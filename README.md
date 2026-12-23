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
- Recherche à la demande dans l'API publique Recherche d'entreprises, avec filtres Construction, entreprise active et département.
- Import manuel des résultats publics sélectionnés, avec pagination de 25 résultats et protection contre les doublons SIREN/SIRET.

L'application ne vérifie pas automatiquement les informations auprès des assureurs ou des organismes de qualification. Une date d'expiration renseignée ne constitue pas une preuve de couverture. Il faut conserver la source et la date de dernière vérification, puis contrôler les justificatifs avant toute décision.

## Données et confidentialité

Les données sont stockées localement avec Room. La sauvegarde Android automatique est désactivée. Le champ « justificatif disponible » est déclaratif : les documents ne sont pas stockés dans l'application.

Le seul accès réseau est la recherche explicitement déclenchée auprès de `https://recherche-entreprises.api.gouv.fr/search`. Les termes saisis dans les champs de recherche sont transmis à cette API publique. Aucune fiche locale, qualification, assurance ou coordonnée manuelle n'est envoyée. L'application utilise `minimal=true&include=siege` et n'importe ni dirigeants, ni finances, ni autres données secondaires.

Le recensement n'est pas exhaustif au premier lancement. Il doit être alimenté manuellement, par CSV ou par imports publics sélectionnés à partir de sources que l'utilisateur est autorisé à utiliser.

## Recherche dans l'Annuaire des Entreprises

L'écran « Rechercher dans l'Annuaire des Entreprises » utilise la [spécification officielle de l'API](https://recherche-entreprises.api.gouv.fr/openapi.json).

- La section `F` correspond à la Construction selon la nomenclature d'activité de l'INSEE.
- Une recherche est nécessaire pour obtenir des résultats ; aucun balayage automatique de l'API n'est effectué.
- Chaque page contient au maximum 25 résultats et les pages suivantes sont chargées uniquement sur action de l'utilisateur.
- Seules les entreprises cochées sont importées, avec les informations publiques du siège.
- Si le SIREN ou le SIRET existe déjà, l'entreprise est ignorée. Sa fiche, ses coordonnées manuelles, ses qualifications et ses assurances ne sont pas modifiées.
- La source indique la date d'import. La date de dernière vérification reste vide tant qu'un utilisateur n'a pas contrôlé la fiche.
- Les codes APE sont conservés ; leur libellé précis peut être complété manuellement dans les activités.

## Compilation

Prérequis : JDK 17 ou supérieur, Android Studio récent et SDK Android 35.

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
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

- `data` : entités Room, DAO, repository, API publique et imports CSV/JSON.
- `model` : filtres métier.
- `util` : calcul des échéances et formats de date.
- `ui` : ViewModel et écrans Jetpack Compose.

## Évolutions possibles

- Synchronisation avec une base en ligne et gestion des droits.
- Libellés NAF détaillés et historique des imports publics.
- Ajout des justificatifs chiffrés et historique des vérifications.
- Export CSV et sauvegarde/restauration explicitement déclenchées par l'utilisateur.
