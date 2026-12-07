package com.example.peers.features.dashboard

import com.example.peers.ui.theme.PeersLavender
import com.example.peers.ui.theme.PeersMint
import com.example.peers.ui.theme.PeersSky
import java.time.LocalDate
import java.time.LocalTime

/** A campus/community event shown in the "Top Events" rail. */
data class DashboardEvent(
    val id: String,
    val title: String,
    val organizer: String,
    val date: LocalDate,
    val time: LocalTime,
    val location: String,
    val attendees: Int,
    val emoji: String,
    val accent: androidx.compose.ui.graphics.Color,
)

/** The signed-in user, mirrored from Firestore `users/{uid}`. */
data class DashboardUser(
    val uid: String,
    val name: String,
    val email: String,
    val university: String,
    val course: String,
    val year: String,
    val city: String,
    val currentState: String = "",
    val photoUrl: String?,
    val interests: List<String>,
    val needs: List<String>,
    val countryOfOrigin: String = "",
    val currentCountry: String = "",
    val degreeLevel: String = "",
    val commencingMonth: String = "",
    val commencingYear: String = "",
    val degreeDurationYears: Int = 0,
    val expectedGraduationYear: String = "",
    val phoneCountryCode: String = "",
    val phoneNumber: String = "",
    val bio: String = "",
    val languagesKnown: List<String> = emptyList(),
    val avatarIndex: Any? = null,
)

/** A lightweight in-app notification entry. */
data class PeerNotification(
    val id: String,
    val title: String,
    val body: String,
    val emoji: String,
    val timestampMillis: Long,
    val isUnread: Boolean,
    val type: NotificationType = NotificationType.INFO,
    val actionData: String = "",
    val resolvedState: String = "",
) {
    val isRoommateRequest: Boolean
        get() = type == NotificationType.ROOMMATE_REQUEST

    val isAccommodationEnquiry: Boolean
        get() = type == NotificationType.ACCOMMODATION_ENQUIRY
}

enum class NotificationType {
    ROOMMATE_REQUEST,
    ROOMMATE_ACCEPTED,
    REQUEST_SENT,
    ACCOMMODATION_ENQUIRY,
    INFO,
}

