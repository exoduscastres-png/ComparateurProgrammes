# Comparateur Programmes — Présidentielles

Application Android (Kotlin / Jetpack Compose) pour comparer les programmes des candidats
à une élection présidentielle, avec suivi des votes parlementaires pour les partis au pouvoir.

## Fonctionnalités

- **Candidats** : liste, ajout (nom, parti, case « parti au pouvoir »), suppression.
- **Collecte des programmes** :
  - téléversement d'un document (PDF, texte, image) ;
  - photographie directe via l'appareil photo (FileProvider + ActivityResult) ;
  - OCR hors-ligne avec **ML Kit** (reconnaissance de texte français) ;
  - découpage automatique en propositions classées par thème (mots-clés).
- **Comparaison par thème** : côte à côte pour 8 thèmes (économie, santé, éducation,
  écologie, sécurité, société, institutions, international).
- **Positions réelles par thème** : chaque scrutin voté est classé par thème
  (mots-clés) ; l'écran « Positions réelles » agrège, thème par thème, les votes
  pour/contre/abstention, la participation, les promesses du programme et un
  verdict de cohérence apparente (soutien / opposition / votes partagés).
  Le même classifieur sert pour les programmes (OCR) et les scrutins, ce qui
  rend les deux sources comparables.
- **Boussole électorale** : 6 questions clés, curseur contre/pour, score de
  correspondance heuristique par candidat.
- **Votes nominatifs réels** : pour chaque candidat dont le parti est au pouvoir,
  l'application interroge l'API ouverte [NosDéputés.fr / NosSénateurs.fr](https://github.com/regardscitoyens/nosdeputes.fr/blob/master/doc/api.md)
  (Regards Citoyens, données ODbL issues de l'Assemblée nationale et du Sénat) :
  `{slug}/votes/json` renvoie, scrutin par scrutin, la position nominative
  (pour / contre / abstention / non-votant). Le slug est déduit du nom
  (minuscules, sans accents, espaces → tirets) ou saisi manuellement.
  Sources officielles correspondantes : open data de l'Assemblée nationale
  (`data.assemblee-nationale.fr`) et du Sénat.

## Structure

```
app/src/main/java/com/politique/comparateur/
├── MainActivity.kt
├── data/
│   ├── model/Models.kt          # Entités Room : Candidat, Proposition, VoteParlement, PositionBoussole
│   ├── store/                   # Base Room + DAO (Flows)
│   └── parlement/               # Retrofit : APIs Assemblée nationale / Sénat
├── ocr/ProgrammeOcr.kt          # ML Kit OCR + classification par thème
└── ui/
    ├── AppViewModel.kt          # État central (ViewModel + StateFlow)
    ├── theme/                   # Thème Material 3
    ├── nav/Navigation.kt        # Navigation Compose
    └── screens/                 # Liste, Détail, Comparaison, Boussole
```

## Compilation

1. Ouvrir le dossier dans **Android Studio** (Ladybug ou plus récent recommandé).
2. Laisser Gradle synchroniser (le wrapper est configuré : Gradle 8.7, AGP 8.5.2,
   Kotlin 1.9.24, JDK 17).
3. `Run ▶` sur un émulateur (minSdk 26) ou un appareil physique.

Ligne de commande :
```bash
./gradlew assembleDebug
```

## Données de démonstration

Au premier lancement, si la base est vide, trois candidats fictifs (Candidat A/B/C)
sont créés avec quelques propositions d'exemple. Supprime-les et ajoute les vrais
candidats depuis l'écran d'accueil.

## Limites connues (roadmap prototype)

- Le score de la boussole est heuristique (mots-clés) ; la version robuste
  nécessite une annotation manuelle des positions par candidat et par question.
- La classification par thème (programmes et scrutins) utilise des mots-clés
  français ; elle peut être remplacée par un modèle embarqué plus précis si besoin.
- Le verdict de cohérence votes/programme est purement descriptif (dominante
  pour/contre et couverture des thèmes) : il ne juge pas l'alignement politique
  réel, qui nécessiterait une analyse sémantique des textes de loi.
- La correspondance nom → slug CPC est heuristique : pour les noms composés ou
  homonymes, saisir le slug explicitement lors de la création du candidat
  (ex. `yael-braun-pivet`).
- Attribution : les données de votes proviennent de NosDéputés.fr / NosSénateurs.fr
  par Regards Citoyens (à partir de l'AN, du Sénat et du JO), licence ODbL — la
  mention de la source doit être conservée dans toute réutilisation.
- **Analyse LLM au scrutin près** : via l'API Mistral (`mistral-small-latest`,
  JSON strict, température 0.1). La clé API est saisie dans les réglages de
  l'app, stockée localement (SharedPreferences) et transmise uniquement à
  l'API Mistral. Sans clé, les verdicts heuristiques par thème restent
  disponibles ; avec clé, chaque scrutin est comparé aux promesses du même
  thème (COHERENT / DIVERGENT / NEUTRE + promesse la plus proche + explication).
- Passage à la version 3 de la base Room : désinstaller l'app ou effacer ses
  données lors de la mise à jour depuis une version antérieure (pas de
  migration gérée dans cette itération).
