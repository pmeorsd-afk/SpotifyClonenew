package com.example.spotifyclone.presentation.player

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.spotifyclone.data.model.Song
import com.example.spotifyclone.data.model.formatDuration
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class BottomSheetType {
    NONE,
    THREE_DOT_MENU,
    SHARE_SHEET,
    INVITE_FRIENDS,
    SAVE_TO_FOLDER,
    QUEUE_SCREEN,
    SLEEP_TIMER
}

data class StickerInfo(
    val emoji: String,
    var offset: Offset = Offset(100f, 150f)
)

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun FullPlayerScreen(
    playerViewModel: PlayerViewModel,
    onCollapse: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val song by playerViewModel.currentSong.collectAsState()
    val isPlaying by playerViewModel.isPlaying.collectAsState()
    val progress by playerViewModel.progress.collectAsState()

    val current = song ?: return

    var isLiked by remember { mutableStateOf(false) }
    var lyricsActive by remember { mutableStateOf(true) }
    var tasteProfileExcluded by remember { mutableStateOf(false) }
    var activeSleepTimer by remember { mutableStateOf<String?>(null) }

    var playlistsList by remember {
        mutableStateOf(
            listOf(
                Triple("שירים שאהבתם", "שירים שאהבתם", true),
                Triple("דוגמה ישי ריבו", "2 שירים", false),
                Triple("פלייליסט חדש", "צור פלייליסט חדש", false)
            )
        )
    }

    var activeSheet by remember { mutableStateOf(BottomSheetType.NONE) }
    var isLyricsEditorOpen by remember { mutableStateOf(false) }
    var isCreatePlaylistDialogOpen by remember { mutableStateOf(false) }
    var newPlaylistName by remember { mutableStateOf("") }

    var snackbarMessage by remember { mutableStateOf<String?>(null) }
    var snackbarType by remember { mutableStateOf("LIKED") }
    var showSnackbar by remember { mutableStateOf(false) }

    var shareCardSelectedTab by remember { mutableStateOf(0) }
    val cardBackgrounds = listOf(
        Brush.linearGradient(colors = listOf(Color(0xFF6A8271), Color(0xFF3B4D40))),
        Brush.linearGradient(colors = listOf(Color(0xFF1F1F1F), Color(0xFF000000))),
        Brush.linearGradient(colors = listOf(Color(0xFF4A4A4A), Color(0xFF282828))),
        Brush.linearGradient(colors = listOf(Color(0xFF8C8C8C), Color(0xFFE5E5E5)))
    )
    var activeBackgroundIndex by remember { mutableStateOf(0) }
    var lyricsEditorBackgroundMode by remember { mutableStateOf("GRADIENT") }
    var lyricsEditorTextStyle by remember { mutableStateOf("קלאסי") }
    var editorStickers by remember { mutableStateOf(listOf<StickerInfo>()) }
    var activeStickerPanelOpen by remember { mutableStateOf(false) }

    var queueTracks by remember {
        mutableStateOf(
            listOf(
                Song("q1", "תוכו רצוף אהבה", "ישי ריבו", "ar7", "al6", "שטח אפור", 212, false, 451000, 1),
                Song("q2", "מניחים את הלב", "ישי ריבו", "ar7", "al6", "שטח אפור", 188, false, 239000, 2),
                Song("q3", "קול פעמונים", "ישי ריבו", "ar7", "al6", "שטח אפור", 243, false, 874000, 3)
            )
        )
    }

    LaunchedEffect(activeSleepTimer) {
        if (activeSleepTimer != null) {
            delay(5000)
            Toast.makeText(context, "טיימר שינה פעיל: $activeSleepTimer", Toast.LENGTH_SHORT).show()
        }
    }

    fun triggerSnackbar(message: String, type: String) {
        snackbarMessage = message
        snackbarType = type
        showSnackbar = true
        scope.launch {
            delay(3500)
            showSnackbar = false
        }
    }

    // FIX 1: NO RTL wrapper — layout elements manually to match screenshots
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF000000))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Section 1: Top Bar
            TopBarSection(
                onCollapse = onCollapse,
                artistName = "ישי ריבו",
                onMenuClick = { activeSheet = BottomSheetType.THREE_DOT_MENU }
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 24.dp)
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                AlbumArtworkCardSection()

                AnimatedVisibility(
                    visible = lyricsActive,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    SyncedLyricsArea(progress = progress)
                }

                Spacer(modifier = Modifier.height(16.dp))

                SongTitleAndArtistSection(
                    title = "לשוב הביתה",
                    artist = "ישי ריבו",
                    isLiked = isLiked,
                    onLikeToggle = {
                        isLiked = !isLiked
                        if (isLiked) {
                            triggerSnackbar("נוסף אל שירים שאהבתם", "LIKED")
                        }
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                ProgressBarSection(
                    progress = progress,
                    durationSec = current.durationSec,
                    onSeek = { playerViewModel.seekTo(it) }
                )

                Spacer(modifier = Modifier.height(16.dp))

                PlaybackControlsSection(
                    isPlaying = isPlaying,
                    onPlayPauseToggle = { playerViewModel.togglePlayPause() },
                    onNext = { playerViewModel.next() },
                    onPrevious = { playerViewModel.previous() }
                )

                Spacer(modifier = Modifier.height(16.dp))

                BottomUtilitySection(
                    onQueueClick = { activeSheet = BottomSheetType.QUEUE_SCREEN },
                    onShareClick = { activeSheet = BottomSheetType.SHARE_SHEET },
                    onDevicesClick = { }
                )

                Spacer(modifier = Modifier.height(24.dp))

                LiveEventBannerSection()

                Spacer(modifier = Modifier.height(16.dp))

                LiveEventDetailSection()

                Spacer(modifier = Modifier.height(24.dp))

                LyricsSection()

                Spacer(modifier = Modifier.height(24.dp))

                SongDNASection()

                Spacer(modifier = Modifier.height(24.dp))

                SongInfoBlockSection()

                Spacer(modifier = Modifier.height(24.dp))

                MoreAboutArtistSection()

                Spacer(modifier = Modifier.height(24.dp))

                CreditsSection()

                Spacer(modifier = Modifier.height(24.dp))

                AboutArtistSection()
            }
        }

        // Bottom Sheets & Modals overlay
        if (activeSheet != BottomSheetType.NONE) {
            DimmedBackdrop(onClick = { activeSheet = BottomSheetType.NONE })

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.BottomCenter
            ) {
                when (activeSheet) {
                    BottomSheetType.THREE_DOT_MENU -> {
                        ThreeDotMenuSheet(
                            lyricsActive = lyricsActive,
                            tasteProfileExcluded = tasteProfileExcluded,
                            onLyricsToggle = { lyricsActive = !lyricsActive },
                            onTasteProfileToggle = { tasteProfileExcluded = !tasteProfileExcluded },
                            onShare = { activeSheet = BottomSheetType.SHARE_SHEET },
                            onAddToLiked = {
                                isLiked = true
                                triggerSnackbar("נוסף אל שירים שאהבתם", "LIKED")
                                activeSheet = BottomSheetType.NONE
                            },
                            onAddToPlaylist = { activeSheet = BottomSheetType.SAVE_TO_FOLDER },
                            onAddToQueue = {
                                triggerSnackbar("נוסף לתור", "QUEUE")
                                activeSheet = BottomSheetType.NONE
                            },
                            onGoToQueue = { activeSheet = BottomSheetType.QUEUE_SCREEN },
                            onGoToSleepTimer = { activeSheet = BottomSheetType.SLEEP_TIMER },
                            onGoToArtist = {
                                activeSheet = BottomSheetType.NONE
                                Toast.makeText(context, "מעבר לעמוד האמן...", Toast.LENGTH_SHORT).show()
                            },
                            onClose = { activeSheet = BottomSheetType.NONE }
                        )
                    }
                    BottomSheetType.SHARE_SHEET -> {
                        ShareSheet(
                            selectedTab = shareCardSelectedTab,
                            onTabSelect = { shareCardSelectedTab = it },
                            cardBackground = cardBackgrounds[activeBackgroundIndex],
                            onColorSelect = { activeBackgroundIndex = it },
                            onEditLyrics = { isLyricsEditorOpen = true },
                            onInviteFriends = { activeSheet = BottomSheetType.INVITE_FRIENDS },
                            onCopyLink = {
                                Toast.makeText(context, "הקישור הועתק ללוח!", Toast.LENGTH_SHORT).show()
                            },
                            onClose = { activeSheet = BottomSheetType.NONE }
                        )
                    }
                    BottomSheetType.INVITE_FRIENDS -> {
                        InviteFriendsSheet(
                            onInviteClick = {
                                Toast.makeText(context, "הזמנה נשלחה!", Toast.LENGTH_SHORT).show()
                                activeSheet = BottomSheetType.SHARE_SHEET
                            },
                            onClose = { activeSheet = BottomSheetType.SHARE_SHEET }
                        )
                    }
                    BottomSheetType.SAVE_TO_FOLDER -> {
                        SaveToFolderSheet(
                            playlists = playlistsList,
                            isLiked = isLiked,
                            onNewPlaylistClick = { isCreatePlaylistDialogOpen = true },
                            onToggleInPlaylist = { index ->
                                val updated = playlistsList.toMutableList()
                                val currentTriple = updated[index]
                                updated[index] = Triple(currentTriple.first, currentTriple.second, !currentTriple.third)
                                playlistsList = updated
                            },
                            onClose = { activeSheet = BottomSheetType.NONE }
                        )
                    }
                    BottomSheetType.QUEUE_SCREEN -> {
                        QueueScreenSheet(
                            queueTracks = queueTracks,
                            onReorder = { from, to ->
                                val updated = queueTracks.toMutableList()
                                if (from in updated.indices && to in updated.indices) {
                                    val item = updated.removeAt(from)
                                    updated.add(to, item)
                                    queueTracks = updated
                                }
                            },
                            onClear = { queueTracks = emptyList() },
                            onTimerClick = { activeSheet = BottomSheetType.SLEEP_TIMER },
                            onClose = { activeSheet = BottomSheetType.NONE }
                        )
                    }
                    BottomSheetType.SLEEP_TIMER -> {
                        SleepTimerSheet(
                            onTimerSelect = { timerOption ->
                                activeSleepTimer = timerOption
                                activeSheet = BottomSheetType.NONE
                                triggerSnackbar("טיימר שינה הוגדר ל-$timerOption", "QUEUE")
                            },
                            onClose = { activeSheet = BottomSheetType.NONE }
                        )
                    }
                    else -> {}
                }
            }
        }

        // Lyrics Editor
        AnimatedVisibility(
            visible = isLyricsEditorOpen,
            enter = slideInVertically { height -> height } + fadeIn(),
            exit = slideOutVertically { height -> height } + fadeOut()
        ) {
            LyricsEditorScreen(
                cardBackground = if (lyricsEditorBackgroundMode == "GRADIENT") cardBackgrounds[activeBackgroundIndex] else null,
                lyricsText = "שוב הביתה\nלא לחפש\nמקום אחר",
                backgroundMode = lyricsEditorBackgroundMode,
                textStyle = lyricsEditorTextStyle,
                stickers = editorStickers,
                onBackgroundModeChange = { lyricsEditorBackgroundMode = it },
                onTextStyleChange = { lyricsEditorTextStyle = it },
                onColorSelect = { activeBackgroundIndex = it },
                onOpenStickers = { activeStickerPanelOpen = true },
                onFinish = { isLyricsEditorOpen = false },
                onClose = { isLyricsEditorOpen = false }
            )
        }

        if (activeStickerPanelOpen) {
            StickersHalfSheet(
                onStickerClick = { emoji ->
                    editorStickers = editorStickers + StickerInfo(emoji = emoji)
                    activeStickerPanelOpen = false
                },
                onClose = { activeStickerPanelOpen = false }
            )
        }

        // Create Playlist Dialog
        if (isCreatePlaylistDialogOpen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.7f))
                    .pointerInput(Unit) {},
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(0.85f).padding(16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF282828))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "תנו שם לפלייליסט",
                            color = Color.White, fontSize = 18.sp,
                            fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        TextField(
                            value = newPlaylistName,
                            onValueChange = { newPlaylistName = it },
                            placeholder = { Text("לשוב הביתה", color = Color.Gray) },
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedIndicatorColor = Color(0xFF1DB954),
                                unfocusedIndicatorColor = Color.Gray
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        // FIX 23: יצירה on LEFT, ביטול on RIGHT
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Button(
                                onClick = {
                                    val playlistName = newPlaylistName.ifBlank { "לשוב הביתה" }
                                    playlistsList = playlistsList + Triple(playlistName, "שיר אחד", true)
                                    newPlaylistName = ""
                                    isCreatePlaylistDialogOpen = false
                                    triggerSnackbar("השיר נוסף לפלייליסט '$playlistName'", "LIKED")
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1DB954), contentColor = Color.White)
                            ) { Text("יצירה") }
                            Spacer(modifier = Modifier.width(16.dp))
                            OutlinedButton(
                                onClick = { isCreatePlaylistDialogOpen = false },
                                border = BorderStroke(1.dp, Color.Gray),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                            ) { Text("ביטול") }
                        }
                    }
                }
            }
        }

        // Snackbar
        AnimatedVisibility(
            visible = showSnackbar,
            enter = slideInVertically { height -> height } + fadeIn(),
            exit = slideOutVertically { height -> height } + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 64.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // שינוי/פתיחה on LEFT
                    Text(
                        text = if (snackbarType == "LIKED") "שינוי" else "פתיחה",
                        color = Color(0xFF1DB954),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable {
                            if (snackbarType == "LIKED") activeSheet = BottomSheetType.SAVE_TO_FOLDER
                            else activeSheet = BottomSheetType.QUEUE_SCREEN
                            showSnackbar = false
                        }
                    )
                    // Message + heart on RIGHT
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = snackbarMessage ?: "",
                            color = Color.Black, fontSize = 13.sp, fontWeight = FontWeight.Bold
                        )
                        if (snackbarType == "LIKED") {
                            Spacer(modifier = Modifier.width(12.dp))
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(
                                        Brush.linearGradient(colors = listOf(Color(0xFF8E2DE2), Color(0xFF4A00E0))),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) { Text("♥", color = Color.White, fontSize = 12.sp) }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// SUB-COMPONENTS — All positions match screenshots
// ==========================================

@Composable
fun SyncedLyricsArea(progress: Float) {
    val lyricLines = listOf("ולשוב אליו", "♪", "הגיע הזמן להתעורר", "לעזוב הכל להתגבר", "לשוב הביתה")
    val lyricIndex = (progress * lyricLines.size).toInt().coerceIn(0, lyricLines.size - 1)

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp),
        // FIX 16: text right-aligned
        horizontalAlignment = Alignment.End
    ) {
        AnimatedContent(
            targetState = lyricLines[lyricIndex],
            transitionSpec = {
                (slideInVertically { height -> height } + fadeIn()) togetherWith
                (slideOutVertically { height -> -height } + fadeOut())
            }
        ) { text ->
            Text(
                text = text, color = Color.White, fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

// FIX 2: Top Bar — ⋮ on LEFT, chevron ▽ on RIGHT
@Composable
fun TopBarSection(onCollapse: () -> Unit, artistName: String, onMenuClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onMenuClick) {
            Icon(Icons.Default.MoreVert, contentDescription = "אפשרויות נוספות", tint = Color.White, modifier = Modifier.size(24.dp))
        }
        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "משמיע מהאמן", color = Color(0xFFB3B3B3), fontSize = 11.sp)
            Text(text = artistName, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
        IconButton(onClick = onCollapse) {
            Icon(Icons.Default.KeyboardArrowDown, contentDescription = "צמצם נגן", tint = Color.White, modifier = Modifier.size(28.dp))
        }
    }
}

@Composable
fun AlbumArtworkCardSection() {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF282828))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.fillMaxWidth().aspectRatio(1f)
                    .clip(RoundedCornerShape(8.dp)).background(Color(0xFF121212))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(brush = Brush.verticalGradient(colors = listOf(Color(0xFF1E1E1E), Color(0xFF0F0F0F))))
                    val lineSpacing = 6.dp.toPx()
                    var y = 0f
                    while (y < size.height) {
                        drawLine(Color.Black.copy(alpha = 0.45f), Offset(0f, y), Offset(size.width, y), strokeWidth = 2.dp.toPx())
                        y += lineSpacing
                    }
                }
                // FIX 17: בס״ד top-right
                Text("בס״ד", color = Color(0xFF909090), fontSize = 11.sp,
                    modifier = Modifier.align(Alignment.TopEnd).padding(12.dp))
                Text("משחראון", color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Black,
                    modifier = Modifier.align(Alignment.Center))
            }
            Spacer(modifier = Modifier.height(16.dp))
            // FIX 17: text right-aligned
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                Text("ישי ריבו", color = Color(0xFFB3B3B3), fontSize = 14.sp)
                Text(" : ", color = Color(0xFFB3B3B3), fontSize = 14.sp)
                Text("שטח אפור", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// FIX 3: +/✓ on LEFT, title on RIGHT
@Composable
fun SongTitleAndArtistSection(title: String, artist: String, isLiked: Boolean, onLikeToggle: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(if (isLiked) Color(0xFF1DB954) else Color.Transparent, CircleShape)
                .border(if (isLiked) 0.dp else 1.dp, if (isLiked) Color.Transparent else Color.White, CircleShape)
                .clickable { onLikeToggle() },
            contentAlignment = Alignment.Center
        ) {
            Text(if (isLiked) "✓" else "+", color = Color.White,
                fontSize = if (isLiked) 12.sp else 16.sp, fontWeight = FontWeight.Bold)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(artist, color = Color(0xFFB3B3B3), fontSize = 14.sp)
        }
    }
}

// FIX 4: Progress bar — drag direction fixed
@Composable
fun ProgressBarSection(progress: Float, durationSec: Int, onSeek: (Float) -> Unit) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        val widthPx = constraints.maxWidth.toFloat()
        Column {
            Box(
                modifier = Modifier.fillMaxWidth().height(20.dp)
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures { change, dragAmount ->
                            change.consume()
                            val deltaFraction = dragAmount / widthPx
                            val newProgress = (progress + deltaFraction).coerceIn(0f, 1f)
                            onSeek(newProgress)
                        }
                    },
                contentAlignment = Alignment.CenterStart
            ) {
                Box(modifier = Modifier.fillMaxWidth().height(4.dp).background(Color(0xFF535353), RoundedCornerShape(2.dp)))
                Box(modifier = Modifier.fillMaxWidth(progress).height(4.dp).background(Color.White, RoundedCornerShape(2.dp)))
                Box(
                    modifier = Modifier.align(Alignment.CenterStart)
                        .graphicsLayer { translationX = (progress * widthPx) - 5.dp.toPx() }
                        .size(10.dp).background(Color.White, CircleShape)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                val elapsedSec = (progress * durationSec).roundToInt()
                Text(formatDuration(elapsedSec), color = Color(0xFFB3B3B3), fontSize = 11.sp)
                Text(formatDuration(durationSec), color = Color(0xFFB3B3B3), fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun PlaybackControlsSection(isPlaying: Boolean, onPlayPauseToggle: () -> Unit, onNext: () -> Unit, onPrevious: () -> Unit) {
    var shuffleOn by remember { mutableStateOf(true) }
    var repeatOn by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            IconButton(onClick = { shuffleOn = !shuffleOn }) {
                Icon(Icons.Default.Shuffle, contentDescription = "ערבוב",
                    tint = if (shuffleOn) Color(0xFF1DB954) else Color.White, modifier = Modifier.size(22.dp))
            }
            if (shuffleOn) Box(modifier = Modifier.size(4.dp).background(Color(0xFF1DB954), CircleShape))
            else Spacer(modifier = Modifier.height(4.dp))
        }
        IconButton(onClick = onPrevious) {
            Icon(Icons.Default.SkipPrevious, contentDescription = "הקודם", tint = Color.White, modifier = Modifier.size(28.dp))
        }
        Box(
            modifier = Modifier.size(56.dp).background(Color.White, CircleShape).clickable { onPlayPauseToggle() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = if (isPlaying) "השהה" else "נגן",
                tint = Color.Black, modifier = Modifier.size(28.dp)
            )
        }
        IconButton(onClick = onNext) {
            Icon(Icons.Default.SkipNext, contentDescription = "הבא", tint = Color.White, modifier = Modifier.size(28.dp))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            IconButton(onClick = { repeatOn = !repeatOn }) {
                Icon(Icons.Default.Repeat, contentDescription = "חזרה",
                    tint = if (repeatOn) Color(0xFF1DB954) else Color.White, modifier = Modifier.size(22.dp))
            }
            if (repeatOn) Box(modifier = Modifier.size(4.dp).background(Color(0xFF1DB954), CircleShape))
            else Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

// FIX 6: Queue + Share on LEFT, Device on RIGHT
@Composable
fun BottomUtilitySection(onQueueClick: () -> Unit, onShareClick: () -> Unit, onDevicesClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onQueueClick) {
                Icon(Icons.Default.QueueMusic, contentDescription = "תור השמעה", tint = Color.White, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            IconButton(onClick = onShareClick) {
                Icon(Icons.Default.Share, contentDescription = "שיתוף", tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
        IconButton(onClick = onDevicesClick) {
            Icon(Icons.Default.Devices, contentDescription = "מכשירים", tint = Color.White, modifier = Modifier.size(20.dp))
        }
    }
}

// FIX 19: Live Event Banner — text positions
@Composable
fun LiveEventBannerSection() {
    Box(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            .background(Brush.horizontalGradient(colors = listOf(Color(0xFF7EC8C8), Color(0xFFD0D0D0))), RoundedCornerShape(10.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("כל האפשרויות", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text("אירוע חי בסביבה שלכם", color = Color.Black, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun LiveEventDetailSection() {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2E332D))
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Box(modifier = Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(10.dp))) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(color = Color(0xFF3F463D))
                    drawCircle(
                        brush = Brush.radialGradient(colors = listOf(Color(0xFFFFD54F), Color(0xFFE65100), Color(0xFF3F463D)), center = center, radius = size.minDimension / 2.6f),
                        center = center, radius = size.minDimension / 2.6f
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Row(
                    modifier = Modifier.background(Color.Black.copy(alpha = 0.4f), CircleShape).padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("נשמר", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("✓", color = Color(0xFF1DB954), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("ישי ריבו", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("יום ד׳, אוג׳ 12, 21:00", color = Color(0xFFE0E0E0), fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(3.dp))
                    Text("זאפה אמפי שוני, Binyamina-giv'at Ada", color = Color(0xFFB3B3B3), fontSize = 12.sp)
                }
            }
        }
    }
}

// FIX 18: Lyrics section — title RIGHT, icons LEFT
@Composable
fun LyricsSection() {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A))
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Article, contentDescription = "הגדל", tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Icon(Icons.Default.Share, contentDescription = "שתף", tint = Color.White, modifier = Modifier.size(18.dp))
                }
                Text("מילות השיר", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(20.dp))
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.End) {
                listOf("ולשוב אליו", "♪", "הגיע הזמן להתעורר", "לעזוב הכל להתגבר", "לשוב הביתה").forEach { line ->
                    if (line == "♪") {
                        Text("♪", color = Color(0xFFB3B3B3), fontSize = 18.sp, modifier = Modifier.padding(vertical = 4.dp))
                    } else {
                        Text(line, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, lineHeight = 28.sp, modifier = Modifier.padding(vertical = 4.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun SongDNASection() {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A))
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End) {
                Box(modifier = Modifier.background(Color(0xFF7EC8C8), RoundedCornerShape(4.dp)).padding(horizontal = 6.dp, vertical = 2.dp)) {
                    Text("בטא", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("SongDNA", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(6.dp))
                Text("⚡", color = Color(0xFF7EC8C8), fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Column(horizontalAlignment = Alignment.End) {
                    Text("ישי ריבו", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("האמנ/ית הראשי/ת ועוד 3", color = Color(0xFFB3B3B3), fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Box(modifier = Modifier.size(60.dp).clip(CircleShape)) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRect(color = Color(0xFFE3D3C4))
                        drawCircle(color = Color(0xFF423229), radius = 18.dp.toPx(), center = Offset(center.x, center.y - 6.dp.toPx()))
                        drawCircle(color = Color(0xFFEAEAEA), radius = 24.dp.toPx(), center = Offset(center.x, center.y + 28.dp.toPx()))
                    }
                }
            }
        }
    }
}

@Composable
fun SongInfoBlockSection() {
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.background(Color(0xFF282828), CircleShape).padding(horizontal = 16.dp, vertical = 8.dp)) {
            Text("עוד דברים מעניינים", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("לשוב הביתה", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text("משתתף 1", color = Color(0xFFB3B3B3), fontSize = 12.sp)
            Text("גלו איך השיר הזה נולד.", color = Color(0xFFB3B3B3), fontSize = 12.sp)
        }
    }
}

@Composable
fun MoreAboutArtistSection() {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Text("מידע נוסף על ישי ריבו", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold,
            textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp))
        Card(modifier = Modifier.width(160.dp).aspectRatio(1f).align(Alignment.End), shape = RoundedCornerShape(12.dp)) {
            Box(modifier = Modifier.fillMaxSize()) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(color = Color(0xFF282828))
                    val lineSpacing = 4.dp.toPx(); var y = 0f
                    while (y < size.height) {
                        drawLine(Color.Black.copy(alpha = 0.4f), Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
                        y += lineSpacing
                    }
                }
                Text("משחראון", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black, modifier = Modifier.align(Alignment.Center))
                Box(modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter).background(Color.Black.copy(alpha = 0.6f)).padding(vertical = 6.dp, horizontal = 8.dp)) {
                    Text("שירים של ישי ריבו", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// FIX 20: Credits — positions swapped
@Composable
fun CreditsSection() {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("הצגת כל האפשרויות", color = Color(0xFF1DB954), fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text("קרדיטים", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.background(Color(0xFF333333), CircleShape).padding(horizontal = 16.dp, vertical = 6.dp)) {
                Text("במעקב", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("ישי ריבו", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(2.dp))
                Text("האמנ/ית הראשי/ת • מלחינ/ה", color = Color(0xFFB3B3B3), fontSize = 12.sp)
            }
        }
    }
}

// FIX 21: About Artist — label TopEnd
@Composable
fun AboutArtistSection() {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF181818))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.fillMaxWidth().height(200.dp)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(brush = Brush.verticalGradient(colors = listOf(Color(0xFFEDE0D4), Color(0xFFD5BDAF))))
                    drawCircle(color = Color(0xFFFAF6F0), radius = 80.dp.toPx(), center = Offset(center.x, size.height + 40.dp.toPx()))
                    drawCircle(color = Color(0xFF4A3E3D), radius = 48.dp.toPx(), center = Offset(center.x, center.y - 10.dp.toPx()))
                    drawCircle(color = Color(0xFFF9D0C4), radius = 35.dp.toPx(), center = Offset(center.x, center.y - 15.dp.toPx()))
                    drawCircle(color = Color(0xFF4A3E3D), radius = 32.dp.toPx(), center = Offset(center.x, center.y + 12.dp.toPx()))
                }
                Text("מידע על האמן או האמנית", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.TopEnd).padding(16.dp))
            }
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.background(Color(0xFF333333), CircleShape).padding(horizontal = 16.dp, vertical = 6.dp)) {
                        Text("במעקב", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(16.dp).background(Color(0xFF3897F0), CircleShape), contentAlignment = Alignment.Center) {
                                Text("✓", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black)
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ישי ריבו", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("477.6K מאזינים חודשיים", color = Color(0xFFB3B3B3), fontSize = 13.sp)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "ישי ריבו נולד וגדל בצרפת, ועלה לישראל בגיל 8. בתחילה התגורר בכפר אדומים, לאחר מכן המשפחה עברה תהליך של התקרבות ומשפחתו התחרדה ועברה לתל ציון. הוא התחנך במוסדות חרדיים ולמד... עוד",
                    color = Color(0xFFB3B3B3), fontSize = 13.sp, lineHeight = 21.sp,
                    textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

// ==========================================
// INTERACTIVE BOTTOM SHEETS
// ==========================================

@Composable
fun GenericBottomSheetContainer(onClose: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            Box(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                Box(modifier = Modifier.size(width = 40.dp, height = 4.dp).background(Color(0xFF535353), RoundedCornerShape(2.dp)))
            }
            content()
        }
    }
}

// FIX 7 + 8 + 9: Three-dot menu — all 15 items, icons RIGHT, text LEFT, header art RIGHT
@Composable
fun ThreeDotMenuSheet(
    lyricsActive: Boolean, tasteProfileExcluded: Boolean,
    onLyricsToggle: () -> Unit, onTasteProfileToggle: () -> Unit,
    onShare: () -> Unit, onAddToLiked: () -> Unit, onAddToPlaylist: () -> Unit,
    onAddToQueue: () -> Unit, onGoToQueue: () -> Unit, onGoToSleepTimer: () -> Unit,
    onGoToArtist: () -> Unit, onClose: () -> Unit
) {
    var expandedHeightFraction by remember { mutableStateOf(0.6f) }

    Box(
        modifier = Modifier.fillMaxHeight(expandedHeightFraction)
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    if (dragAmount.y < -10) expandedHeightFraction = 0.95f
                    else if (dragAmount.y > 10) {
                        if (expandedHeightFraction > 0.7f) expandedHeightFraction = 0.6f
                        else onClose()
                    }
                }
            }
    ) {
        GenericBottomSheetContainer(onClose = onClose) {
            // FIX 9: Header — art on RIGHT, text to its LEFT
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                Column(horizontalAlignment = Alignment.End) {
                    Text("לשוב הביתה", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("ישי ריבו", color = Color.Gray, fontSize = 13.sp)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Box(modifier = Modifier.size(48.dp).clip(RoundedCornerShape(4.dp))) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRect(color = Color(0xFF282828))
                        val spacing = 2.dp.toPx(); var y = 0f
                        while (y < size.height) { drawLine(Color.Black.copy(0.3f), Offset(0f, y), Offset(size.width, y), 1f); y += spacing }
                    }
                    Text("משחראון", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black, modifier = Modifier.align(Alignment.Center))
                }
            }

            HorizontalDivider(color = Color(0xFF333333), modifier = Modifier.padding(vertical = 8.dp))

            // FIX 7: All 15 menu items
            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                item { MenuRow(icon = Icons.Default.Share, label = "שיתוף", onClick = onShare) }
                item { MenuRow(icon = Icons.Default.Article, label = if (lyricsActive) "מילות השיר • פועלות" else "מילות השיר • כבויות", onClick = onLyricsToggle) }
                item { MenuRow(icon = Icons.Default.Favorite, label = "הוספה לשירים שאהבתם", onClick = onAddToLiked) }
                item { MenuRow(icon = Icons.Default.PlaylistAdd, label = "הוספה לפלייליסט", onClick = onAddToPlaylist) }
                item { MenuRow(icon = Icons.Default.AddToPhotos, label = "הוספה לתור", onClick = onAddToQueue) }
                item { MenuRow(icon = Icons.Default.QueueMusic, label = "מעבר לתור ההשמעה", onClick = onGoToQueue) }
                item { MenuRow(icon = Icons.Default.Album, label = "מעבר לאלבום", onClick = { }) }
                item { MenuRow(icon = Icons.Default.Person, label = "מעבר לאמן או לאמנית", onClick = onGoToArtist) }
                item {
                    // SongDNA with Beta badge
                    Row(
                        modifier = Modifier.fillMaxWidth().height(56.dp).clickable { }.padding(horizontal = 20.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End
                    ) {
                        Box(Modifier.background(Color(0xFF1DB954), RoundedCornerShape(4.dp)).padding(horizontal = 6.dp, vertical = 2.dp)) {
                            Text("בטא", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(8.dp))
                        Text("גלו את ה-SongDNA", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        Spacer(Modifier.width(20.dp))
                        Icon(Icons.Default.AccountTree, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                }
                item { MenuRow(icon = Icons.Default.Group, label = "לפתיחת Jam", onClick = { }) }
                item {
                    MenuRow(
                        icon = if (tasteProfileExcluded) Icons.Default.AddCircleOutline else Icons.Default.Cancel,
                        label = if (tasteProfileExcluded) "לכלול את הטראק בפרופיל הטעמים שלכם" else "לא לכלול את הטראק בפרופיל הטעמים שלכם",
                        onClick = onTasteProfileToggle
                    )
                }
                item { MenuRow(icon = Icons.Default.Bedtime, label = "טיימר שינה", onClick = onGoToSleepTimer) }
                item { MenuRow(icon = Icons.Default.Radio, label = "מעבר לרדיו שיר", onClick = { }) }
                item { MenuRow(icon = Icons.Default.Badge, label = "לצפייה בקרדיטים ליוצרי השיר", onClick = { }) }
                item { MenuRow(icon = Icons.Default.QrCode, label = "הציגו את קוד Spotify", onClick = { }) }
            }
        }
    }
}

// FIX 8: Menu row — icon on RIGHT, text on LEFT
@Composable
fun MenuRow(icon: ImageVector, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().height(56.dp).clickable { onClick() }.padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.End
    ) {
        Text(label, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.width(20.dp))
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
    }
}

// FIX 13 + 14: Share Sheet — tabs + buttons positioned correctly
@Composable
fun ShareSheet(
    selectedTab: Int, onTabSelect: (Int) -> Unit, cardBackground: Brush,
    onColorSelect: (Int) -> Unit, onEditLyrics: () -> Unit, onInviteFriends: () -> Unit,
    onCopyLink: () -> Unit, onClose: () -> Unit
) {
    GenericBottomSheetContainer(onClose = onClose) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            // Card preview
            Box(
                modifier = Modifier.width(260.dp).height(340.dp).clip(RoundedCornerShape(16.dp)).background(cardBackground).padding(16.dp)
            ) {
                if (selectedTab == 1) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(28.dp).background(Color.DarkGray, RoundedCornerShape(4.dp)))
                            Column(horizontalAlignment = Alignment.End) {
                                Text("לשוב הביתה", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text("שיר • ישי ריבו", color = Color.LightGray, fontSize = 9.sp)
                            }
                        }
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text("הגיע הזמן להתעורר,\nלעזוב הכל,\nלהתגבר", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        }
                        Text("Spotify", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.End))
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceBetween) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(modifier = Modifier.size(140.dp).clip(RoundedCornerShape(8.dp)).background(Color.Black)) {
                            Text("משחראון", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black, modifier = Modifier.align(Alignment.Center))
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("לשוב הביתה", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("ישי ריבו", color = Color.LightGray, fontSize = 13.sp)
                        }
                        Text("Spotify", color = Color(0xFF1DB954), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // FIX 13: Tabs — מילות השיר LEFT, שיר RIGHT
            Row(
                modifier = Modifier.fillMaxWidth().height(44.dp).background(Color(0xFF282828), RoundedCornerShape(22.dp)).padding(4.dp)
            ) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxHeight()
                        .background(if (selectedTab == 1) Color.White else Color.Transparent, RoundedCornerShape(20.dp))
                        .then(if (selectedTab == 1) Modifier.border(BorderStroke(1.dp, Color(0xFF1DB954)), RoundedCornerShape(20.dp)) else Modifier)
                        .clickable { onTabSelect(1) },
                    contentAlignment = Alignment.Center
                ) { Text("מילות השיר", color = if (selectedTab == 1) Color.Black else Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                Box(
                    modifier = Modifier.weight(1f).fillMaxHeight()
                        .background(if (selectedTab == 0) Color.White else Color.Transparent, RoundedCornerShape(20.dp))
                        .clickable { onTabSelect(0) },
                    contentAlignment = Alignment.Center
                ) { Text("שיר", color = if (selectedTab == 0) Color.Black else Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold) }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (selectedTab == 1) {
                Button(onClick = onEditLyrics, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF333333)), shape = CircleShape) {
                    Text("עריכת מילות השיר", color = Color.White, fontSize = 12.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.Default.Edit, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    listOf(Color(0xFF6A8271), Color.Black, Color.Gray, Color.White).forEachIndexed { index, color ->
                        Box(modifier = Modifier.size(28.dp).background(color, CircleShape).border(1.dp, Color.White, CircleShape).clickable { onColorSelect(index) })
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Invite friends section — on RIGHT
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.End) {
                Text("שיתוף דרך הודעות Spotify", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { onInviteFriends() }) {
                    Text("הזמנת חברים", color = Color.White, fontSize = 12.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Box(modifier = Modifier.size(48.dp).background(Color(0xFF282828), CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // FIX 14: Bottom buttons — העתקת קישור RIGHT, עוד LEFT
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { }.padding(horizontal = 16.dp)) {
                    Box(modifier = Modifier.size(48.dp).background(Color(0xFF282828), CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.MoreHoriz, contentDescription = null, tint = Color.White)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("...עוד", color = Color.White, fontSize = 11.sp)
                }
                Spacer(Modifier.width(24.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onCopyLink() }.padding(horizontal = 16.dp)) {
                    Box(modifier = Modifier.size(48.dp).background(Color(0xFF282828), CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Link, contentDescription = null, tint = Color.White)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("העתקת קישור", color = Color.White, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
fun InviteFriendsSheet(onInviteClick: () -> Unit, onClose: () -> Unit) {
    GenericBottomSheetContainer(onClose = onClose) {
        Column(modifier = Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("שיתוף עם", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            Text("הזמינו חברים ל״הודעות״", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text("שלחו לחבר או לחברה קישור לצ'אט ב-Spotify. התוכן שתשתפו ייכלל בהזמנה.", color = Color(0xFFB3B3B3), fontSize = 13.sp, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = onInviteClick, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF333333)), shape = CircleShape, modifier = Modifier.fillMaxWidth(0.8f)) {
                Text("שליחת הזמנה", color = Color.White, fontSize = 13.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.Default.Share, contentDescription = null, tint = Color.White)
            }
        }
    }
}

// FIX 22: Save to Folder — title RIGHT, פלייליסט חדש LEFT, thumbnails RIGHT, checkmarks LEFT
@Composable
fun SaveToFolderSheet(
    playlists: List<Triple<String, String, Boolean>>, isLiked: Boolean,
    onNewPlaylistClick: () -> Unit, onToggleInPlaylist: (Int) -> Unit, onClose: () -> Unit
) {
    GenericBottomSheetContainer(onClose = onClose) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
            ) {
                Text("פלייליסט חדש", color = Color(0xFF1DB954), fontSize = 13.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onNewPlaylistClick() })
                Text("נשמר בתיקייה", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(12.dp))

            playlists.forEachIndexed { index, playlist ->
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { onToggleInPlaylist(index) }.padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Checkmark LEFT
                    Box(
                        modifier = Modifier.size(24.dp)
                            .background(if (playlist.third) Color(0xFF1DB954) else Color.Transparent, CircleShape)
                            .border(if (playlist.third) 0.dp else 1.dp, if (playlist.third) Color.Transparent else Color.Gray, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (playlist.third) Text("✓", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        else Text("+", color = Color.Gray, fontSize = 16.sp)
                    }
                    // Name + Thumbnail RIGHT
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(playlist.first, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text(playlist.second, color = Color.Gray, fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Box(
                            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(6.dp))
                                .background(
                                    if (playlist.first == "שירים שאהבתם") Brush.linearGradient(colors = listOf(Color(0xFF8E2DE2), Color(0xFF4A00E0)))
                                    else Brush.linearGradient(colors = listOf(Color(0xFF333333), Color(0xFF121212)))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (playlist.first == "שירים שאהבתם") Text("♥", color = Color.White, fontSize = 18.sp)
                            else if (playlist.first == "פלייליסט חדש") Text("+", color = Color.White, fontSize = 24.sp)
                            else Icon(Icons.Default.MusicNote, contentDescription = null, tint = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}

// FIX 10 + 12: Queue Screen — drag handles as ≡, positions fixed
@Composable
fun QueueScreenSheet(
    queueTracks: List<Song>, onReorder: (Int, Int) -> Unit,
    onClear: () -> Unit, onTimerClick: () -> Unit, onClose: () -> Unit
) {
    var shuffleActive by remember { mutableStateOf(false) }
    var repeatActive by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth().fillMaxHeight(0.55f).clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                Box(modifier = Modifier.size(width = 40.dp, height = 4.dp).background(Color(0xFF535353), RoundedCornerShape(2.dp)))
            }

            // FIX 12: Header — buttons LEFT, title RIGHT
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = { }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF282828)), shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) { Text("עריכה", color = Color.White, fontSize = 11.sp) }
                    Button(onClick = onClear, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF282828)), shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) { Text("מחיקה", color = Color.White, fontSize = 11.sp) }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("תור", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("מנגן במכשיר ישי ריבו", color = Color.Gray, fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Currently playing
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().background(Color(0xFF282828), RoundedCornerShape(8.dp)).padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(modifier = Modifier.size(32.dp).border(1.dp, Color.White, CircleShape), contentAlignment = Alignment.Center) {
                        Text("▶", color = Color.White, fontSize = 10.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text("...לשוב הביתה", color = Color(0xFF1DB954), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("ישי ריבו", color = Color.Gray, fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Box(modifier = Modifier.size(44.dp).background(Color.DarkGray, RoundedCornerShape(4.dp)))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Queue list
            LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 20.dp)) {
                item { Text("הבאים בתור", color = Color.Gray, fontSize = 12.sp, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) }

                itemsIndexed(queueTracks) { index, song ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // FIX 11: Drag handle (≡) on LEFT
                        Icon(Icons.Default.Menu, contentDescription = "גרור", tint = Color.Gray, modifier = Modifier.size(20.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(song.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(song.artistName, color = Color.Gray, fontSize = 12.sp)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(Icons.Default.QueueMusic, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(12.dp))
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Box(modifier = Modifier.size(44.dp).background(Color.DarkGray, RoundedCornerShape(4.dp)))
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("בשלב הבא: טראקים מומלצים", color = Color.Gray, fontSize = 12.sp, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp))
                }

                item {
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Icon(Icons.Default.Menu, contentDescription = "גרור", tint = Color.Gray, modifier = Modifier.size(20.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text("צבעים שונים", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text("ישי ריבו", color = Color.Gray, fontSize = 12.sp)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Box(modifier = Modifier.size(44.dp).background(Color.DarkGray, RoundedCornerShape(4.dp)))
                        }
                    }
                }
            }

            // Bottom controls
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                Button(onClick = onTimerClick, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF282828)), shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).padding(horizontal = 4.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.WatchLater, contentDescription = null, tint = Color.White)
                        Text("טיימר", fontSize = 10.sp, color = Color.White)
                    }
                }
                Button(onClick = { repeatActive = !repeatActive }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF282828)), shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).padding(horizontal = 4.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Repeat, contentDescription = null, tint = if (repeatActive) Color(0xFF1DB954) else Color.White)
                        Text("השמעה חוזרת", fontSize = 10.sp, color = if (repeatActive) Color(0xFF1DB954) else Color.White)
                    }
                }
                Button(onClick = { shuffleActive = !shuffleActive }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF282828)), shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).padding(horizontal = 4.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Shuffle, contentDescription = null, tint = if (shuffleActive) Color(0xFF1DB954) else Color.White)
                        Text("השמעה אקראית", fontSize = 10.sp, color = if (shuffleActive) Color(0xFF1DB954) else Color.White)
                    }
                }
            }
        }
    }
}

// FIX 10: Sleep Timer — correct text format
@Composable
fun SleepTimerSheet(onTimerSelect: (String) -> Unit, onClose: () -> Unit) {
    GenericBottomSheetContainer(onClose = onClose) {
        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("טיימר שינה", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            HorizontalDivider(color = Color(0xFF333333), modifier = Modifier.padding(vertical = 12.dp))
            listOf("נשארו 5 דקות", "נשארו 10 דקות", "נשארו 15 דקות", "נשארו 30 דקות", "נשארו 45 דקות", "שעה 1", "סוף השיר").forEach { option ->
                Row(
                    modifier = Modifier.fillMaxWidth().height(48.dp).clickable { onTimerSelect(option) }.padding(horizontal = 24.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End
                ) { Text(option, color = Color.White, fontSize = 16.sp) }
            }
        }
    }
}

// FIX 15: Lyrics Editor — arrow points RIGHT (→)
@Composable
fun LyricsEditorScreen(
    cardBackground: Brush?, lyricsText: String, backgroundMode: String, textStyle: String,
    stickers: List<StickerInfo>, onBackgroundModeChange: (String) -> Unit,
    onTextStyleChange: (String) -> Unit, onColorSelect: (Int) -> Unit,
    onOpenStickers: () -> Unit, onFinish: () -> Unit, onClose: () -> Unit
) {
    var showColorMenu by remember { mutableStateOf(false) }
    var showImageMenu by remember { mutableStateOf(false) }
    var showTextMenu by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceBetween
        ) {
            // FIX 15: Arrow → on right side
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.End) {
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.ArrowForward, contentDescription = "חזרה", tint = Color.White)
                }
            }

            // Canvas
            Box(
                modifier = Modifier.width(300.dp).height(360.dp).clip(RoundedCornerShape(16.dp))
                    .background(if (backgroundMode == "GRADIENT" && cardBackground != null) cardBackground else Brush.linearGradient(colors = listOf(Color(0xFF2E332D), Color(0xFF1E1E1E))))
                    .padding(16.dp)
            ) {
                if (backgroundMode == "ALBUM_ART") {
                    Canvas(modifier = Modifier.fillMaxSize()) { drawRect(color = Color(0xFF282828)) }
                    Text("משחראון", color = Color.White.copy(0.15f), fontSize = 32.sp, fontWeight = FontWeight.Black, modifier = Modifier.align(Alignment.Center))
                } else if (backgroundMode == "ARTIST_PHOTO") {
                    Canvas(modifier = Modifier.fillMaxSize()) { drawRect(color = Color(0xFFD5BDAF)) }
                }

                Column(modifier = Modifier.align(Alignment.TopEnd)) {
                    Text("לשוב הביתה", color = Color.White.copy(0.7f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("שיר • ישי ריבו", color = Color.White.copy(0.5f), fontSize = 9.sp)
                }

                Text(
                    text = lyricsText, color = Color.White,
                    fontSize = when (textStyle) { "רחב" -> 32.sp; "צר" -> 24.sp; else -> 28.sp },
                    fontWeight = FontWeight.Bold,
                    fontStyle = if (textStyle == "נטוי") FontStyle.Italic else FontStyle.Normal,
                    textAlign = TextAlign.Center, lineHeight = 40.sp,
                    modifier = Modifier.align(Alignment.Center)
                )

                stickers.forEach { sticker ->
                    var stickerOffset by remember { mutableStateOf(IntOffset(sticker.offset.x.toInt(), sticker.offset.y.toInt())) }
                    Box(
                        modifier = Modifier.offset { stickerOffset }
                            .pointerInput(Unit) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    stickerOffset = IntOffset((stickerOffset.x + dragAmount.x).toInt(), (stickerOffset.y + dragAmount.y).toInt())
                                }
                            }
                    ) { Text(sticker.emoji, fontSize = 48.sp) }
                }
            }

            // Floating menus
            Box(modifier = Modifier.fillMaxWidth().height(64.dp), contentAlignment = Alignment.Center) {
                if (showColorMenu) {
                    Row(modifier = Modifier.background(Color(0xFF282828), RoundedCornerShape(12.dp)).padding(8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf(Color(0xFF6A8271), Color.Black, Color.Gray, Color.White).forEachIndexed { idx, col ->
                            Box(modifier = Modifier.size(28.dp).background(col, CircleShape).border(1.dp, Color.White, CircleShape).clickable { onColorSelect(idx); showColorMenu = false })
                        }
                    }
                }
                if (showImageMenu) {
                    Row(modifier = Modifier.background(Color(0xFF282828), RoundedCornerShape(12.dp)).padding(8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(modifier = Modifier.size(36.dp).background(Color.DarkGray, RoundedCornerShape(4.dp)).clickable { onBackgroundModeChange("ALBUM_ART"); showImageMenu = false }) {
                            Text("עטיפה", fontSize = 9.sp, color = Color.White, modifier = Modifier.align(Alignment.Center))
                        }
                        Box(modifier = Modifier.size(36.dp).background(Color.LightGray, CircleShape).clickable { onBackgroundModeChange("ARTIST_PHOTO"); showImageMenu = false }) {
                            Text("אמן", fontSize = 9.sp, color = Color.Black, modifier = Modifier.align(Alignment.Center))
                        }
                    }
                }
                if (showTextMenu) {
                    Row(modifier = Modifier.background(Color(0xFF282828), RoundedCornerShape(12.dp)).padding(8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf("קלאסי", "רחב", "צר", "נטוי").forEach { style ->
                            Text(style, color = Color.White, fontSize = 12.sp,
                                modifier = Modifier.clickable { onTextStyleChange(style); showTextMenu = false }.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }
                }
            }

            // Toolbar buttons
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Column(horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.background(Color(0xFF282828), RoundedCornerShape(12.dp))
                        .clickable { showColorMenu = !showColorMenu; showImageMenu = false; showTextMenu = false; onBackgroundModeChange("GRADIENT") }.padding(10.dp)) {
                    Icon(Icons.Default.Palette, contentDescription = null, tint = Color.White)
                    Text("צבע", color = Color.White, fontSize = 11.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.background(Color(0xFF282828), RoundedCornerShape(12.dp))
                        .clickable { showImageMenu = !showImageMenu; showColorMenu = false; showTextMenu = false }.padding(10.dp)) {
                    Icon(Icons.Default.Image, contentDescription = null, tint = Color.White)
                    Text("תמונות", color = Color.White, fontSize = 11.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.background(Color(0xFF282828), RoundedCornerShape(12.dp))
                        .clickable { showTextMenu = !showTextMenu; showColorMenu = false; showImageMenu = false }.padding(10.dp)) {
                    Icon(Icons.Default.TextFields, contentDescription = null, tint = Color.White)
                    Text("טקסט", color = Color.White, fontSize = 11.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.background(Color(0xFF282828), RoundedCornerShape(12.dp)).clickable { onOpenStickers() }.padding(10.dp)) {
                    Icon(Icons.Default.EmojiEmotions, contentDescription = null, tint = Color.White)
                    Text("מדבקות", color = Color.White, fontSize = 11.sp)
                }
            }

            Button(onClick = onFinish, colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                shape = CircleShape, modifier = Modifier.fillMaxWidth(0.8f).padding(bottom = 16.dp)) {
                Text("סיום", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    }
}

@Composable
fun StickersHalfSheet(onStickerClick: (String) -> Unit, onClose: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)).pointerInput(Unit) { detectTapGestures { onClose() } },
        contentAlignment = Alignment.BottomCenter
    ) {
        Card(
            modifier = Modifier.fillMaxWidth().fillMaxHeight(0.5f).clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Box(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp), contentAlignment = Alignment.Center) {
                    Box(modifier = Modifier.size(width = 40.dp, height = 4.dp).background(Color.Gray, RoundedCornerShape(2.dp)))
                }
                val emojis = listOf("❤️", "🌸", "🍀", "😎", "✨", "💖", "💧", "🕶️", "🌈", "💋", "🔥", "🎀", "🐬", "☁️", "🪩", "❤️‍🔥", "💯", "💦", "🧊", "😊")
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    val rows = emojis.chunked(4)
                    itemsIndexed(rows) { _, rowEmojis ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                            rowEmojis.forEach { emoji ->
                                Text(emoji, fontSize = 40.sp, modifier = Modifier.clickable { onStickerClick(emoji) }.padding(4.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DimmedBackdrop(onClick: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.6f))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onClick() }
    )
}
