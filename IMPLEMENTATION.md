# Suivi d’implémentation

| Exigence | Implémentation | Tests | Statut | Commit link |
|---|---|---|---|---|
| EF-01 — Localisation | `MainActivity.kt`, `LocalisationService.kt`, `LocalisationRepository.kt`, `LocalisationDao.kt` | `LocalisationDaoTest.kt` (stockage) ; permission et récupération non testées | Code présent, tests à exécuter | [09ae943](https://github.com/missipsa-bouhadad/todays-outfit/commit/09ae943ae188e7de284eeb124b221af58eb1d230) |
| EF-02 — Météo 7 jours |  |  |  |  |
| EF-03 — Gestion des villes |  |  |  |  |
| EF-04 — Suggestion de tenue |  |  |  |  |
| EF-05 — Règles de composition |  |  |  |  |
| EF-06 — Autre proposition |  |  |  |  |
| EF-07 — Varier les suggestions |  |  |  |  |
| EF-08 — Expliquer le choix |  |  |  |  |
| EF-09 — Gestion des vêtements | `VetementRepository.kt`, `AjoutVetementViewModel.kt`, `EcranGardeRobe.kt` | `VetementDaoTest.kt` | Code présent, tests à exécuter | [e42bbb8](https://github.com/missipsa-bouhadad/todays-outfit/commit/e42bbb8a3a6cdabcac93d4a32453746d41c511b1), [74eb83c](https://github.com/missipsa-bouhadad/todays-outfit/commit/74eb83c47e647d39d96355bbf39a2b62f0c75d49), [78f02d9](https://github.com/missipsa-bouhadad/todays-outfit/commit/78f02d95a9faf37f26ae783a6a78df1f260f0133), [5728d2b](https://github.com/missipsa-bouhadad/todays-outfit/commit/5728d2b1ceb8a5413b9f1325ca8d69797a0bb636) |
| EF-10 — Champs obligatoires | `AjoutVetementViewModel.kt`, `EcranAjoutVetement.kt`, `StockagePhotos.kt` | Aucun test dédié à la validation du formulaire | Code présent, tests à ajouter | [e42bbb8](https://github.com/missipsa-bouhadad/todays-outfit/commit/e42bbb8a3a6cdabcac93d4a32453746d41c511b1), [74eb83c](https://github.com/missipsa-bouhadad/todays-outfit/commit/74eb83c47e647d39d96355bbf39a2b62f0c75d49) |
| EF-11 — Attributs optionnels | `Vetement.kt`, `AjoutVetementViewModel.kt`, `ChoixCaracteristiques.kt` | `VetementDaoTest.kt` (champs) ; formulaire non testé | Code présent, tests à exécuter | [e42bbb8](https://github.com/missipsa-bouhadad/todays-outfit/commit/e42bbb8a3a6cdabcac93d4a32453746d41c511b1), [74eb83c](https://github.com/missipsa-bouhadad/todays-outfit/commit/74eb83c47e647d39d96355bbf39a2b62f0c75d49), [78f02d9](https://github.com/missipsa-bouhadad/todays-outfit/commit/78f02d95a9faf37f26ae783a6a78df1f260f0133) |
| EF-12 — Filtres garde-robe | `Filtres.kt`, `GardeRobeViewModel.kt`, `MenuFiltres.kt` | `FiltresTest.kt`, `RechercheTest.kt` | Code présent, tests à exécuter | [78f02d9](https://github.com/missipsa-bouhadad/todays-outfit/commit/78f02d95a9faf37f26ae783a6a78df1f260f0133) |
| EF-13 — Gestion des tenues | `ComposerTenueViewModel.kt`, `TenuesViewModel.kt`, `TenueRepository.kt`, `TenueDao.kt` | `TenueDaoTest.kt`, `ComposerTenueViewModelTest.kt` | Code présent, tests à exécuter | [9d80f1f](https://github.com/missipsa-bouhadad/todays-outfit/commit/9d80f1f8008df6c1a72be0c3d5d861a738ad50eb), [b9c32ac](https://github.com/missipsa-bouhadad/todays-outfit/commit/b9c32ac0641ec98c7a5f7d4071c7d96852536667) |
| EF-14 — Historique quotidien |  |  |  |  |
| EF-15 — Calendrier passé |  |  |  |  |
| EF-16 — Statistiques d’usage |  |  |  |  |
| EF-17 — Filtre par période |  |  |  |  |
| EF-18 — Pseudo obligatoire |  |  |  |  |
| EF-19 — Publication et envoi |  |  |  |  |
| EF-20 — Fil et détails |  |  |  |  |
| EF-21 — Suppression publiée |  |  |  |  |
| EF-22 — Avertissement confidentiel |  |  |  |  |
