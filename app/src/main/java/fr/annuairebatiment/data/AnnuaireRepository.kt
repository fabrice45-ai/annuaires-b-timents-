package fr.annuairebatiment.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow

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
