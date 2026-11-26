# Cahier des charges — MeteoScore

**Application mobile Android — Java + XML**
Version 1.1 — 26 novembre 2026
Projet individuel — Examen TP « Application Android avec Java et XML »

---

## 1. Présentation du projet

### 1.1 Contexte

Avant une activité en plein air (course, randonnée, pique-nique), on consulte
généralement la météo. Mais les prévisions seules ne répondent pas à deux questions
importantes : *l'air sera-t-il agréable à respirer ?* et *quelle activité convient le
mieux à ces conditions ?*

**MeteoScore** est une application Android qui centralise les prévisions météo et la
qualité de l'air, puis calcule un **score de confort (0–100)** pour trois activités
outdoor. L'utilisateur voit en un coup d'œil le meilleur jour de la semaine et l'activité
la plus adaptée.

### 1.2 Problème traité

| Besoin réel | Réponse apportée |
|---|---|
| Les prévisions météo brutes sont difficiles à interpréter | Traduction en score lisible et en conseil contextualisé |
| La pollution de l'air est souvent ignorée | Indice AQI intégré au calcul et affiché |
| On ne sait pas quelle activité choisir | Comparaison course / randonnée / pique-nique pour chaque jour |
| Les villes consultées sont perdues à chaque visite | Favoris et journal conservés localement |

### 1.3 Objectifs

1. Fournir une recommandation fiable et compréhensible pour 7 jours.
2. Consommer des API externes publiques, sans clé d'authentification.
3. Offrir une interface française, stable et navigable (Material Design).
4. Respecter le sujet : **Java** pour le code, **XML** pour l'interface, **Android Studio**,
   dépôt **GitHub** avec commits significatifs, **APK** livré.

### 1.4 Périmètre

**Inclus (v1.1)** : recherche de ville, conditions actuelles, prévisions 7 jours,
scores par activité, détail d'une journée, favoris, journal local, actualisation,
gestion des erreurs réseau.

**Exclus** : comptes utilisateurs, synchronisation cloud, notifications push,
paiement, carte interactive, prévisions horaires détaillées, version iOS.

---

## 2. Acteurs

| Acteur | Description | Droits |
|---|---|---|
| Utilisateur | Personne planifiant une activité outdoor | Rechercher une ville, consulter prévisions et scores, gérer ses favoris, alimenter son journal |

Pas de rôles multiples : l'application est volontairement simple et sans authentification.

---

## 3. Besoins fonctionnels

| ID | Fonctionnalité | Critère d'acceptation |
|---|---|---|
| F1 | Choisir une ville | La recherche retourne des villes via l'API de géocodage ; un clic sélectionne la ville et recharge les données |
| F2 | Ville par défaut | Au premier lancement, Paris est sélectionnée automatiquement : l'app est utilisable immédiatement |
| F3 | Conditions actuelles | Température, ressenti, humidité, vent, description météo et AQI sont affichés |
| F4 | Prévisions 7 jours | Une liste affiche pour chaque jour : date, icône, températures, précipitations, vent, meilleure activité et score |
| F5 | Meilleur jour | Le jour ayant le score maximal est mis en évidence dans la liste et annoncé dans l'onglet « Aujourd'hui » |
| F6 | Comparer les activités | L'écran de détail permet de basculer entre course, randonnée et pique-nique ; le score et le conseil se recalculent |
| F7 | Favoris | L'utilisateur peut ajouter, ouvrir et supprimer une ville favorite ; la liste persiste après redémarrage |
| F8 | Journal | L'utilisateur peut ajouter une journée au journal, la consulter et la supprimer ; 50 entrées maximum |
| F9 | Actualisation | Le bouton du toolbar relance le chargement ; les états « chargement » et « erreur » sont visibles |
| F10 | Navigation | Trois onglets (Aujourd'hui / Prévisions / Favoris) + écrans secondaires avec bouton retour |

---

## 4. Règles métier — moteur de score

Le score est calculé par `ScoreEngine.score(activité, jour)` :

1. Température moyenne = `(tempMax + tempMin) / 2`.
2. Plages de confort : course **8–21 °C**, randonnée **13–26 °C**, pique-nique **18–29 °C**.
   Pénalité = écart à la plage × **3,5**.
3. Précipitations : pénalité = `mm × 8` (course/rando, max 45) ou `mm × 14` (pique-nique, max 55).
4. Vent : pénalité = `(vent − 20) × 1,5` si vent > 20 km/h (max 30).
5. UV : pénalité = `(UV − 6) × 4` si UV > 6 (max 20).
6. Qualité de l'air (US AQI) : pénalité = `(AQI − 50) × 0,55` si AQI > 50 (max 40).
7. Score final = `100 − somme des pénalités`, borné entre **0 et 100**.

| Score | Libellé |
|---|---|
| ≥ 75 | Excellent |
| ≥ 50 | Correct |
| < 50 | Déconseillé |

Le conseil affiché (`ScoreEngine.advice`) privilégie dans l'ordre : précipitations,
pollution, vent, UV, puis message général selon le score.

---

## 5. API externes utilisées

| Service | Endpoint | Données consommées |
|---|---|---|
| Géocodage | `geocoding-api.open-meteo.com/v1/search` | nom, pays, région, latitude, longitude, fuseau |
| Prévisions | `api.open-meteo.com/v1/forecast` | current : température, ressenti, humidité, vent, code météo, jour/nuit ; daily : 7 jours de températures, précipitations, vent, UV |
| Qualité de l'air | `air-quality-api.open-meteo.com/v1/air-quality` | AQI actuel + AQI horaire moyen par jour |

Ces API sont **gratuites et sans clé**. La qualité de l'air est facultative : si
l'appel échoue, les prévisions restent affichées avec l'AQI courant.

---

## 6. Besoins non fonctionnels

- **Langue :** interface 100 % française, messages d'erreur en français.
- **Stabilité :** requêtes réseau hors du thread UI (`ExecutorService` + `Handler`),
  timeouts de 15 s, vérification de la connexion, gestion des JSON incomplets,
  états de chargement et d'erreur sans crash.
- **Performance :** 3 endpoints maximum par chargement, parsing `org.json` léger,
  listes en `RecyclerView`.
- **Persistance :** `SharedPreferences` (`meteoscore_preferences`) — ville sélectionnée,
  favoris (JSON), journal (JSON, 50 entrées max).
- **Compatibilité :** minSdk 24 (Android 7.0), targetSdk 36, Java 17.
- **Accessibilité :** libellés, `contentDescription` sur les boutons image, contrastes
  du thème Material, navigation au clavier via les onglets.
- **Sécurité :** HTTPS uniquement, aucune donnée personnelle collectée, aucun compte.

---

## 7. Architecture et organisation du code

```
app/src/main/java/com/montassar/meteoscore/
├── MainActivity.java              navigation, toolbar, chargement partagé
├── data/
│   ├── Place.java                 ville (géocodage)
│   ├── CurrentConditions.java     météo actuelle
│   ├── DayForecast.java           prévision journalière
│   ├── WeatherBundle.java         agrégat envoyé aux fragments
│   ├── JournalEntry.java          entrée du journal
│   ├── ApiCallback.java           callback générique
│   ├── ApiClient.java             HttpURLConnection + JSON + thread UI
│   └── WeatherRepository.java     appels et parsing des 3 API
├── ui/
│   ├── CitySearchActivity.java    recherche de ville
│   ├── DayDetailActivity.java     détail + comparaison + actions
│   ├── JournalActivity.java       journal local
│   ├── TodayFragment.java         onglet Aujourd'hui
│   ├── ForecastFragment.java      onglet Prévisions
│   ├── FavoritesFragment.java     onglet Favoris
│   └── *Adapter.java             4 adaptateurs RecyclerView
└── util/
    ├── ScoreEngine.java           calcul du score (pur, testable)
    ├── WeatherUtils.java          codes WMO, dates, couleurs
    └── PreferencesManager.java    persistance locale
app/src/main/res/layout/           12 fichiers XML de layout
app/src/main/res/values/           colors.xml, strings.xml, themes.xml
app/src/main/res/menu/             menu principal + navigation basse
app/src/test/.../ScoreEngineTest.java   5 tests JUnit
```

Dépendances : AndroidX AppCompat 1.7.1, Material Components 1.13.0,
ConstraintLayout 2.2.1, RecyclerView 1.4.0. Gradle 9.6.0 + Android Gradle Plugin 9.4.1.

---

## 8. Parcours utilisateur typique

1. Lancement → Paris est chargée (ou la dernière ville choisie).
2. Onglet **Aujourd'hui** → température actuelle, AQI, et 3 scores du jour.
3. Clic sur une activité → écran **détail** → conseil, métriques, boutons
   « Ajouter aux favoris » et « Ajouter au journal ».
4. Onglet **Prévisions** → 7 jours, meilleur jour surligné.
5. Icône loupe → recherche « Tunis » → sélection → rechargement.
6. Onglet **Favoris** → ville enregistrée, clic pour revenir à ses prévisions.
7. Icône journal → liste des sorties planifiées, suppression possible.

---

## 9. Stratégie de tests

Tests unitaires JUnit (`./gradlew testDebugUnitTest`), **5 tests, tous verts** :

| Test | Vérification |
|---|---|
| `idealConditionsGiveExcellentScore` | Conditions idéales → score 100 |
| `rainReducesScoreAndHurtsPicnicMoreThanRunning` | La pluie réduit le score, davantage pour le pique-nique |
| `pollutedAirReducesScore` | Un AQI élevé réduit le score |
| `scoreAlwaysStaysBetweenZeroAndHundred` | Valeurs extrêmes → score borné 0–100 |
| `bestDayIndexSelectsTheHighestScore` | Le meilleur jour est bien identifié |

Contrôle manuel recommandé dans l'émulateur : rotation d'écran, perte de réseau,
recherche sans résultat, ajout/suppression de favoris et d'entrées de journal.

---

## 10. Conformité avec le sujet de l'examen

| Critère | Points | Élément correspondant |
|---|---|---|
| Fonctionnalités, navigation, stabilité | 12 | 3 onglets, 4 écrans, API asynchrone, états d'erreur, tests verts |
| GitHub avec commits réguliers | 2 | 10 commits significatifs, dont un commit dédié par couche fonctionnelle |
| Intégration d'au moins une API externe | 2 | 3 endpoints Open-Meteo consommés |
| Pertinence, originalité, innovation | 3 | Score inédit combinant météo + qualité de l'air + activité |

**Total visé : 20/20.**

---

## 11. Livrables

- Dépôt GitHub : https://github.com/montassarchraigui99-ops/MeteoScore
- Code source complet (Java + XML + Gradle) sur la branche `master`
- Historique Git : 10 commits, tags `v1.0` et `v1.1`
- APK fonctionnel : https://github.com/montassarchraigui99-ops/MeteoScore/releases/download/v1.1/app-debug.apk
- Documentation : `README.md`, `Cahier_des_charges.md`
- Commandes : `./gradlew assembleDebug` et `./gradlew testDebugUnitTest`

---

## 12. Planning de réalisation (suivi)

| Phase | Contenu | État |
|---|---|---|
| 1 | Analyse du sujet, choix de l'idée, vérification des API | Terminé |
| 2 | Initialisation du projet Android Studio, thème, icônes | Terminé |
| 3 | Couche réseau et modèle de données | Terminé |
| 4 | Moteur de score et persistance locale | Terminé |
| 5 | Interface (navigation, onglets, recherche, détail, favoris, journal) | Terminé |
| 6 | Tests unitaires, build, APK | Terminé |
| 7 | GitHub, commits, release, renommage MeteoScore | Terminé |
| 8 | Rédaction du cahier des charges | Terminé |

---

*Document rédigé pour aider à la compréhension et à la soutenance du projet.
L'étudiant doit rester capable d'expliquer chaque classe et chaque règle de calcul.*
