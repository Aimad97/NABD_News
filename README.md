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

- [x] **Authentification locale** : inscription et connexion (nom d'utilisateur ou e-mail) sur une base SQLite (Room), mots de passe hachés avec bcrypt
- [x] **Déconnexion** depuis le menu latéral
- [x] **Session persistante** : l'utilisateur reste connecté entre deux lancements (`SharedPreferences`)
- [x] **Fil d'actualités** : liste des articles chargée depuis le backend (`ListView` + adaptateur personnalisé)
- [x] **Images des articles** avec Glide : l'API ne fournit pas d'image, elle est donc lue dans la page de l'article (balise `og:image`), avec une image de remplacement si elle est absente ou invalide
- [x] **Gestion des états** : chargement, liste vide, erreur réseau avec bouton « Réessayer »
- [x] **Détail d'un article** : navigation par Intent explicite avec transmission d'un objet `Serializable`
- [x] **Favoris hors ligne (CRUD local)** : ajout / consultation / suppression d'articles favoris avec Room (SQLite), boîte de dialogue de confirmation avant suppression
- [x] **Navigation** : bouton « Accueil » au centre de la barre, menu latéral (Accueil, Favoris, Profil) et menu d'options (Favoris)
- [x] **Article source** ouvert dans le navigateur (Intent implicite)
- [ ] Partage d'un article
- [ ] Recommandation personnalisée des articles

## 🛠️ Stack technique

| Catégorie | Technologies |
|-----------|--------------|
| Langage | Java 11 |
| Plateforme | Android SDK — `minSdk 26`, `targetSdk 37` |
| Interface | XML Layouts, Material Components, ConstraintLayout |
| Réseau | Retrofit 2, Gson, OkHttp 5 (+ Logging Interceptor) |
| Images | Glide 4.16 |
| Persistance locale | SharedPreferences (session), Room 2.8 / SQLite (comptes et favoris) |
| Sécurité | bcrypt (`at.favre.lib:bcrypt`) |
| Tests | JUnit 4, Espresso |
| Build | Gradle (Kotlin DSL), Version Catalog (`libs.versions.toml`) |
| Backend | [Moroccan-News-Insight-Backend](https://github.com/badrchoukri/Moroccan-News-Insight-Backend) (API REST) |

## 📂 Structure du projet

```
app/src/main/
├── java/com/example/nabd_news/
│   ├── LoginActivity.java          # Écran de connexion (point d'entrée)
│   ├── RegistreActivity.java       # Écran d'inscription
│   ├── BaseDrawerActivity.java     # Menu latéral, bouton Accueil, déconnexion
│   ├── MainActivity.java           # Fil d'actualités
│   ├── FavoritesActivity.java      # Liste des favoris (Room)
│   ├── ProfileActivity.java        # Profil
│   ├── ArticleDetailActivity.java  # Détail d'un article (+ ajout/retrait des favoris)
│   ├── Adapter/                    # Adaptateurs des ListView (articles, favoris)
│   ├── api/                        # ApiClient, ApiService (Retrofit), NewsRepository
│   ├── data/                       # Room : comptes, favoris, AppDatabase ; AuthRepository
│   ├── image/                      # Recherche et affichage de l'image d'un article
│   ├── model/                      # Article, ArticleListResponse
│   └── utils/                      # AppExecutors, SessionManager, PasswordHasher, FieldErrors
└── res/
    ├── layout/                     # Écrans, carte d'article, barre du haut, en-tête du menu
    └── menu/                       # menu_main (options), menu_drawer (menu latéral)
```

## 🔌 API utilisée

| Méthode | Endpoint | Description |
|---------|----------|-------------|
| `GET` | `/api/v1/articles?page=&page_size=` | Liste paginée des articles (`{ meta, articles }`) |

Cette API ne demande pas de clé.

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
3. **Configurer l'URL du backend** dans `app/src/main/java/com/example/nabd_news/api/ApiClient.java` :
   ```java
   private static final String BASE_URL = "http://10.0.2.2:5000/";
   ```
   - Émulateur → serveur sur votre machine : `http://10.0.2.2:<port>/`
   - Appareil physique sur le même Wi-Fi : `http://<IP-locale-du-PC>:<port>/`
   - Backend déployé : `https://<votre-app>.onrender.com/`
4. **Lancer l'application** avec ▶️ *Run 'app'*.

## 🧪 Tests

| Tests | Dossier | Commande |
|-------|---------|----------|
| Locaux (mots de passe, fil d'actualités, recherche d'image) | `app/src/test` | `./gradlew testDebugUnitTest` |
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
