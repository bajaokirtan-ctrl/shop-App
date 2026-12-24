package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val AUSPICIOUS_TIME_SLOTS = listOf(
    "06:30 AM",
    "08:00 AM",
    "09:00 AM",
    "10:30 AM",
    "12:00 PM",
    "04:30 PM",
    "06:00 PM",
    "07:30 PM"
)

private fun startOfTodayUtcMillis(): Long {
    val localCal = Calendar.getInstance()
    val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(
            localCal.get(Calendar.YEAR),
            localCal.get(Calendar.MONTH),
            localCal.get(Calendar.DAY_OF_MONTH),
            0, 0, 0
        )
    }
    return utcCal.timeInMillis
}

private fun formatUtcMillisToDisplayDate(utcMillis: Long): String {
    val formatter = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return formatter.format(Date(utcMillis))
}

private fun parseInitialTimeToHourMinute(timeStr: String): Pair<Int, Int> {
    val cleaned = timeStr.trim().uppercase(Locale.ENGLISH)
    val match = Regex("""^(\d{1,2}):(\d{2})\s*(AM|PM)$""").find(cleaned)
    if (match != null) {
        val rawHour = match.groupValues[1].toIntOrNull() ?: 9
        val minute = (match.groupValues[2].toIntOrNull() ?: 0).coerceIn(0, 59)
        val period = match.groupValues[3]
        val hour24 = when {
            period == "AM" && rawHour == 12 -> 0
            period == "PM" && rawHour in 1..11 -> rawHour + 12
            else -> rawHour.coerceIn(0, 23)
        }
        return hour24 to minute
    }
    return 9 to 0
}

private fun formatHourMinuteTo12Hour(hour24: Int, minute: Int): String {
    val period = if (hour24 >= 12) "PM" else "AM"
    val hour12 = when {
        hour24 == 0 -> 12
        hour24 > 12 -> hour24 - 12
        else -> hour24
    }
    return String.format(Locale.ENGLISH, "%02d:%02d %s", hour12, minute, period)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleDateTimeSelector(
    selectedDate: String,
    selectedTime: String,
    onDateSelected: (String) -> Unit,
    onTimeSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    sectionTitle: String = "Select Puja Date & Time *",
    quickDates: List<String> = emptyList()
) {
    var showDateDialog by remember { mutableStateOf(false) }
    var showTimeDialog by remember { mutableStateOf(false) }
    val currentYear = remember { Calendar.getInstance().get(Calendar.YEAR) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = sectionTitle,
            style = MaterialTheme.typography.titleSmall,
            color = DeepMaroon,
            fontWeight = FontWeight.Bold
        )

        if (quickDates.isNotEmpty()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(quickDates) { shortDate ->
                    val normalized = if (shortDate.any { it.isDigit() } && shortDate.length <= 8) {
                        "$shortDate $currentYear"
                    } else {
                        shortDate
                    }
                    val isSelected = selectedDate.equals(normalized, ignoreCase = true)
                    FilterChip(
                        selected = isSelected,
                        onClick = { onDateSelected(normalized) },
                        label = { Text(shortDate, maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepMaroon,
                            selectedLabelColor = PureWhite,
                            containerColor = WarmCream,
                            labelColor = DarkText
                        )
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Interactive Calendar Date Picker Trigger
            Card(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 64.dp)
                    .clickable { showDateDialog = true }
                    .testTag("booking_date_picker_field"),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, GoldenBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SaffronSoft,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.CalendarMonth,
                                contentDescription = "Pick Date from Calendar",
                                tint = DeepMaroon,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Puja Date",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedText
                        )
                        Text(
                            text = selectedDate.ifBlank { "Pick Date" },
                            style = MaterialTheme.typography.bodyMedium,
                            color = DarkText,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Interactive Clock & Slot Time Picker Trigger
            Card(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 64.dp)
                    .clickable { showTimeDialog = true }
                    .testTag("booking_time_picker_field"),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, GoldenBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SaffronSoft,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Schedule,
                                contentDescription = "Pick Puja Time",
                                tint = DeepMaroon,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Puja Time",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedText
                        )
                        Text(
                            text = selectedTime.ifBlank { "Pick Time" },
                            style = MaterialTheme.typography.bodyMedium,
                            color = DarkText,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }

    if (showDateDialog) {
        val minUtcMillis = remember { startOfTodayUtcMillis() }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = minUtcMillis,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis >= minUtcMillis
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDateDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            onDateSelected(formatUtcMillisToDisplayDate(millis))
                        }
                        showDateDialog = false
                    },
                    modifier = Modifier.testTag("booking_date_picker_confirm")
                ) {
                    Text("Select Date", color = DeepMaroon, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDateDialog = false }) {
                    Text("Cancel", color = MutedText)
                }
            },
            colors = DatePickerDefaults.colors(containerColor = IvoryWhite)
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    containerColor = IvoryWhite,
                    selectedDayContainerColor = DeepMaroon,
                    selectedDayContentColor = PureWhite,
                    todayDateBorderColor = DeepMaroon,
                    todayContentColor = DeepMaroon
                )
            )
        }
    }

    if (showTimeDialog) {
        val (initHour, initMinute) = remember(selectedTime) { parseInitialTimeToHourMinute(selectedTime) }
        val timePickerState = rememberTimePickerState(
            initialHour = initHour,
            initialMinute = initMinute,
            is24Hour = false
        )

        Dialog(
            onDismissRequest = { showTimeDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(20.dp),
                color = IvoryWhite,
                tonalElevation = 6.dp,
                border = BorderStroke(1.dp, GoldenBorder)
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Select Puja Time",
                        style = MaterialTheme.typography.titleLarge,
                        color = DeepMaroon,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.Start)
                    )
                    Text(
                        text = "Pick an auspicious Muhurat slot or dial any exact time below.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedText,
                        modifier = Modifier.align(Alignment.Start)
                    )

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(AUSPICIOUS_TIME_SLOTS) { slot ->
                            val active = selectedTime.equals(slot, ignoreCase = true)
                            FilterChip(
                                selected = active,
                                onClick = {
                                    onTimeSelected(slot)
                                    showTimeDialog = false
                                },
                                label = { Text(slot) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DeepMaroon,
                                    selectedLabelColor = PureWhite,
                                    containerColor = WarmCream
                                )
                            )
                        }
                    }

                    TimePicker(
                        state = timePickerState,
                        colors = TimePickerDefaults.colors(
                            selectorColor = DeepMaroon,
                            clockDialSelectedContentColor = PureWhite,
                            clockDialUnselectedContentColor = DarkText,
                            periodSelectorSelectedContainerColor = DeepMaroon,
                            periodSelectorSelectedContentColor = PureWhite,
                            timeSelectorSelectedContainerColor = SaffronSoft,
                            timeSelectorSelectedContentColor = DeepMaroon
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { showTimeDialog = false }) {
                            Text("Cancel", color = MutedText)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                onTimeSelected(formatHourMinuteTo12Hour(timePickerState.hour, timePickerState.minute))
                                showTimeDialog = false
                            },
                            modifier = Modifier.testTag("booking_time_picker_confirm"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon)
                        ) {
                            Text("Confirm Time", color = PureWhite)
                        }
                    }
                }
            }
        }
    }
}
