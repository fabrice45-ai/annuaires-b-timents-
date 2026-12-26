package fr.annuairebatiment.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow

data class PublicImportResult(val added: Int, val duplicates: Int)

data class RgeImportResult(
    val companiesAdded: Int,
    val qualificationsAdded: Int,
    val duplicates: Int
)

fun RgeImportResult.toUserMessage(): String =
    "$companiesAdded entreprise(s) créée(s) · " +
        "$qualificationsAdded qualification(s) ajoutée(s) · " +
        "$duplicates doublon(s) ignoré(s)."

class AnnuaireRepository(private val database: AnnuaireDatabase) {
    private val dao = database.companyDao()

    fun observeCompanies(): Flow<List<CompanyWithDetails>> = dao.observeCompanies()

    fun observeCompany(id: Long): Flow<CompanyWithDetails?> = dao.observeCompany(id)

    suspend fun siretExists(siret: String, excludedCompanyId: Long): Boolean {
        if (siret.isBlank()) return false
        val existing = dao.findBySiret(siret) ?: return false
        return existing.id != excludedCompanyId
    }

    suspend fun saveCompany(company: CompanyEntity): Long {
        if (company.id == 0L) return dao.insertCompany(company)
        dao.updateCompany(company)
        return company.id
    }

    suspend fun deleteCompany(company: CompanyEntity) = dao.deleteCompany(company)

    suspend fun saveQualification(qualification: QualificationEntity) {
        if (qualification.id == 0L) {
            dao.insertQualification(qualification)
        } else {
            dao.updateQualification(qualification)
        }
    }

    suspend fun deleteQualification(qualification: QualificationEntity) =
        dao.deleteQualification(qualification)

    suspend fun saveInsurance(insurance: InsuranceEntity) {
        if (insurance.id == 0L) {
            dao.insertInsurance(insurance)
        } else {
            dao.updateInsurance(insurance)
        }
    }

    suspend fun deleteInsurance(insurance: InsuranceEntity) = dao.deleteInsurance(insurance)

    suspend fun importPublicCompanies(companies: List<CompanyEntity>): PublicImportResult =
        database.withTransaction {
            var added = 0
            var duplicates = 0
            companies.forEach { company ->
                val bySiren = if (company.siren.isNotBlank()) {
                    dao.findBySiren(company.siren)
                } else {
                    null
                }
                val bySiret = if (bySiren == null && company.siret.isNotBlank()) {
                    dao.findBySiret(company.siret)
                } else {
                    null
                }
                if (bySiren == null && bySiret == null) {
                    dao.insertCompany(company)
                    added++
                } else {
                    duplicates++
                }
            }
            PublicImportResult(added, duplicates)
        }

    suspend fun importRge(rows: List<RgeImportRow>): RgeImportResult =
        database.withTransaction {
            var companiesAdded = 0
            var qualificationsAdded = 0
            var duplicates = 0
            rows.forEach { row ->
                val bySiret = dao.findBySiret(row.company.siret)
                val incompleteMatch = if (bySiret == null && row.company.siren.isNotBlank()) {
                    dao.findBySirenWithoutSiret(row.company.siren)
                } else {
                    null
                }
                val existing = bySiret ?: incompleteMatch
                val companyId = if (existing == null) {
                    dao.insertCompany(row.company).also { companiesAdded++ }
                } else {
                    existing.id
                }
                val duplicate = dao.findQualificationsForCompany(companyId).any {
                    it.hasSameRgeIdentity(row.qualification)
                }
                if (duplicate) {
                    duplicates++
                } else {
                    dao.insertQualification(row.qualification.copy(companyId = companyId))
                    qualificationsAdded++
                }
            }
            RgeImportResult(companiesAdded, qualificationsAdded, duplicates)
        }

    suspend fun import(rows: List<ImportedCompany>) {
        database.withTransaction {
            rows.forEach { row ->
                val existing = if (row.company.siret.isNotBlank()) {
                    dao.findBySiret(row.company.siret)
                } else {
                    null
                }
                val companyId = if (existing == null) {
                    dao.insertCompany(row.company)
                } else {
                    dao.updateCompany(row.company.copy(id = existing.id))
                    dao.deleteQualificationsForCompany(existing.id)
                    dao.deleteInsurancesForCompany(existing.id)
                    existing.id
                }
                row.qualifications.forEach { qualification ->
                    dao.insertQualification(qualification.copy(companyId = companyId))
                }
                row.insurances.forEach { insurance ->
                    dao.insertInsurance(insurance.copy(companyId = companyId))
                }
            }
        }
    }
}
