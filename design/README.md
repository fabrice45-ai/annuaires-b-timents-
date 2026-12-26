# Ergonomie grand public — proposition artisanale

Cette proposition rend l’application plus visuelle et plus simple sans modifier le code Android. Elle privilégie le langage courant, les icônes et les actions principales, tout en conservant les informations officielles dans des sections secondaires.

![Vue d’ensemble des trois maquettes](mockups/00-vue-ensemble.png)

## Direction artistique

- **Crème chaud** `#FAF6F0` pour le fond et **`#F3EAE0`** pour la présentation.
- **Terracotta** `#B85C38` pour les actions principales et les éléments de marque.
- **Sauge** `#5F7A61` pour les informations à jour.
- **Ambre** `#A96D1D` pour les informations à compléter ou les échéances.
- **Brun** `#3D2C29` pour les titres et **`#7A6A63`** pour les textes secondaires.
- Cartes blanches aux coins arrondis, icônes dessinées simplement et typographie Lato.

Chaque statut associe une couleur, une icône et un libellé : la couleur ne porte jamais l’information à elle seule.

## 1. Accueil — trouver rapidement

![Maquette de l’accueil](mockups/01-accueil.png)

- Un titre orienté bénéfice : « Trouvez un professionnel de confiance ».
- Une recherche unique : nom, SIRET ou code postal.
- Les filtres détaillés sont relégués dans « Recherche avancée ».
- Quatre raccourcis visuels : Favoris, Alertes, Documents et Aide.
- Une navigation inférieure limitée à trois destinations : Accueil, Suivis et Aide.

## 2. Fiche entreprise — comprendre sans jargon

![Maquette de la fiche entreprise](mockups/02-fiche-entreprise.png)

- Identité, métier et localisation visibles immédiatement.
- Actions principales « Appeler » et « Site web ».
- Statuts courts : « 2 labels RGE » et « Assurance à renseigner ».
- Rubrique « Compétences et labels » plutôt que le seul terme technique « qualifications ».
- SIRET, références et sources regroupés dans « Coordonnées et informations officielles ».

## 3. Import RGE — voir le résultat

![Maquette de l’import RGE](mockups/03-import-rge.png)

- Explication courte de l’action attendue.
- Résultat sélectionné présenté comme une carte lisible.
- Confirmation persistante : « Import terminé » et « 0 ajout · 1 déjà dans vos suivis ».
- Explication rassurante : « Aucune fiche en double n’a été créée ».
- Bouton direct « Voir la fiche » et rappel que le message reste jusqu’à la prochaine recherche.

## Principes pour le prototype Android

1. Une action principale par écran.
2. Des libellés grand public : « labels », « suivis », « documents » et « date limite ».
3. Les sigles expliqués à leur première apparition.
4. Les détails administratifs et les sources dans une section dépliable.
5. Des zones tactiles d’au moins 48 dp et une taille de texte compatible avec les réglages d’accessibilité Android.
6. Des contrastes à valider selon WCAG AA avant publication.

## Validation avant publication

- Faire tester les trois parcours à un petit groupe de particuliers.
- Vérifier qu’ils comprennent la différence entre un label RGE et une assurance.
- Mesurer s’ils trouvent facilement une entreprise, comprennent son statut et ajoutent un suivi.
- Contrôler les petits écrans, le mode sombre et l’agrandissement des polices.

Ces images sont des **maquettes statiques de proposition**. Elles ne modifient ni le fonctionnement ni le code de l’application.
