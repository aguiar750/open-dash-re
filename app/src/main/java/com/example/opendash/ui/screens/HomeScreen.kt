package com.example.opendash.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.opendash.ui.OpenDashIcons
import com.example.opendash.ui.components.*
import com.example.opendash.ui.theme.*
import com.example.opendash.viewmodel.ConnectionState
import com.example.opendash.viewmodel.RidesViewModel
import com.example.opendash.viewmodel.RouteViewModel
import com.example.opendash.data.VehicleStore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    conn: ConnectionState,
    onNavigate: (String) -> Unit,
    routeViewModel: RouteViewModel = viewModel(),
    ridesViewModel: RidesViewModel = viewModel(),
) {
    val saved by routeViewModel.saved.collectAsState()
    val rides by ridesViewModel.rides.collectAsState()
    val vehicles by VehicleStore.vehicles.collectAsState()
    val activeVehicleId by VehicleStore.activeVehicleId.collectAsState()
    val activeVehicle = vehicles.firstOrNull { it.id == activeVehicleId } ?: vehicles.first()
    val status = when (conn) {
        ConnectionState.Connected -> Triple("Conectado", "Transmitindo para o painel", Gold)
        ConnectionState.Searching -> Triple("Procurando…", "Buscando o Tripper Dash", Warn)
        ConnectionState.Offline   -> Triple("Desconectado", "Painel não encontrado", Offline)
    }
    val (statusLabel, statusSub, statusDot) = status

    // Pulse animation for connected dot
    val infiniteTransition = rememberInfiniteTransition(label = "dot-pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        1f, 0.35f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp)
            .padding(bottom = 24.dp),
    ) {
        ScreenHeader(
            wordmark = true,
        )

        // Connection hero card
        OpenDashCard(
            glow = conn == ConnectionState.Connected,
            padding = 20.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularDash(
                    size = 118.dp,
                    pan = Offset.Zero,
                    zoom = 1f,
                    compact = true,
                    live = conn == ConnectionState.Connected,
                )

                Spacer(Modifier.width(18.dp))

                Column(Modifier.weight(1f)) {
                    Eyebrow("Tripper Dash compatível")

                    Spacer(Modifier.height(7.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(9.dp).clip(CircleShape).background(
                                statusDot.copy(alpha = if (conn == ConnectionState.Connected) pulseAlpha else 1f)
                            )
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            statusLabel, color = TextHi, fontSize = 19.sp,
                            fontWeight = FontWeight.Bold, fontFamily = GeistFamily,
                            letterSpacing = (-0.38).sp,
                        )
                    }

                    Spacer(Modifier.height(4.dp))

                    Text(statusSub, color = TextMid, fontSize = 13.sp)

                    Spacer(Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OpenDashChip(activeVehicle.title, ChipTone.Gold, icon = OpenDashIcons.Motor)
                    }
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        Eyebrow("Bear 650 · Two Four Nine", Modifier.padding(bottom = 8.dp, start = 4.dp))
        OpenDashCard(modifier = Modifier.fillMaxWidth(), padding = 6.dp) {
            OpenDashRow(
                "Iniciar navegação",
                icon = OpenDashIcons.Navi,
                sub = "Escolha o destino e mande pro painel",
                trailingIcon = true,
                onClick = { onNavigate("route") },
            )
            OpenDashDivider(Modifier.padding(horizontal = 4.dp))
            OpenDashRow(
                if (conn == ConnectionState.Connected) "Painel ao vivo" else "Conectar ao painel",
                icon = if (conn == ConnectionState.Connected) OpenDashIcons.Dash else OpenDashIcons.Wifi,
                sub = if (conn == ConnectionState.Connected) "Controles da projeção" else "Parear, autenticar e transmitir",
                trailingIcon = true,
                onClick = { onNavigate("dash") },
            )
        }

        Spacer(Modifier.height(18.dp))

        Eyebrow("Destinos salvos", Modifier.padding(bottom = 6.dp, start = 4.dp))

        if (saved.isEmpty()) {
            OpenDashCard(modifier = Modifier.fillMaxWidth(), padding = 16.dp) {
                Text(
                    "Nenhum destino salvo ainda. Compartilhe um lugar pelo Google Maps e toque em “Save this destination”.",
                    color = TextLo, fontSize = 13.sp,
                )
            }
        } else {
            OpenDashCard(modifier = Modifier.fillMaxWidth(), padding = 6.dp) {
                saved.forEachIndexed { i, loc ->
                    if (i > 0) OpenDashDivider(Modifier.padding(horizontal = 4.dp))
                    OpenDashRow(
                        loc.name, icon = OpenDashIcons.LocationPin,
                        sub = loc.note.ifBlank { "%.4f, %.4f".format(loc.lat, loc.lng) },
                        trailingIcon = true,
                        onClick = { routeViewModel.selectSaved(loc); onNavigate("route") },
                    )
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        Eyebrow("Rolês", Modifier.padding(bottom = 6.dp, start = 4.dp))
        OpenDashCard(modifier = Modifier.fillMaxWidth(), padding = 6.dp) {
            if (rides.isEmpty()) {
                OpenDashRow(
                    "Nenhum rolê gravado ainda",
                    icon = OpenDashIcons.History,
                    sub = "Os rolês conectados aparecem aqui sozinhos",
                    trailingIcon = false,
                    onClick = {},
                )
            } else {
                val totalKm = rides.sumOf { it.distanceKm }
                val totalMinutes = rides.sumOf { it.durationSec } / 60
                OpenDashRow(
                    "${rides.size} rolês · %.1f km".format(totalKm),
                    icon = OpenDashIcons.History,
                    sub = "$totalMinutes min gravados · Ver histórico completo",
                    trailingIcon = true,
                    onClick = { onNavigate("rides") },
                )
                rides.take(3).forEach { ride ->
                    OpenDashDivider(Modifier.padding(horizontal = 4.dp))
                    OpenDashRow(
                        "%.1f km · %s".format(ride.distanceKm, formatRideDuration(ride.durationSec)),
                        icon = OpenDashIcons.Navi,
                        sub = formatRideDate(ride.startMs),
                        trailingIcon = false,
                        onClick = { onNavigate("rides") },
                    )
                }
            }
        }
    }
}

private fun formatRideDate(timeMs: Long): String =
    SimpleDateFormat("d MMM yyyy, h:mm a", Locale.getDefault()).format(Date(timeMs))

private fun formatRideDuration(seconds: Long): String {
    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    return if (hours > 0) "${hours}h ${minutes}m" else "${minutes}m"
}
