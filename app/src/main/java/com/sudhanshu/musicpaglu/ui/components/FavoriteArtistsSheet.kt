package com.sudhanshu.musicpaglu.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.sudhanshu.musicpaglu.data.FavoriteArtist
import com.sudhanshu.musicpaglu.data.FavoriteArtistsStore
import com.sudhanshu.musicpaglu.data.YtMusicRepository
import com.sudhanshu.musicpaglu.data.model.BrowseType
import com.sudhanshu.musicpaglu.data.model.SearchFilter
import com.sudhanshu.musicpaglu.data.model.SearchResult
import com.sudhanshu.musicpaglu.ui.theme.NeoBrutalistPalette
import com.sudhanshu.musicpaglu.ui.theme.neoBrutalistPalette
import com.sudhanshu.musicpaglu.ui.theme.neoBrutalistTheme
import kotlinx.coroutines.delay

private val NON_ALNUM_REGEX = Regex("[^\\p{L}\\p{N}]")

private fun normalizeArtistKey(name: String): String =
    name.trim().lowercase().replace(NON_ALNUM_REGEX, "")

/**
 * Large rotating pool of artist discovery seeds used when browsing without a
 * typed query so users can scroll endlessly and keep discovering new artists
 * with strict zero-duplicate filtering.
 */
private val DISCOVERY_ARTIST_SEEDS = listOf(
    "Arijit Singh",
    "Shreya Ghoshal",
    "Atif Aslam",
    "Pritam",
    "A. R. Rahman",
    "Bollywood singers",
    "Hindi romantic singers",
    "Punjabi singers",
    "Sonu Nigam",
    "Kishore Kumar",
    "Lata Mangeshkar",
    "Diljit Dosanjh",
    "Indie Indian artists",
    "Sufi ghazal singers",
    "Retro Hindi singers",
    "Tamil playback singers",
    "Telugu playback singers",
    "Indian hip hop artists",
    "Pop singers",
    "The Weeknd",
    "Taylor Swift",
    "Billie Eilish",
    "Coldplay",
    "Ed Sheeran",
    "Hip hop rap artists",
    "Lo-fi chill artists",
    "Rock bands",
    "Electronic DJ artists",
    "K-pop artists",
    "R&B soul singers",
    "Classical vocalists",
    "Acoustic indie singers",
    "Marathi playback singers",
    "Bengali singers",
    "Pakistani singers",
    "Global chart artists",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoriteArtistsSheet(
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) { FavoriteArtistsStore.ensureLoaded(context) }

    val selected by FavoriteArtistsStore.artists.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val gridState = rememberLazyGridState()

    val nbP: NeoBrutalistPalette? = if (neoBrutalistTheme()) neoBrutalistPalette() else null
    val accent = nbP?.accentCoral ?: MaterialTheme.colorScheme.primary
    val accentSecondary = nbP?.accentCoral ?: MaterialTheme.colorScheme.tertiary
    val onAccent = nbP?.onAccentCoral ?: MaterialTheme.colorScheme.onPrimary
    val onSurface = nbP?.ink ?: MaterialTheme.colorScheme.onSurface
    val onSurfaceVar = nbP?.inkMuted ?: MaterialTheme.colorScheme.onSurfaceVariant
    val containerSurface = nbP?.surface ?: MaterialTheme.colorScheme.surface
    val cardVariant = nbP?.surface ?: MaterialTheme.colorScheme.surfaceVariant

    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<FavoriteArtist>>(emptyList()) }
    var initialLoading by remember { mutableStateOf(false) }
    var loadingMore by remember { mutableStateOf(false) }
    var continuationToken by remember { mutableStateOf<String?>(null) }
    var nextSeedIndex by remember { mutableIntStateOf(0) }
    var hasMore by remember { mutableStateOf(true) }
    var loadMoreTrigger by remember { mutableIntStateOf(0) }

    // Stable deduplication sets scoped to the current query session.
    val seenIds = remember(query) { HashSet<String>() }
    val seenNames = remember(query) { HashSet<String>() }

    fun filterUnique(candidates: List<FavoriteArtist>): List<FavoriteArtist> {
        val added = mutableListOf<FavoriteArtist>()
        for (a in candidates) {
            val id = a.browseId.trim()
            val normName = normalizeArtistKey(a.name)
            if (id.isBlank() || normName.isBlank()) continue
            if (seenIds.contains(id) || seenNames.contains(normName)) continue
            seenIds.add(id)
            seenNames.add(normName)
            added += a
        }
        return added
    }

    fun extractArtists(items: List<SearchResult>): List<FavoriteArtist> =
        items.filterIsInstance<SearchResult.Browse>()
            .map { it.item }
            .filter { it.type == BrowseType.ARTIST || it.browseId.startsWith("UC") }
            .map { FavoriteArtist(it.browseId, it.title, it.thumbnailUrl) }

    // Initial page load whenever the search query changes.
    LaunchedEffect(query) {
        val trimmed = query.trim()
        if (trimmed.isNotEmpty() && trimmed.length < 2) return@LaunchedEffect

        initialLoading = true
        loadingMore = false
        continuationToken = null
        nextSeedIndex = 0
        hasMore = true
        seenIds.clear()
        seenNames.clear()

        if (trimmed.isNotEmpty()) delay(260)

        val initialBatch = mutableListOf<FavoriteArtist>()
        if (trimmed.isEmpty()) {
            // Show already-loved artists first so the grid feels personal immediately.
            initialBatch += filterUnique(selected)
            var idx = 0
            while (idx < DISCOVERY_ARTIST_SEEDS.size && initialBatch.size < 18) {
                val page = runCatching {
                    YtMusicRepository.searchPage(DISCOVERY_ARTIST_SEEDS[idx], SearchFilter.ARTISTS).getOrNull()
                }.getOrNull()
                if (page != null) {
                    initialBatch += filterUnique(extractArtists(page.rows))
                    continuationToken = page.continuation
                }
                idx++
            }
            nextSeedIndex = idx
            hasMore = continuationToken != null || nextSeedIndex < DISCOVERY_ARTIST_SEEDS.size
        } else {
            val page = runCatching {
                YtMusicRepository.searchPage(trimmed, SearchFilter.ARTISTS).getOrNull()
            }.getOrNull()
            if (page != null) {
                initialBatch += filterUnique(extractArtists(page.rows))
                continuationToken = page.continuation
            }
            hasMore = continuationToken != null
        }

        results = initialBatch
        initialLoading = false
        runCatching { gridState.scrollToItem(0) }
    }

    // Infinite scroll trigger when nearing the bottom of the grid.
    val shouldLoadMore by remember {
        derivedStateOf {
            val layout = gridState.layoutInfo
            val total = layout.totalItemsCount
            if (total == 0) return@derivedStateOf false
            val lastVisible = layout.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisible >= total - 6
        }
    }

    LaunchedEffect(shouldLoadMore, hasMore, initialLoading, loadingMore) {
        if (shouldLoadMore && hasMore && !initialLoading && !loadingMore) {
            loadMoreTrigger++
        }
    }

    LaunchedEffect(loadMoreTrigger) {
        if (loadMoreTrigger == 0 || !hasMore || initialLoading || loadingMore) return@LaunchedEffect
        val trimmed = query.trim()
        loadingMore = true

        val newlyAdded = mutableListOf<FavoriteArtist>()
        val targetBatchSize = 12
        var safetyHops = 0

        while (newlyAdded.size < targetBatchSize && safetyHops < 5) {
            safetyHops++
            val token = continuationToken
            if (token != null) {
                val page = runCatching {
                    YtMusicRepository.searchContinuation(token, SearchFilter.ARTISTS).getOrNull()
                }.getOrNull()
                continuationToken = page?.continuation
                if (page != null) {
                    newlyAdded += filterUnique(extractArtists(page.rows))
                }
                if (trimmed.isNotEmpty() && continuationToken == null) {
                    hasMore = false
                    break
                }
            } else if (trimmed.isEmpty() && nextSeedIndex < DISCOVERY_ARTIST_SEEDS.size) {
                val seed = DISCOVERY_ARTIST_SEEDS[nextSeedIndex++]
                val page = runCatching {
                    YtMusicRepository.searchPage(seed, SearchFilter.ARTISTS).getOrNull()
                }.getOrNull()
                continuationToken = page?.continuation
                if (page != null) {
                    newlyAdded += filterUnique(extractArtists(page.rows))
                }
            } else {
                hasMore = false
                break
            }
        }

        if (newlyAdded.isNotEmpty()) {
            results = results + newlyAdded
        }
        hasMore = continuationToken != null || (trimmed.isEmpty() && nextSeedIndex < DISCOVERY_ARTIST_SEEDS.size)
        loadingMore = false
    }

    val fieldShape = if (nbP != null) RoundedCornerShape(10.dp) else RoundedCornerShape(18.dp)
    val chipShape = if (nbP != null) RoundedCornerShape(8.dp) else RoundedCornerShape(50)

    SlideDownBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = containerSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 20.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(if (nbP != null) RoundedCornerShape(10.dp) else CircleShape)
                        .then(
                            if (nbP != null) {
                                Modifier
                                    .background(accent, RoundedCornerShape(10.dp))
                                    .border(2.dp, nbP.border, RoundedCornerShape(10.dp))
                            } else {
                                Modifier.background(
                                    Brush.linearGradient(
                                        colors = listOf(accent, accentSecondary),
                                    ),
                                )
                            },
                        ),
                ) {
                    ArtistHeartIcon(
                        filled = true,
                        tint = if (nbP != null) nbP.ink else onAccent,
                        innerTint = accent,
                        size = 21.dp,
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Favorite Artists",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = if (nbP != null) FontWeight.Black else FontWeight.Bold,
                        color = onSurface,
                    )
                    Text(
                        text = when (selected.size) {
                            0 -> "Tap artists you love to build your mix"
                            1 -> "1 artist loved"
                            else -> "${selected.size} artists loved"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = onSurfaceVar,
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = onSurface)
                }
            }

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                placeholder = {
                    Text(
                        text = "Search artists or singers...",
                        color = onSurfaceVar.copy(alpha = 0.78f),
                    )
                },
                leadingIcon = {
                    Icon(
                        Icons.Rounded.Search,
                        contentDescription = null,
                        tint = onSurfaceVar,
                    )
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = onSurfaceVar)
                        }
                    }
                },
                shape = fieldShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = onSurface,
                    unfocusedTextColor = onSurface,
                    cursorColor = accent,
                    focusedBorderColor = nbP?.border ?: accent,
                    unfocusedBorderColor = nbP?.border ?: onSurface.copy(alpha = 0.22f),
                    focusedContainerColor = cardVariant.copy(alpha = if (nbP != null) 1f else 0.42f),
                    unfocusedContainerColor = cardVariant.copy(alpha = if (nbP != null) 1f else 0.30f),
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            if (selected.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                ) {
                    selected.forEach { artist ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(chipShape)
                                .background(
                                    if (nbP != null) accent.copy(alpha = 0.22f)
                                    else accent.copy(alpha = 0.16f),
                                )
                                .border(
                                    width = if (nbP != null) 1.5.dp else 1.dp,
                                    color = if (nbP != null) nbP.border else accent.copy(alpha = 0.45f),
                                    shape = chipShape,
                                )
                                .clickable { FavoriteArtistsStore.remove(context, artist.browseId) }
                                .padding(start = 6.dp, end = 10.dp, top = 5.dp, bottom = 5.dp),
                        ) {
                            if (!artist.thumbnailUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = artist.thumbnailUrl,
                                    contentDescription = artist.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape),
                                )
                                Spacer(Modifier.width(6.dp))
                            }
                            Text(
                                text = artist.name,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = onSurface,
                                maxLines = 1,
                            )
                            Spacer(Modifier.width(5.dp))
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = "Remove",
                                tint = onSurfaceVar,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 280.dp, max = 480.dp),
            ) {
                when {
                    initialLoading -> CircularProgressIndicator(
                        color = accent,
                        modifier = Modifier.align(Alignment.Center),
                    )
                    results.isEmpty() -> Text(
                        text = "No artists found. Try another name.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = onSurfaceVar,
                        modifier = Modifier.align(Alignment.Center),
                    )
                    else -> LazyVerticalGrid(
                        state = gridState,
                        columns = GridCells.Fixed(3),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                        contentPadding = PaddingValues(top = 4.dp, bottom = 16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        items(results, key = { it.browseId }) { artist ->
                            val isPicked = selected.any { it.browseId == artist.browseId }
                            ArtistCircleTile(
                                artist = artist,
                                selected = isPicked,
                                accent = accent,
                                onAccent = onAccent,
                                surface = containerSurface,
                                surfaceVariant = cardVariant,
                                onSurface = onSurface,
                                onSurfaceVar = onSurfaceVar,
                                nbP = nbP,
                                onClick = { FavoriteArtistsStore.toggle(context, artist) },
                            )
                        }
                        if (loadingMore) {
                            item(span = { GridItemSpan(3) }) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp),
                                ) {
                                    CircularProgressIndicator(
                                        color = accent,
                                        strokeWidth = 2.5.dp,
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ArtistCircleTile(
    artist: FavoriteArtist,
    selected: Boolean,
    accent: Color,
    onAccent: Color,
    surface: Color,
    surfaceVariant: Color,
    onSurface: Color,
    onSurfaceVar: Color,
    nbP: NeoBrutalistPalette?,
    onClick: () -> Unit,
) {
    val avatarScale by animateFloatAsState(
        targetValue = if (selected) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "artistCircleScale",
    )
    val ringColor by animateColorAsState(
        targetValue = if (selected) accent else Color.Transparent,
        animationSpec = tween(220),
        label = "artistRingColor",
    )
    val badgeBg by animateColorAsState(
        targetValue = if (selected) accent else surfaceVariant.copy(alpha = if (nbP != null) 1f else 0.92f),
        animationSpec = tween(200),
        label = "artistBadgeBg",
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(92.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(86.dp)
                    .graphicsLayer {
                        scaleX = avatarScale
                        scaleY = avatarScale
                    }
                    .clip(CircleShape)
                    .border(
                        width = when {
                            selected -> 2.5.dp
                            nbP != null -> 2.dp
                            else -> 1.dp
                        },
                        color = when {
                            selected -> ringColor
                            nbP != null -> nbP.border
                            else -> onSurface.copy(alpha = 0.14f)
                        },
                        shape = CircleShape,
                    )
                    .padding(if (selected) 3.dp else 0.dp)
                    .clip(CircleShape)
                    .background(surfaceVariant),
            ) {
                if (!artist.thumbnailUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = artist.thumbnailUrl,
                        contentDescription = artist.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape),
                    )
                } else {
                    Icon(
                        Icons.Rounded.Person,
                        contentDescription = null,
                        tint = onSurfaceVar,
                        modifier = Modifier.size(34.dp),
                    )
                }
                if (selected) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(accent.copy(alpha = 0.16f)),
                    )
                }
            }

            // Floating Artist-Heart badge on bottom-right of the circle
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(badgeBg)
                    .border(
                        width = 1.5.dp,
                        color = nbP?.border ?: surface,
                        shape = CircleShape,
                    ),
            ) {
                AnimatedArtistHeart(
                    liked = selected,
                    tint = if (selected) onAccent else onSurfaceVar,
                    innerTint = if (selected) accent else surfaceVariant,
                    burstColor = accent,
                    size = 16.dp,
                )
            }
        }

        Spacer(Modifier.height(7.dp))

        Text(
            text = artist.name,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) onSurface else onSurface.copy(alpha = 0.85f),
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 2.dp),
        )
    }
}
