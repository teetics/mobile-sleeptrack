package com.example.sleeptrack.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.DateRangePickerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.sleeptrack.ui.theme.MimpyTheme
import com.example.sleeptrack.ui.theme.SleepTrackTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private fun formatMillisToDateString(millis: Long): String {
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return formatter.format(Date(millis))
}

private fun parseDateStringToMillis(dateStr: String): Long? {
    return try {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        formatter.parse(dateStr)?.time
    } catch (_: Exception) {
        null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
private object FutureDisabledSelectableDates : SelectableDates {
    override fun isSelectableDate(utcTimeMillis: Long): Boolean {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }
        return utcTimeMillis <= cal.timeInMillis
    }
}

/**
 * Input tunggal tanggal read-only (yyyy-MM-dd) menggunakan Material 3 DatePickerDialog.
 * Disables future dates (tanggal setelah hari ini tidak dapat dipilih).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerField(
    selectedDate: String,
    onDateSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Tanggal",
    placeholder: String = "Pilih Tanggal (YYYY-MM-DD)",
    enabled: Boolean = true
) {
    var showDialog by remember { mutableStateOf(false) }

    val initialMillis = remember(selectedDate) {
        parseDateStringToMillis(selectedDate)
    }

    ClayCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { showDialog = true },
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
                    text = selectedDate.ifBlank { placeholder },
                    style = MimpyTheme.typography.bodyMedium,
                    color = if (selectedDate.isNotBlank()) MimpyTheme.colors.textPrimary else MimpyTheme.colors.textSecondary
                )
            }

            Icon(
                imageVector = Icons.Default.DateRange,
                contentDescription = label,
                tint = MimpyTheme.colors.primary
            )
        }
    }

    if (showDialog) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialMillis ?: System.currentTimeMillis(),
            selectableDates = FutureDisabledSelectableDates
        )

        DatePickerDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val selMillis = datePickerState.selectedDateMillis
                        if (selMillis != null) {
                            onDateSelected(formatMillisToDateString(selMillis))
                        }
                        showDialog = false
                    }
                ) {
                    Text(
                        text = "Pilih",
                        style = MimpyTheme.typography.titleMedium,
                        color = MimpyTheme.colors.primary
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text(
                        text = "Batal",
                        style = MimpyTheme.typography.titleMedium,
                        color = MimpyTheme.colors.textSecondary
                    )
                }
            },
            colors = DatePickerDefaults.colors(
                containerColor = MimpyTheme.colors.surface
            )
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    containerColor = MimpyTheme.colors.surface,
                    titleContentColor = MimpyTheme.colors.textPrimary,
                    headlineContentColor = MimpyTheme.colors.primary,
                    weekdayContentColor = MimpyTheme.colors.textSecondary,
                    subheadContentColor = MimpyTheme.colors.textPrimary,
                    yearContentColor = MimpyTheme.colors.textPrimary,
                    currentYearContentColor = MimpyTheme.colors.primary,
                    selectedYearContentColor = MimpyTheme.colors.surface,
                    selectedYearContainerColor = MimpyTheme.colors.primary,
                    dayContentColor = MimpyTheme.colors.textPrimary,
                    disabledDayContentColor = MimpyTheme.colors.textSecondary.copy(alpha = 0.4f),
                    selectedDayContentColor = MimpyTheme.colors.surface,
                    selectedDayContainerColor = MimpyTheme.colors.primary,
                    todayContentColor = MimpyTheme.colors.primary,
                    todayDateBorderColor = MimpyTheme.colors.primary
                )
            )
        }
    }
}

/**
 * Input rentang tanggal read-only untuk filter halaman Riwayat.
 * Membuka DateRangePicker dalam DatePickerDialog.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateRangeField(
    startDate: String?,
    endDate: String?,
    onRangeSelected: (String?, String?) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Filter Rentang Tanggal",
    placeholder: String = "Semua Tanggal"
) {
    var showDialog by remember { mutableStateOf(false) }

    val displayText = remember(startDate, endDate) {
        if (!startDate.isNullOfBlank() && !endDate.isNullOfBlank()) {
            "$startDate s/d $endDate"
        } else if (!startDate.isNullOfBlank()) {
            "Mulai $startDate"
        } else if (!endDate.isNullOfBlank()) {
            "Sampai $endDate"
        } else {
            placeholder
        }
    }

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
                    text = displayText,
                    style = MimpyTheme.typography.bodyMedium,
                    color = if (displayText != placeholder) MimpyTheme.colors.textPrimary else MimpyTheme.colors.textSecondary
                )
            }

            Icon(
                imageVector = Icons.Default.DateRange,
                contentDescription = label,
                tint = MimpyTheme.colors.primary
            )
        }
    }

    if (showDialog) {
        val startMillis = remember(startDate) { parseDateStringToMillis(startDate ?: "") }
        val endMillis = remember(endDate) { parseDateStringToMillis(endDate ?: "") }

        val dateRangePickerState = rememberDateRangePickerState(
            initialSelectedStartDateMillis = startMillis,
            initialSelectedEndDateMillis = endMillis
        )

        DatePickerDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val sMillis = dateRangePickerState.selectedStartDateMillis
                        val eMillis = dateRangePickerState.selectedEndDateMillis
                        val sStr = sMillis?.let { formatMillisToDateString(it) }
                        val eStr = eMillis?.let { formatMillisToDateString(it) }
                        onRangeSelected(sStr, eStr)
                        showDialog = false
                    }
                ) {
                    Text(
                        text = "Terapkan",
                        style = MimpyTheme.typography.titleMedium,
                        color = MimpyTheme.colors.primary
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        onRangeSelected(null, null)
                        showDialog = false
                    }
                ) {
                    Text(
                        text = "Reset",
                        style = MimpyTheme.typography.titleMedium,
                        color = MimpyTheme.colors.textSecondary
                    )
                }
            },
            colors = DatePickerDefaults.colors(
                containerColor = MimpyTheme.colors.surface
            )
        ) {
            DateRangePicker(
                state = dateRangePickerState,
                modifier = Modifier.weight(1f),
                colors = DatePickerDefaults.colors(
                    containerColor = MimpyTheme.colors.surface,
                    titleContentColor = MimpyTheme.colors.textPrimary,
                    headlineContentColor = MimpyTheme.colors.primary,
                    weekdayContentColor = MimpyTheme.colors.textSecondary,
                    subheadContentColor = MimpyTheme.colors.textPrimary,
                    dayContentColor = MimpyTheme.colors.textPrimary,
                    disabledDayContentColor = MimpyTheme.colors.textSecondary.copy(alpha = 0.4f),
                    selectedDayContentColor = MimpyTheme.colors.surface,
                    selectedDayContainerColor = MimpyTheme.colors.primary,
                    dayInSelectionRangeContentColor = MimpyTheme.colors.primary,
                    dayInSelectionRangeContainerColor = MimpyTheme.colors.primaryContainer,
                    todayContentColor = MimpyTheme.colors.primary,
                    todayDateBorderColor = MimpyTheme.colors.primary
                )
            )
        }
    }
}

private fun String?.isNullOfBlank(): Boolean = this == null || this.isBlank()

@Preview(name = "DatePickerField Light Mode", showBackground = true, backgroundColor = 0xFFFDFBF7)
@Composable
fun DatePickerFieldLightPreview() {
    SleepTrackTheme(darkTheme = false) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DatePickerField(
                selectedDate = "2026-10-29",
                onDateSelected = {}
            )
            DateRangeField(
                startDate = "2026-10-20",
                endDate = "2026-10-29",
                onRangeSelected = { _, _ -> }
            )
        }
    }
}

@Preview(name = "DatePickerField Night Mode", showBackground = true, backgroundColor = 0xFF141625)
@Composable
fun DatePickerFieldNightPreview() {
    SleepTrackTheme(darkTheme = true) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DatePickerField(
                selectedDate = "2026-10-29",
                onDateSelected = {}
            )
            DateRangeField(
                startDate = null,
                endDate = null,
                onRangeSelected = { _, _ -> }
            )
        }
    }
}
