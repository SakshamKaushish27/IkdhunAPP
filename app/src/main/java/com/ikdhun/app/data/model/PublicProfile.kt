package com.ikdhun.app.data.model

data class PublicProfile(
    val id: String,
    val name: String,
    val city: String,
    val trailerIds: List<String>,
    val snippets: List<PublicSnippet>
)

data class PublicProfileFeed(
    val profiles: List<PublicProfile>,
    val trailers: List<PublicTrailer>,
    val soulEpisodes: List<PublicSoulEpisode>
)

data class PublicTrailer(
    val id: String,
    val title: String,
    val location: String,
    val date: String,
    val description: String,
    val embedUrl: String
)

data class PublicSoulEpisode(
    val id: String,
    val name: String,
    val embedUrl: String
)

data class PublicSnippet(
    val id: String,
    val title: String,
    val embedUrl: String
)
