---
title: DeDe
parent: Robots
nav_order: 1
has_children: false
---

# DeDe : le robot FTC (équipe 24698)

Le robot FTC d'Isaac et de l'équipe 24698, saison 2026-2027. Il a un **Control Hub** REV sur le robot et un **Driver Hub** REV pour le piloter.

## Le matériel

Relevé le 2026-12-03 sur le Control Hub.

| Élément | Détail |
|---|---|
| Contrôleur | REV **Control Hub** (Android 7.1.2), application Robot Controller **12.0** (SDK FTC 12) |
| Poste de pilotage | REV **Driver Hub** (Android 10), application Driver Station 12.0, nom `24698-DS` |
| Wi-Fi du robot | `FTC-K4kY` (5 GHz). Le mot de passe est dans le Teams de l'équipe |
| Moteurs | 4 × **Studica Maverick**, ports 0 à 3 : `FRONT LEFT`, `FRONT RIGHT`, `BACK LEFT`, `BACK RIGHT` |
| Servo | `SERVO1`, port 0 |
| IMU | Intégrée au Control Hub (BHI260AP), nom `imu` |
| Caméra | Webcam **Logitech C270** sur USB, nom `CAM` (ou `Webcam 1` dans la configuration « Caméra ») |
| Capteur de couleur | REV Color Sensor V3 `sensor`, seulement dans la configuration « moteurs » |

### Les configurations sur le Control Hub

| Nom | Contenu | Usage |
|---|---|---|
| **24698 2026-2027** | 4 moteurs Maverick, `SERVO1`, `imu`, webcam `CAM` | Configuration du robot de match |
| **Caméra** | `imu`, webcam `Webcam 1` | Essais caméra (active le 2026-12-03) |
| **moteurs** | 4 moteurs (déclarés Tetrix), 3 servos, capteur de couleur | Ancienne configuration d'essai |

Les fichiers `.xml` sont copiés dans [code-2026-12-03/configurations/](code-2026-12-03/configurations/24698%202026-2027.xml).

## Se connecter

En FTC (REV), on se branche surtout **en USB**. Schéma complet : [Connexions → DeDe](../../notions/connexions.md#dede-ftc-rev).

```mermaid
flowchart LR
  PC["💻 Ordinateur<br/>REV Hardware Client 2"]
  CH["🟧 Control Hub de DeDe<br/>Wi-Fi « FTC-K4kY »<br/>192.168.43.1"]
  DH["🟩 Driver Hub"]
  PC -- "A : câble USB-A → USB-C" --> CH
  PC -. "B : Wi-Fi « FTC-K4kY »" .-> CH
  CH <-. "Wi-Fi « FTC-K4kY »" .-> DH
```

- **Méthode A, celle d'Isaac** : un câble USB entre l'ordinateur et le **Control Hub**, puis **REV Hardware Client 2** → choisir le Control Hub → **Open Console**. L'ordinateur garde Internet.
- **Méthode B** : mettre l'ordinateur sur le Wi-Fi `FTC-K4kY` (mot de passe dans le Teams), puis ouvrir <http://192.168.43.1:8080>.

Le pas à pas des deux méthodes est dans le [tutoriel FTC 1](../../tutoriels/ftc-1-premier-programme.md#étape-2--relier-lordinateur-au-control-hub).

{: .note }
À confirmer avec Isaac : est-ce qu'il branche le câble sur le **Control Hub** (ce que dit la doc REV) ou sur le **Driver Hub** ?

<details markdown="block">
<summary>😕 Ça marche pas ? (connexion)</summary>

| Ce que je vois | Pourquoi | Quoi faire |
|---|---|---|
| REV Hardware Client ne montre que le Driver Hub | Le câble est sur le Driver Hub | Brancher le câble sur le **Control Hub** |
| REV Hardware Client ne voit rien | Câble qui ne fait que charger, ou branché sur un dock | Un câble de données, directement sur l'ordinateur |
| <http://192.168.43.1:8080> ne répond pas (méthode B) | L'ordinateur n'est pas sur le Wi-Fi du robot (souvent : il est resté sur le partage de connexion d'un téléphone) | Menu Wi-Fi → `FTC-K4kY`. L'ordinateur perd Internet pendant ce temps : c'est normal |
| Le Driver Hub affiche « Robot Disconnected » | Le Control Hub est éteint, démarre encore (1 minute), ou la batterie est vide | Attendre la LED verte du Control Hub ; vérifier la batterie (plus de 12,5 V) |

</details>

**Méthode C, pour les codeurs (essayée le 2026-12-03)** : brancher le **Driver Hub** à l'ordinateur en USB-C, **directement** sur un port de l'ordinateur et pas sur le port de charge d'un dock. `adb devices` le voit alors. Le Driver Hub est sur le Wi-Fi du robot : il peut relayer la console et `adb` vers le Control Hub.

```bash
adb shell 'toybox nc -p 18080 -L toybox nc 192.168.43.1 8080 &'
adb forward tcp:18080 tcp:18080
```

La console est alors sur <http://localhost:18080>. Pour `adb` vers le Control Hub, même chose avec le port 5555, puis `adb connect localhost:15555`.

<details markdown="block">
<summary>😕 Ça marche pas ? (méthode C)</summary>

| Ce que je vois | Pourquoi | Quoi faire |
|---|---|---|
| `adb devices` est vide | Câble qui ne fait que charger, ou branché sur le port de charge (PD) d'un dock | Un câble USB-C de données, branché directement sur l'ordinateur. Puis `adb kill-server`, `adb devices` |
| `adb devices` montre `offline` pour `localhost:15555` | Le relais est tombé (le câble a bougé, le Driver Hub a redémarré) | `adb disconnect`, relancer les deux commandes, puis `adb connect localhost:15555` |
| `curl http://localhost:18080` ne renvoie rien | `adb forward` perdu après une reconnexion USB | Relancer `adb forward tcp:18080 tcp:18080` |

</details>

## Le code

- Le code de l'équipe est surtout en **Blocks** : TeleOp, Autonome, modes TANK, MECANUM, DRONE et GTA, essais moteurs et servo…
- Il y a aussi un peu de **Java** (OnBot Java).
- Copie prise le 2026-12-03 : [code-2026-12-03/](code-2026-12-03/blocks/24698%202026-2027%20TANK%20MOD.blk) (Blocks, Java, configurations). Pour comprendre les `.blk`, voir le [tutoriel FTC 3](../../tutoriels/ftc-3-fichiers-blocks.md).

## Journal

### 2026-12-05 : champ de vision de la C270 (même modèle, sur le Mac)

- ✅ Champ de vision mesuré : **46,4° en largeur, 36,3° en hauteur** en 640 × 480. La focale est d'environ 740 px, alors que le SDK FTC suppose 822 px : les distances d'AprilTag seraient environ 11 % trop grandes. À vérifier sur DeDe.
- ✅ Balles de tennis : 5 sur 5 trouvées par leur couleur, sans fausse détection. Détails : [Caméra C270](../../vision/camera-c270.md).
- ✅ AprilTags BIOBUZZ 30 à 33 (autocollant de la ruche rouge) lus à environ 2,8 m par le [testeur de caméra](../../vision/testeur-camera.md#essai-du-2026-12-05). Écarts entre tags conformes au manuel. Distance pas encore comparée au ruban.

### 2026-12-03 : caméra et AprilTags

- ✅ Webcam C270 : image à 30 images par seconde en 640 × 480.
- ✅ 4 tags vus en même temps : 38, 39 et 40 avec distance (environ 214 à 216 cm), et 41 vu sans distance (hors de la liste du programme). Voir le [tutoriel FTC 2](../../tutoriels/ftc-2-camera-apriltag.md).
- ❌ Une deuxième webcam était branchée, mais le Control Hub ne la voyait pas sur USB.
- ❓ La distance n'est pas encore vérifiée au ruban, et la taille réelle des tags imprimés n'est pas mesurée.

**Le Java ne compilait plus.** OnBot Java compile tous les fichiers ensemble : une seule erreur empêche d'installer quoi que ce soit. Les erreurs venaient de la mise à jour au SDK 12.
- `Test.java` : deux lignes collées par erreur à la fin. Retirées.
- Mis de côté dans `/sdcard/FIRST/java/de-cote-2026-12-03/` sur le Control Hub (rien d'effacé) :
  - `cameraEXTRA.java`, `REVOROBINOEXTRADELUXEPREMIUMEDITION.java` et `…2.java` : ils utilisent TensorFlow (`tfod`), retiré du SDK 12 ;
  - `RobotAutoDriveToAprilTagOmni.java` : ancien exemple FIRST, écrit pour l'ancienne API AprilTag ;
  - `ftc.java` : la classe publique `MonTeleOp` doit être dans un fichier `MonTeleOp.java`. **Le renommer suffit** pour le remettre.
- Ajoutés : `VideoCameras.java` et `DiagnosticCameras.java`. Compilation ✅.

## Prochaines étapes

- [ ] Tag et balle à **1,00 m mesuré** : comparer avec la distance annoncée, puis corriger la focale si besoin (`setLensIntrinsics`, voir [Caméra C270](../../vision/camera-c270.md#pour-dede)).

- [ ] Trouver pourquoi la 2ᵉ webcam n'est pas détectée (câble, port USB), puis faire **Scan** dans Configure Robot.
- [ ] Mesurer les tags imprimés et vérifier la distance au ruban (50 cm et 100 cm).
- [ ] Essayer la version **Blocks** du test des tags ([tutoriel FTC 3](../../tutoriels/ftc-3-fichiers-blocks.md)).
- [ ] Renommer `ftc.java` en `MonTeleOp.java` et le remettre dans le code.
- [ ] Récrire `cameraEXTRA` et les `REVOROBINO…` sans TensorFlow, avec `ColorBlobLocatorProcessor` (détection par couleur) ou des AprilTags.
- [ ] Essayer les [modes de conduite](../../ftc/README.md#2-les-modes-de-conduite) (tank, arcade, mecanum), **sur cales**.
