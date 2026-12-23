package fr.annuairebatiment.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "companies")
data class CompanyEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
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
    val lastVerifiedEpochDay: Long? = null,
    val updatedAtEpochDay: Long
)

@Entity(
    tableName = "qualifications",
    foreignKeys = [
        ForeignKey(
            entity = CompanyEntity::class,
            parentColumns = ["id"],
            childColumns = ["companyId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("companyId")]
)
data class QualificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val companyId: Long,
    val organism: String,
    val reference: String = "",
    val specialty: String = "",
    val expiryEpochDay: Long? = null,
    val source: String = "",
    val lastVerifiedEpochDay: Long? = null
)

@Entity(
    tableName = "insurances",
    foreignKeys = [
        ForeignKey(
            entity = CompanyEntity::class,
            parentColumns = ["id"],
            childColumns = ["companyId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("companyId")]
)
data class InsuranceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val companyId: Long,
    val insurer: String,
    val contractReference: String = "",
    val guarantees: String = "",
    val expiryEpochDay: Long? = null,
    val source: String = "",
    val lastVerifiedEpochDay: Long? = null,
    val documentAvailable: Boolean = false
)

data class CompanyWithDetails(
    @Embedded val company: CompanyEntity,
    @Relation(parentColumn = "id", entityColumn = "companyId")
    val qualifications: List<QualificationEntity>,
    @Relation(parentColumn = "id", entityColumn = "companyId")
    val insurances: List<InsuranceEntity>
)
