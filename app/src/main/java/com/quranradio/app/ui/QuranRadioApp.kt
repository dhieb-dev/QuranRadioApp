package com.quranradio.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.TextDecrease
import androidx.compose.material.icons.filled.TextIncrease
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quranradio.app.data.model.RadioStation
import com.quranradio.app.data.model.Reciter
import com.quranradio.app.data.model.SurahMeta
import com.quranradio.app.data.model.SurahTextData
import com.quranradio.app.player.NowPlayingState
import com.quranradio.app.player.PlaybackType
import com.quranradio.app.ui.theme.GoldAccent
import java.util.Locale

private enum class AppTab(val title: String) {
    QURAN("القرآن"),
    RECITERS("التلاوات"),
    RADIO("الراديو")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranRadioApp(viewModel: MainViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val playbackState by viewModel.playbackState.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        if (uiState.readerSurah != null || uiState.isReaderLoading || uiState.readerError != null) {
            SurahReaderScreen(
                surah = uiState.readerSurah,
                isLoading = uiState.isReaderLoading,
                error = uiState.readerError,
                fontSizeSp = uiState.readerFontSizeSp,
                onBack = { viewModel.closeSurahReader() },
                onIncreaseFont = { viewModel.adjustReaderFontSize(2f) },
                onDecreaseFont = { viewModel.adjustReaderFontSize(-2f) },
                onPlaySurah = { num -> viewModel.playSurah(num) },
                playbackState = playbackState,
                onTogglePlayPause = { viewModel.playerManager.togglePlayPause() }
            )
            return@CompositionLocalProvider
        }

        val currentTab = AppTab.entries[selectedTab]

        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "نور القرآن والراديو",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = when (currentTab) {
                                    AppTab.QURAN -> "تصفح واقرأ السور الكريمة"
                                    AppTab.RECITERS -> "استمع إلى أشهر القراء"
                                    AppTab.RADIO -> "بث مباشر على مدار الساعة"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = { viewModel.loadAllData() }) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "تحديث البيانات",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            },
            bottomBar = {
                Column {
                    AnimatedVisibility(visible = playbackState.hasActiveMedia) {
                        MiniPlayerBar(
                            state = playbackState,
                            onTogglePlayPause = { viewModel.playerManager.togglePlayPause() },
                            onNext = { viewModel.playNextSurah() },
                            onPrevious = { viewModel.playPreviousSurah() },
                            onSeek = { viewModel.playerManager.seekTo(it) },
                            onClose = { viewModel.playerManager.stop() }
                        )
                    }
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        AppTab.entries.forEachIndexed { index, tab ->
                            NavigationBarItem(
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
                                icon = {
                                    Icon(
                                        imageVector = when (tab) {
                                            AppTab.QURAN -> Icons.AutoMirrored.Filled.MenuBook
                                            AppTab.RECITERS -> Icons.Default.Headphones
                                            AppTab.RADIO -> Icons.Default.Radio
                                        },
                                        contentDescription = tab.title
                                    )
                                },
                                label = { Text(tab.title) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                when {
                    uiState.isLoading -> LoadingState()
                    uiState.error != null -> ErrorState(
                        message = uiState.error!!,
                        onRetry = { viewModel.loadAllData() }
                    )
                    else -> when (currentTab) {
                        AppTab.QURAN -> QuranTabScreen(
                            suwar = uiState.suwar,
                            activeReciterName = uiState.selectedReciter?.name,
                            playbackState = playbackState,
                            onReadSurah = { viewModel.openSurahReader(it.id) },
                            onPlaySurah = { viewModel.playSurah(it.id) }
                        )
                        AppTab.RECITERS -> RecitersTabScreen(
                            reciters = uiState.reciters,
                            suwar = uiState.suwar,
                            selectedReciter = uiState.selectedReciter,
                            selectedMoshaf = uiState.selectedMoshaf,
                            playbackState = playbackState,
                            onSelectReciter = { viewModel.selectReciter(it) },
                            onSelectMoshaf = { viewModel.selectMoshaf(it) },
                            onPlaySurah = { num -> viewModel.playSurah(num) }
                        )
                        AppTab.RADIO -> RadioTabScreen(
                            radios = uiState.radios,
                            favoriteIds = uiState.favoriteRadioIds,
                            showFavoritesOnly = uiState.showFavoritesOnly,
                            playbackState = playbackState,
                            onToggleFavoritesFilter = { viewModel.toggleFavoritesFilter() },
                            onToggleFavorite = { viewModel.toggleFavoriteRadio(it) },
                            onPlayRadio = { viewModel.playRadio(it) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuranTabScreen(
    suwar: List<SurahMeta>,
    activeReciterName: String?,
    playbackState: NowPlayingState,
    onReadSurah: (SurahMeta) -> Unit,
    onPlaySurah: (SurahMeta) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(suwar, query) {
        if (query.isBlank()) suwar
        else suwar.filter { it.name.contains(query.trim()) || it.id.toString() == query.trim() }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            placeholder = { Text("ابحث عن سورة بالاسم أو الرقم...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Default.Close, contentDescription = "مسح")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )

        if (!activeReciterName.isNullOrBlank()) {
            Text(
                text = "القارئ الافتراضي للتشغيل: $activeReciterName",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 2.dp)
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered, key = { it.id }) { surah ->
                val isCurrent = playbackState.type == PlaybackType.SURAH &&
                    playbackState.surahNumber == surah.id
                SurahCard(
                    surah = surah,
                    isCurrent = isCurrent,
                    isPlaying = isCurrent && playbackState.isPlaying,
                    onClick = { onReadSurah(surah) },
                    onPlayClick = { onPlaySurah(surah) }
                )
            }
        }
    }
}

@Composable
private fun SurahCard(
    surah: SurahMeta,
    isCurrent: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onPlayClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .then(
                if (isCurrent) Modifier.border(
                    width = 1.5.dp,
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(16.dp)
                ) else Modifier
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = surah.id.toString(),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "سورة ${surah.name}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${surah.revelationLabel} • ص ${surah.startPage}-${surah.endPage}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onPlayClick,
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(
                        if (isCurrent) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.primaryContainer
                    )
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.GraphicEq else Icons.Default.PlayArrow,
                    contentDescription = "تشغيل السورة",
                    tint = if (isCurrent) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
private fun RecitersTabScreen(
    reciters: List<Reciter>,
    suwar: List<SurahMeta>,
    selectedReciter: Reciter?,
    selectedMoshaf: com.quranradio.app.data.model.Moshaf?,
    playbackState: NowPlayingState,
    onSelectReciter: (Reciter) -> Unit,
    onSelectMoshaf: (com.quranradio.app.data.model.Moshaf) -> Unit,
    onPlaySurah: (Int) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var pickingReciter by remember { mutableStateOf(selectedReciter == null) }

    val filteredReciters = remember(reciters, query) {
        if (query.isBlank()) reciters
        else reciters.filter { it.name.contains(query.trim()) }
    }

    val suwarMap = remember(suwar) { suwar.associateBy { it.id } }

    Column(modifier = Modifier.fillMaxSize()) {
        if (!pickingReciter && selectedReciter != null && selectedMoshaf != null) {
            // Selected reciter header
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedReciter.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "${selectedMoshaf.name} • ${selectedMoshaf.surahTotal} سورة",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                        Button(onClick = { pickingReciter = true }) {
                            Text("تغيير القارئ")
                        }
                    }

                    if (selectedReciter.moshaf.size > 1) {
                        Spacer(Modifier.height(10.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(selectedReciter.moshaf, key = { it.id }) { moshaf ->
                                FilterChip(
                                    selected = moshaf.id == selectedMoshaf.id,
                                    onClick = { onSelectMoshaf(moshaf) },
                                    label = { Text(moshaf.name, maxLines = 1) }
                                )
                            }
                        }
                    }
                }
            }

            val availableSurahs = remember(selectedMoshaf) {
                selectedMoshaf.availableSurahNumbers()
            }

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(availableSurahs, key = { it }) { surahNum ->
                    val meta = suwarMap[surahNum]
                    val isCurrent = playbackState.type == PlaybackType.SURAH &&
                        playbackState.surahNumber == surahNum &&
                        playbackState.subtitle.startsWith(selectedReciter.name)

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPlaySurah(surahNum) },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isCurrent) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = surahNum.toString().padStart(3, '0'),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.width(14.dp))
                            Text(
                                text = "سورة ${meta?.name ?: surahNum}",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = if (isCurrent && playbackState.isPlaying)
                                    Icons.Default.GraphicEq else Icons.Default.PlayArrow,
                                contentDescription = "تشغيل",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        } else {
            // Reciters directory
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                placeholder = { Text("ابحث عن قارئ...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "مسح")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredReciters, key = { it.id }) { reciter ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelectReciter(reciter)
                                pickingReciter = false
                            },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Headphones,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = reciter.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "${reciter.moshaf.size} رواية/مصحف",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RadioTabScreen(
    radios: List<RadioStation>,
    favoriteIds: Set<Int>,
    showFavoritesOnly: Boolean,
    playbackState: NowPlayingState,
    onToggleFavoritesFilter: () -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onPlayRadio: (RadioStation) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(radios, query, favoriteIds, showFavoritesOnly) {
        radios.filter { station ->
            val matchesQuery = query.isBlank() || station.name.contains(query.trim())
            val matchesFav = !showFavoritesOnly || favoriteIds.contains(station.id)
            matchesQuery && matchesFav
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            placeholder = { Text("ابحث في إذاعات القرآن الكريم...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Default.Close, contentDescription = "مسح")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = !showFavoritesOnly,
                onClick = { if (showFavoritesOnly) onToggleFavoritesFilter() },
                label = { Text("الكل (${radios.size})") }
            )
            FilterChip(
                selected = showFavoritesOnly,
                onClick = { if (!showFavoritesOnly) onToggleFavoritesFilter() },
                label = { Text("المفضلة (${favoriteIds.size})") },
                leadingIcon = {
                    Icon(
                        Icons.Default.Favorite,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            )
        }

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = if (showFavoritesOnly) "لم تضف أي إذاعة إلى المفضلة بعد" else "لا توجد إذاعات مطابقة للبحث",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { station ->
                    val isCurrent = playbackState.type == PlaybackType.RADIO &&
                        playbackState.url == station.url
                    val isFav = favoriteIds.contains(station.id)

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPlayRadio(station) }
                            .then(
                                if (isCurrent) Modifier.border(
                                    width = 1.5.dp,
                                    color = GoldAccent,
                                    shape = RoundedCornerShape(16.dp)
                                ) else Modifier
                            ),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isCurrent) GoldAccent.copy(alpha = 0.2f)
                                        else MaterialTheme.colorScheme.primaryContainer
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isCurrent && playbackState.isPlaying)
                                        Icons.Default.GraphicEq else Icons.Default.Radio,
                                    contentDescription = null,
                                    tint = if (isCurrent) GoldAccent else MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = station.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isCurrent && playbackState.isPlaying) "● يبث الآن" else "بث مباشر",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isCurrent && playbackState.isPlaying)
                                        Color(0xFFC62828) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onToggleFavorite(station.id) }) {
                                Icon(
                                    imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "مفضلة",
                                    tint = if (isFav) Color(0xFFD32F2F) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SurahReaderScreen(
    surah: SurahTextData?,
    isLoading: Boolean,
    error: String?,
    fontSizeSp: Float,
    onBack: () -> Unit,
    onIncreaseFont: () -> Unit,
    onDecreaseFont: () -> Unit,
    onPlaySurah: (Int) -> Unit,
    playbackState: NowPlayingState,
    onTogglePlayPause: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = surah?.name ?: "تحميل السورة...",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "رجوع",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onDecreaseFont) {
                        Icon(
                            Icons.Default.TextDecrease,
                            contentDescription = "تصغير الخط",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    IconButton(onClick = onIncreaseFont) {
                        Icon(
                            Icons.Default.TextIncrease,
                            contentDescription = "تكبير الخط",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    if (surah != null) {
                        val isThisPlaying = playbackState.type == PlaybackType.SURAH &&
                            playbackState.surahNumber == surah.number &&
                            playbackState.isPlaying
                        IconButton(
                            onClick = {
                                if (playbackState.surahNumber == surah.number && playbackState.type == PlaybackType.SURAH) {
                                    onTogglePlayPause()
                                } else {
                                    onPlaySurah(surah.number)
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (isThisPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "استماع",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when {
                isLoading -> LoadingState()
                error != null -> ErrorState(message = error, onRetry = onBack)
                surah != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Decorative Bismillah header for all surahs except At-Tawbah (9) and Al-Fatihah (1)
                        if (surah.number != 9 && surah.number != 1) {
                            Text(
                                text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                                fontSize = (fontSizeSp + 2f).sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(bottom = 18.dp)
                            )
                        }

                        val fullText = remember(surah) {
                            buildString {
                                surah.ayahs.forEach { ayah ->
                                    val body = ayah.cleanText
                                    append(body)
                                    append(" ﴿${ayah.numberInSurah}﴾ ")
                                }
                            }
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Text(
                                text = fullText,
                                fontSize = fontSizeSp.sp,
                                lineHeight = (fontSizeSp * 1.95f).sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(20.dp)
                            )
                        }

                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = "صَدَقَ اللهُ العَظِيمُ • ${surah.numberOfAyahs} آية",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniPlayerBar(
    state: NowPlayingState,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Long) -> Unit,
    onClose: () -> Unit
) {
    Surface(
        tonalElevation = 8.dp,
        shadowElevation = 6.dp,
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "إغلاق", modifier = Modifier.size(18.dp))
                }
                Column(modifier = Modifier.weight(1f).padding(horizontal = 6.dp)) {
                    Text(
                        text = state.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = state.error ?: state.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (state.error != null) Color(0xFFB71C1C)
                        else MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (state.type == PlaybackType.SURAH) {
                    IconButton(onClick = onPrevious) {
                        Icon(Icons.Default.SkipNext, contentDescription = "السابق")
                    }
                }

                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .clickable(onClick = onTogglePlayPause),
                    contentAlignment = Alignment.Center
                ) {
                    if (state.isBuffering) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = if (state.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "تشغيل/إيقاف",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }

                if (state.type == PlaybackType.SURAH) {
                    IconButton(onClick = onNext) {
                        Icon(Icons.Default.SkipPrevious, contentDescription = "التالي")
                    }
                }
            }

            if (state.type == PlaybackType.SURAH && state.durationMs > 0L) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatMs(state.positionMs),
                        style = MaterialTheme.typography.labelSmall
                    )
                    Slider(
                        value = state.positionMs.coerceIn(0L, state.durationMs).toFloat(),
                        onValueChange = { onSeek(it.toLong()) },
                        valueRange = 0f..state.durationMs.toFloat(),
                        modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                    )
                    Text(
                        text = formatMs(state.durationMs),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}

@Composable
private fun LoadingState() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(12.dp))
            Text("جاري التحميل...", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun ErrorState(message: String, onRetry: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))
            Button(onClick = onRetry) {
                Text("إعادة المحاولة")
            }
        }
    }
}

private fun formatMs(ms: Long): String {
    val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.US, "%02d:%02d", minutes, seconds)
}
