# Spécifications

## Sommaire

- [1. Scénarios utilisateur (user stories)](#1-scénarios-utilisateur-user-stories)
- [2. Exigences fonctionnelles](#2-exigences-fonctionnelles)
- [3. Règles de composition d'une tenue](#3-règles-de-composition-dune-tenue)
- [4. Données et services externes](#4-données-et-services-externes)
- [5. Exigences non fonctionnelles et critères de réussite](#5-exigences-non-fonctionnelles-et-critères-de-réussite)

## 1. Scénarios utilisateur (user stories)

### US1 : Gérer ma garde-robe (indispensable)

En tant qu'utilisateur, je veux enregistrer mes vêtements afin que l'application puisse composer des tenues avec.

1. **Étant donné** une garde-robe vide, **quand** j'ajoute un vêtement avec une photo, une catégorie et au moins une saison, **alors** il apparaît dans ma garde-robe.
2. **Étant donné** un formulaire incomplet, **quand** je valide, **alors** les champs manquants sont signalés et rien n'est enregistré.
3. **Étant donné** plusieurs vêtements, **quand** je filtre par « veste » et « hiver », **alors** seules les vestes d'hiver s'affichent.

### US2 : Voir la météo et une tenue adaptée (indispensable)

En tant qu'utilisateur, je veux voir la météo et une tenue suggérée pour chaque jour afin de savoir quoi porter.

1. **Étant donné** la localisation autorisée, **quand** j'ouvre l'application, **alors** je vois la météo du jour, les prévisions et une tenue par jour.
2. **Étant donné** un jour de pluie à 6 °C et une garde-robe fournie, **quand** la tenue est proposée, **alors** elle est cohérente, chaude et adaptée à la pluie.
3. **Étant donné** une tenue qui ne me plaît pas, **quand** je demande une autre proposition, **alors** j'obtiens une tenue différente si ma garde-robe le permet.
4. **Étant donné** une tenue proposée, **quand** je remplace, ajoute ou retire une pièce, **alors** ma version est conservée pour ce jour et ce lieu.

### US3 : Suivre plusieurs villes (indispensable)

En tant qu'utilisateur, je veux ajouter d'autres villes afin de préparer mes déplacements.

1. **Quand** je recherche « Amman » et choisis un résultat, **alors** un onglet Amman s'ajoute avec sa météo et ses suggestions.
2. **Quand** je supprime une ville, **alors** son onglet disparaît.

### US4 : Composer mes propres tenues (indispensable)

En tant qu'utilisateur, je veux composer et enregistrer des tenues afin de les réutiliser.

1. **Quand** je choisis des vêtements, donne un nom et enregistre, **alors** la tenue apparaît dans mes tenues.

### US5 : Enregistrer ce que je porte (indispensable)

En tant qu'utilisateur, je veux noter la tenue portée chaque jour afin de garder un historique.

1. **Étant donné** une tenue suggérée ou composée, **quand** je touche « Je la porte », **alors** elle est enregistrée à la date du jour.
2. **Étant donné** le calendrier, **quand** j'ouvre un jour passé, **alors** je peux consulter, ajouter, modifier ou supprimer la tenue portée.

### US6 : Partager des tenues avec la promotion (indispensable)

En tant qu'utilisateur, je veux partager mes tenues et voir celles des autres, quelle que soit leur application.

1. **Quand** je publie une tenue, **alors** elle est visible avec ses photos dans les applications des autres groupes.
2. **Quand** j'envoie une tenue à un pseudo, **alors** son destinataire la retrouve dans ses tenues reçues et elle n'apparaît pas dans le fil public.
3. **Étant donné** une tenue que j'ai publiée depuis cet appareil, **quand** je la supprime, **alors** elle disparaît du serveur.

### US7 : Consulter mes statistiques (indispensable)

En tant qu'utilisateur, je veux analyser mes habitudes afin de mieux utiliser ma garde-robe.

1. **Étant donné** un historique, **quand** j'ouvre les statistiques, **alors** les chiffres correspondent aux tenues du calendrier.
2. **Étant donné** un historique vide, **quand** j'ouvre l'écran, **alors** un message m'explique comment l'alimenter.

### Cas limites

| Situation | Comportement attendu |
|---|---|
| Localisation refusée ou indisponible | Proposer la recherche d'une ville, le reste de l'application fonctionne |
| Pas de réseau | Afficher la dernière météo connue avec sa date ; garde-robe, calendrier et statistiques restent utilisables |
| Garde-robe insuffisante | Proposer une tenue partielle et indiquer ce qui manque |
| Appareil photo refusé | L'import depuis la galerie reste possible |
| Suppression d'un vêtement déjà porté | Demander confirmation et conserver l'historique |
| Serveur de partage en panne | Message clair et bouton « Réessayer », sans perdre la tenue |
| Tenue reçue sans photo ou avec des champs vides | L'afficher avec une image de remplacement |

## 2. Exigences fonctionnelles

### Météo et villes

- **EF-01** : L'application DOIT récupérer la position de l'utilisateur, après son autorisation.
- **EF-02** : Elle DOIT afficher la météo du jour et les prévisions sur 7 jours *(choix)* : température, ressenti, pluie, vent.
- **EF-03** : L'utilisateur DOIT pouvoir rechercher, ajouter et supprimer des villes, chacune dans son onglet.

### Suggestions

- **EF-04** : L'application DOIT proposer une tenue par jour et par ville, uniquement avec les vêtements de la garde-robe.
- **EF-05** : Une tenue suggérée DOIT respecter les règles de la section 3 (en bas).
- **EF-06** : L'utilisateur DOIT pouvoir demander une autre tenue ou modifier la proposition.
- **EF-07** : L'application DEVRAIT varier les propositions en évitant les vêtements portés récemment.
- **EF-08** (facultatif) : L'application DEVRAIT expliquer son choix en une phrase (ex. « Pluie prévue : veste imperméable »).

### Garde-robe et tenues

- **EF-09** : L'utilisateur DOIT pouvoir ajouter, consulter, modifier et supprimer un vêtement.
- **EF-10** : Un vêtement DOIT avoir une photo (appareil photo ou galerie), une catégorie et une ou plusieurs saisons.
- **EF-11** : Un vêtement DEVRAIT aussi avoir un nom, une couleur, un niveau de chaleur et un indicateur « imperméable » *(choix)*.
- **EF-12** : L'utilisateur DOIT pouvoir filtrer au moins par catégorie et par saison.
- **EF-13** : L'utilisateur DOIT pouvoir composer et enregistrer des tenues, puis DEVRAIT pouvoir les modifier et les supprimer.

### Historique et statistiques

- **EF-14** : L'utilisateur DOIT pouvoir enregistrer la tenue portée chaque jour, suggérée ou composée. Une seule tenue par jour *(choix)*.
- **EF-15** : Un calendrier DOIT permettre de consulter et de modifier les jours passés.
- **EF-16** : Les statistiques DOIVENT présenter :
  - les vêtements les plus portés, les moins portés et jamais portés ;
  - la fréquence d'utilisation de chaque vêtement ;
  - les associations de vêtements les plus fréquentes ;
  - les tenues les plus portées.
- **EF-17** : L'utilisateur PEUT filtrer les statistiques par période (bonus).

### Partage

- **EF-18** : L'utilisateur DOIT choisir un pseudo avant son premier partage.
- **EF-19** : L'utilisateur DOIT pouvoir publier une tenue pour toute la promotion ou l'envoyer à un pseudo.
- **EF-20** : L'application DOIT afficher le fil public, les tenues reçues et le détail d'une tenue.
- **EF-21** : L'utilisateur DOIT pouvoir supprimer une tenue qu'il a publiée.
- **EF-22** : Avant un envoi à une personne, l'application DOIT préciser qu'il n'est pas confidentiel.

## 3. Règles de composition d'une tenue

**Structure**

- Une base : **un haut et un bas**, ou **une robe**.
- **Une seule** paire de chaussures.
- Au plus une veste et un manteau, un couvre-chef (chapeau, bonnet..), et 2 accessoires (écharpe, gants...).

**Adaptation à la météo** (seuils proposés, à ajuster pendant les tests)

| Condition | Règle |
|---|---|
| Ressenti inférieur à 10 °C | Manteau ou veste chaude ; vêtements chauds privilégiés |
| Ressenti de 10 à 18 °C | Veste ou haut chaud |
| Ressenti de 18 à 25 °C | Tenue légère, veste facultative |
| Ressenti supérieur à 25 °C | Vêtements légers, ni veste ni manteau (sauf protection légère contre la pluie) |
| Pluie probable (50 % ou plus) | Vêtements et chaussures imperméables privilégiés |
| Vent fort (40 km/h ou plus) | Veste ou manteau privilégié, sauf forte chaleur |

La saison des vêtements sert de préférence. En cas de conflit, la météo prime : une journée froide en avril peut demander un vêtement d'hiver.

## 4. Données et services externes

### Données à enregistrer dans l'application

- **Vêtement** : photo, catégorie, saisons, nom, couleur, chaleur, imperméable.
- **Tenue** : nom, liste de vêtements, origine (suggérée ou composée).
- **Tenue portée** : date, tenue portée ce jour-là.
- **Ville** : nom, pays, coordonnées.
- **Publication** : tenue partagée, identifiant du serveur, jeton de suppression, destinataire éventuel.

Pour rester compatibles avec les autres groupes, nous reprenons les **catégories de l'API de partage** : `haut`, `bas`, `robe`, `veste`, `manteau`, `chaussures`, `accessoire`, `couvre_chef`, `autre`. Saisons : `printemps`, `ete`, `automne`, `hiver`.

### Services

| Service | Usage |
|---|---|
| [Open-Meteo Forecast](https://open-meteo.com/en/docs) | Prévisions météo |
| [Open-Meteo Geocoding](https://open-meteo.com/en/docs/geocoding-api) | Recherche de villes |
| [API de partage de Julien](https://m2-android.julienc.me/) | Échange de tenues entre applications (JSON, sans authentification) |

### Contraintes de l'API de partage

- Chaque photo est envoyée d'abord (`POST /images`, 15 Mo max), puis la tenue avec les URL obtenues (`POST /tenues`).
- Une tenue contient 1 à 15 pièces, un nom (80 caractères max), un pseudo (40 max) et les 1 à 4 développeurs de l'application.
- Le fil est paginé, 20 tenues par défaut (`GET /tenues`).
- Le **jeton de suppression** doit être conservé localement dès la publication : il n'est renvoyé qu'une fois.
- Republier un même `id_local` (identifiant que notre app donne à la tenue partagée, pour que le serveur la reconnaisse) ne crée pas de doublon. Nous utiliserons donc un identifiant unique **par publication**, réutilisé seulement en cas de nouvel essai, et non le numéro de la tenue en base.
- Le serveur est annoncé en ligne jusqu'en mars 2027.

## 5. Exigences non fonctionnelles et critères de réussite

### Exigences non fonctionnelles

- **ENF-01** : L'application DOIT fonctionner sous Android 15, sur smartphone et tablette, avec le Wi-Fi seul (sans carte SIM).
- **ENF-02** : Elle DOIT passer l'Accessibility Scanner : contrastes, taille des zones tactiles, descriptions des images.
- **ENF-03** : L'interface DOIT s'adapter aux grands écrans et à la rotation.
- **ENF-04** : La garde-robe, les tenues et l'historique DOIVENT être conservés sur l'appareil après fermeture.
- **ENF-05** : L'application DOIT avoir un nom et un logo personnalisés.

### Critères de réussite

- **CR-01** : Toutes les fonctionnalités indispensables sont démontrables sur un smartphone et une tablette de l'université.
- **CR-02** : Sur 20 suggestions testées avec une garde-robe variée et des météos différentes, aucune ne viole les règles de structure.
- **CR-03** : Avec une garde-robe variée, 5 recompositions de suite donnent au moins 3 tenues différentes.
- **CR-04** : Une tenue est échangée dans les deux sens avec l'application d'au moins un autre groupe, photos comprises.
- **CR-05** : L'Accessibility Scanner ne signale aucun problème sur les écrans principaux.
