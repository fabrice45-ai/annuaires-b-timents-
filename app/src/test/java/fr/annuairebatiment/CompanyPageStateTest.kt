package fr.annuairebatiment

import fr.annuairebatiment.data.CompanyEntity
import fr.annuairebatiment.data.CompanyWithDetails
import fr.annuairebatiment.ui.companyPageState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CompanyPageStateTest {
    @Test
    fun `une page complète sans élément supplémentaire n’a pas de suite`() {
        val state = companyPageState(List(100) { details(it.toLong()) }, page = 0, pageSize = 100)

        assertEquals(100, state.items.size)
        assertFalse(state.hasMore)
        assertFalse(state.loading)
    }

    @Test
    fun `un élément supplémentaire active la page suivante sans alourdir la page`() {
        val state = companyPageState(List(101) { details(it.toLong()) }, page = 2, pageSize = 100)

        assertEquals(100, state.items.size)
        assertEquals(2, state.page)
        assertTrue(state.hasMore)
        assertEquals(99L, state.items.last().company.id)
    }

    private fun details(id: Long) = CompanyWithDetails(
        company = CompanyEntity(id = id, name = "Entreprise $id", updatedAtEpochDay = 0),
        qualifications = emptyList(),
        insurances = emptyList()
    )
}
