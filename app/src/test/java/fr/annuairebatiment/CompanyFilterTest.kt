package fr.annuairebatiment

import fr.annuairebatiment.data.CompanyEntity
import fr.annuairebatiment.data.CompanyWithDetails
import fr.annuairebatiment.data.InsuranceEntity
import fr.annuairebatiment.data.QualificationEntity
import fr.annuairebatiment.model.CompanyFilter
import fr.annuairebatiment.model.InsuranceFilter
import fr.annuairebatiment.model.QualificationFilter
import fr.annuairebatiment.model.filterCompanies
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class CompanyFilterTest {
    private val today = LocalDate.of(2026, 1, 1)

    @Test
    fun `la recherche ignore la casse et interroge plusieurs champs`() {
        val companies = listOf(
            details(id = 1, name = "Dupont Couverture", city = "Paris"),
            details(id = 2, name = "Martin Plomberie", city = "Lyon")
        )
        val result = filterCompanies(companies, CompanyFilter(query = "dupont"), today)
        assertEquals(listOf(1L), result.map { it.company.id })
    }

    @Test
    fun `la recherche accepte un code postal`() {
        val companies = listOf(
            details(id = 1, name = "Dupont Couverture", postalCode = "73000"),
            details(id = 2, name = "Martin Plomberie", postalCode = "75001")
        )
        val result = filterCompanies(companies, CompanyFilter(query = "73000"), today)
        assertEquals(listOf(1L), result.map { it.company.id })
    }

    @Test
    fun `le filtre assurance détecte une échéance proche`() {
        val companies = listOf(
            details(
                id = 1,
                name = "À renouveler",
                insuranceExpiry = today.plusDays(10).toEpochDay()
            ),
            details(
                id = 2,
                name = "Valide",
                insuranceExpiry = today.plusDays(300).toEpochDay()
            )
        )
        val result = filterCompanies(
            companies,
            CompanyFilter(insurance = InsuranceFilter.EXPIRING_SOON),
            today
        )
        assertEquals(listOf(1L), result.map { it.company.id })
    }

    @Test
    fun `le filtre qualification exige une qualification présente`() {
        val companies = listOf(
            details(
                id = 1,
                name = "Qualifiée",
                qualificationExpiry = today.plusDays(300).toEpochDay()
            ),
            details(id = 2, name = "Non qualifiée")
        )
        val result = filterCompanies(
            companies,
            CompanyFilter(qualification = QualificationFilter.WITH),
            today
        )
        assertEquals(listOf(1L), result.map { it.company.id })
    }

    private fun details(
        id: Long,
        name: String,
        city: String = "",
        postalCode: String = "",
        insuranceExpiry: Long? = null,
        qualificationExpiry: Long? = null
    ): CompanyWithDetails = CompanyWithDetails(
        company = CompanyEntity(
            id = id,
            name = name,
            city = city,
            postalCode = postalCode,
            updatedAtEpochDay = today.toEpochDay()
        ),
        qualifications = if (qualificationExpiry == null) {
            emptyList()
        } else {
            listOf(
                QualificationEntity(
                    companyId = id,
                    organism = "Qualibat",
                    expiryEpochDay = qualificationExpiry
                )
            )
        },
        insurances = if (insuranceExpiry == null) {
            emptyList()
        } else {
            listOf(
                InsuranceEntity(
                    companyId = id,
                    insurer = "Assureur",
                    expiryEpochDay = insuranceExpiry
                )
            )
        }
    )
}
