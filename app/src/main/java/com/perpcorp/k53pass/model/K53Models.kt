package com.perpcorp.k53pass.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class VehicleCode(
    val wireValue: String,
    val title: String,
    val shortLabel: String,
    val description: String
) {
    CODE_1(
        wireValue = "CODE_1",
        title = "Code 1",
        shortLabel = "Motorcycles",
        description = "Motorcycles, scooters & tricycles (16+ yrs ≤125cc, 18+ >125cc)"
    ),
    CODE_2(
        wireValue = "CODE_2",
        title = "Code 2",
        shortLabel = "Light Motor",
        description = "Cars, bakkies & minibuses up to 3,500 kg GVM (17+ yrs)"
    ),
    CODE_3(
        wireValue = "CODE_3",
        title = "Code 3",
        shortLabel = "Heavy Motor",
        description = "Trucks, buses & articulated vehicles over 3,500 kg GVM (18+ yrs)"
    );

    companion object {
        fun fromWire(raw: String?): VehicleCode =
            entries.firstOrNull { it.wireValue == raw } ?: CODE_2
    }
}

enum class K53Section(
    val wireValue: String,
    val title: String,
    val shortTitle: String,
    val examQuestions: Int,
    val examPassMark: Int
) {
    RULES(
        wireValue = "RULES",
        title = "Rules of the Road",
        shortTitle = "Rules",
        examQuestions = 30,
        examPassMark = 22
    ),
    SIGNS(
        wireValue = "SIGNS",
        title = "Road Traffic Signs, Signals & Markings",
        shortTitle = "Signs",
        examQuestions = 30,
        examPassMark = 23
    ),
    CONTROLS(
        wireValue = "CONTROLS",
        title = "Controls of the Vehicle",
        shortTitle = "Controls",
        examQuestions = 8,
        examPassMark = 6
    );

    companion object {
        fun fromWire(raw: String?): K53Section? =
            entries.firstOrNull { it.wireValue == raw }
    }
}

enum class PracticeMode(val wireValue: String, val label: String) {
    MOCK_EXAM_68("MOCK_EXAM_68", "68-Question Mock Exam"),
    QUICK_QUIZ("QUICK_QUIZ", "Quick Topic Quiz");

    companion object {
        fun fromWire(raw: String?): PracticeMode =
            entries.firstOrNull { it.wireValue == raw } ?: QUICK_QUIZ
    }
}

enum class SignCategory(
    val wireValue: String,
    val title: String,
    val shortLabel: String,
    val ruleSummary: String
) {
    REGULATORY(
        wireValue = "REGULATORY",
        title = "Regulatory Signs",
        shortLabel = "Regulatory",
        ruleSummary = "Legal commands, prohibitions, and priorities. Disobeying is a traffic offence."
    ),
    WARNING(
        wireValue = "WARNING",
        title = "Warning Signs",
        shortLabel = "Warning",
        ruleSummary = "Upward red-bordered triangles alerting you to hazards ahead."
    ),
    GUIDANCE(
        wireValue = "GUIDANCE",
        title = "Guidance & Info",
        shortLabel = "Guidance",
        ruleSummary = "Green and blue rectangles guiding routes, freeways, and facilities."
    ),
    TEMPORARY(
        wireValue = "TEMPORARY",
        title = "Temporary Signs",
        shortLabel = "Temporary",
        ruleSummary = "Yellow-backed signs for roadworks or emergencies. They override permanent signs."
    ),
    MARKINGS_SIGNALS(
        wireValue = "MARKINGS_SIGNALS",
        title = "Markings & Signals",
        shortLabel = "Markings",
        ruleSummary = "Surface-painted road lines, traffic lights, and officer hand signals."
    );

    companion object {
        fun fromWire(raw: String?): SignCategory =
            entries.firstOrNull { it.wireValue == raw } ?: REGULATORY
    }
}

enum class MasteryStatus(val wireValue: String) {
    LEARNING("LEARNING"),
    MASTERED("MASTERED");

    companion object {
        fun fromWire(raw: String?): MasteryStatus =
            entries.firstOrNull { it.wireValue == raw } ?: LEARNING
    }
}

enum class SignVisualType {
    STOP_OCTAGON,
    YIELD_TRIANGLE,
    SPEED_LIMIT_60,
    SPEED_LIMIT_120,
    NO_OVERTAKING,
    NO_U_TURN,
    NO_ENTRY,
    NO_STOPPING,
    COMMAND_KEEP_LEFT,
    COMMAND_TURN_RIGHT,
    COMMAND_MOTORCYCLES_ONLY,
    PEDESTRIAN_PRIORITY,
    WARN_STEEP_DESCENT,
    WARN_SHARP_CURVE_RIGHT,
    WARN_PEDESTRIAN_CROSSING,
    WARN_TRAFFIC_SIGNALS,
    WARN_FOUR_WAY_STOP,
    WARN_RAILWAY_CROSSING,
    WARN_DOMESTIC_ANIMALS,
    WARN_SLIPPERY_ROAD,
    GUIDE_FREEWAY_START,
    GUIDE_HOSPITAL,
    GUIDE_DEAD_END,
    GUIDE_ROUNDABOUT,
    TEMP_ROADWORKS,
    TEMP_SPEED_40,
    TEMP_LANE_CLOSED_RIGHT,
    TEMP_FLAGMAN,
    MARKING_SOLID_BARRIER,
    MARKING_YELLOW_EDGE,
    MARKING_PEDESTRIAN_ISLAND,
    SIGNAL_FLASHING_GREEN_ARROW
}

data class RoadSign(
    val id: String,
    val sartsCode: String,
    val name: String,
    val category: SignCategory,
    val visualType: SignVisualType,
    val meaning: String,
    val driverAction: String
)

data class K53Question(
    val id: String,
    val section: K53Section,
    val applicableCodes: Set<VehicleCode>,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val signId: String? = null
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val selectedCode: String = VehicleCode.CODE_2.wireValue,
    val displayName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun vehicleCodeEnum(): VehicleCode = VehicleCode.fromWire(selectedCode)
}

@Keep
@IgnoreExtraProperties
data class TestAttempt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val vehicleCode: String = VehicleCode.CODE_2.wireValue,
    val mode: String = PracticeMode.QUICK_QUIZ.wireValue,
    val sectionFilter: String = "ALL",
    val rulesCorrect: Int = 0,
    val rulesTotal: Int = 0,
    val signsCorrect: Int = 0,
    val signsTotal: Int = 0,
    val controlsCorrect: Int = 0,
    val controlsTotal: Int = 0,
    val totalCorrect: Int = 0,
    val totalQuestions: Int = 0,
    val passed: Boolean = false,
    val durationSeconds: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun vehicleCodeEnum(): VehicleCode = VehicleCode.fromWire(vehicleCode)
    fun practiceModeEnum(): PracticeMode = PracticeMode.fromWire(mode)
}

@Keep
@IgnoreExtraProperties
data class SignMastery(
    @DocumentId val id: String = "",
    val userId: String = "",
    val signId: String = "",
    val category: String = SignCategory.REGULATORY.wireValue,
    val status: String = MasteryStatus.LEARNING.wireValue,
    val reviewCount: Int = 1,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun statusEnum(): MasteryStatus = MasteryStatus.fromWire(status)
    fun categoryEnum(): SignCategory = SignCategory.fromWire(category)
}

enum class BookingType(
    val wireValue: String,
    val title: String,
    val subtitle: String
) {
    LEARNER_CLASS(
        wireValue = "LEARNER_CLASS",
        title = "Learner's Theory Class",
        subtitle = "Classroom K53 rules, road signs & exam coaching"
    ),
    YARD_PRACTICE(
        wireValue = "YARD_PRACTICE",
        title = "K53 Yard Practice",
        subtitle = "Pre-trip inspection, incline start, alley docking & 3-point turn"
    ),
    ROAD_DRIVING(
        wireValue = "ROAD_DRIVING",
        title = "On-Road Driving Lesson",
        subtitle = "K53 observation system, lane discipline & city/freeway driving"
    ),
    FULL_PACKAGE(
        wireValue = "FULL_PACKAGE",
        title = "Full K53 Prep Package",
        subtitle = "Combined learner coaching, yard drills & DLTC road-test prep"
    );

    companion object {
        fun fromWire(raw: String?): BookingType =
            entries.firstOrNull { it.wireValue == raw } ?: YARD_PRACTICE
    }
}

enum class TransmissionType(val wireValue: String, val label: String) {
    MANUAL("MANUAL", "Manual"),
    AUTOMATIC("AUTOMATIC", "Automatic");

    companion object {
        fun fromWire(raw: String?): TransmissionType =
            entries.firstOrNull { it.wireValue == raw } ?: MANUAL
    }
}

enum class BookingStatus(val wireValue: String, val label: String) {
    REQUESTED("REQUESTED", "Requested"),
    CONFIRMED("CONFIRMED", "Confirmed"),
    COMPLETED("COMPLETED", "Completed"),
    CANCELLED("CANCELLED", "Cancelled");

    companion object {
        fun fromWire(raw: String?): BookingStatus =
            entries.firstOrNull { it.wireValue == raw } ?: REQUESTED
    }
}

@Keep
@IgnoreExtraProperties
data class DrivingBooking(
    @DocumentId val id: String = "",
    val userId: String = "",
    val learnerName: String = "",
    val phoneNumber: String = "",
    val vehicleCode: String = VehicleCode.CODE_2.wireValue,
    val bookingType: String = BookingType.YARD_PRACTICE.wireValue,
    val transmission: String = TransmissionType.MANUAL.wireValue,
    val preferredDate: String = "",
    val timeSlot: String = "",
    val pickupSuburb: String = "",
    val notes: String = "",
    val status: String = BookingStatus.REQUESTED.wireValue,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun vehicleCodeEnum(): VehicleCode = VehicleCode.fromWire(vehicleCode)
    fun bookingTypeEnum(): BookingType = BookingType.fromWire(bookingType)
    fun transmissionEnum(): TransmissionType = TransmissionType.fromWire(transmission)
    fun statusEnum(): BookingStatus = BookingStatus.fromWire(status)
}

object KasiDrivingSchoolInfo {
    const val SCHOOL_NAME = "Kasi Driving School"
    const val FACEBOOK_URL =
        "https://www.facebook.com/KasiDrivingSchool/?wtsid=rdr_0pgnAFgVzRALsNE82&from_intent_redirect=1"

    val TIME_SLOTS: List<String> = listOf(
        "07:30 - 09:00",
        "09:30 - 11:00",
        "11:30 - 13:00",
        "14:00 - 15:30",
        "16:00 - 17:30"
    )

    fun formatShareMessage(booking: DrivingBooking): String = buildString {
        appendLine("Hi $SCHOOL_NAME! I'd like to book driving instruction:")
        appendLine("• Learner: ${booking.learnerName}")
        appendLine("• Phone: ${booking.phoneNumber}")
        appendLine("• Licence Code: ${booking.vehicleCodeEnum().title} (${booking.vehicleCodeEnum().shortLabel})")
        appendLine("• Session: ${booking.bookingTypeEnum().title}")
        appendLine("• Transmission: ${booking.transmissionEnum().label}")
        appendLine("• Preferred Date: ${booking.preferredDate}")
        appendLine("• Time Slot: ${booking.timeSlot}")
        appendLine("• Pickup / Area: ${booking.pickupSuburb}")
        if (booking.notes.isNotBlank()) {
            appendLine("• Notes: ${booking.notes}")
        }
        append("Booking Ref: ${booking.id.take(8).uppercase()}")
    }
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
