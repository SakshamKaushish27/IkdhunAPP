package com.ikdhun.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ikdhun.app.components.EmbeddedVideo
import com.ikdhun.app.data.model.PublicProfile
import com.ikdhun.app.data.model.PublicProfileFeed
import com.ikdhun.app.data.model.PublicSoulEpisode
import com.ikdhun.app.data.model.PublicTrailer
import com.ikdhun.app.data.repository.PublicProfileRepository
import java.io.IOException

private val discoveryCategories = listOf(
    "All",
    "Meetup trailers",
    "Ikdhunites",
    "Soul Podcasts"
)

private sealed interface ProfileFeedState {
    data object Loading : ProfileFeedState
    data class Loaded(val feed: PublicProfileFeed) : ProfileFeedState
    data class Failed(val message: String) : ProfileFeedState
}

@Composable
fun DiscoverScreen() {
    var selectedCategory by remember { mutableStateOf("All") }
    var refreshKey by remember { mutableIntStateOf(0) }
    var feedState by remember { mutableStateOf<ProfileFeedState>(ProfileFeedState.Loading) }
    var activeVideoKey by remember { mutableStateOf<String?>(null) }
    val repository = remember { PublicProfileRepository() }

    LaunchedEffect(refreshKey) {
        feedState = ProfileFeedState.Loading
        feedState = try {
            activeVideoKey = null
            ProfileFeedState.Loaded(repository.fetchFeed())
        } catch (error: IOException) {
            ProfileFeedState.Failed(
                error.message ?: "Could not load public videos and profiles. Please try again."
            )
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Explore Ikdhun.",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Normal,
                    letterSpacing = (-0.8).sp
                )
            )
            Text(
                text = "Start anywhere. No account needed.",
                modifier = Modifier.padding(top = 5.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                discoveryCategories.forEach { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        label = { Text(category) }
                    )
                }
            }
        }

        when (val state = feedState) {
            ProfileFeedState.Loading -> item {
                FeedMessage {
                    CircularProgressIndicator(
                        modifier = Modifier.size(28.dp),
                        strokeWidth = 2.dp
                    )
                    Text(
                        text = "Loading public profiles…",
                        modifier = Modifier.padding(top = 12.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            is ProfileFeedState.Failed -> item {
                FeedMessage {
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Button(
                        onClick = { refreshKey += 1 },
                        modifier = Modifier.padding(top = 14.dp)
                    ) {
                        Text("Try again")
                    }
                }
            }

            is ProfileFeedState.Loaded -> {
                val trailerTitles = state.feed.trailers.associate { it.id to it.title }

                if (selectedCategory == "All" || selectedCategory == "Meetup trailers") {
                    item { FeedSectionHeading("MEETUP TRAILERS") }
                    if (state.feed.trailers.isEmpty()) {
                        item {
                            FeedMessage {
                                Icon(
                                    imageVector = Icons.Outlined.Explore,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "No public meetup trailers are available right now.",
                                    modifier = Modifier.padding(top = 12.dp),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    } else {
                        items(state.feed.trailers, key = { "trailer-${it.id}" }) { trailer ->
                            PublicTrailerCard(
                                trailer = trailer,
                                isPlaying = activeVideoKey == "trailer:${trailer.id}",
                                onPlay = {
                                    activeVideoKey = if (activeVideoKey == "trailer:${trailer.id}") {
                                        null
                                    } else {
                                        "trailer:${trailer.id}"
                                    }
                                }
                            )
                        }
                    }
                }

                if (selectedCategory == "All" || selectedCategory == "Soul Podcasts") {
                    item { FeedSectionHeading("IKDHUN SOULS · PUBLISHED STORIES") }
                    if (state.feed.soulEpisodes.isEmpty()) {
                        item {
                            FeedMessage {
                                Text(
                                    text = "No published Soul Podcasts are available right now.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    } else {
                        items(state.feed.soulEpisodes, key = { "soul-${it.id}" }) { episode ->
                            PublicSoulEpisodeCard(
                                episode = episode,
                                isPlaying = activeVideoKey == "soul:${episode.id}",
                                onPlay = {
                                    activeVideoKey = if (activeVideoKey == "soul:${episode.id}") {
                                        null
                                    } else {
                                        "soul:${episode.id}"
                                    }
                                }
                            )
                        }
                    }
                }

                if (selectedCategory == "All" || selectedCategory == "Ikdhunites") {
                    item { FeedSectionHeading("REAL PEOPLE · PUBLIC PROFILES") }
                    if (state.feed.profiles.isEmpty()) {
                        item {
                            FeedMessage {
                                Icon(
                                    imageVector = Icons.Outlined.Explore,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "No public profiles are available right now.",
                                    modifier = Modifier.padding(top = 12.dp),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    } else {
                        items(state.feed.profiles, key = { "profile-${it.id}" }) { profile ->
                            PublicProfileCard(
                                profile = profile,
                                trailerTitles = trailerTitles,
                                activeVideoKey = activeVideoKey,
                                onPlaySnippet = { snippetKey ->
                                    activeVideoKey = if (activeVideoKey == snippetKey) null else snippetKey
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeedSectionHeading(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(top = 8.dp, bottom = 2.dp),
        style = MaterialTheme.typography.labelSmall.copy(
            letterSpacing = 1.1.sp,
            fontWeight = FontWeight.Bold
        ),
        color = MaterialTheme.colorScheme.tertiary
    )
}

@Composable
private fun FeedMessage(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            content = content
        )
    }
}

@Composable
private fun PublicTrailerCard(
    trailer: PublicTrailer,
    isPlaying: Boolean,
    onPlay: () -> Unit
) {
    MediaCard(
        title = trailer.title,
        subtitle = listOf(trailer.location, trailer.date)
            .filter(String::isNotBlank)
            .joinToString(" · "),
        description = trailer.description,
        embedUrl = trailer.embedUrl,
        isPlaying = isPlaying,
        onPlay = onPlay
    )
}

@Composable
private fun PublicSoulEpisodeCard(
    episode: PublicSoulEpisode,
    isPlaying: Boolean,
    onPlay: () -> Unit
) {
    MediaCard(
        title = episode.name,
        subtitle = "Ikdhun Souls · published conversation",
        description = "A longer story from the Ikdhun Souls channel.",
        embedUrl = episode.embedUrl,
        isPlaying = isPlaying,
        onPlay = onPlay
    )
}

@Composable
private fun MediaCard(
    title: String,
    subtitle: String,
    description: String,
    embedUrl: String,
    isPlaying: Boolean,
    onPlay: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(17.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.SemiBold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            if (description.isNotBlank()) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (isPlaying) {
                EmbeddedVideo(embedUrl = embedUrl, title = title)
            }
            Button(onClick = onPlay) {
                Icon(
                    imageVector = Icons.Outlined.PlayArrow,
                    contentDescription = null
                )
                Text(if (isPlaying) "Close video" else "Play video")
            }
        }
    }
}

@Composable
private fun PublicProfileCard(
    profile: PublicProfile,
    trailerTitles: Map<String, String>,
    activeVideoKey: String?,
    onPlaySnippet: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(17.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = profile.name.first().uppercase(),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Normal
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Column(modifier = Modifier.padding(start = 14.dp)) {
                    Text(
                        text = profile.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (profile.city.isNotBlank()) {
                        Text(
                            text = profile.city,
                            modifier = Modifier.padding(top = 3.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
            profile.snippets.take(5).forEach { snippet ->
                val videoKey = "snippet:${profile.id}:${snippet.id}"
                val isPlaying = activeVideoKey == videoKey
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = snippet.title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (isPlaying) {
                        EmbeddedVideo(embedUrl = snippet.embedUrl, title = snippet.title)
                    }
                    Button(onClick = { onPlaySnippet(videoKey) }) {
                        Icon(
                            imageVector = Icons.Outlined.PlayArrow,
                            contentDescription = null
                        )
                        Text(if (isPlaying) "Close video" else "Play conversation")
                    }
                }
            }
            val linkedTrailers = profile.trailerIds.mapNotNull(trailerTitles::get)
            if (linkedTrailers.isNotEmpty()) {
                Text(
                    text = "Meetup videos: ${linkedTrailers.joinToString()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            } else if (profile.trailerIds.isNotEmpty()) {
                Text(
                    text = "Featured in ${profile.trailerIds.size} meetup conversation(s)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}
