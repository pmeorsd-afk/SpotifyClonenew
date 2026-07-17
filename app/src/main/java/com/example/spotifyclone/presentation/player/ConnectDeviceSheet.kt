package com.example.spotifyclone.presentation.player

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Laptop
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Speaker
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.spotifyclone.data.model.DeviceKind
import com.example.spotifyclone.ui.theme.SpotifyGreen
import com.example.spotifyclone.ui.theme.SpotifySurface
import com.example.spotifyclone.ui.theme.TextSecondary

/** Screen 13: "Connect to a device" bottom sheet with simulated Spotify Connect targets. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConnectDeviceSheet(playerViewModel: PlayerViewModel, onDismiss: () -> Unit) {
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val activeId by playerViewModel.activeDeviceId.collectAsState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = state,
        containerColor = SpotifySurface
    ) {
        Column(modifier = Modifier.padding(bottom = 32.dp)) {
            Text(
                "Connect to a device",
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )
            HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
            playerViewModel.devices.forEach { device ->
                val selected = device.id == activeId
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            playerViewModel.selectDevice(device.id)
                            onDismiss()
                        }
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        when (device.kind) {
                            DeviceKind.PHONE -> Icons.Default.Smartphone
                            DeviceKind.TV -> Icons.Default.Tv
                            DeviceKind.SPEAKER -> Icons.Default.Speaker
                            DeviceKind.LAPTOP -> Icons.Default.Laptop
                        },
                        contentDescription = null,
                        tint = if (selected) SpotifyGreen else Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 16.dp)
                    ) {
                        Text(
                            device.name,
                            color = if (selected) SpotifyGreen else Color.White,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        if (device.id == "d1") {
                            Text("This phone", color = TextSecondary, fontSize = 12.sp)
                        }
                    }
                    if (selected) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Active", tint = SpotifyGreen, modifier = Modifier.size(20.dp))
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
