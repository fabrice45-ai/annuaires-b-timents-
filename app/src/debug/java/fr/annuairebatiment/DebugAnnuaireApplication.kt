package fr.annuairebatiment

class DebugAnnuaireApplication : AnnuaireApplication() {
    override fun onCreate() {
        super.onCreate()
        DebugDataSeeder(applicationContext, repository).seedIfNeeded()
    }
}
