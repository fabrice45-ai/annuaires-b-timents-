package fr.annuairebatiment.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ExpiryTest {
    private val today = LocalDate.of(2026, 1, 1)

    @Test
    fun `une échéance absente est inconnue`() {
        assertEquals(ExpiryStatus.UNKNOWN, expiryStatus(null, today))
    }

    @Test
    fun `une échéance dépassée est expirée`() {
        val expiry = today.minusDays(1).toEpochDay()
        assertEquals(ExpiryStatus.EXPIRED, expiryStatus(expiry, today))
    }

    @Test
    fun `le trentième jour est dans la zone d'alerte`() {
        val expiry = today.plusDays(30).toEpochDay()
        assertEquals(ExpiryStatus.EXPIRING_SOON, expiryStatus(expiry, today))
    }

    @Test
    fun `le trente et unième jour reste valide`() {
        val expiry = today.plusDays(31).toEpochDay()
        assertEquals(ExpiryStatus.VALID, expiryStatus(expiry, today))
    }

    @Test
    fun `une échéance proche est visible même avec une autre assurance valide`() {
        val status = overallExpiryStatus(
            listOf(today.plusDays(10).toEpochDay(), today.plusDays(300).toEpochDay()),
            today
        )
        assertEquals(ExpiryStatus.EXPIRING_SOON, status)
    }

    @Test
    fun `les dates ISO sont validées`() {
        assertTrue(isValidIsoDate("2026-02-28"))
        assertTrue(isValidIsoDate(""))
        assertFalse(isValidIsoDate("28/02/2026"))
        assertFalse(isValidIsoDate("2026-02-30"))
    }
}
