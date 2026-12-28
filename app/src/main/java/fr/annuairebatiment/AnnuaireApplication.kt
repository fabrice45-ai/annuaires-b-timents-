package fr.annuairebatiment

import android.app.Application
import fr.annuairebatiment.data.AnnuaireDatabase
import fr.annuairebatiment.data.AnnuaireEntreprisesApi
import fr.annuairebatiment.data.AnnuaireRepository
import fr.annuairebatiment.data.RgeApi

open class AnnuaireApplication : Application() {
    val database by lazy { AnnuaireDatabase.create(this) }
    val repository by lazy { AnnuaireRepository(database) }
    val publicApi by lazy { AnnuaireEntreprisesApi() }
    val rgeApi by lazy { RgeApi() }
}
