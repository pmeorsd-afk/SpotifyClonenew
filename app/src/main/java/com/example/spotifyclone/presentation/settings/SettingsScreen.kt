package com.example.spotifyclone.presentation.settings

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.navigation.NavHostController
import com.example.spotifyclone.ui.theme.SpotifyGreen
import com.example.spotifyclone.ui.theme.TextSecondary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor() : ViewModel() {
    val toggles = MutableStateFlow(
        mapOf(
            "offline" to false,
            "normalize" to true,
            "monoAudio" to false,
            "downloadWifi" to true,
            "explicit" to true,
            "newMusicNotif" to true,
            "playlistNotif" to false,
            "privateSession" to false,
            "listeningActivity" to true,
            "autoplay" to true,
            "crossfade" to false,
            "gapless" to true,
            "carMode" to false
        )
    )

    fun toggle(key: String) {
        toggles.value = toggles.value.toMutableMap().apply {
            this[key] = !(this[key] ?: false)
        }
    }
}

private sealed interface SettingsItem {
    data class Header(val title: String) : SettingsItem
    data class Toggle(val key: String, val title: String, val subtitle: String? = null) : SettingsItem
    data class Entry(val title: String, val value: String? = null) : SettingsItem
    data object LogOut : SettingsItem
}

/** Screen 10: Settings with grouped sections and a red Log Out button. */
@Composable
fun SettingsScreen(
    navController: NavHostController,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val toggles by viewModel.toggles.collectAsState()

    val items = listOf(
        SettingsItem.Header("Account"),
        SettingsItem.Entry("Email", "demo@example.com"),
        SettingsItem.Entry("Subscription", "Premium (simulated)"),
        SettingsItem.Toggle("offline", "Offline mode", "When you go offline, you'll only be able to play the music you've downloaded"),

        SettingsItem.Header("Audio Quality"),
        SettingsItem.Entry("Streaming quality", "Very high"),
        SettingsItem.Toggle("normalize", "Normalize volume", "Set the same volume level for all tracks"),
        SettingsItem.Toggle("monoAudio", "Mono audio", "Make left and right speakers play the same audio"),

        SettingsItem.Header("Downloads"),
        SettingsItem.Toggle("downloadWifi", "Download using Wi-Fi only"),
        SettingsItem.Entry("Downloaded music quality", "High"),

        SettingsItem.Header("Playback"),
        SettingsItem.Toggle("autoplay", "Autoplay", "Keep listening to similar songs when your music ends"),
        SettingsItem.Toggle("crossfade", "Crossfade", "Allows you to crossfade between songs"),
        SettingsItem.Toggle("gapless", "Gapless playback"),
        SettingsItem.Toggle("explicit", "Allow explicit content", "Turn on to play songs marked with an E tag"),

        SettingsItem.Header("Notifications"),
        SettingsItem.Toggle("newMusicNotif", "New music from artists you follow"),
        SettingsItem.Toggle("playlistNotif", "Playlist updates"),

        SettingsItem.Header("Privacy & Social"),
        SettingsItem.Toggle("privateSession", "Private session", "Start a private listening session"),
        SettingsItem.Toggle("listeningActivity", "Listening activity", "Share what you listen to with your followers"),

        SettingsItem.Header("Car"),
        SettingsItem.Toggle("carMode", "Car mode", "Simplified interface while driving"),

        SettingsItem.Header("Language"),
        SettingsItem.Entry("App language", "English"),

        SettingsItem.Header("About"),
        SettingsItem.Entry("Version", "1.0.0 (clone)"),
        SettingsItem.Entry("Third-party software"),
        SettingsItem.LogOut
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(
                "Settings",
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            // Profile header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            Toast.makeText(context, "Profile page is not part of this clone", Toast.LENGTH_SHORT).show()
                        }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF7358FF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("D", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 14.dp)
                    ) {
                        Text("Demo User", color = Color.White, fontWeight = FontWeight.Bold)
                        Text("View profile", color = TextSecondary, fontSize = 13.sp)
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextSecondary)
                }
            }

            items(items.size) { index ->
                when (val item = items[index]) {
                    is SettingsItem.Header -> Text(
                        item.title,
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 8.dp)
                    )

                    is SettingsItem.Toggle -> Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.toggle(item.key) }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, color = Color.White, fontSize = 15.sp)
                            if (item.subtitle != null) {
                                Text(item.subtitle, color = TextSecondary, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
                            }
                        }
                        Switch(
                            checked = toggles[item.key] == true,
                            onCheckedChange = { viewModel.toggle(item.key) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = SpotifyGreen,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = Color(0xFF535353)
                            )
                        )
                    }

                    is SettingsItem.Entry -> Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                Toast.makeText(context, item.title + " is simulated", Toast.LENGTH_SHORT).show()
                            }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(item.title, color = Color.White, fontSize = 15.sp, modifier = Modifier.weight(1f))
                        if (item.value != null) {
                            Text(item.value, color = TextSecondary, fontSize = 13.sp)
                        }
                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextSecondary, modifier = Modifier.padding(start = 6.dp))
                    }

                    SettingsItem.LogOut -> Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "Log Out",
                            color = Color(0xFFE91429),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clickable {
                                    Toast.makeText(context, "Logged out (simulated)", Toast.LENGTH_SHORT).show()
                                }
                                .padding(12.dp)
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}
