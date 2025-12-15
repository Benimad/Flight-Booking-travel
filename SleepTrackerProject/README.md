# Sleep Tracker App - Application de Suivi du Sommeil

## 📱 Description

Application Android de suivi du sommeil développée en Kotlin permettant aux utilisateurs d'améliorer leur hygiène de sommeil en :
- Enregistrant la durée et la qualité du sommeil
- Configurant des rappels personnalisés (coucher, réveil)
- Visualisant des analyses détaillées avec graphiques
- Accédant à des conseils personnalisés sur le sommeil

## 🏗️ Architecture du Projet

### Structure des Packages

```
com.sleep_tracker.app/
├── activities/                 # Activités principales
│   ├── SplashActivity.kt       # Écran de démarrage
│   ├── OnboardingActivity.kt   # Présentation initiale (3 pages)
│   ├── AuthActivity.kt         # Container d'authentification
│   └── MainActivity.kt         # Activité principale avec onglets
├── fragments/                  # Fragments UI
│   ├── DashboardFragment.kt    # Tableau de bord avec graphiques
│   ├── GoalsFragment.kt        # Gestion des objectifs
│   ├── TipsFragment.kt         # Conseils de sommeil
│   ├── AccountFragment.kt      # Paramètres utilisateur
│   └── auth/                   # Fragments d'authentification
│       ├── LoginFragment.kt
│       ├── RegisterFragment.kt
│       └── ForgotPasswordFragment.kt
├── models/                     # Modèles de données
│   ├── SleepSession.kt         # Session de sommeil
│   ├── User.kt                 # Utilisateur
│   ├── Goal.kt                 # Objectifs
│   └── Tip.kt                  # Conseils
├── viewmodels/                 # Logique métier
│   ├── DashboardViewModel.kt
│   ├── GoalsViewModel.kt
│   ├── TipsViewModel.kt
│   ├── AccountViewModel.kt
│   └── AuthViewModel.kt
├── ui/                         # Composants UI
│   ├── adapters/               # Adapters RecyclerView
│   ├── dialogs/                # Dialogs réutilisables
│   └── components/             # Composants custom
├── utils/                      # Utilitaires
│   ├── ChartHelper.kt          # Gestionnaire de graphiques MPAndroidChart
│   ├── WorkManagerHelper.kt    # Gestionnaire de rappels
│   ├── PreferenceManager.kt    # Gestionnaire de préférences
│   └── NotificationHelper.kt   # Gestionnaire de notifications
├── repository/                 # Couche de données
├── database/                   # Base de données Room
└── network/                    # Services réseau
```

## 🛠️ Technologies Utilisées

- **Kotlin** : Langage principal de développement
- **Material Design 3** : Système de design moderne
- **MPAndroidChart** : Visualisation de données avec graphiques
- **WorkManager** : Gestion des rappels en arrière-plan
- **Room** : Base de données locale
- **Hilt** : Injection de dépendances
- **ViewModel & LiveData** : Architecture MVVM
- **Navigation Component** : Navigation entre écrans

## 🎨 Design System

### Palette de Couleurs
- **Dégradé Principal** : #A4D7E1 → #4A90E2 (bleu apaisant)
- **Qualité Excellent** : #7ED321 (vert)
- **Qualité Bon** : #4A90E2 (bleu)
- **Qualité Moyen** : #F5A623 (orange)
- **Qualité Pauvre** : #D0021B (rouge)

### Typographie
- **Titre Principal** : 32sp, Bold
- **Sous-titres** : 24sp, Medium
- **Texte Corps** : 16sp, Regular
- **Texte Secondaire** : 12sp, Regular

### Icônes
- **Lune stylisée** : Icône principale de l'app
- **Oreiller** : Élément thématique sommeil
- **Étoiles** : Indicateurs de qualité
- **Tab Icons** : Dashboard, Goals, Tips, Account

## 📊 Fonctionnalités Principales

### 1. Splash Screen
- Animation de chargement du logo
- Redirection automatique selon le statut utilisateur

### 2. Onboarding (3 pages)
1. **Pourquoi suivre son sommeil** : Bénéfices du suivi
2. **Comment enregistrer** : Automatic/manuel
3. **Rappels & objectifs** : Configuration personnalisée

### 3. Authentification
- **Inscription** : Nom, email, mot de passe, date de naissance (≥18 ans)
- **Connexion** : Email/mot de passe avec validation
- **Mot de passe oublié** : Réinitialisation par email

### 4. Dashboard (Onglet 1)
- **Résumé quotidien** : Durée et qualité dernière nuit
- **Graphique hebdomadaire** : MPAndroidChart BarChart
- **Statistiques KPI** : Moyenne, meilleure/pire nuit
- **Insights personnalisés** : Suggestions automatiques
- **FAB d'ajout** : Session manuelle ou suivi auto

### 5. Goals (Onglet 2)
- **Objectifs durée** : 4h-12h par nuit
- **Objectifs qualité** : 50%-100%
- **Suivi progression** : Barres de progression animées
- **Historique** : Objectifs passés avec statuts

### 6. Tips (Onglet 3)
- **Conseils par catégorie** : Routine, environnement, santé, lifestyle
- **Filtres et recherche** : Par difficulté, favoris, texte
- **Liens externes** : Articles éducatifs (WebView)
- **Partage social** : Partage de conseils

### 7. Account (Onglet 4)
- **Informations utilisateur** : Nom, email, objectif, timezone
- **Préférences** : Notifications, auto-tracking, langue, thème
- **Gestion données** : Export CSV, effacement
- **Sécurité** : Déconnexion, validation 18+

## 🌐 Internationalisation

### Langues Supportées
- **Français** (défaut) : 147 textes
- **Anglais** : Traduction complète
- **Arabe** : Support RTL complet

### Caractéristiques RTL
- Disposition adaptative droite vers gauche
- Icônes et illustrations optimisées
- Test de compatibilité automatique

## 🔔 Système de Rappels

### Types de Rappels
1. **Rappel de coucher** : À l'heure configurée
2. **Rappel de réveil** : Heure de réveil personnalisée
3. **Rappel pré-sommeil** : 30 min avant coucher
4. **Rappel d'inactivité** : Si <6h de sommeil/jour

### Configuration WorkManager
- Planification unique avec réinitialisation automatique
- Contraintes adaptées (batterie, réseau)
- Gestion des cas d'edge (heure déjà passée)

## 📈 Visualisation de Données

### Types de Graphiques
1. **BarChart** : Durée de sommeil hebdomadaire
2. **LineChart** : Évolution score qualité
3. **PieChart** : Répartition des qualites
4. **ProgressBar** : Avancement des objectifs

### Animations
- **Entrée** : fade_in, slide_up, scale_in
- **Interactions** : bounce, pulse, shake
- **Transitions** : slide_in/out, rotation

## 🔐 Sécurité et Optimisation

### Proguard
- Obfuscation du code en release
- Conservation des classes modèles
- Optimisation des APK

### Stockage Sécurisé
- **Preferences** : DataStore pour settings
- **Données sensibles** : EncryptedSharedPreferences
- **Base de données** : Room avec Migration

### Performance
- Architecture MVVM optimisée
- Repository pattern pour données
- Lazy loading des composants

## 📱 Responsive Design

### Adaptations Écran
- **Téléphone** : Layout portrait/landscape
- **Tablette** : sw600dp et plus
- **Mode sombre** : Thème adaptatif Android 12+

### Compatibilité
- **Min SDK** : 24 (Android 7.0)
- **Target SDK** : 34 (Android 14)
- **Testé** : Pixel, Samsung, Xiaomi

## 🚀 Configuration et Déploiement

### Prérequis
- Android Studio Arctic Fox ou supérieur
- JDK 11
- Android SDK 34
- Gradle 8.0+

### Installation
1. Cloner le projet
2. Ouvrir dans Android Studio
3. Synchroniser Gradle
4. Build et déploiement

### Build Release
```bash
./gradlew assembleRelease
```

### Tests
```bash
./gradlew test              # Tests unitaires
./gradlew connectedAndroidTest  # Tests instrumentés
```

## 📄 License

Projet développé pour un cours de développement mobile (2ème année, Module Composant Android M205).

---

**Développé par MiniMax Agent** 🤖