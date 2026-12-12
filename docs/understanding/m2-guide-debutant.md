# Guide du M2 pour quelqu'un qui ne connaît ni Kotlin ni Jetpack

Ce guide explique le code ajouté pour le M2 (PR #24 à #29) en partant de zéro. Il est fait pour la soutenance : comprendre chaque fichier, savoir le modifier en direct, et répondre aux questions du prof.

Comparaisons avec C# partout où c'est possible.

---

## 1. Ce que fait le M2, en une phrase par exigence

| Exigence du prof | Ce que fait l'app | Fichier principal |
|---|---|---|
| Couche distante (Retrofit) | Télécharge le fichier JSON d'une langue depuis GitHub | `core/network/.../ContentApi.kt` |
| Synchro hors ligne (WorkManager + Room) | Une fois par jour, en arrière-plan, télécharge les packs et les range dans la base Room. Les écrans lisent toujours Room. | `app/.../sync/ContentSyncWorker.kt` |
| Une permission à l'exécution | Demande l'autorisation d'afficher des notifications, depuis Réglages, pour un rappel quotidien | `feature/settings/.../NotificationPermissionCard.kt` |
| Images réseau (Coil) | Affiche une image de couverture à côté de chaque texte dans la Bibliothèque | `feature/reading/.../library/TextCover.kt` |

## 2. Le chemin des données

```
 GitHub (fichiers statiques)                        Téléphone
 ─────────────────────────                          ─────────────────────────────────────────
 packs/ro-RO.json  ──Retrofit──►  ContentSyncWorker ──écrit──►  Room (table downloaded_pack)
 covers/park.png                  (WorkManager,                       │
        │                          1×/jour, en wifi)                  │ lit
        │                                                             ▼
        │                                        DownloadedPacks : lit les packs de Room
        │                                                             │
        │                                                             ▼
        └──────────────Coil─────────────────────────────►  Écrans (Bibliothèque, Lecteur…)
```

Idée clé, **offline first** : les écrans ne parlent **jamais** au réseau. Ils lisent la base de données locale (Room), qui est **la seule source** de contenu. Le réseau sert seulement à remplir cette base, en arrière-plan. Résultat : sans réseau, l'app marche pareil avec le contenu déjà téléchargé. L'APK ne contient aucun texte : avant le premier téléchargement, la Bibliothèque affiche « connectez-vous au wifi ».

## 3. Les notions de Kotlin à connaître pour lire ce code

| Kotlin | Ce que ça veut dire | Équivalent C# |
|---|---|---|
| `val x = 3` | Variable qu'on ne peut pas réassigner | `readonly` / `var` sans réassignation |
| `var x = 3` | Variable modifiable | `var x = 3;` |
| `String?` | Peut valoir `null` | `string?` |
| `fun f(a: Int): String` | Fonction | `string F(int a)` |
| `class A(private val b: B)` | Classe dont le constructeur prend `b` et le garde en champ | constructeur principal C# 12 : `class A(B b)` |
| `object Foo` | Classe à une seule instance, créée automatiquement | `static class Foo` |
| `companion object { const val X = 1 }` | Membres « statiques » d'une classe | `public const int X = 1;` |
| `suspend fun` | Fonction qui peut attendre (réseau, base) sans bloquer | `async Task<T>` |
| `Flow<T>` | Suite de valeurs dans le temps : une nouvelle valeur arrive à chaque changement | `IObservable<T>` (Rx) |
| `@Quelquechose` | Annotation, lue par une bibliothèque | Attribut `[Quelquechose]` |
| `listOf(1, 2)` / `mutableListOf()` | Liste non modifiable / modifiable | `new[] {1, 2}` / `new List<int>()` |
| `x?.let { … }` | Exécute le bloc seulement si `x` n'est pas null | `if (x != null) { … }` |
| `when (x) { … }` | `switch` amélioré | `switch` expression |
| `"Bonjour $nom"` | Texte avec variable | `$"Bonjour {nom}"` |

## 4. Les briques Jetpack (Android) utilisées

| Brique | À quoi elle sert | Équivalent dans le monde .NET |
|---|---|---|
| **Hilt** | Injection de dépendances : on déclare comment créer un objet une fois, Hilt le donne à qui en a besoin | `services.AddSingleton<…>()` d'ASP.NET Core |
| **Room** | Base SQLite avec des classes Kotlin (`@Entity` = table, `@Dao` = requêtes) | Entity Framework sur SQLite |
| **Retrofit** | Écrire une interface, Retrofit fait les appels HTTP | Refit |
| **WorkManager** | Lancer un travail en arrière-plan, même si l'app est fermée, avec des conditions (réseau…) et des réessais | Hangfire / un `BackgroundService` avec reprise |
| **Compose** | Construire l'écran avec des fonctions `@Composable` | Blazor / MAUI en C# pur |
| **Coil** | Charger une image depuis une URL dans Compose, avec cache | `<Image Source="https://…">` en MAUI |

## 5. Fichier par fichier

### Retrofit (PR #24)

**`core/network/.../ContentApi.kt`**, l'interface :

```kotlin
@GET("packs/{languageCode}.json")
suspend fun downloadPack(@Path("languageCode") languageCode: String): String
```

- `@GET(...)` : l'adresse appelée, ajoutée à l'adresse de base. `{languageCode}` est remplacé par le paramètre marqué `@Path`.
- On n'écrit **aucune classe** qui implémente cette interface : Retrofit la crée.
- Le résultat est le texte JSON brut (`String`) : l'app a déjà un lecteur de JSON (`ContentPackParser`), on le réutilise.

**`app/.../di/NetworkModule.kt`** construit Retrofit avec l'adresse de base `CONTENT_BASE_URL`, et le donne à Hilt.

**Pourquoi GitHub et pas un vrai serveur ?** Le dépôt de contenu est public, ses fichiers sont accessibles par une URL. Pas de serveur à lancer, à payer ou à garder allumé pour la démo. C'est un « serveur de fichiers statiques ».

### WorkManager et Room (PR #25)

**`core/data/.../database/Entities.kt`**, nouvelle table :

```kotlin
@Entity(tableName = "downloaded_pack")
data class DownloadedPackEntity(
    @PrimaryKey val languageCode: String,  // "ro-RO"
    val version: Int,                      // version du contenu
    val json: String,                      // le fichier entier
)
```

`data class` = une classe qui ne fait que porter des données (comme un `record` C#).

**`Daos.kt`**, `DownloadedPackDao` : les requêtes. `@Query("SELECT …")` contient le SQL. `@Upsert` = insérer ou remplacer.

**`LanguageLearningDatabase.kt`** : la base passe en `version = 2`. `AutoMigration(from = 1, to = 2)` dit à Room de créer lui-même la nouvelle table quand l'app est mise à jour, sans perdre la progression de l'utilisateur.

**`app/.../sync/ContentSyncWorker.kt`**, le travail en arrière-plan. Lis `doWork()` de haut en bas :
1. Pour chaque langue de `LANGUAGES`, `downloadIfNewer` télécharge le pack.
2. Si le JSON est invalide, on garde l'ancien.
3. Si la version téléchargée est plus grande que celle de Room, on l'enregistre.
4. `Result.success()` = fini. `Result.retry()` = « pas de réseau, réessaie plus tard ».

Les deux paramètres marqués `@Assisted` sont fournis par WorkManager, les autres (`contentApi`, `packDao`) par Hilt.

**`app/.../sync/ContentSync.kt`**, la planification : tous les jours, **seulement en wifi** (`NetworkType.UNMETERED`, « réseau non facturé » : jamais les données mobiles), réessai avec un délai qui double (1 min, 2, 4…). Aucune contrainte de batterie : le téléchargement est petit et passe au plus une fois par jour.

**Et quand l'app est fermée ?** Oui, WorkManager peut lancer le travail même app fermée : c'est son rôle. Mais c'est Android qui décide du moment exact. Il regroupe les travaux de toutes les apps pour réveiller le téléphone le moins possible (mode « Doze »). Une synchro par jour, en wifi, qui dure quelques secondes, ne se voit pas sur la batterie.

**Pourquoi un délai exponentiel ?** Si le serveur ou le wifi a un problème, réessayer toutes les 10 secondes vide la batterie et surcharge le serveur pour rien. En doublant le délai, on réessaie vite pour une petite coupure, puis de plus en plus rarement si la panne dure. L'autre choix de WorkManager est `BackoffPolicy.LINEAR` : le délai augmente d'une valeur fixe (1 min, 2, 3, 4…). `enqueueUniquePeriodicWork` + `KEEP` : si le travail est déjà planifié, on n'en ajoute pas un deuxième.

**`LanguageLearningApplication.kt`** : au démarrage de l'app, planifie la synchro et le rappel quotidien. Le code `Configuration.Provider` sert à donner à WorkManager la « fabrique » de Hilt, pour qu'il puisse injecter les dépendances du worker. C'est pour ça que `AndroidManifest.xml` désactive le démarrage automatique de WorkManager.

**`core/data/.../pack/DownloadedPacks.kt`** : lit les packs rangés dans Room et les transforme en objets Kotlin. `map` (comme `Select` en LINQ) refait ce travail dès que Room change, donc la Bibliothèque se met à jour toute seule après un téléchargement.

**`feature/reading/.../library/LibraryScreen.kt`**, `noContentMessage()` : le message affiché quand rien n'a encore été téléchargé.

### Permission (PR #26)

Android sépare les permissions en deux :
- **normales** (comme `INTERNET`) : accordées à l'installation, on les déclare juste dans `AndroidManifest.xml` ;
- **dangereuses** (comme `POST_NOTIFICATIONS`, la caméra, le micro) : l'utilisateur doit dire oui dans une fenêtre système, pendant que l'app tourne. C'est ce que demande le prof.

**`feature/settings/.../NotificationPermissionCard.kt`** :
- `isNotificationPermissionGranted` vérifie si on l'a déjà.
- `rememberLauncherForActivityResult(RequestPermission())` prépare la fenêtre système. Le bloc `{ isGranted -> … }` s'exécute quand l'utilisateur a répondu.
- `permissionLauncher.launch(...)` ouvre la fenêtre (bouton « Autoriser »).
- Après un refus, Android peut ne plus montrer la fenêtre : on propose alors d'ouvrir les réglages Android de l'app.
- `remember { mutableStateOf(...) }` : une variable que Compose surveille. Quand elle change, la carte se redessine (comme `INotifyPropertyChanged`).

**`app/.../reminder/DailyReminder.kt`** : le rappel quotidien « C'est l'heure de pratiquer ». `schedule()` demande à WorkManager de lancer `ReminderWorker` une fois par jour. Le premier lancement est calculé pour tomber à l'heure choisie (19 h par défaut), donc le rappel arrive chaque jour vers la même heure. `reschedule()` remplace le planning quand l'utilisateur change l'heure. Android peut le décaler de quelques minutes pour économiser la batterie. `show()` affiche la notification **seulement si** la permission est accordée. Sans elle, l'app fonctionne pareil.

**`app/.../reminder/ReminderWorker.kt`** : le travail lancé chaque jour. Il ne fait qu'appeler `DailyReminder.show()`.

**L'heure du rappel, réglable dans Réglages** (boutons − et +) :
- elle est enregistrée avec les autres préférences (`reminderHour` dans `UserPreferences`, 19 par défaut) ;
- `SettingsViewModel.onReminderHourChange` l'enregistre puis appelle `ReminderScheduler.scheduleDailyReminder(hour)` ;
- `ReminderScheduler` est une **interface** dans `core/domain` (comme une interface C# `IReminderScheduler`). L'écran Réglages ne connaît pas WorkManager. C'est `:app` qui fournit la vraie classe, `WorkManagerReminderScheduler`, via Hilt (`di/ReminderModule.kt`). Dans les tests, on donne une fausse version qui note juste les heures demandées.

### Coil (PR #27)

**`feature/reading/.../library/TextCover.kt`** :

```kotlin
AsyncImage(
    model = coverUrl,                  // l'adresse de l'image
    placeholder = ColorPainter(color), // pendant le chargement
    error = ColorPainter(color),       // si ça échoue
    contentScale = ContentScale.Crop,  // remplit le carré
    modifier = Modifier.size(52.dp).clip(MaterialTheme.shapes.medium),
)
```

S'il n'y a pas d'URL pour un texte, on affiche la tuile de niveau comme avant. Coil garde les images en cache : vues une fois, elles s'affichent aussi hors ligne.

Le champ `coverUrl` vient du JSON et passe par `PackText` → `ReadingText` → `TextItem` jusqu'à l'écran.

## 6. Modifications en direct (recettes)

| On te demande de… | Où | Quoi changer |
|---|---|---|
| Changer de serveur | `NetworkModule.kt` | `CONTENT_BASE_URL` (doit finir par `/`) |
| Synchroniser plus souvent | `ContentSync.kt` | `1, TimeUnit.DAYS` → `15, TimeUnit.MINUTES` (minimum Android) |
| Ne télécharger que le roumain | `ContentSyncWorker.kt` | `LANGUAGES = listOf("ro-RO")` |
| Synchroniser aussi en données mobiles | `ContentSync.kt` | `NetworkType.UNMETERED` → `NetworkType.CONNECTED` |
| Réessayer avec un délai linéaire | `ContentSync.kt` | `BackoffPolicy.EXPONENTIAL` → `BackoffPolicy.LINEAR` |
| Changer l'heure par défaut du rappel | `UserPreferences.kt` | `DEFAULT_REMINDER_HOUR = 19` (pour un nouvel utilisateur) |
| Changer le pas des boutons − / + | `NotificationPermissionCard.kt` | `(hour + 1) % 24` → `(hour + 2) % 24`, etc. |
| Changer le texte du rappel | `app/src/main/res/values*/strings.xml` | `notification_reminder_*` |
| Agrandir les images | `TextCover.kt` | `52.dp` → `72.dp` |
| Images rondes | `TextCover.kt` | `.clip(CircleShape)` (import `androidx.compose.foundation.shape.CircleShape`) |
| Retirer la permission de l'app | `AndroidManifest.xml` + `SettingsScreen.kt` | Supprimer la ligne `POST_NOTIFICATIONS` et l'appel `NotificationPermissionCard()` |

## 7. Démo conseillée

1. Désinstaller l'app, couper le wifi, installer et lancer : la Bibliothèque affiche « connectez-vous au wifi », car l'APK ne contient aucun texte.
2. Réglages → Notifications → Autoriser : la fenêtre système apparaît. C'est la permission à l'exécution.
3. Rallumer le wifi : WorkManager lance la synchro. Dans Logcat, filtrer sur `ContentSync` : on voit « Sync done, 3 language pack(s) updated ».
4. La Bibliothèque se remplit et affiche les couvertures (Coil).

Pour montrer le rappel sans attendre 19 h : Réglages → régler l'heure sur l'heure suivante, puis attendre ce moment.
5. Recouper le wifi et relancer l'app : les textes restent (Room) et les couvertures aussi (cache Coil). C'est le hors ligne.

Pour voir le travail planifié : Android Studio → App Inspection → Background Task Inspector.

## 8. Questions probables du prof

- **« Pourquoi l'écran ne lit pas directement le réseau ? »** Pour marcher hors ligne et ne jamais attendre le réseau : l'écran lit Room, le réseau remplit Room en arrière-plan. Room est la source de vérité.
- **« Que se passe-t-il sans réseau ? »** WorkManager ne lance pas le travail (contrainte réseau). S'il échoue en cours, `Result.retry()` le relance plus tard. L'app affiche ce qu'elle a déjà dans Room, ou le message « connectez-vous » si c'est le tout premier lancement.
- **« Pourquoi aucun texte dans l'APK ? »** Pour n'avoir qu'une seule source de contenu (Room) : plus simple à comprendre, et le contenu se met à jour sans republier l'app. Le prix : il faut du réseau au premier lancement.
- **« Pourquoi stocker le JSON entier dans une colonne ? »** Le pack est toujours remplacé en entier et le lecteur de JSON existe déjà. Une table par type de contenu serait plus « propre » en SQL mais bien plus de code, pour rien dans ce projet.
- **« Et si l'utilisateur refuse la permission ? »** L'app marche pareil, seul le rappel quotidien n'apparaît pas. Un bouton mène aux réglages Android pour revenir sur le refus.
- **« Pourquoi Coil 3.5.0 et pas la dernière version ? »** La 3.6 et plus récentes demandent un SDK de compilation plus récent que celui du projet (37.1) : le build échouait.
- **« La migration de base ? »** `AutoMigration(1 → 2)` : Room compare les schémas `core/data/schemas/.../1.json` et `2.json` et crée la table. La progression de l'utilisateur est gardée.
