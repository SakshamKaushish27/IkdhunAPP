package com.ikdhun.app.data.repository

import com.ikdhun.app.data.model.PublicProfile
import com.ikdhun.app.data.model.PublicProfileFeed
import com.ikdhun.app.data.model.PublicSoulEpisode
import com.ikdhun.app.data.model.PublicSnippet
import com.ikdhun.app.data.model.PublicTrailer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.io.Reader
import java.net.HttpURLConnection
import java.net.URL

class PublicProfileRepository {
    suspend fun fetchFeed(): PublicProfileFeed = withContext(Dispatchers.IO) {
        val connection = URL("$BASE_URL/api/mobile/public-profiles")
            .openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = CONNECT_TIMEOUT_MS
            connection.readTimeout = READ_TIMEOUT_MS
            connection.instanceFollowRedirects = false
            connection.setRequestProperty("Accept", "application/json")

            val status = connection.responseCode
            val stream = if (status in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            }
            val contentLength = connection.contentLengthLong
            if (contentLength > MAX_RESPONSE_CHARACTERS) {
                throw IOException("The profile feed response is too large.")
            }
            val body = stream?.bufferedReader()?.use(::readLimited).orEmpty()

            if (status == 429) {
                throw IOException("Too many refreshes. Please try again shortly.")
            }
            if (status !in 200..299) {
                throw IOException("Public profiles are temporarily unavailable (HTTP $status).")
            }

            parseFeed(body)
        } finally {
            connection.disconnect()
        }
    }

    private fun parseFeed(body: String): PublicProfileFeed {
        try {
            val response = JSONObject(body)
            if (response.optInt("version") != RESPONSE_VERSION) {
                throw IOException("The profile service returned an unsupported response.")
            }
            val profiles = response.optJSONArray("profiles")
                ?: throw IOException("The profile service returned an invalid response.")
            val trailers = response.optJSONArray("trailers")
                ?: throw IOException("The profile service returned invalid trailer data.")
            val episodes = response.optJSONArray("soulEpisodes")
                ?: throw IOException("The profile service returned invalid podcast data.")

            val parsedProfiles = buildList(profiles.length()) {
                for (index in 0 until profiles.length()) {
                    val profile = profiles.optJSONObject(index)
                        ?: throw IOException("The profile service returned an invalid profile.")
                    val id = profile.optString("id").trim()
                    val name = profile.optString("name").trim()
                    if (id.isEmpty() || name.isEmpty()) {
                        throw IOException("The profile service returned an invalid profile.")
                    }

                    val trailerIds = profile.optJSONArray("trailerIds")
                    val snippets = profile.optJSONArray("snippets")
                    add(
                        PublicProfile(
                            id = id,
                            name = name,
                            city = profile.optString("city").trim(),
                            trailerIds = buildList {
                                if (trailerIds != null) {
                                    for (trailerIndex in 0 until trailerIds.length()) {
                                        trailerIds.optString(trailerIndex)
                                            .takeIf(String::isNotBlank)
                                            ?.let(::add)
                                    }
                                }
                            },
                            snippets = buildList {
                                if (snippets != null) {
                                    for (snippetIndex in 0 until snippets.length()) {
                                        val snippet = snippets.optJSONObject(snippetIndex) ?: continue
                                        val snippetId = snippet.optString("id").trim()
                                        val title = snippet.optString("title").trim()
                                        val embedUrl = snippet.optString("embedUrl").trim()
                                        if (snippetId.isNotEmpty() && title.isNotEmpty() && embedUrl.isNotEmpty()) {
                                            add(PublicSnippet(snippetId, title, embedUrl))
                                        }
                                    }
                                }
                            }
                        )
                    )
                }
            }
            val parsedTrailers = buildList(trailers.length()) {
                for (index in 0 until trailers.length()) {
                    val trailer = trailers.optJSONObject(index)
                        ?: throw IOException("The profile service returned an invalid trailer.")
                    add(
                        PublicTrailer(
                            id = requiredString(trailer, "id", "trailer"),
                            title = requiredString(trailer, "title", "trailer"),
                            location = trailer.optString("location").trim(),
                            date = trailer.optString("date").trim(),
                            description = trailer.optString("description").trim(),
                            embedUrl = requiredString(trailer, "embedUrl", "trailer")
                        )
                    )
                }
            }
            val parsedEpisodes = buildList(episodes.length()) {
                for (index in 0 until episodes.length()) {
                    val episode = episodes.optJSONObject(index)
                        ?: throw IOException("The profile service returned an invalid podcast episode.")
                    add(
                        PublicSoulEpisode(
                            id = requiredString(episode, "id", "podcast episode"),
                            name = requiredString(episode, "name", "podcast episode"),
                            embedUrl = requiredString(episode, "embedUrl", "podcast episode")
                        )
                    )
                }
            }
            return PublicProfileFeed(parsedProfiles, parsedTrailers, parsedEpisodes)
        } catch (error: JSONException) {
            throw IOException("The profile service returned invalid JSON.", error)
        }
    }

    private fun requiredString(
        value: JSONObject,
        key: String,
        itemName: String
    ): String {
        val result = value.optString(key).trim()
        if (result.isEmpty() || result == "null") {
            throw IOException("The profile service returned an invalid $itemName.")
        }
        return result
    }

    private fun readLimited(reader: Reader): String {
        val result = StringBuilder()
        val buffer = CharArray(8_192)
        while (true) {
            val count = reader.read(buffer)
            if (count == -1) break
            if (result.length + count > MAX_RESPONSE_CHARACTERS) {
                throw IOException("The profile feed response is too large.")
            }
            result.append(buffer, 0, count)
        }
        return result.toString()
    }

    private companion object {
        const val BASE_URL = "https://www.ikdhun.com"
        const val CONNECT_TIMEOUT_MS = 10_000
        const val READ_TIMEOUT_MS = 15_000
        const val MAX_RESPONSE_CHARACTERS = 2_000_000
        const val RESPONSE_VERSION = 2
    }
}
