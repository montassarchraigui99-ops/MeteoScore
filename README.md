# MeteoScore — planificateur d'activités outdoor

Application mobile Android (Java + XML) qui aide à choisir le meilleur moment pour
pratiquer une activité en plein air. Pour chaque ville et pour les 7 prochains jours,
**MeteoScore** combine la météo et la qualité de l'air afin de produire un score simple
pour trois activités : course à pied, randonnée et pique-nique.

## Problème traité

On consulte souvent la météo avant une sortie, mais les prévisions seules ne disent
pas si l'air sera agréable à respirer, ni quelle activité convient le mieux. MeteoScore
centralise ces informations et donne une recommandation lisible en un coup d'œil.

## Fonctionnalités

- Recherche de ville (API de géocodage) et sélection de la ville courante.
- Conditions actuelles : température, ressenti météo, vent, humidité, indice de qualité de l'air.
- Prévisions sur 7 jours avec score pour chaque activité et mise en évidence du meilleur jour.
- Détail d'une journée : températures, précipitations, vent, UV, AQI et conseil contextualisé.
- Favoris : enregistrement et suppression de villes, stockage local.
- Journal : historique des sorties planifiées, stocké localement.
- Interface 100 % française, Material Design, navigation par onglets.

## API externes utilisées (Open-Meteo, sans clé)

- Géocodage : `https://geocoding-api.open-meteo.com/v1/search`
- Prévisions : `https://api.open-meteo.com/v1/forecast`
- Qualité de l'air : `https://air-quality-api.open-meteo.com/v1/air-quality`

## Stack technique

- Java 17, Android SDK 36 (minSdk 24)
- AndroidX AppCompat, Material Components, RecyclerView, ConstraintLayout
- Requêtes réseau via `HttpURLConnection` et parsing `org.json`
- Persistance via `SharedPreferences`
- Tests unitaires JUnit pour le moteur de score

## Build

Ouvrir le dossier dans Android Studio (Arctic Fox ou plus récent), synchroniser Gradle,
puis lancer :

```bash
./gradlew assembleDebug
```

L'APK se trouve dans `app/build/outputs/apk/debug/app-debug.apk`.

## Organisation du code

```
app/src/main/java/com/montassar/meteoscore/
├── data/        modèle de données et accès réseau API
├── ui/          activités, fragments et adaptateurs RecyclerView
├── util/        moteur de score, préférences, utilitaires météo
└── MainActivity navigation principale
```

## Conformité avec le sujet

| Critère du barème | Élément correspondant |
|---|---|
| Fonctionnalités, navigation, stabilité (12 pts) | 3 onglets, recherche, favoris, journal, detail, gestion des erreurs réseau |
| GitHub avec commits réguliers (2 pts) | Historique de commits par étape fonctionnelle |
| API externe (2 pts) | 3 endpoints Open-Meteo consommés |
| Originalité et pertinence (3 pts) | Score combinant météo + qualité de l'air pour plusieurs activités |

## Livrables

- Dépôt GitHub : https://github.com/montassarchraigui99-ops/MeteoScore
- APK fonctionnel (release v1.1) : https://github.com/montassarchraigui99-ops/MeteoScore/releases/download/v1.1/app-debug.apk
- Cahier des charges complet : [Cahier_des_charges.md](Cahier_des_charges.md)
- Tests : `./gradlew testDebugUnitTest` (5 tests unitaires, tous verts)
