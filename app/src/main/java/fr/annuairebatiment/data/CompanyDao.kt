package fr.annuairebatiment.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CompanyDao {
    @Transaction
    @Query("SELECT * FROM companies ORDER BY name COLLATE NOCASE ASC")
    fun observeCompanies(): Flow<List<CompanyWithDetails>>

    @Transaction
    @Query("SELECT * FROM companies WHERE id = :id LIMIT 1")
    fun observeCompany(id: Long): Flow<CompanyWithDetails?>

    @Query("SELECT * FROM companies WHERE siret = :siret LIMIT 1")
    suspend fun findBySiret(siret: String): CompanyEntity?

    @Query("SELECT * FROM companies WHERE siren = :siren LIMIT 1")
    suspend fun findBySiren(siren: String): CompanyEntity?

    @Query("SELECT * FROM companies WHERE siren = :siren AND siret = '' LIMIT 1")
    suspend fun findBySirenWithoutSiret(siren: String): CompanyEntity?

    @Query("SELECT * FROM qualifications WHERE companyId = :companyId")
    suspend fun findQualificationsForCompany(companyId: Long): List<QualificationEntity>

    @Insert
    suspend fun insertCompany(company: CompanyEntity): Long

    @Update
    suspend fun updateCompany(company: CompanyEntity)

    @Delete
    suspend fun deleteCompany(company: CompanyEntity)

    @Insert
    suspend fun insertQualification(qualification: QualificationEntity): Long

    @Update
    suspend fun updateQualification(qualification: QualificationEntity)

    @Delete
    suspend fun deleteQualification(qualification: QualificationEntity)

    @Query("DELETE FROM qualifications WHERE companyId = :companyId")
    suspend fun deleteQualificationsForCompany(companyId: Long)

    @Insert
    suspend fun insertInsurance(insurance: InsuranceEntity): Long

    @Update
    suspend fun updateInsurance(insurance: InsuranceEntity)

    @Delete
    suspend fun deleteInsurance(insurance: InsuranceEntity)

    @Query("DELETE FROM insurances WHERE companyId = :companyId")
    suspend fun deleteInsurancesForCompany(companyId: Long)
}
