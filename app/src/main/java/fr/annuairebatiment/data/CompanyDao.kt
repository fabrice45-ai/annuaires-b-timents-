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
    @Query(
        """
        SELECT c.* FROM companies c
        WHERE (
            :query = '' OR
            c.name LIKE '%' || :query || '%' OR
            c.siren LIKE '%' || :query || '%' OR
            c.siret LIKE '%' || :query || '%' OR
            c.contactName LIKE '%' || :query || '%' OR
            c.city LIKE '%' || :query || '%' OR
            c.postalCode LIKE '%' || :query || '%' OR
            c.activities LIKE '%' || :query || '%'
        )
        AND (
            :department = '' OR
            c.department LIKE '%' || :department || '%' OR
            c.postalCode LIKE '%' || :department || '%'
        )
        AND (
            :activity = '' OR
            c.activities LIKE '%' || :activity || '%'
        )
        AND (
            :insurance = 'ALL' OR
            (:insurance = 'UNKNOWN' AND (
                NOT EXISTS (SELECT 1 FROM insurances i WHERE i.companyId = c.id) OR
                EXISTS (
                    SELECT 1 FROM insurances i
                    WHERE i.companyId = c.id AND i.expiryEpochDay IS NULL
                )
            )) OR
            (:insurance = 'VALID' AND EXISTS (
                SELECT 1 FROM insurances i
                WHERE i.companyId = c.id
                    AND i.expiryEpochDay IS NOT NULL
                    AND i.expiryEpochDay >= :today
            )) OR
            (:insurance = 'EXPIRING_SOON' AND EXISTS (
                SELECT 1 FROM insurances i
                WHERE i.companyId = c.id
                    AND i.expiryEpochDay IS NOT NULL
                    AND i.expiryEpochDay >= :today
                    AND i.expiryEpochDay <= :warningLimit
            )) OR
            (:insurance = 'EXPIRED' AND EXISTS (
                SELECT 1 FROM insurances i
                WHERE i.companyId = c.id
                    AND i.expiryEpochDay IS NOT NULL
                    AND i.expiryEpochDay < :today
            ))
        )
        AND (
            :qualification = 'ALL' OR
            (:qualification = 'WITH' AND EXISTS (
                SELECT 1 FROM qualifications q WHERE q.companyId = c.id
            )) OR
            (:qualification = 'VALID' AND EXISTS (
                SELECT 1 FROM qualifications q
                WHERE q.companyId = c.id
                    AND q.expiryEpochDay IS NOT NULL
                    AND q.expiryEpochDay >= :today
            )) OR
            (:qualification = 'EXPIRING_SOON' AND EXISTS (
                SELECT 1 FROM qualifications q
                WHERE q.companyId = c.id
                    AND q.expiryEpochDay IS NOT NULL
                    AND q.expiryEpochDay >= :today
                    AND q.expiryEpochDay <= :warningLimit
            )) OR
            (:qualification = 'EXPIRED' AND EXISTS (
                SELECT 1 FROM qualifications q
                WHERE q.companyId = c.id
                    AND q.expiryEpochDay IS NOT NULL
                    AND q.expiryEpochDay < :today
            ))
        )
        ORDER BY c.name COLLATE NOCASE ASC, c.id ASC
        LIMIT :limit OFFSET :offset
        """
    )
    fun observeCompaniesPage(
        query: String,
        department: String,
        activity: String,
        insurance: String,
        qualification: String,
        today: Long,
        warningLimit: Long,
        limit: Int,
        offset: Int
    ): Flow<List<CompanyWithDetails>>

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
