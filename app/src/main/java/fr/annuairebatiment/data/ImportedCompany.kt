package fr.annuairebatiment.data

data class ImportedCompany(
    val company: CompanyEntity,
    val qualifications: List<QualificationEntity>,
    val insurances: List<InsuranceEntity>
)
