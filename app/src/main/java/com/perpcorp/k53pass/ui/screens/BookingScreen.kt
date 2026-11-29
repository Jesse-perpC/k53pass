package com.perpcorp.k53pass.ui.screens

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.perpcorp.k53pass.model.BookingStatus
import com.perpcorp.k53pass.model.BookingType
import com.perpcorp.k53pass.model.DrivingBooking
import com.perpcorp.k53pass.model.KasiDrivingSchoolInfo
import com.perpcorp.k53pass.model.TransmissionType
import com.perpcorp.k53pass.model.VehicleCode
import com.perpcorp.k53pass.ui.components.VehicleCodeSelector
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private const val ONE_DAY_MILLIS = 86_400_000L

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BookingScreen(
    selectedCode: VehicleCode,
    userDisplayName: String,
    bookings: List<DrivingBooking>,
    onCreateBooking: (DrivingBooking, (DrivingBooking) -> Unit) -> Unit,
    onCancelBooking: (String) -> Unit,
    onDeleteBooking: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val todayUtcMillis = remember { currentUtcDayStartMillis() }
    val defaultTomorrowMillis = remember(todayUtcMillis) { todayUtcMillis + ONE_DAY_MILLIS }

    var bookingCode by rememberSaveable(selectedCode) { mutableStateOf(selectedCode) }
    var bookingType by rememberSaveable { mutableStateOf(BookingType.YARD_PRACTICE) }
    var transmission by rememberSaveable { mutableStateOf(TransmissionType.MANUAL) }
    var learnerName by rememberSaveable(userDisplayName) {
        mutableStateOf(userDisplayName.takeIf { it.isNotBlank() && it != "Offline Learner" }.orEmpty())
    }
    var phoneNumber by rememberSaveable { mutableStateOf("") }
    var selectedDateMillis by rememberSaveable { mutableStateOf(defaultTomorrowMillis) }
    var selectedTimeSlot by rememberSaveable { mutableStateOf(KasiDrivingSchoolInfo.TIME_SLOTS.first()) }
    var pickupSuburb by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }
    var validationError by rememberSaveable { mutableStateOf<String?>(null) }

    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var pendingCancelBooking by remember { mutableStateOf<DrivingBooking?>(null) }

    val formattedPreferredDate = remember(selectedDateMillis) { formatUtcDate(selectedDateMillis) }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDateMillis,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis >= todayUtcMillis
                }
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { selectedDateMillis = it }
                        showDatePicker = false
                    }
                ) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    pendingCancelBooking?.let { bookingToCancel ->
        AlertDialog(
            onDismissRequest = { pendingCancelBooking = null },
            title = { Text("Cancel Booking Request?") },
            text = {
                Text(
                    "Mark your ${bookingToCancel.bookingTypeEnum().title} on ${bookingToCancel.preferredDate} (${bookingToCancel.timeSlot}) as cancelled?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onCancelBooking(bookingToCancel.id)
                        pendingCancelBooking = null
                    }
                ) {
                    Text("Cancel Booking", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingCancelBooking = null }) {
                    Text("Keep")
                }
            }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("booking_lazy_column"),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "DRIVING INSTRUCTION & PRACTICE",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = KasiDrivingSchoolInfo.SCHOOL_NAME,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Book K53 learner's coaching, yard manoeuvres, and road-driving lessons directly with our instructors.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Driving School Hero & Direct Facebook Card
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.onBackground,
                contentColor = MaterialTheme.colorScheme.background,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.tertiary
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.School,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onTertiary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "K53 PRACTICAL & THEORY",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onTertiary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Text(
                            text = "Codes 1 • 2 • 3",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }

                    Text(
                        text = "Train With ${KasiDrivingSchoolInfo.SCHOOL_NAME}",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.background
                    )
                    Text(
                        text = "• K53 pre-trip inspections, alley docking, incline start & 3-point turns\n" +
                            "• On-road observation routines, defensive driving & DLTC test prep\n" +
                            "• Submit a booking below, then send it via Facebook or WhatsApp/SMS",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.background.copy(alpha = 0.85f)
                    )

                    Button(
                        onClick = { openKasiFacebookPage(context) },
                        shape = MaterialTheme.shapes.medium,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("kasi_facebook_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Visit Kasi Driving School on Facebook",
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                }
            }
        }

        // Step 1 Card: Vehicle Code, Session Type & Transmission
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "1. Licence Code & Training Type",
                        style = MaterialTheme.typography.titleLarge
                    )
                    VehicleCodeSelector(
                        selectedCode = bookingCode,
                        onSelectCode = { bookingCode = it }
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        BookingType.entries.forEach { type ->
                            val selected = type == bookingType
                            Surface(
                                onClick = { bookingType = type },
                                shape = MaterialTheme.shapes.medium,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                },
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outline
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("booking_type_${type.wireValue.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = type.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (selected) {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                        Text(
                                            text = type.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (selected) {
                                                MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                    }
                                    if (selected) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = "Selected",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Text(
                        text = "Vehicle Transmission",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TransmissionType.entries.forEach { option ->
                            val selected = option == transmission
                            FilterChip(
                                selected = selected,
                                onClick = { transmission = option },
                                label = { Text(option.label) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.DirectionsCar,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("booking_transmission_${option.wireValue.lowercase()}")
                            )
                        }
                    }
                }
            }
        }

        // Step 2 Card: Preferred Date & Time Slot
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "2. Preferred Date & Time Slot",
                        style = MaterialTheme.typography.titleLarge
                    )
                    OutlinedButton(
                        onClick = { showDatePicker = true },
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("booking_date_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CalendarMonth,
                            contentDescription = "Select date"
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Date: $formattedPreferredDate",
                            style = MaterialTheme.typography.titleSmall
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        KasiDrivingSchoolInfo.TIME_SLOTS.forEachIndexed { index, slot ->
                            FilterChip(
                                selected = selectedTimeSlot == slot,
                                onClick = { selectedTimeSlot = slot },
                                label = { Text(slot) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.Schedule,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("booking_slot_$index")
                            )
                        }
                    }
                }
            }
        }

        // Step 3 Card: Learner Contact & Pickup Area
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "3. Learner Details & Pickup Area",
                        style = MaterialTheme.typography.titleLarge
                    )
                    OutlinedTextField(
                        value = learnerName,
                        onValueChange = {
                            learnerName = it.take(80)
                            validationError = null
                        },
                        label = { Text("Full Name") },
                        placeholder = { Text("e.g. Thabo Mokoena") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_name_input")
                    )

                    OutlinedTextField(
                        value = phoneNumber,
                        onValueChange = {
                            phoneNumber = it.take(20)
                            validationError = null
                        },
                        label = { Text("Cell / WhatsApp Number") },
                        placeholder = { Text("e.g. 072 123 4567") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Filled.Phone, contentDescription = null)
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_phone_input")
                    )

                    OutlinedTextField(
                        value = pickupSuburb,
                        onValueChange = {
                            pickupSuburb = it.take(80)
                            validationError = null
                        },
                        label = { Text("Pickup Area / Township / Suburb") },
                        placeholder = { Text("e.g. Soweto / Orlando East / Testing Centre") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Filled.LocationOn, contentDescription = null)
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_suburb_input")
                    )

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it.take(240) },
                        label = { Text("Notes for Instructor (Optional)") },
                        placeholder = { Text("e.g. Focus on alley docking or learner's test date") },
                        minLines = 2,
                        maxLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_notes_input")
                    )
                }
            }
        }

        // Validation error + Submit CTA item
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                validationError?.let { errorMsg ->
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMsg,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        val trimmedName = learnerName.trim()
                        val trimmedPhone = phoneNumber.trim()
                        val trimmedSuburb = pickupSuburb.trim()
                        val digitCount = trimmedPhone.count { it.isDigit() }
                        when {
                            trimmedName.length < 2 -> {
                                validationError = "Enter the learner's full name (at least 2 characters)."
                            }
                            digitCount < 7 || trimmedPhone.length > 20 -> {
                                validationError = "Enter a valid South African phone/WhatsApp number (at least 7 digits)."
                            }
                            trimmedSuburb.length < 2 -> {
                                validationError = "Enter your pickup township, suburb, or meeting point."
                            }
                            else -> {
                                validationError = null
                                val draft = DrivingBooking(
                                    learnerName = trimmedName,
                                    phoneNumber = trimmedPhone,
                                    vehicleCode = bookingCode.wireValue,
                                    bookingType = bookingType.wireValue,
                                    transmission = transmission.wireValue,
                                    preferredDate = formattedPreferredDate,
                                    timeSlot = selectedTimeSlot,
                                    pickupSuburb = trimmedSuburb,
                                    notes = notes.trim(),
                                    status = BookingStatus.REQUESTED.wireValue
                                )
                                onCreateBooking(draft) {
                                    notes = ""
                                }
                            }
                        }
                    },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("submit_booking_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.EventAvailable,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Submit Booking Request",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }

        // Existing Bookings Section Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "My Lesson & Practice Bookings",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "${bookings.size} total",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        if (bookings.isEmpty()) {
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.School,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = "No bookings yet",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Fill out the form above to schedule practical driving lessons or learner's coaching with ${KasiDrivingSchoolInfo.SCHOOL_NAME}.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(bookings, key = { it.id }) { booking ->
                BookingHistoryCard(
                    booking = booking,
                    onSendViaFacebook = {
                        copyBookingAndOpenFacebook(context, booking)
                    },
                    onShareDetails = {
                        shareBookingDetails(context, booking)
                    },
                    onRequestCancel = { pendingCancelBooking = booking },
                    onDelete = { onDeleteBooking(booking.id) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun BookingHistoryCard(
    booking: DrivingBooking,
    onSendViaFacebook: () -> Unit,
    onShareDetails: () -> Unit,
    onRequestCancel: () -> Unit,
    onDelete: () -> Unit
) {
    val status = booking.statusEnum()
    val (badgeBg, badgeFg) = when (status) {
        BookingStatus.REQUESTED -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        BookingStatus.CONFIRMED -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        BookingStatus.COMPLETED -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        BookingStatus.CANCELLED -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
    }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("booking_card_${booking.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = booking.bookingTypeEnum().title,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "${booking.vehicleCodeEnum().title} • ${booking.transmissionEnum().label}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = badgeBg
                ) {
                    Text(
                        text = status.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeFg,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "${booking.preferredDate} • ${booking.timeSlot}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${booking.learnerName} (${booking.phoneNumber})",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Area: ${booking.pickupSuburb}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (booking.notes.isNotBlank()) {
                    Text(
                        text = "Notes: ${booking.notes}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onSendViaFacebook,
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("booking_send_fb_${booking.id}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Send via Facebook", maxLines = 1)
                }

                OutlinedButton(
                    onClick = onShareDetails,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("booking_share_${booking.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = "Share booking details",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                if (status == BookingStatus.REQUESTED || status == BookingStatus.CONFIRMED) {
                    TextButton(
                        onClick = onRequestCancel,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("booking_cancel_${booking.id}")
                    ) {
                        Text("Cancel Booking", color = MaterialTheme.colorScheme.error)
                    }
                } else {
                    TextButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("booking_delete_${booking.id}")
                    ) {
                        Text("Remove Record")
                    }
                }
            }
        }
    }
}

private fun currentUtcDayStartMillis(): Long {
    val localCal = Calendar.getInstance()
    val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(
            localCal.get(Calendar.YEAR),
            localCal.get(Calendar.MONTH),
            localCal.get(Calendar.DAY_OF_MONTH)
        )
    }
    return utcCal.timeInMillis
}

private fun formatUtcDate(utcMillis: Long): String {
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return formatter.format(Date(utcMillis))
}

private fun openKasiFacebookPage(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(KasiDrivingSchoolInfo.FACEBOOK_URL))
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(
            context,
            "No browser or Facebook app found to open ${KasiDrivingSchoolInfo.SCHOOL_NAME}.",
            Toast.LENGTH_SHORT
        ).show()
    }
}

private fun copyBookingAndOpenFacebook(context: Context, booking: DrivingBooking) {
    val message = KasiDrivingSchoolInfo.formatShareMessage(booking)
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText("Kasi Driving School Booking", message))
    Toast.makeText(
        context,
        "Booking summary copied — paste it in a message on ${KasiDrivingSchoolInfo.SCHOOL_NAME}'s page.",
        Toast.LENGTH_LONG
    ).show()
    openKasiFacebookPage(context)
}

private fun shareBookingDetails(context: Context, booking: DrivingBooking) {
    val message = KasiDrivingSchoolInfo.formatShareMessage(booking)
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "${KasiDrivingSchoolInfo.SCHOOL_NAME} Booking Request")
        putExtra(Intent.EXTRA_TEXT, message)
    }
    try {
        context.startActivity(Intent.createChooser(shareIntent, "Send booking to ${KasiDrivingSchoolInfo.SCHOOL_NAME}"))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, "No sharing app available on this device.", Toast.LENGTH_SHORT).show()
    }
}
