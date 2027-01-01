# Plan technique

Comment nous réalisons l'application décrite dans [SPECS.md](SPECS.md).

## Sommaire

- [1. Technos](#1-technos)
- [2. Architecture](#2-architecture)
- [3. Organisation du code](#3-organisation-du-code)
- [4. Base de données](#4-base-de-données)
- [5. Choix importants](#5-choix-importants)

## 1. Technos

| Besoin | Choix | Pourquoi |
|---|---|---|
| Langage | Kotlin | Langage recommandé par Google pour développer des applications Android |
| Interface | Jetpack Compose + Material 3 (avec Navigation Compose) | Bibliothèques Android : Compose pour créer les écrans en Kotlin (sans XML), Material 3 pour les composants prêts à l'emploi (boutons, listes...), Navigation Compose pour passer d'un écran à l'autre |
| Base de données | Room (ORM basé sur SQLite) | Bibliothèque Android pour enregistrer les données dans des tables, avec des classes Kotlin et des requêtes SQL vérifiées à la compilation |
| Petites données (ex. réglages) | DataStore | Bibliothèque Android pour garder quelques valeurs simples (clé → valeur), sans créer de table |
| Appels API | Retrofit + kotlinx.serialization | Retrofit : bibliothèque pour envoyer les requêtes aux API et recevoir les réponses<br>kotlinx.serialization : bibliothèque pour convertir le JSON en objets Kotlin (et inversement) |
| Affichage des images | Coil | Bibliothèque pour charger et afficher les images (photos du téléphone et du serveur) |
| Retrait du fond des photos | ML Kit Subject Segmentation (Google Play Services, bêta) | Outil Google gratuit, qui travaille sur le téléphone : la photo n'est pas envoyée. Internet est nécessaire la première fois, pour télécharger le modèle |
| Localisation | Fused Location Provider (Google Play Services) | Service Google gratuit pour obtenir la position, même avec le Wi-Fi seul |
| Tests | JUnit | Bibliothèque pour écrire des tests automatiques, surtout pour les règles de composition d'une tenue |

Versions d'Android : `minSdk` 26 (Android 8), testé en priorité sur Android 15.

## 2. Architecture

**MVVM** = Model – View – ViewModel :

| Lettres | Nom | Rôle | Dans notre app |
|---|---|---|---|
| **M** | Model | Les données et les règles | Room, API, Repository, composition d'une tenue |
| **V** | View | Ce que l'utilisateur voit | Les écrans Compose |
| **VM** | ViewModel | Le lien entre les deux | Prépare les données pour l'écran |

Architecture **MVVM**, en un seul module :

![Schéma de l'architecture MVVM](docs/architecture.svg)

- **Écran** : affiche l'état et transmet les actions de l'utilisateur. Aucun calcul.
- **ViewModel** : prépare l'état de l'écran (`StateFlow`) et le conserve pendant une rotation.
- **Repository** : seul endroit qui sait d'où viennent les données (base ou API).
- **DAO** : interface créée avec Room, qui contient les requêtes SQL. Seul à interroger la base.
- **Domaine** : les règles de composition d'une tenue, en Kotlin pur, donc testables sans téléphone.

Les objets partagés (base, API, repositories) sont créés une seule fois, dans une classe `AppContainer`.

## 3. Organisation du code

```
data/            # les données
  local/         # tables + DAO + DataStore
  remote/        # appels aux API
  repository/    # utilise local et remote (un repository par type de données)
domain/          # règles pour choisir une tenue (fonctions Kotlin + modèles)
ui/              # écrans + ViewModels
  meteo/
  garderobe/
  tenues/
  calendrier/
  statistiques/
  partage/
  theme/         # couleurs et polices
```

## 4. Base de données

Les tables sont créées au fur et à mesure, avec la fonctionnalité qui en a besoin.

| Table | Contenu | Créée avec | Commentaire |
|---|---|---|---|
| Vêtement | id (Long)<br>photo (String)<br>catégorie (Enum : haut, bas, robe, veste, manteau, chaussures, accessoire, couvre-chef, autre)<br>saisons (List\<Enum> : printemps, été, automne, hiver)<br>nom (String?)<br>couleur (String?)<br>chaleur (Enum : léger, moyen, chaud)<br>imperméable (Boolean)<br>supprimé (Boolean) | Garde-robe | On ne supprime pas vraiment un vêtement (statut « supprimé »), car il doit rester dans le calendrier et les statistiques |
| Tenue enregistrée | id (Long)<br>nom (String)<br>supprimé (Boolean) | Composer une tenue | Les tenues que l'utilisateur garde : elles seront portées plus tard, ou jamais |
| Tenue enregistrée – Vêtement | id de la tenue (Long)<br>id du vêtement (Long)<br>x et y (Float : le centre du vêtement) et taille (Float), mesurés avec la largeur de la zone<br>rotation (Float, en degrés)<br>ordre (Int : le plus grand est devant) | Composer une tenue | Les vêtements de chaque tenue enregistrée et leur place (une ligne par vêtement) |
| Ville | id (Long)<br>nom (String)<br>pays (String)<br>latitude (Double)<br>longitude (Double) | Ajouter une ville | Les villes ajoutées, une par onglet |
| Météo | id de la ville (Long, 0 = position actuelle)<br>prévisions reçues (String, JSON)<br>date de réception (Instant) | Afficher la météo | La dernière météo reçue, pour l'afficher sans réseau |
| Suggestion | date (LocalDate)<br>id de la ville (Long, 0 = position actuelle)<br>vêtements proposés ou modifiés (List\<Long>) | Proposer une tenue | On garde la tenue proposée (et ses modifications) pour éviter qu'elle change à chaque ouverture de l'app |
| Tenue portée | date (LocalDate, unique)<br>id de la tenue enregistrée (Long?) | Enregistrer la tenue portée | Quelle tenue ce jour-là (une ligne par jour) |
| Tenue portée – Vêtement | date (LocalDate)<br>id du vêtement (Long) | Enregistrer la tenue portée | Quels vêtements ce jour-là : le passé reste juste même si la tenue change ensuite |
| Publication | id de la tenue (Long)<br>`id_local` (String)<br>identifiant du serveur (String?)<br>jeton de suppression (String?)<br>destinataire (String?) | Publier une tenue | Les tenues partagées<br>`id_local` : créé par notre app à chaque partage, pour éviter les doublons si on réessaie<br>jeton : pour supprimer la tenue du serveur |

## 5. Choix importants

- **Photos** : copiées et réduites dans le stockage privé de l'app. La base garde seulement le chemin du fichier.
- **Photo sans fond** : elle remplace la photo du vêtement dans l'app. La photo de la galerie ne change pas.
- **Suppression d'un vêtement** : il est marqué « supprimé » et masqué, pas effacé, pour conserver l'historique.
- **Disposition d'une tenue** : les positions et les tailles sont mesurées avec la largeur de la zone, pas en pixels. La tenue garde ainsi la même disposition dans tous les affichages.
- **Tenue portée** : elle garde sa propre liste de vêtements. Modifier une tenue plus tard ne change donc pas le passé.
- **Suggestion** : on écarte les vêtements inadaptés à la météo, on note les autres (chaleur, pluie, saison, porté récemment), puis on tire au sort parmi les mieux notés pour varier.
- **Localisation** : position approximative seulement, suffisante pour la météo. En cas d'échec, recherche d'une ville.
- **Hors ligne** : l'app affiche d'abord les données de la base, puis les met à jour avec le réseau.
- **Tablettes** : l'affichage dépend de la largeur de la fenêtre, avec une barre de navigation en bas sur téléphone et sur le côté sur tablette.
