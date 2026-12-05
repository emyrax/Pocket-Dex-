package com.example.ui.audio

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.audio.SoundCueType
import com.example.domain.model.AudioConfig
import com.example.domain.model.SynthMode
import com.example.ui.PocketDexUiState
import com.example.ui.components.Icon3DAudioLab
import com.example.ui.components.ModernTopBar
import com.example.ui.theme.DarkCanvas
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.NegativeRed
import com.example.ui.theme.PositiveGreen
import com.example.ui.theme.SolanaCyan
import com.example.ui.theme.SolanaGold
import com.example.ui.theme.SolanaPurple
import com.example.ui.theme.SolanaTeal
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Dedicated Audio & Sound Lab screen controlling Trading Deck SFX, rotary dial ticks,
 * synth mode (Retro 8-Bit vs Modern Chime), haptics sync, and live interactive test pads.
 */
@Composable
fun AudioScreen(
    uiState: PocketDexUiState,
    onUpdateAudioConfig: (AudioConfig) -> Unit,
    onSelectSynthMode: (SynthMode) -> Unit,
    onPreviewCue: (SoundCueType) -> Unit,
    onOpenWallet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val config = uiState.snapshot.audioConfig
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DarkCanvas)
            .testTag("audio_screen")
    ) {
        ModernTopBar(
            title = "Audio & Sound Lab",
            subtitle = "Console synth, rotary ticks & haptic sync",
            walletState = uiState.walletState,
            onWalletClick = onOpenWallet
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Master Controls Card
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(DarkSurface)
                        .border(1.dp, DarkCardBorder, RoundedCornerShape(18.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon3DAudioLab(selected = config.masterEnabled, size = 32.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Master Console Audio",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Synthesized trade, dial, and milestone cues",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                        Switch(
                            checked = config.masterEnabled,
                            onCheckedChange = { enabled ->
                                onUpdateAudioConfig(config.copy(masterEnabled = enabled))
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = DarkCanvas,
                                checkedTrackColor = SolanaTeal
                            ),
                            modifier = Modifier.testTag("audio_master_switch")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Haptic Feedback Sync",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                            Text(
                                text = "Tactile pulse on 15s–1d dial detents & order fills",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        Switch(
                            checked = config.hapticsEnabled,
                            onCheckedChange = { enabled ->
                                onUpdateAudioConfig(config.copy(hapticsEnabled = enabled))
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = DarkCanvas,
                                checkedTrackColor = SolanaCyan
                            ),
                            modifier = Modifier.testTag("audio_haptics_switch")
                        )
                    }
                }
            }

            // Synth Mode Selector
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(DarkSurface)
                        .border(1.dp, DarkCardBorder, RoundedCornerShape(18.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Sound Pack / Synth Engine",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SynthMode.entries.forEach { mode ->
                            val selected = config.synthMode == mode
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (selected) {
                                            Brush.linearGradient(listOf(SolanaPurple, SolanaCyan))
                                        } else {
                                            Brush.linearGradient(listOf(DarkSurfaceElevated, DarkSurfaceElevated))
                                        }
                                    )
                                    .border(
                                        1.dp,
                                        if (selected) SolanaCyan else DarkCardBorder,
                                        RoundedCornerShape(14.dp)
                                    )
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelectSynthMode(mode)
                                    }
                                    .padding(vertical = 12.dp, horizontal = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) DarkCanvas else TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Channel Volume Sliders
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(DarkSurface)
                        .border(1.dp, DarkCardBorder, RoundedCornerShape(18.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Channel Mixers",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )

                    VolumeChannelSlider(
                        label = "Trade & Fill SFX",
                        value = config.tradeSfxVolume,
                        accent = PositiveGreen,
                        onValueChange = { v -> onUpdateAudioConfig(config.copy(tradeSfxVolume = v)) }
                    )

                    VolumeChannelSlider(
                        label = "Rotary Dial & UI Ticks",
                        value = config.dialTickVolume,
                        accent = SolanaCyan,
                        onValueChange = { v -> onUpdateAudioConfig(config.copy(dialTickVolume = v)) }
                    )

                    VolumeChannelSlider(
                        label = "Milestone & Devnet Alerts",
                        value = config.alertVolume,
                        accent = SolanaGold,
                        onValueChange = { v -> onUpdateAudioConfig(config.copy(alertVolume = v)) }
                    )
                }
            }

            // 3D Interactive Sound Test Pad
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(DarkSurface)
                        .border(1.dp, DarkCardBorder, RoundedCornerShape(18.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Interactive Sound Pad",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Tap any 3D keycap below to audition live sound & haptic cues.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    val pads = listOf(
                        SoundCueType.BUY_BLIP to PositiveGreen,
                        SoundCueType.SELL_CHIME to SolanaCyan,
                        SoundCueType.DIAL_TICK to SolanaGold,
                        SoundCueType.SIZE_STEP to SolanaTeal,
                        SoundCueType.WIN_FANFARE to SolanaPurple,
                        SoundCueType.ALERT_BUZZ to NegativeRed
                    )
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pads.chunked(2).forEach { rowPads ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowPads.forEach { (cue, color) ->
                                    SoundKeycapPad(
                                        label = cue.label,
                                        accentColor = color,
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onPreviewCue(cue)
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(
                    modifier = Modifier
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .height(92.dp)
                )
            }
        }
    }
}

@Composable
private fun VolumeChannelSlider(
    label: String,
    value: Float,
    accent: Color,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            Text(text = "${(value * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = accent)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = DarkSurfaceElevated
            )
        )
    }
}

@Composable
private fun SoundKeycapPad(
    label: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(54.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(DarkSurfaceElevated, DarkCanvas)
                )
            )
            .border(1.5.dp, accentColor.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = accentColor,
            fontWeight = FontWeight.Bold
        )
    }
}
