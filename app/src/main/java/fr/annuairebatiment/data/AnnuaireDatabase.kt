package fr.annuairebatiment.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [CompanyEntity::class, QualificationEntity::class, InsuranceEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AnnuaireDatabase : RoomDatabase() {
    abstract fun companyDao(): CompanyDao

    companion object {
        fun create(context: Context): AnnuaireDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                AnnuaireDatabase::class.java,
                "annuaire-batiment.db"
            ).build()
    }
}
