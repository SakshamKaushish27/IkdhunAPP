package com.ikdhun.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class DiscoveryFeature(
    val number: String,
    val eyebrow: String,
    val title: String,
    val description: String,
    val imageLabel: String,
    val icon: ImageVector,
    val colors: List<Color>
)

private val discoveryFeatures = listOf(
    DiscoveryFeature(
        number = "01",
        eyebrow = "START HERE",
        title = "Meetup trailers",
        description = "See the chemistry in real meetups.",
        imageLabel = "FROM OUR CIRCLES",
        icon = Icons.Outlined.PlayArrow,
        colors = listOf(Color(0xFFE8D7B8), Color(0xFFF5EBDD))
    ),
    DiscoveryFeature(
        number = "02",
        eyebrow = "DISCOVER PEOPLE",
        title = "Ikdhunites",
        description = "Meet the people behind the conversations.",
        imageLabel = "REAL CONVERSATIONS",
        icon = Icons.Outlined.Groups,
        colors = listOf(Color(0xFFE8CFC5), Color(0xFFF7E8DB))
    ),
    DiscoveryFeature(
        number = "03",
        eyebrow = "SOULS · ON RECORD",
        title = "Soul Podcasts",
        description = "Longer conversations. Deeper stories.",
        imageLabel = "SOUL PODCASTS",
        icon = Icons.Outlined.Headphones,
        colors = listOf(Color(0xFFD8DFD1), Color(0xFFEEF0E6))
    )
)

@Composable
fun HomeScreen(
    onDiscover: () -> Unit,
    onJoin: () -> Unit
) {
    var howItWorksOpen by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = buildAnnotatedString {
                            append("ikdhun")
                            withStyle(SpanStyle(color = MaterialTheme.colorScheme.tertiary)) {
                                append(".")
                            }
                        },
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-1.5).sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = { howItWorksOpen = true }) {
                            Text("How it works")
                        }
                        Button(
                            onClick = onJoin,
                            contentPadding = PaddingValues(horizontal = 15.dp, vertical = 9.dp),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text("Join Ikdhun")
                        }
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.tertiary)
                        )
                        Text(
                            text = "  REAL PEOPLE. REAL CONVERSATIONS.  ·  INTRODUCED WITH CARE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 0.7.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }

                Spacer(Modifier.height(28.dp))
                Text(
                    text = "GOOD COMPANY HAS NO PIN CODE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 1.5.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.tertiary
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = buildAnnotatedString {
                        append("Design your own\n")
                        withStyle(
                            SpanStyle(
                                color = MaterialTheme.colorScheme.primary,
                                fontStyle = FontStyle.Italic
                            )
                        ) {
                            append("social life.")
                        }
                    },
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Serif,
                        fontWeight = FontWeight.Normal,
                        fontSize = 43.sp,
                        lineHeight = 45.sp,
                        letterSpacing = (-1.6).sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Find your kind of people, wherever you are.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(Modifier.height(18.dp))
                OutlinedButton(
                    onClick = { howItWorksOpen = true },
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 17.dp, vertical = 11.dp)
                ) {
                    Text("How Ikdhun works")
                    Spacer(Modifier.size(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                }

                Spacer(Modifier.height(34.dp))
                Text(
                    text = "Explore Ikdhun.",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Serif,
                        fontWeight = FontWeight.Normal,
                        letterSpacing = (-0.8).sp
                    )
                )
                Text(
                    text = "Start anywhere. No account needed.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                )
            }
        }
        items(discoveryFeatures.size) { index ->
            DiscoveryFeatureCard(
                feature = discoveryFeatures[index],
                onClick = onDiscover,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 7.dp)
            )
        }
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(Modifier.height(25.dp))
                PhilosophyCard()
            }
        }
    }

    if (howItWorksOpen) {
        HowItWorksDialog(onDismiss = { howItWorksOpen = false }, onJoin = onJoin)
    }
}

@Composable
private fun DiscoveryFeatureCard(
    feature: DiscoveryFeature,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
                    .background(Brush.linearGradient(feature.colors))
                    .padding(18.dp)
            ) {
                Text(
                    text = feature.imageLabel,
                    modifier = Modifier.align(Alignment.TopStart),
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 1.3.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = feature.number,
                    modifier = Modifier.align(Alignment.BottomStart),
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Serif,
                        fontWeight = FontWeight.Normal,
                        fontSize = 48.sp,
                        letterSpacing = (-2).sp
                    ),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.68f)
                )
                Surface(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(54.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.84f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = feature.icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(25.dp)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.8f))
                )
            }
            Column(modifier = Modifier.padding(horizontal = 17.dp, vertical = 15.dp)) {
                Text(
                    text = feature.eyebrow,
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 1.1.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.tertiary
                )
                Text(
                    text = feature.title,
                    modifier = Modifier.padding(top = 5.dp),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Serif,
                        fontWeight = FontWeight.Normal,
                        letterSpacing = (-0.4).sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = feature.description,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                        contentDescription = "Explore ${feature.title}",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(start = 8.dp).size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PhilosophyCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(modifier = Modifier.padding(22.dp)) {
            Text(
                text = "WHY IKDHUN EXISTS",
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 1.4.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.tertiary
            )
            Text(
                text = "No one is ordinary once you have the patience to listen to their story.",
                modifier = Modifier.padding(top = 10.dp),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Serif,
                    fontWeight = FontWeight.Normal,
                    fontStyle = FontStyle.Italic,
                    lineHeight = 30.sp
                ),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Thoughtful conversations can bring your kind of people a little closer.",
                modifier = Modifier.padding(top = 9.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

@Composable
private fun HowItWorksDialog(
    onDismiss: () -> Unit,
    onJoin: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "How Ikdhun works.",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Serif,
                    fontWeight = FontWeight.Normal
                )
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = "Explore freely and join the conversations you like. Everyone is welcome to express interest.",
                    style = MaterialTheme.typography.bodyMedium
                )
                HowStep("01", "Find your vibe", "Watch meetup trailers, Ikdhunite videos and Soul Podcasts.")
                HowStep("02", "Tell us what you love", "Save the people and conversations that feel right for you.")
                HowStep("03", "Come to a meetup", "We help you find a small, hosted conversation. Introductions are mutual.")
                HowStep("04", "Stay connected", "Keep discovering new people and weekly rooms.")
            }
        },
        confirmButton = {
            Button(
                onClick = onJoin,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Join Ikdhun")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        },
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Composable
private fun HowStep(number: String, title: String, description: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(11.dp)) {
        Text(
            text = number,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = androidx.compose.ui.text.font.FontFamily.Serif,
                color = MaterialTheme.colorScheme.tertiary
            )
        )
        Column {
            Text(title, style = MaterialTheme.typography.labelLarge)
            Text(
                description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}
