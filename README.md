# Annuaire Bâtiment

Application Android native de recensement local des entreprises du bâtiment, de leurs qualifications et de leurs assurances.

## Fonctionnalités

- Annuaire hors ligne avec recherche par nom, SIREN, SIRET, contact, ville ou activité.
- Filtres par département, activité, qualification et état de l'assurance.
- Fiche entreprise avec coordonnées, activités, source et date de vérification.
- Qualifications multiples : organisme, référence, spécialité, échéance et source.
- Assurances multiples : assureur, contrat, garanties, échéance, source et justificatif déclaré disponible.
- Création, modification et suppression des fiches.
- Alertes visuelles pour les échéances dépassées ou proches, avec un seuil de 30 jours.
- Import CSV avec validation et mise à jour des entreprises existantes par SIRET.

L'application ne vérifie pas automatiquement les informations auprès des assureurs ou des organismes de qualification. Une date d'expiration renseignée ne constitue pas une preuve de couverture. Il faut conserver la source et la date de dernière vérification, puis contrôler les justificatifs avant toute décision.

## Données et confidentialité

Les données sont stockées localement avec Room. L'application ne contient aucun client réseau, aucun compte et aucune synchronisation. La sauvegarde Android automatique est désactivée. Le champ « justificatif disponible » est déclaratif : les documents ne sont pas stockés dans l'application.

Le recensement n'est pas exhaustif au premier lancement. Il doit être alimenté manuellement ou par import à partir de sources que l'utilisateur est autorisé à utiliser.

## Compilation

Prérequis : JDK 17 ou supérieur, Android Studio récent et SDK Android 35.

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```

L'APK de debug est généré dans `app/build/outputs/apk/debug/`.

## Import CSV

Le modèle se trouve dans [`docs/modele-import.csv`](docs/modele-import.csv). Les séparateurs virgule et point-virgule sont acceptés, ainsi que les champs entre guillemets.

- `name` est obligatoire.
- `siren` doit contenir 9 chiffres et `siret` 14 chiffres, si renseignés.
- Les dates utilisent le format ISO `AAAA-MM-JJ`.
- `insurance_document` accepte `oui`, `true` ou `1`.
- Une ligne peut contenir une qualification et une assurance. Pour en ajouter plusieurs, utiliser la fiche entreprise dans l'application.
- Si le SIRET existe déjà, l'entreprise est mise à jour et ses qualifications et assurances sont remplacées par celles de la ligne importée.
- Les SIRET dupliqués dans un même fichier sont refusés.

## Structure

- `data` : entités Room, DAO, repository et import CSV.
- `model` : filtres métier.
- `util` : calcul des échéances et formats de date.
- `ui` : ViewModel et écrans Jetpack Compose.

## Évolutions possibles

- Synchronisation avec une base en ligne et gestion des droits.
- Import de sources publiques autorisées, comme l'Annuaire des Entreprises.
- Ajout des justificatifs chiffrés et historique des vérifications.
- Export CSV et sauvegarde/restauration explicitement déclenchées par l'utilisateur.
