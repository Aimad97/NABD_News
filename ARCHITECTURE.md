# 🏗️ Architecture et Fonctionnement de NABD News

Ce document explique en détail comment fonctionne l'application Android **NABD News**, de son démarrage jusqu'à l'affichage des clusters d'actualités, la gestion hors ligne des favoris, le suivi d'engagement et le mode sombre.

---

## 1. Vue d'ensemble de l'architecture

L'application suit une architecture modulaire organisée autour de quatre couches principales :

```mermaid
flowchart TD
    UI["Couche Présentation (Activities, Adapters, Layouts XML)"]
    REPO["Couche Accès aux Données (NewsRepository, InteractionTracker)"]
    NET["Couche Réseau (Retrofit 2 / OkHttp / ApiService)"]
    LOCAL["Persistance Locale (Room SQLite + SharedPreferences)"]
    API[("Backend FastAPI\nMoroccan News Discovery API\n/api/v1/*")]

    UI --> REPO
    UI --> LOCAL
    REPO --> NET
    NET --> API
```

- **Présentation (`com.example.nabd_news` & `Adapter/`)** : activités Android, menu latéral partagé (`BaseDrawerActivity`), adaptateurs de listes (`ClusterAdapter`, `ArticleAdapter`, `FavoriteAdapter`) et ressources Material 3 (`values/` & `values-night/`).
- **Accès distant (`api/`)** :
  - `ApiClient` configure `OkHttpClient` (avec journalisation HTTP et gestion TLS du serveur) et construit l'instance `Retrofit`.
  - `ApiService` déclare tous les endpoints REST `/api/v1/*`.
  - `NewsRepository` centralise la pagination, le filtrage des valeurs nulles et l'annulation propre des requêtes en cours lors de la destruction d'un écran (`onDestroy()`).
  - `InteractionTracker` envoie en arrière-plan les signaux de lecture destinés au moteur de recommandation.
- **Chargement intelligent d'images (`image/`)** : extension Glide capable d'extraire automatiquement l'image `og:image` de la page web d'un article lorsque l'API ne fournit pas d'URL d'image.
- **Persistance locale (`data/` & `utils/`)** :
  - **SharedPreferences** : `SessionManager` (jeton JWT et e-mail) et `ThemeManager` (préférence Mode clair / Mode sombre).
  - **Room (SQLite)** : `AppDatabase` et `FavoriteDao` pour stocker et consulter les articles favoris hors ligne, exécutés hors du thread UI grâce à `AppExecutors`.

---

## 2. Cycle de démarrage et Authentification

```mermaid
sequenceDiagram
    participant App as NabdApplication
    participant Login as LoginActivity
    participant Session as SessionManager
    participant API as Backend (/api/v1/auth)
    participant Main as MainActivity

    App->>App: ThemeManager.applySavedTheme()
    App->>Login: Lancement (MAIN / LAUNCHER)
    Login->>Session: isLoggedIn() ?
    alt Session déjà enregistrée
        Login->>Main: Redirection immédiate
        Main->>API: GET /api/v1/auth/me (Bearer token)
        alt Token expiré (HTTP 401)
            Main->>Session: clear()
            Main->>Login: Retour à l'écran de connexion
        end
    else Aucune session active
        Login->>API: POST /api/v1/auth/login {email, password}
        API-->>Login: 200 OK {access_token, token_type}
        Login->>Session: saveSession(access_token, email)
        Login->>Main: Intent explicite vers MainActivity
    end
```

1. **Initialisation du thème (`NabdApplication`)** : avant même l'affichage du premier écran, `NabdApplication.onCreate()` appelle `ThemeManager.applySavedTheme()` afin d'appliquer immédiatement le mode clair, le mode sombre ou le thème du système.
2. **Inscription (`RegistreActivity`)** : valide les champs côté client (format e-mail, mot de passe d'au moins 6 caractères, confirmation identique) avec affichage des erreurs sur les `TextInputLayout` (`FieldErrors`), puis appelle `POST /api/v1/auth/register`. Une boîte de dialogue confirme la création du compte.
3. **Connexion et persistance (`LoginActivity` & `SessionManager`)** : appelle `POST /api/v1/auth/login`, récupère le jeton JWT (`access_token`) et le sauvegarde dans `SharedPreferences` (`nabd_session`). Aux lancements suivants, l'utilisateur accède directement au fil d'actualités.
4. **Vérification de validité** : `MainActivity` vérifie le jeton via `GET /api/v1/auth/me`. Si le serveur répond `401 Unauthorized`, la session locale est effacée et l'utilisateur est invité à se reconnecter.

---

## 3. Fil d'événements (Clusters), Filtres et Pagination

Contrairement à un lecteur RSS classique qui affiche des articles isolés, **NABD News** affiche des **événements (clusters)** regroupant plusieurs articles de différents médias marocains traitant du même sujet.

1. **Chargement des thèmes (`GET /api/v1/clusters/topics`)** :
   - `MainActivity` récupère dynamiquement la liste des thèmes disponibles (ex. *Politique*, *Économie*, *Sport*...) et génère des puces filtrantes (`ChipGroup` horizontal) précédées de la puce **Tous**.
   - Sélectionner un thème annule uniquement les requêtes de pages en cours et recharge le fil à partir de la page 1 pour ce thème.
2. **Chargement paginé des clusters (`GET /api/v1/clusters`)** :
   - `NewsRepository.loadClusters()` demande 20 événements par page (`page_size = 20`, `min_articles = 2`, `min_sources = 1`, `days_limit = 15`).
   - Chaque carte (`item_cluster.xml` via `ClusterAdapter`) affiche :
     - L'image 16:9 de l'événement et le badge du thème (`topic_label`)
     - Le titre de l'événement
     - Le résumé généré par l'IA (`ai_summary`)
     - La liste des médias sources (ex. *Hespress · Le360 · Medias24 +2*)
     - Le nombre d'articles regroupés et la date relative (`Dates`)
3. **Défilement infini (`LOAD_AHEAD = 3`)** :
   - Lorsque l'utilisateur fait défiler la liste et qu'il ne reste plus que 3 cartes sous l'écran, la page suivante est chargée automatiquement avec un indicateur en pied de liste (`view_list_footer.xml`).

---

## 4. Détail d'un événement et Détail d'un article

```mermaid
flowchart LR
    Feed["MainActivity\n(Liste des clusters)"] -- "Clic sur un cluster\n(Intent + Cluster Serializable)" --> CD["ClusterDetailActivity\n(Résumé IA + Sources + Articles)"]
    Stats["StatsActivity\n(L'essentiel du jour)"] -- "Clic sur un briefing\n(Intent + cluster_id)" --> CD
    CD -- "Clic sur un article\n(Intent + Article Serializable)" --> AD["ArticleDetailActivity\n(Aperçu + Favori + Source)"]
    AD -- "Voir la source\n(Intent.ACTION_VIEW)" --> Web["Navigateur externe\n(Article original)"]
```

- **`ClusterDetailActivity`** :
  - Affiche immédiatement les informations déjà connues du cluster en en-tête (`view_cluster_header.xml`), pendant que `GET /api/v1/clusters/{cluster_id}` charge le résumé IA complet, les mots-clés (`keywords`) et la liste complète des articles couvrant l'événement.
- **`ArticleDetailActivity`** :
  - Reçoit l'objet `Article` (`Serializable`) via un `Intent` explicite.
  - Affiche l'image, la source, la date et le contenu disponible, avec une barre d'actions fixe en bas d'écran :
    - **Ajouter / Retirer des favoris** (stockage local SQLite via Room).
    - **Voir la source** : ouvre l'article complet sur le site du média d'origine via un `Intent` implicite (`Intent.ACTION_VIEW` géré par `Browser`).

---

## 5. Résolution intelligente des images (`image/`)

Certains articles ou clusters renvoyés par le backend n'ont pas d'image directe (`image_url` absent ou invalide). Le package `image/` résout ce problème de manière transparente avec Glide :

1. `ArticleImages.into(imageView, imageUrl, pageUrl)` enregistre un chargeur personnalisé (`ArticleImageLoader`) dans le registre de Glide.
2. Si `imageUrl` est valide, Glide télécharge et met en cache cette image directement.
3. Sinon, si l'URL de la page de l'article (`pageUrl`) est connue, `PreviewImageFinder` récupère l'en-tête HTML de la page source et extrait la métadonnée OpenGraph (`<meta property="og:image" content="...">`).
4. En attendant le chargement ou en cas d'échec réseau, le vecteur adaptatif `placeholder_article.xml` est affiché.

---

## 6. Favoris hors ligne avec Room / SQLite (`data/`)

Les articles enregistrés restent accessibles même sans connexion Internet :

- **Entité `FavoriteArticle`** : table SQLite `favorite_articles` stockant l'identifiant de l'article, le titre, la description, le contenu, l'URL de l'image, la date de publication, la source, l'URL web et l'horodatage d'ajout (`savedAt`).
- **DAO `FavoriteDao`** : expose `insert()` (avec stratégie `REPLACE`), `deleteById()`, `getAll()` (triés du plus récent au plus ancien) et `isFavorite()`.
- **Exécution asynchrone (`AppExecutors`)** : toutes les requêtes SQLite s'exécutent sur un thread dédié (`diskIO`), puis publient leur résultat sur le thread principal (`mainThread`) pour ne jamais bloquer l'interface.
- **Écrans liés** :
  - `ArticleDetailActivity` permet d'ajouter ou retirer un favori (avec boîte de dialogue de confirmation avant suppression).
  - `FavoritesActivity` liste tous les articles sauvegardés (clic simple pour lire, appui long pour supprimer avec confirmation).
  - `ProfileActivity` affiche en temps réel le nombre total d'articles enregistrés.

---

## 7. Suivi d'engagement et Recommandation (`InteractionTracker`)

Pour alimenter le système de recommandation personnalisé du backend sans perturber la lecture, `InteractionTracker` envoie en arrière-plan (avec l'en-tête `Authorization: Bearer <token>`) :

| Action utilisateur | Méthode appelée | Endpoint backend | Règle appliquée |
|--------------------|-----------------|------------------|-----------------|
| Ouverture d'un cluster | `clusterOpened(clusterId)` | `POST /api/v1/interactions/click` (`click`) | Envoyé au clic dans le fil |
| Ouverture d'un média source | `sourceVisited(clusterId)` | `POST /api/v1/interactions/click` (`visit_source`) | Envoyé lors de l'ouverture du lien externe |
| Lecture d'un cluster | `clusterRead(clusterId, seconds)` | `POST /api/v1/interactions/read` | Temps mesuré entre `onResume()` et `onPause()`, envoyé uniquement si **≥ 3 secondes** |
| Défilement du fil | `feedSeen(lowestCard)` | `POST /api/v1/interactions/visibility` | Envoie l'indice maximal de carte atteinte lorsque le défilement s'arrête |

Toutes ces requêtes sont *fire-and-forget* : en cas d'absence de réseau, l'erreur est ignorée silencieusement afin de ne jamais gêner l'utilisateur.

---

## 8. Statistiques (`StatsActivity`)

Accessible depuis le menu latéral, `StatsActivity` combine deux appels API successifs :

1. **`GET /api/v1/stats`** : affiche dans trois cartes en haut d'écran le nombre total d'**articles analysés**, d'**événements (clusters)** et de **sources**.
2. **`GET /api/v1/stats/sidebar`** : construit dynamiquement quatre sections :
   - **L'essentiel** : résumés courts cliquables qui ouvrent directement `ClusterDetailActivity` sur l'événement correspondant.
   - **Thèmes les plus couverts** : barres de progression proportionnelles (`LinearProgressIndicator`) indiquant le volume par catégorie.
   - **Langues des articles** : répartition en pourcentage entre Français, Anglais et Arabe.
   - **Médias** : liste des sources actives avec leur nombre d'articles et leur titre phare cliquable dans le navigateur.

---

## 9. Navigation partagée et Mode sombre (`BaseDrawerActivity` & `ThemeManager`)

- **Navigation unifiée (`BaseDrawerActivity`)** :
  - Fournit à `MainActivity`, `StatsActivity`, `FavoritesActivity` et `ProfileActivity` la même barre supérieure (`view_toolbar.xml`) avec le bouton **Accueil** centré et le tiroir latéral (`NavigationView`).
  - Intercepte le bouton Retour (`OnBackPressedCallback`) pour refermer d'abord le menu latéral s'il est ouvert.
  - Gère la déconnexion (`SessionManager.clear()` + retour à `LoginActivity` en vidant la pile d'activités).
- **Mode sombre (`ThemeManager` & `values-night/`)** :
  - Les styles (`styles.xml`), sélecteurs (`res/color/*.xml`) et mises en page utilisent des jetons de couleur sémantiques (`nabd_background`, `nabd_surface`, `nabd_text_primary`, `nabd_text_secondary`, `nabd_divider`, `nabd_primary`, `nabd_secondary`).
  - En mode sombre (`res/values-night/colors.xml`), l'arrière-plan passe en `#121212`, les cartes et le menu latéral en `#1E1E1E`, et les couleurs identitaires rouge/vert sont éclaircies (`#E54B50` / `#34A86A`) pour garantir un contraste de lecture optimal.
  - L'utilisateur peut basculer à tout moment via l'interrupteur **Mode sombre** dans `ProfileActivity` ; son choix est persisté dans `SharedPreferences` (`nabd_theme`).
