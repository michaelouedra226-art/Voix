# 🎙️ Vox Gemini - Synthèse Vocale Hyper-Réaliste

**Vox Gemini** est une application Android native haut de gamme permettant de réaliser une synthèse vocale hyper-réaliste en s'appuyant sur la toute nouvelle API **Gemini 3.1 Flash TTS Preview**. 

Avec son design épuré et sophistiqué inspiré du *glassmorphism* à la Apple, l'application propose une interface futuriste tout en garantissant des performances optimales et une sécurité maximale pour le stockage de vos clés API.

---

## ✨ Fonctionnalités Principales

### 🔑 1. Sécurité Avancée des Clés API
*   **Chiffrement à l'état de l'art** : Votre clé API Google Gemini est chiffrée de bout en bout grâce à un gestionnaire cryptographique (`CryptoManager`) s'appuyant sur le **Keystore Android** avec l'algorithme de chiffrement **AES-GCM (256-bit)**.
*   **Écran d'onboarding dédié** : Si aucune clé n'est configurée au démarrage, un écran d'accueil immersif vous guide pour saisir votre clé de manière sécurisée.
*   **Gestion dynamique** : Possibilité de révoquer, modifier ou supprimer la clé à tout moment depuis les paramètres de l'application.

### 🎭 2. Personnalisation Vocale Haute Fidélité
*   **Catalogue de 30 Voix Préconstruites** : Sélectionnez votre narrateur idéal parmi un éventail de 30 voix aux styles distincts (Chaleureux, Robotique, Éducatif, Narratif, etc.) classées par genre (Féminin, Masculin, Neutre).
*   **Ajustements Précis** :
    *   **Pitch (Hauteur)** : Ajustez la tonalité de la voix de -20.0 Hz à +20.0 Hz.
    *   **Speed (Vitesse)** : Ajustez le débit d'élocution de 0.25x à 4.0x.
*   **Styles d'Élocution Personnalisés** : Saisissez un style d'élocution en texte libre (ex: *"Parle avec enthousiasme et de manière théâtrale"*, *"Chuchote doucement"*...) pour influencer directement le ton de la voix générée.

### 📝 3. Éditeur de Texte Intelligent
*   **Insertion Facile de Balises** : Des boutons d'action rapide permettent d'insérer des pauses de silence structurées au format API Gemini :
    *   `[pause: short]` (0.5 secondes)
    *   `[pause: medium]` (1.5 secondes)
    *   `[pause: long]` (3.0 secondes)
*   **Indicateurs de limites** : Compteur de caractères en temps réel pour optimiser vos requêtes.

### 📚 4. Bibliothèque & Historique Local
*   **Persistance Locale Sécurisée** : Sauvegarde automatique de vos générations dans une base de données locale **Room** (SQLite).
*   **Lecteur Audio Intégré** : Écoutez vos fichiers audios directement depuis la bibliothèque avec un lecteur interactif affichant la barre de progression en temps réel, l'écoulement des millisecondes et un contrôle de pause/relecture.
*   **Export Direct (Scoped Storage)** : Exportez vos fichiers audio générés au format `.wav` directement dans votre dossier public **Downloads (Téléchargements)** pour une utilisation externe.
*   **Gestion Intuitive** : Tri automatique par date décroissante, copie rapide du texte source d'un élément d'historique et suppression d'un élément individuel par double-clic sécurisé ou via le bouton d'action.

---

## 🛠️ Architecture Technique

L'application a été développée en respectant les meilleures pratiques modernes d'Android :
*   **Interface Utilisateur** : Écrite entièrement avec **Jetpack Compose** et respectant la charte graphique Material Design 3.
*   **Architecture logicielle** : **MVVM (Model-View-ViewModel)** avec gestion d'état unidirectionnelle via `StateFlow` et cycle de vie.
*   **Base de Données** : **Room Database** pour stocker l'historique de génération et les métadonnées (chemin du fichier, voix, hauteur, vitesse, date).
*   **Réseau** : Client **Retrofit / OkHttp** avec convertisseur **Moshi** pour dialoguer avec l'API Gemini TTS de Google.
*   **Chiffrement** : Utilisation du **Keystore Android (AES/GCM/NoPadding)** pour sécuriser la clé API.

---

## 🚀 Comment compiler et générer l'APK

Pour installer et tester l'application sur votre propre appareil Android, vous pouvez générer l'APK en suivant ces étapes.

### 📋 Prérequis
*   **Java Development Kit (JDK)** : Version 17 ou ultérieure installée.
*   **Android SDK** : Assurez-vous d'avoir configuré l'environnement de développement Android.

### 🔑 Configuration de la Signature (Mode Release)
Le fichier `app/build.gradle.kts` est préconfiguré pour lire les clés de signature de production à l'aide de variables d'environnement.

Pour configurer votre propre keystore de signature, vous pouvez choisir l'une des deux méthodes suivantes :

#### Option A : Via variables d'environnement (Recommandé)
Définissez les variables suivantes dans votre terminal avant de lancer la compilation :
```bash
export KEYSTORE_PATH="/chemin/vers/votre/vox-gemini-keystore.jks"
export STORE_PASSWORD="votre_mot_de_passe_keystore"
export KEY_PASSWORD="votre_mot_de_passe_cle"
```

#### Option B : Via le fichier `gradle.properties`
Ajoutez les lignes suivantes à votre fichier `gradle.properties` (à la racine du projet ou dans votre dossier utilisateur `~/.gradle/gradle.properties`) :
```properties
KEYSTORE_PATH=/chemin/vers/votre/vox-gemini-keystore.jks
STORE_PASSWORD=votre_mot_de_passe_keystore
KEY_PASSWORD=votre_mot_de_passe_cle
```

### 🔨 Commandes de compilation

Ouvrez un terminal à la racine du projet et exécutez l'une des commandes suivantes :

1.  **Générer l'APK de Débogage (Debug)** (Recommandé pour tester rapidement sans configuration de signature de production) :
    ```bash
    ./gradlew assembleDebug
    ```
    *Le fichier APK généré se trouvera dans :* `app/build/outputs/apk/debug/app-debug.apk`

2.  **Générer l'APK de Production Signé (Release)** :
    ```bash
    ./gradlew assembleRelease
    ```
    *Le fichier APK signé se trouvera dans :* `app/build/outputs/apk/release/app-release.apk`

3.  **Générer l'Android App Bundle (AAB)** (pour publication sur le Google Play Store) :
    ```bash
    ./gradlew bundleRelease
    ```
    *Le fichier AAB généré se trouvera dans :* `app/build/outputs/bundle/release/app-release.aab`

---

## 🎭 Catalogue des Voix Préconstruites inclues

Voici la liste complète des 30 personnages intégrés dans l'interface pour personnaliser la voix générée :

| Nom de la Voix | Genre | Style / Tonalité | Description |
| :--- | :--- | :--- | :--- |
| **Puck** | Masculine | Chaleureux & Amical | Idéal pour les podcasts et les narrations quotidiennes. |
| **Charon** | Masculine | Grave & Profond | Parfait pour les drames, les voix-off de films ou les histoires d'épouvante. |
| **Kore** | Féminine | Doux & Posé | Une voix calme et réconfortante pour la méditation ou la relaxation. |
| **Fenrir** | Masculine | Rugueux & Puissant | Style robuste pour les personnages d'action ou de jeux de rôle. |
| **Aoede** | Féminine | Mélodieux & Expressif | Idéal pour conter des histoires d'enfants ou de la poésie. |
| **Hermes** | Masculine | Rapide & Dynamique | Énergique et enjoué, parfait pour les annonces publicitaires. |
| **Hestia** | Féminine | Maternel & Bienveillant | Rassurant et chaleureux, idéal pour l'assistance vocale de maison. |
| **Orpheus** | Masculine | Poétique & Inspirant | Ton lyrique et posé pour les citations et les présentations artistiques. |
| **Tethys** | Féminine | Clair & Professionnel | Voix de type reportage ou présentatrice de journal télévisé. |
| **Helios** | Masculine | Éclatant & Sûr | Parfait pour le e-learning, les tutoriels et les explications techniques. |
| **Selene** | Féminine | Mystérieux & Éthéré | Une tonalité de rêve ou de fantaisie. |
| **Erebus** | Masculine | Sombre & Intrigant | Voix de conspiration ou de narration de thrillers. |
| **Iris** | Féminine | Joyeux & Pétillant | Excellente élocution pour les tutoriels de jeunesse ou divertissements. |
| **Zephyr** | Neutre | Fluide & Léger | Une voix neutre, douce et apaisante comme une brise. |
| **Boreas** | Masculine | Froid & Autoritaire | Convient pour les lectures de documents officiels ou de science-fiction. |
| **Nyx** | Féminine | Sombre & Velouté | Une voix de nuit enveloppante pour les récits nocturnes. |
| **Castor** | Masculine | Équilibré & Standard | Voix tout-terrain pour les articles de blog audio. |
| **Pollux** | Masculine | Robuste & Jovial | Voix dynamique de conteur de taverne ou de récits épiques. |
| **Athena** | Féminine | Érudit & Captivant | Ton magistral et intelligent, idéal pour les documentaires historiques. |
| **Ares** | Masculine | Combatif & Direct | Style énergique et percutant pour le sport ou l'entraînement. |
| **Artemis** | Féminine | Aventurier & Précis | Idéal pour les récits d'exploration et de plein air. |
| **Apollo** | Masculine | Inspirant & Lumineux | Ton enthousiaste de guide spirituel ou de coach de vie. |
| **Demeter** | Féminine | Naturel & Terre-à-terre | Ton humble et rassurant, idéal pour les documentaires animaliers. |
| **Hephaestus**| Masculine | Industriel & Rugueux | Style artisanal ou d'atelier pour les récits techniques de fabrication. |
| **Aphrodite** | Féminine | Séducteur & Doux | Voix suave et intime pour la poésie romantique. |
| **Poseidon** | Masculine | Majestueux & Tempétueux | Idéal pour la lecture de récits mythologiques ou de récits marins. |
| **Hera** | Féminine | Royal & Distingué | Tonalité noble et posée pour des présentations de luxe. |
| **Janus** | Neutre | Dualiste & Moderne | Style technologique équilibré, parfait pour les assistants IA. |
| **Chronos** | Masculine | Ancien & Sclérosé | Idéal pour simuler un grand-père ou un sage très âgé racontant des légendes. |
| **Gaia** | Féminine | Ancestral & Riche | Idéal pour la voix de la Terre mère, enveloppante et résonante. |

---

## 🔒 Confidentialité & Sécurité
Toutes les générations audio sont traitées et stockées **uniquement en local** dans l'espace de stockage privé de votre application Android (`context.filesDir`). Aucune donnée, aucun texte saisi ni clé API ne quitte votre téléphone à l'exception de la requête directe HTTPS et sécurisée (TLS/SSL) envoyée à l'API officielle de Google Generative Language.

---

Développé avec passion pour l'écosystème Android avec **Google Gemini**. 🚀
