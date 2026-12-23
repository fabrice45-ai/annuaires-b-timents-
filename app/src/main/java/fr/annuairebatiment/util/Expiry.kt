package fr.annuairebatiment.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

enum class ExpiryStatus {
    UNKNOWN,
    VALID,
    EXPIRING_SOON,
    EXPIRED
}

fun expiryStatus(
    expiryEpochDay: Long?,
    today: LocalDate = LocalDate.now(),
    warningDays: Long = 30
): ExpiryStatus {
    if (expiryEpochDay == null) return ExpiryStatus.UNKNOWN
    val daysUntilExpiry = expiryEpochDay - today.toEpochDay()
    return when {
        daysUntilExpiry < 0 -> ExpiryStatus.EXPIRED
        daysUntilExpiry <= warningDays -> ExpiryStatus.EXPIRING_SOON
        else -> ExpiryStatus.VALID
    }
}

fun overallExpiryStatus(
    expiries: List<Long?>,
    today: LocalDate = LocalDate.now()
): ExpiryStatus {
    if (expiries.isEmpty()) return ExpiryStatus.UNKNOWN
    val statuses = expiries.map { expiryStatus(it, today) }
    return when {
        statuses.any { it == ExpiryStatus.EXPIRED } &&
            statuses.none { it == ExpiryStatus.VALID || it == ExpiryStatus.EXPIRING_SOON } ->
            ExpiryStatus.EXPIRED
        statuses.any { it == ExpiryStatus.EXPIRING_SOON } -> ExpiryStatus.EXPIRING_SOON
        statuses.any { it == ExpiryStatus.VALID } -> ExpiryStatus.VALID
        statuses.any { it == ExpiryStatus.EXPIRED } -> ExpiryStatus.EXPIRED
        else -> ExpiryStatus.UNKNOWN
    }
}

fun parseIsoDate(value: String): LocalDate? {
    if (value.isBlank()) return null
    return LocalDate.parse(value.trim(), DateTimeFormatter.ISO_LOCAL_DATE)
}

fun isValidIsoDate(value: String): Boolean {
    if (value.isBlank()) return true
    return try {
        parseIsoDate(value)
        true
    } catch (error: DateTimeParseException) {
        false
    }
}

fun formatEpochDay(value: Long?): String {
    if (value == null) return "Non renseignée"
    return LocalDate.ofEpochDay(value).format(DateTimeFormatter.ofPattern("dd/MM/uuuu"))
}
