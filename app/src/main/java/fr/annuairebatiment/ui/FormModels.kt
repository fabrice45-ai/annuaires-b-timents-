package fr.annuairebatiment.ui

import fr.annuairebatiment.data.CompanyEntity
import fr.annuairebatiment.data.InsuranceEntity
import fr.annuairebatiment.data.QualificationEntity
import fr.annuairebatiment.data.displayRgeSpecialty
import java.time.LocalDate

data class CompanyForm(
    val name: String = "",
    val siren: String = "",
    val siret: String = "",
    val contactName: String = "",
    val email: String = "",
    val phone: String = "",
    val address: String = "",
    val postalCode: String = "",
    val city: String = "",
    val department: String = "",
    val activities: String = "",
    val source: String = "",
    val lastVerified: String = ""
) {
    companion object {
        fun from(company: CompanyEntity?): CompanyForm {
            if (company == null) return CompanyForm()
            return CompanyForm(
                name = company.name,
                siren = company.siren,
                siret = company.siret,
                contactName = company.contactName,
                email = company.email,
                phone = company.phone,
                address = company.address,
                postalCode = company.postalCode,
                city = company.city,
                department = company.department,
                activities = company.activities,
                source = company.source,
                lastVerified = company.lastVerifiedEpochDay.toIsoDate()
            )
        }
    }
}

data class QualificationForm(
    val organism: String = "",
    val reference: String = "",
    val specialty: String = "",
    val expiry: String = "",
    val source: String = "",
    val lastVerified: String = ""
) {
    companion object {
        fun from(qualification: QualificationEntity?): QualificationForm {
            if (qualification == null) return QualificationForm()
            return QualificationForm(
                organism = qualification.organism,
                reference = qualification.reference,
                specialty = qualification.displayRgeSpecialty(),
                expiry = qualification.expiryEpochDay.toIsoDate(),
                source = qualification.source,
                lastVerified = qualification.lastVerifiedEpochDay.toIsoDate()
            )
        }
    }
}

data class InsuranceForm(
    val insurer: String = "",
    val contractReference: String = "",
    val guarantees: String = "",
    val expiry: String = "",
    val source: String = "",
    val lastVerified: String = "",
    val documentAvailable: Boolean = false
) {
    companion object {
        fun from(insurance: InsuranceEntity?): InsuranceForm {
            if (insurance == null) return InsuranceForm()
            return InsuranceForm(
                insurer = insurance.insurer,
                contractReference = insurance.contractReference,
                guarantees = insurance.guarantees,
                expiry = insurance.expiryEpochDay.toIsoDate(),
                source = insurance.source,
                lastVerified = insurance.lastVerifiedEpochDay.toIsoDate(),
                documentAvailable = insurance.documentAvailable
            )
        }
    }
}

private fun Long?.toIsoDate(): String =
    this?.let { LocalDate.ofEpochDay(it).toString() }.orEmpty()
