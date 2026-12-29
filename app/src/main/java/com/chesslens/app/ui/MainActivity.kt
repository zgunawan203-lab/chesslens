package com.chesslens.app.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chesslens.app.overlay.OverlayService
import com.chesslens.app.overlay.OverlayState
import com.chesslens.app.permissions.PermissionManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val state by OverlayState.state.collectAsState()

                Surface(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(text = "ChessLens", fontSize = 32.sp, fontWeight = FontWeight.Bold)
                        Text(text = "Offline move analysis companion", fontSize = 14.sp)

                        Spacer(Modifier.height(8.dp))

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Overlay", fontWeight = FontWeight.Medium)
                            Text(if (state.overlayAttached) "Attached" else "Idle")
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Session", fontWeight = FontWeight.Medium)
                            Text(state.session.name)
                        }

                        Spacer(Modifier.weight(1f))

                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(
                                onClick = {
                                    if (!PermissionManager.canDrawOverlays(this@MainActivity)) {
                                        startActivity(PermissionManager.overlaySettingsIntent(this@MainActivity))
                                    } else {
                                        OverlayService.show(this@MainActivity)
                                        OverlayState.update { it.copy(session = OverlayState.SessionStatus.RUNNING) }
                                    }
                                },
                                enabled = state.session == OverlayState.SessionStatus.IDLE,
                                modifier = Modifier.weight(1f)
                            ) { Text("START") }

                            OutlinedButton(
                                onClick = {
                                    OverlayService.hide(this@MainActivity)
                                    OverlayState.update { it.copy(session = OverlayState.SessionStatus.IDLE) }
                                },
                                enabled = state.session == OverlayState.SessionStatus.RUNNING,
                                modifier = Modifier.weight(1f)
                            ) { Text("STOP") }
                        }
                    }
                }
            }
        }
    }
}
