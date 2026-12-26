<div align="center">

<img src="app/src/main/res/drawable/logo_nabd.jpg" alt="Logo NABD" width="140"/>

# NABD News

**Plateforme intelligente d'agrégation et de recommandation d'actualités**

![Android](https://img.shields.io/badge/Android-API%2026%2B-3DDC84?logo=android&logoColor=white)
![Java](https://img.shields.io/badge/Java-11-ED8B00?logo=openjdk&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-Kotlin%20DSL-02303A?logo=gradle&logoColor=white)
![Retrofit](https://img.shields.io/badge/Retrofit-2.9-48B983)
![Statut](https://img.shields.io/badge/statut-en%20développement-orange)

</div>

---

## 📖 À propos

**NABD** (« pulsation » en arabe) est une application mobile Android qui rassemble en un seul endroit les actualités issues de différentes sources marocaines, afin de prendre le pouls de l'information en temps réel. L'objectif à terme est de proposer à chaque utilisateur un fil d'actualités personnalisé grâce à un système de recommandation.

Projet réalisé dans le cadre du module **Développement Mobile** — 4ᵉ année Ingénierie Informatique et Réseaux (4IIR), **EMSI**.

## ✨ Fonctionnalités

- [x] **Authentification** : inscription et connexion via une API REST (JWT)
- [x] **Déconnexion** depuis le menu latéral
- [x] **Session persistante** : l'utilisateur reste connecté entre deux lancements (`SharedPreferences`)
- [x] **Fil d'événements** : les articles sont regroupés en clusters (image, thème, résumé IA, sources), avec filtres par thème et chargement page par page
- [x] **Détail d'un événement** : résumé complet, mots-clés, sources et articles liés
- [x] **Statistiques** : totaux, essentiel du jour, thèmes, langues et médias
- [x] **Images des articles** avec Glide : celle de l'API, sinon celle de la page de l'article (balise `og:image`), sinon une image de remplacement
- [x] **Gestion des états** : chargement, liste vide, erreur réseau avec bouton « Réessayer »
- [x] **Détail d'un article** : navigation par Intent explicite avec transmission d'un objet `Serializable`
- [x] **Favoris hors ligne (CRUD local)** : ajout / consultation / suppression d'articles favoris avec Room (SQLite), boîte de dialogue de confirmation avant suppression
- [x] **Navigation** : bouton « Accueil » au centre de la barre, menu latéral (Accueil, Statistiques, Favoris, Profil) et menu d'options (Favoris)
- [x] **Article source** ouvert dans le navigateur (Intent implicite)
- [x] **Mode sombre (Dark Mode)** : adaptation automatique au thème système (`DayNight`) + interrupteur persistant dans l'écran Profil
- [x] **Suivi de lecture pour la recommandation** : envoi en arrière-plan des clics, du temps de lecture (≥ 3 s) et de la profondeur de défilement (`/api/v1/interactions/*`)
- [ ] Partage d'un article

## 🛠️ Stack technique

| Catégorie | Technologies |
|-----------|--------------|
| Langage | Java 11 |
| Plateforme | Android SDK — `minSdk 26`, `targetSdk 37` |
| Interface | XML Layouts, Material 3 Components (clair & sombre), ConstraintLayout |
| Réseau | Retrofit 2, Gson, OkHttp 5 (+ Logging Interceptor) |
| Images | Glide 4.16 (+ `ModelLoader` personnalisé pour extraction `og:image`) |
| Persistance locale | SharedPreferences (session JWT & thème), Room 2.8 / SQLite (favoris) |
| Tests | JUnit 4, Espresso |
| Build | Gradle (Kotlin DSL), Version Catalog (`libs.versions.toml`) |
| Backend | [Moroccan-News-Insight-Backend](https://github.com/badrchoukri/Moroccan-News-Insight-Backend) (API REST) |

## 📂 Structure du projet

```
app/src/main/
├── java/com/example/nabd_news/
│   ├── NabdApplication.java        # Initialisation globale (application du thème clair/sombre sauvegardé)
│   ├── LoginActivity.java          # Écran de connexion (point d'entrée)
│   ├── RegistreActivity.java       # Écran d'inscription
│   ├── BaseDrawerActivity.java     # Menu latéral, bouton Accueil, déconnexion
│   ├── MainActivity.java           # Fil d'événements (clusters), filtres par thème et pagination
│   ├── ClusterDetailActivity.java  # Détail d'un événement et ses articles
│   ├── StatsActivity.java          # Statistiques et tendances
│   ├── FavoritesActivity.java      # Liste des favoris hors ligne (Room)
│   ├── ProfileActivity.java        # Profil utilisateur, compteur de favoris et switch Mode sombre
│   ├── ArticleDetailActivity.java  # Détail d'un article (+ ajout/retrait des favoris)
│   ├── Adapter/                    # Adaptateurs des ListView (clusters, articles, favoris)
│   ├── api/                        # ApiClient, ApiService (Retrofit), NewsRepository, InteractionTracker
│   ├── data/                       # Room : AppDatabase, FavoriteArticle, FavoriteDao, ArticleMapper
│   ├── image/                      # ArticleImages, ArticleImageLoader, PreviewImageFinder (og:image)
│   ├── model/                      # Schémas JSON de l'API
│   └── utils/                      # AppExecutors, SessionManager, ThemeManager, FieldErrors, Dates, Browser
└── res/
    ├── color/                      # Sélecteurs d'états (chips, champs, menu latéral, badges)
    ├── drawable/                   # Icônes vectorielles, logo et image de remplacement
    ├── layout/                     # Écrans, cartes (cluster, article, stat), barre du haut, menu
    ├── menu/                       # menu_main (options), menu_drawer (menu latéral)
    ├── values/                     # Couleurs (clair), textes, styles Material 3 et thèmes
    └── values-night/               # Palette et thème du Mode sombre
```

> 📘 Pour une explication détaillée de l'architecture interne, des flux de données et du fonctionnement de chaque écran, consultez **[ARCHITECTURE.md](ARCHITECTURE.md)**.

## 🔌 API utilisée

| Méthode | Endpoint | Description |
|---------|----------|-------------|
| `POST` | `/api/v1/auth/register` | Création d'un compte |
| `POST` | `/api/v1/auth/login` | Connexion — retourne `{ access_token, token_type }` |
| `GET` | `/api/v1/auth/me` | Vérifie que la session est encore valable |
| `GET` | `/api/v1/clusters?page=&page_size=&min_articles=&min_sources=&days_limit=&topic=` | Événements, page par page |
| `GET` | `/api/v1/clusters/{cluster_id}` | Détail d'un événement et ses articles |
| `GET` | `/api/v1/clusters/topics` | Thèmes des filtres |
| `GET` | `/api/v1/stats`, `/api/v1/stats/sidebar` | Statistiques |
| `POST` | `/api/v1/interactions/click`, `/read`, `/visibility` | Lectures de l'utilisateur connecté, pour les recommandations |

Cette API ne demande pas de clé. Documentation : `https://68.221.174.36/docs`.

## 🚀 Installation et lancement

### Prérequis

- [Android Studio](https://developer.android.com/studio) (version récente)
- JDK 11 ou supérieur
- Un émulateur ou un appareil Android (Android 8.0 / API 26 minimum)
- Le [backend](https://github.com/badrchoukri/Moroccan-News-Insight-Backend) lancé en local ou déployé

### Étapes

1. **Cloner le dépôt**
   ```bash
   git clone https://github.com/Aimad97/NABD_News.git
   ```
2. **Ouvrir le projet** dans Android Studio et laisser Gradle synchroniser les dépendances.
3. **Vérifier l'URL du backend** dans `app/src/main/java/com/example/nabd_news/api/ApiClient.java` :
   - Par défaut, l'application pointe déjà vers le backend déployé (`https://68.221.174.36/`).
   - Pour utiliser un serveur local ou une autre instance :
     - Émulateur → serveur sur votre machine : `http://10.0.2.2:<port>/`
     - Appareil physique sur le même Wi-Fi : `http://<IP-locale-du-PC>:<port>/`
     - Backend déployé avec domaine : `https://<votre-domaine>/`
4. **Lancer l'application** avec ▶️ *Run 'app'*.

## 🧪 Tests

| Tests | Dossier | Commande |
|-------|---------|----------|
| Locaux (fil d'actualités, recherche d'image) | `app/src/test` | `./gradlew testDebugUnitTest` |
| Sur appareil (SQLite, inscription, connexion, déconnexion, navigation, images) | `app/src/androidTest` | `./gradlew connectedDebugAndroidTest` |

Dans Android Studio : clic droit sur le dossier → *Run tests*. Les tests sur appareil ferment la session en cours :
utilisez un émulateur. Par défaut, Gradle désinstalle l'application (et ses données) après ces tests ; une option de
`gradle.properties` l'en empêche.

## 👥 Équipe

| Membre | GitHub |
|--------|--------|
| **CHOUKRI Badr** | [@badrchoukri](https://github.com/badrchoukri) |
| **AMIRI Yasser** | [@yasseramiri12](https://github.com/yasseramiri12) |
| **KHATIM Wassim** | — |
| **ABERIANE Aimad** | [@Aimad97](https://github.com/Aimad97) |

**Encadrement :** EMSI — Module Développement Mobile (Android Studio), 4IIR, Semestre 7.

## 📄 Licence

Projet académique réalisé à des fins pédagogiques.
