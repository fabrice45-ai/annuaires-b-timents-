# Annuaire Bâtiment

Application Android native de recensement local des entreprises du bâtiment, de leurs qualifications et de leurs assurances.

## Initialisation

Le projet utilise Kotlin, Jetpack Compose, Room et Gradle Kotlin DSL. Android Studio Ladybug ou une version ultérieure est recommandée, avec le SDK Android 35.

```bash
./gradlew :app:assembleDebug
```

Le MVP fonctionne hors ligne. Les données sont saisies dans l'application ou importées depuis un fichier CSV. Elles ne sont envoyées à aucun serveur.
