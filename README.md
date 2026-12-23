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
- Recherche à la demande dans la base ouverte RGE de l'ADEME et import des qualifications sélectionnées.
- Création des entreprises RGE absentes et protection contre les doublons d'entreprises et de qualifications.

L'application ne vérifie pas automatiquement les informations auprès des assureurs ou des organismes de qualification. Une date d'expiration renseignée ne constitue pas une preuve de couverture. Il faut conserver la source et la date de dernière vérification, puis contrôler les justificatifs avant toute décision. Une mention RGE ne prouve pas la validité de l'assurance décennale.

## Données et confidentialité

Les données sont stockées localement avec Room. La sauvegarde Android automatique est désactivée. Le champ « justificatif disponible » est déclaratif : les documents ne sont pas stockés dans l'application.

Les seuls accès réseau sont les recherches explicitement déclenchées auprès de `https://recherche-entreprises.api.gouv.fr/search` et de l'API ouverte ADEME `https://data.ademe.fr/data-fair/api/v1/datasets/liste-des-entreprises-rge-2/lines`. Les critères saisis sont transmis à ces API publiques. Aucune fiche locale, qualification, assurance ou coordonnée manuelle n'est envoyée. Pour l'Annuaire des Entreprises, l'application utilise `minimal=true&include=siege` et n'importe ni dirigeants, ni finances, ni autres données secondaires.

Le recensement n'est pas exhaustif au premier lancement. Il doit être alimenté manuellement, par CSV ou par imports publics/RGE sélectionnés à partir de sources que l'utilisateur est autorisé à utiliser.

## Recherche dans l'Annuaire des Entreprises

L'écran « Rechercher dans l'Annuaire des Entreprises » utilise la [spécification officielle de l'API](https://recherche-entreprises.api.gouv.fr/openapi.json).

- La section `F` correspond à la Construction selon la nomenclature d'activité de l'INSEE.
- Une recherche est nécessaire pour obtenir des résultats ; aucun balayage automatique de l'API n'est effectué.
- Chaque page contient au maximum 25 résultats et les pages suivantes sont chargées uniquement sur action de l'utilisateur.
- Seules les entreprises cochées sont importées, avec les informations publiques du siège.
- Si le SIREN ou le SIRET existe déjà, l'entreprise est ignorée. Sa fiche, ses coordonnées manuelles, ses qualifications et ses assurances ne sont pas modifiées.
- La source indique la date d'import. La date de dernière vérification reste vide tant qu'un utilisateur n'a pas contrôlé la fiche.
- Les codes APE sont conservés ; leur libellé précis peut être complété manuellement dans les activités.

## Import RGE ADEME

L'écran « Importer des qualifications RGE (ADEME) » utilise la [base ouverte Liste des entreprises RGE](https://www.data.gouv.fr/datasets/liste-des-entreprises-rge), publiée sous Licence Ouverte 2.0.

- La recherche combine du texte libre `q` et des filtres `qs` sur le SIRET et le code postal.
- Un SIREN de 9 chiffres recherche les SIRET correspondants par préfixe.
- Un département numérique de 2 ou 3 chiffres recherche les codes postaux correspondants. Pour la Corse, utiliser directement un code postal de 5 chiffres.
- Au moins un critère est obligatoire. Chaque page contient 25 qualifications et la page suivante n'est chargée que sur action de l'utilisateur.
- Seules les qualifications cochées sont importées.
- Le rattachement se fait par SIRET. À défaut, une fiche existante avec le même SIREN et un SIRET encore vide peut être utilisée.
- Une entreprise absente est créée à partir des informations publiques RGE. Une fiche existante n'est pas écrasée.
- Une qualification est considérée comme doublon si son organisme, sa référence, sa spécialité et son échéance sont identiques. Un renouvellement avec une nouvelle échéance peut donc être ajouté.
- Si le nom est absent dans la source, un libellé temporaire basé sur le SIRET est créé et doit être complété manuellement.
- La source conserve le lien ADEME et, lorsqu'il existe, le lien de vérification de l'organisme. La date de vérification manuelle reste vide.

## Compilation

Prérequis : JDK 17 ou supérieur, Android Studio récent et SDK Android 35.

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
```

L'APK de debug est généré dans `app/build/outputs/apk/debug/`.

## Release signée — 0.3.0 (code 3)

L'APK de debug ne doit pas être publié sur le Play Store. La release utilise un AAB signé avec une clé privée conservée hors du dépôt.

### Android Studio — méthode recommandée

1. Ouvrir **Build → Generate Signed Bundle / APK**, puis **Android App Bundle**.
2. Choisir **Create new key store** et enregistrer le keystore hors du dépôt, par exemple dans `Documents/secure/annuaire-batiment-release.p12`.
3. Utiliser un mot de passe long et unique, l'alias `annuairebatiment` et une validité d'au moins 10 000 jours.
4. Conserver le keystore et les mots de passe dans un gestionnaire de mots de passe, avec une sauvegarde chiffrée hors ligne.
5. Générer le bundle en variant **release**, puis le tester sur une piste de **test interne** de Play Console avant la production.

Ne jamais committer le keystore, ses mots de passe ou sa version Base64. Play App Signing est recommandé pour que Google gère la clé de signature de production.

### Ligne de commande et CI

La configuration Gradle lit ces variables d'environnement :

- `ANNUAIRE_KEYSTORE_PATH` : chemin absolu du keystore ;
- `ANNUAIRE_KEYSTORE_PASSWORD` : mot de passe du keystore ;
- `ANNUAIRE_KEY_ALIAS` : alias de la clé ;
- `ANNUAIRE_KEY_PASSWORD` : mot de passe de la clé ;
- `ANNUAIRE_REQUIRE_SIGNING=true` : exige toutes les variables et un keystore existant pour `assembleRelease` ou `bundleRelease`.

Les mots de passe doivent être fournis par un gestionnaire de secrets, sans les écrire dans l'historique du shell ni dans Git. Avec les quatre variables renseignées :

```bash
export ANNUAIRE_REQUIRE_SIGNING=true
./gradlew :app:bundleRelease
```

L'AAB est généré dans `app/build/outputs/bundle/release/app-release.aab`.

### Workflow GitHub Actions manuel

Le workflow **Release AAB** se lance uniquement manuellement et ne publie rien. Avant de l'utiliser, créer ces secrets dans **Settings → Secrets and variables → Actions** :

- `ANNUAIRE_KEYSTORE_BASE64` : keystore encodé en Base64, calculé uniquement sur la machine locale ;
- `ANNUAIRE_KEYSTORE_PASSWORD` ;
- `ANNUAIRE_KEY_ALIAS` ;
- `ANNUAIRE_KEY_PASSWORD`.

Le workflow vérifie les secrets, décode le keystore dans un fichier temporaire, construit l'AAB, vérifie sa signature avec `jarsigner`, puis publie uniquement l'artefact `annuaire-batiment-release-aab`. Aucune étape de déploiement ou de publication Play Store n'est incluse.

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

- `data` : entités Room, DAO, repository, API publiques et imports CSV/JSON.
- `model` : filtres métier.
- `util` : calcul des échéances et formats de date.
- `ui` : ViewModel et écrans Jetpack Compose.

## Évolutions possibles

- Synchronisation avec une base en ligne et gestion des droits.
- Libellés NAF détaillés et historique des imports publics.
- Ajout des justificatifs chiffrés et historique des vérifications.
- Export CSV et sauvegarde/restauration explicitement déclenchées par l'utilisateur.
