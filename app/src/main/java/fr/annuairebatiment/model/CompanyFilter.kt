package fr.annuairebatiment.model

import fr.annuairebatiment.data.CompanyWithDetails
import fr.annuairebatiment.util.ExpiryStatus
import fr.annuairebatiment.util.expiryStatus
import java.time.LocalDate

enum class InsuranceFilter {
    ALL,
    VALID,
    EXPIRING_SOON,
    EXPIRED,
    UNKNOWN
}

enum class QualificationFilter {
    ALL,
    WITH,
    VALID,
    EXPIRING_SOON,
    EXPIRED
}

data class CompanyFilter(
    val query: String = "",
    val department: String = "",
    val activity: String = "",
    val insurance: InsuranceFilter = InsuranceFilter.ALL,
    val qualification: QualificationFilter = QualificationFilter.ALL
)

fun filterCompanies(
    companies: List<CompanyWithDetails>,
    filter: CompanyFilter,
    today: LocalDate = LocalDate.now()
): List<CompanyWithDetails> = companies.filter { details ->
    val company = details.company
    val queryMatches = filter.query.isBlank() || listOf(
        company.name,
        company.siren,
        company.siret,
        company.contactName,
        company.city,
        company.postalCode,
        company.activities
    ).any { it.contains(filter.query.trim(), ignoreCase = true) }
    val departmentMatches = filter.department.isBlank() ||
        company.department.contains(filter.department.trim(), ignoreCase = true) ||
        company.postalCode.contains(filter.department.trim(), ignoreCase = true)
    val activityMatches = filter.activity.isBlank() ||
        company.activities.contains(filter.activity.trim(), ignoreCase = true)
    val insuranceStatuses = details.insurances.map { expiryStatus(it.expiryEpochDay, today) }
    val insuranceMatches = when (filter.insurance) {
        InsuranceFilter.ALL -> true
        InsuranceFilter.VALID -> insuranceStatuses.any {
            it == ExpiryStatus.VALID || it == ExpiryStatus.EXPIRING_SOON
        }
        InsuranceFilter.EXPIRING_SOON -> insuranceStatuses.any { it == ExpiryStatus.EXPIRING_SOON }
        InsuranceFilter.EXPIRED -> insuranceStatuses.any { it == ExpiryStatus.EXPIRED }
        InsuranceFilter.UNKNOWN -> insuranceStatuses.isEmpty() ||
            insuranceStatuses.any { it == ExpiryStatus.UNKNOWN }
    }
    val qualificationStatuses = details.qualifications.map { expiryStatus(it.expiryEpochDay, today) }
    val qualificationMatches = when (filter.qualification) {
        QualificationFilter.ALL -> true
        QualificationFilter.WITH -> details.qualifications.isNotEmpty()
        QualificationFilter.VALID -> qualificationStatuses.any {
            it == ExpiryStatus.VALID || it == ExpiryStatus.EXPIRING_SOON
        }
        QualificationFilter.EXPIRING_SOON -> qualificationStatuses.any { it == ExpiryStatus.EXPIRING_SOON }
        QualificationFilter.EXPIRED -> qualificationStatuses.any { it == ExpiryStatus.EXPIRED }
    }
    queryMatches && departmentMatches && activityMatches && insuranceMatches && qualificationMatches
}
