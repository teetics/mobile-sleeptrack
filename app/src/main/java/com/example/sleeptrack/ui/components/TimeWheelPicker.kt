package com.example.sleeptrack.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.sleeptrack.ui.theme.MimpyTheme
import com.example.sleeptrack.ui.theme.SleepTrackTheme

/**
 * Komponen pemilih jam & menit (HH:mm) berbasis roda scroll vertikal dengan snapping (rememberSnapFlingBehavior).
 * 100% read-only tanpa keyboard.
 */
@Composable
fun TimeWheelPicker(
    selectedTime: String,
    onTimeSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val (initialHour, initialMinute) = remember(selectedTime) {
        val parts = selectedTime.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 22
        val m = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0
        h to m
    }

    val hours = remember { (0..23).toList() }
    val minutes = remember { (0..59).toList() }

    val hourListState = rememberLazyListState(initialFirstVisibleItemIndex = initialHour)
    val minuteListState = rememberLazyListState(initialFirstVisibleItemIndex = initialMinute)

    val hourFlingBehavior = rememberSnapFlingBehavior(lazyListState = hourListState)
    val minuteFlingBehavior = rememberSnapFlingBehavior(lazyListState = minuteListState)

    val currentSelectedHour by remember {
        derivedStateOf { hourListState.firstVisibleItemIndex.coerceIn(0, 23) }
    }
    val currentSelectedMinute by remember {
        derivedStateOf { minuteListState.firstVisibleItemIndex.coerceIn(0, 59) }
    }

    LaunchedEffect(currentSelectedHour, currentSelectedMinute) {
        val formatted = "%02d:%02d".format(currentSelectedHour, currentSelectedMinute)
        if (formatted != selectedTime) {
            onTimeSelected(formatted)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(130.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(MimpyTheme.colors.surface),
        contentAlignment = Alignment.Center
    ) {
        // Center selection highlight bar
        Box(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .height(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MimpyTheme.colors.primaryContainer)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Hours Wheel
            Box(
                modifier = Modifier
                    .width(70.dp)
                    .height(130.dp),
                contentAlignment = Alignment.Center
            ) {
                LazyColumn(
                    state = hourListState,
                    flingBehavior = hourFlingBehavior,
                    contentPadding = PaddingValues(vertical = 44.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    items(hours.size) { index ->
                        val isSelected = index == currentSelectedHour
                        Text(
                            text = "%02d".format(hours[index]),
                            style = if (isSelected) {
                                MimpyTheme.typography.displayLarge.copy(fontWeight = FontWeight.Bold)
                            } else {
                                MimpyTheme.typography.titleMedium
                            },
                            color = if (isSelected) {
                                MimpyTheme.colors.primary
                            } else {
                                MimpyTheme.colors.textSecondary.copy(alpha = 0.5f)
                            },
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .height(42.dp)
                                .padding(vertical = 4.dp)
                        )
                    }
                }
            }

            Text(
                text = ":",
                style = MimpyTheme.typography.displayLarge.copy(fontWeight = FontWeight.Bold),
                color = MimpyTheme.colors.primary,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            // Minutes Wheel
            Box(
                modifier = Modifier
                    .width(70.dp)
                    .height(130.dp),
                contentAlignment = Alignment.Center
            ) {
                LazyColumn(
                    state = minuteListState,
                    flingBehavior = minuteFlingBehavior,
                    contentPadding = PaddingValues(vertical = 44.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    items(minutes.size) { index ->
                        val isSelected = index == currentSelectedMinute
                        Text(
                            text = "%02d".format(minutes[index]),
                            style = if (isSelected) {
                                MimpyTheme.typography.displayLarge.copy(fontWeight = FontWeight.Bold)
                            } else {
                                MimpyTheme.typography.titleMedium
                            },
                            color = if (isSelected) {
                                MimpyTheme.colors.primary
                            } else {
                                MimpyTheme.colors.textSecondary.copy(alpha = 0.5f)
                            },
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .height(42.dp)
                                .padding(vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Field input read-only untuk jam (HH:mm) yang membuka dialog pemilih roda jam saat diklik.
 */
@Composable
fun TimePickerField(
    selectedTime: String,
    onTimeSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Waktu",
    placeholder: String = "00:00"
) {
    var showDialog by remember { mutableStateOf(false) }
    var tempTime by remember(selectedTime) { mutableStateOf(selectedTime.ifBlank { "22:00" }) }

    ClayCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable { showDialog = true },
        containerColor = MimpyTheme.colors.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = label,
                    style = MimpyTheme.typography.labelMedium,
                    color = MimpyTheme.colors.textSecondary
                )
                Text(
                    text = selectedTime.ifBlank { placeholder },
                    style = MimpyTheme.typography.bodyMedium,
                    color = if (selectedTime.isNotBlank()) MimpyTheme.colors.textPrimary else MimpyTheme.colors.textSecondary
                )
            }

            Icon(
                imageVector = Icons.Default.Schedule,
                contentDescription = label,
                tint = MimpyTheme.colors.primary
            )
        }
    }

    if (showDialog) {
        Dialog(onDismissRequest = { showDialog = false }) {
            ClayCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MimpyTheme.colors.surface
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Pilih $label",
                        style = MimpyTheme.typography.headlineMedium,
                        color = MimpyTheme.colors.textPrimary
                    )

                    TimeWheelPicker(
                        selectedTime = tempTime,
                        onTimeSelected = { tempTime = it }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showDialog = false }) {
                            Text(
                                text = "Batal",
                                style = MimpyTheme.typography.titleMedium,
                                color = MimpyTheme.colors.textSecondary
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        TextButton(
                            onClick = {
                                onTimeSelected(tempTime)
                                showDialog = false
                            }
                        ) {
                            Text(
                                text = "Pilih",
                                style = MimpyTheme.typography.titleMedium,
                                color = MimpyTheme.colors.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "TimeWheelPicker Light Mode", showBackground = true, backgroundColor = 0xFFFDFBF7)
@Composable
fun TimeWheelPickerLightPreview() {
    SleepTrackTheme(darkTheme = false) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TimeWheelPicker(
                selectedTime = "22:30",
                onTimeSelected = {}
            )
            TimePickerField(
                selectedTime = "06:15",
                onTimeSelected = {},
                label = "Waktu Bangun"
            )
        }
    }
}

@Preview(name = "TimeWheelPicker Night Mode", showBackground = true, backgroundColor = 0xFF141625)
@Composable
fun TimeWheelPickerNightPreview() {
    SleepTrackTheme(darkTheme = true) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TimeWheelPicker(
                selectedTime = "23:00",
                onTimeSelected = {}
            )
            TimePickerField(
                selectedTime = "07:00",
                onTimeSelected = {},
                label = "Mulai Tidur"
            )
        }
    }
}
