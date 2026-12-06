---
title: "2. Caméra et premier AprilTag"
parent: Tutoriels FTC
nav_order: 2
---

# Tutoriel FTC 2 : brancher une caméra et lire un premier AprilTag

**But** : voir l'image d'une webcam sur le Driver Hub, et lire l'ID et la distance d'AprilTags imprimés. Aucun moteur ne bouge.

**Il faut** :
- avoir fait le [tutoriel 1](ftc-1-premier-programme.md) ;
- une webcam USB : la **Logitech C270** marche, et le SDK connaît son réglage ;
- des AprilTags de la famille **36h11** imprimés (celle de FTC et de FRC) ;
- un ruban à mesurer.

**Avant de commencer**, passer la webcam au [testeur de caméra](../vision/camera-fov/index.html), sur un ordinateur (5 minutes). Si elle lit un tag là, la caméra et son câble sont bons : une panne plus tard viendra du robot ou du code. Voir [Tester une caméra, trouver une panne](../vision/testeur-camera.md).

**Durée** : 30 minutes. Essayé sur [DeDe](../robots/dede/index.md) le 2026-12-03, SDK FTC 12.0.

## Comment ça marche

```mermaid
flowchart LR
  CAM["📷 Webcam"]
  CH["🟧 Control Hub<br/>configuration (nom de la webcam)<br/>OpMode : VisionPortal<br/>+ AprilTagProcessor"]
  DH["🟩 Driver Hub<br/>choisir l'OpMode, INIT<br/>télémétrie, Camera Stream"]
  CAM -- "câble USB (port USB-A du Control Hub)" --> CH
  CH <-. "Wi-Fi du robot" .-> DH
```

1. **La webcam se branche sur le Control Hub**, jamais sur le Driver Hub. C'est le Control Hub qui calcule.
2. **La configuration du robot** dit au Control Hub quelles pièces il a, avec un nom pour chacune. Une webcam qui n'est pas dans la configuration **active** n'existe pas pour le code.
3. **Un OpMode** ouvre la caméra (`VisionPortal`) et y ajoute un détecteur de tags (`AprilTagProcessor`). Sans OpMode qui tourne, pas d'image.
4. **Le Driver Hub** ne fait qu'afficher : la télémétrie et, pendant INIT, une image de la caméra.
5. **La distance** est calculée à partir de la taille du tag dans l'image. Le code doit donc connaître la vraie taille du tag imprimé. Si la taille est fausse, la distance est fausse, mais l'ID reste juste.

---

## Étape 1 : brancher la webcam

**Pourquoi** : le Control Hub doit voir la webcam sur son USB avant qu'on la configure.

Brancher la webcam sur un port **USB du Control Hub**, robot allumé.

**Ça a marché si** la webcam apparaît à l'étape 2 (Scan).

<details markdown="block">
<summary>😕 Ça marche pas ?</summary>

| Ce que je vois | Pourquoi | Quoi faire |
|---|---|---|
| La webcam n'apparaît pas au Scan | Faux contact, rallonge ou hub USB, ou port défectueux | Brancher directement sur le Control Hub, essayer l'autre port, une autre webcam |
| Deux webcams branchées, une seule vue (DeDe, 2026-12-03) | Même chose, ou les deux sur un hub USB qui ne fournit pas assez de courant | Une webcam par port du Control Hub ; refaire Scan |

</details>

## Étape 2 : mettre la webcam dans la configuration

**Pourquoi** : le code demande ses pièces au Control Hub par la **configuration active**.

1. Sur le Driver Hub : ⋮ → **Configure Robot**.
2. Choisir une configuration et faire **Edit**, ou en créer une avec **New**.
3. **Scan** : le Control Hub liste ce qui est branché. La webcam apparaît avec son numéro de série.
4. Lui donner un nom, par exemple `Webcam 1`.
5. **Save**, puis accepter de l'**activer**.

**Ça a marché si** le nom de la configuration s'affiche sur l'écran principal du Driver Hub (par exemple « Caméra »).

Nos exemples prennent les webcams de la configuration active **quel que soit leur nom**. Les exemples de FIRST demandent exactement `Webcam 1`.
{: .note }

<details markdown="block">
<summary>😕 Ça marche pas ?</summary>

| Ce que je vois | Pourquoi | Quoi faire |
|---|---|---|
| Le programme dit « Aucune webcam dans la configuration active » | La webcam est dans une **autre** configuration que celle qui est active | Configure Robot → choisir la bonne → **Activate** |
| Un exemple FIRST plante sur `Webcam 1` | La webcam a un autre nom (sur DeDe : `CAM` dans la configuration de match) | La renommer `Webcam 1`, ou changer le nom dans le code |
| On a modifié la configuration, mais rien ne change | Pas sauvegardée, ou pas réactivée | **Save**, puis activer |
| On a peur d'abîmer la configuration de match | — | Faire une configuration à part pour les essais (« Caméra » sur DeDe) |

</details>

## Étape 3 : mettre le programme sur le Control Hub

**Pourquoi** : c'est l'OpMode qui ouvre la caméra et cherche les tags.

On a deux programmes, qui ne font bouger aucun moteur :
- `VideoCameras.java` : l'image seulement (A et B changent de webcam, X prend une photo) ;
- `DiagnosticCameras.java` : l'image, et pour chaque tag son ID, sa distance et ses angles.

Il en existe aussi une version **Blocks** : [tutoriel 3](ftc-3-fichiers-blocks.md).

1. Ouvrir le fichier sur GitHub : [DiagnosticCameras.java](https://github.com/jorisdeguet/meKano3533/blob/main/ftc/teamcode/DiagnosticCameras.java), puis **Copy raw file**.
2. Console du robot (<http://192.168.43.1:8080>) → **OnBot Java** → **+** → fichier `DiagnosticCameras`, coller, puis compiler avec la **clé à molette**.

**Ça a marché si** le message dit **« Build SUCCEEDED! »**.

<details markdown="block">
<summary>😕 Ça marche pas ?</summary>

Voir aussi les erreurs de compilation du [tutoriel 1](ftc-1-premier-programme.md#étape-5--compiler).

| Message | Pourquoi | Quoi faire |
|---|---|---|
| `cannot find symbol … variable id` (ou `metadata`, `center`) | Code écrit pour un SDK plus ancien que 12 | Voir « Avec le SDK 12 » plus bas |
| `package org.firstinspires.ftc.vision.tfod does not exist` | TensorFlow a été retiré du SDK 12 | Mettre le fichier de côté |
| Erreur dans un fichier qu'on n'a pas touché | OnBot Java compile tout | Mettre ce fichier de côté, sans l'effacer |

</details>

### Avec le SDK 12

Dans le SDK 12, `getDetections()` donne des `AprilTagDetection`. Pour un tag seul, il faut prendre un `AprilTagSingleDetection` :

```java
for (AprilTagDetection vu : aprilTag.getDetections()) {
  if (!(vu instanceof AprilTagSingleDetection)) continue;   // les « grappes » de tags sont ignorées
  AprilTagSingleDetection d = (AprilTagSingleDetection) vu;
  telemetry.addData("ID", d.id);                            // id, metadata, center : ici
  telemetry.addData("Distance", d.ftcPose.range);           // ftcPose : comme avant
}
```

## Étape 4 : choisir l'OpMode et faire INIT

**Pourquoi INIT et pas START** : la caméra démarre dès INIT, et l'image en direct n'est offerte **qu'avant** START.

Sur le Driver Hub : la flèche de la liste TeleOp → **« Diagnostic caméras et AprilTags »**, puis **INIT**.

![OpMode choisi, bouton INIT](images/01-opmode-choisi-init.png)

**Ça a marché si** après 2 ou 3 secondes, la télémétrie affiche `STREAMING`.

<details markdown="block">
<summary>😕 Ça marche pas ?</summary>

| Ce que je vois | Pourquoi | Quoi faire |
|---|---|---|
| L'OpMode n'est pas dans la liste | La compilation a échoué | Étape 3 ; puis ⋮ → **Restart Robot** |
| `OPENING_CAMERA_DEVICE` qui ne change pas | Câble, ou webcam occupée par un autre OpMode | STOP, débrancher et rebrancher la webcam, INIT |
| `ERROR` comme état de caméra | Webcam pas dans la configuration active, ou débranchée | Étape 2 |

</details>

## Étape 5 : lire la télémétrie

Montrer les tags à la caméra.

![Télémétrie avec 4 tags](images/02-telemetrie-4-tags.png)

| Ligne | Sens |
|---|---|
| `Caméra : Webcam 1 (STREAMING)` | La webcam marche |
| `Images par seconde : 30.1` | 30 = parfait ; sous 10, le Control Hub est surchargé |
| `ID 38 (Imprimé 38) : distance 216.0 cm, cap 4.7°, hauteur -1.5°` | Distance jusqu'au tag ; angle à gauche (+) ou à droite (−) ; angle vers le haut (+) ou le bas (−) |
| `x -17.6  y 215.3  z -5.7 cm  lacet -5.4°` | Position du tag : x à droite, y devant, z en haut. Le lacet dit si le tag est tourné |
| `ID 41 : inconnu (pas dans la liste)` | Tag vu, mais sa taille n'est pas connue du code : pas de distance |

<details markdown="block">
<summary>😕 Ça marche pas ?</summary>

| Ce que je vois | Pourquoi | Quoi faire |
|---|---|---|
| `Tags vus : 0`, tag bien en face | Trop loin, trop petit, flou, reflet, ou tag d'une autre famille | Approcher, éclairer sans reflet ; vérifier que c'est du **36h11** |
| Tag « inconnu », sans distance | L'ID n'est pas dans la liste du programme | Changer `DERNIER_ID` dans le code |
| Peu d'images par seconde | Résolution trop haute, ou deux caméras à la fois | 640 × 480 suffit |
| Distance environ 10 % trop grande avec une C270 | Le SDK suppose une focale de 822 px ; mesurée à environ 740 px le 2026-12-05 (à confirmer) | Comparer à une distance mesurée au ruban ; voir [Caméra C270](../vision/camera-c270.md#pour-dede) |

</details>

## Étape 6 : voir l'image (Camera Stream)

Toujours pendant INIT : ⋮ → **Camera Stream**. **Toucher l'image pour la rafraîchir** : c'est une photo, pas une vidéo.

![Camera Stream avec les tags 38 à 41 encadrés](images/03-camera-stream.png)

Les tags reconnus sont encadrés avec leur ID. En bas : 29,94 images par seconde en 640 × 480, et 24 ms de calcul par image.

Pour revenir à la télémétrie : ⋮ → Camera Stream de nouveau.

<details markdown="block">
<summary>😕 Ça marche pas ?</summary>

| Ce que je vois | Pourquoi | Quoi faire |
|---|---|---|
| Pas de « Camera Stream » dans le menu ⋮ | On a fait START, ou la caméra n'est pas encore ouverte | STOP, puis INIT ; attendre `STREAMING` |
| Image figée | Elle ne se rafraîchit qu'au toucher | Toucher l'image |
| Image noire | Cache sur l'objectif, ou webcam en erreur | Regarder l'état de la caméra dans la télémétrie |
| On veut l'image sur un grand écran | — | Driver Hub branché à un ordinateur en USB-C, puis `scrcpy` (installé sur le Mac de Joris) |

</details>

### Une vraie vidéo, en continu ?

Pas sur le Driver Hub. **Camera Stream** n'existe que pendant INIT, et c'est une photo qu'on rafraîchit en la touchant. Après START, il disparaît : pas d'image pendant un match.

Pour régler la caméra à l'atelier, deux pistes :

| Piste | Ce qu'il faut | Avec Blocks ou OnBot Java ? |
|---|---|---|
| Voir l'écran du Control Hub. L'application Robot Controller y affiche l'image de la caméra, en continu, avec les cadres des tags | `adb connect 192.168.43.1:5555`, puis `scrcpy`, sur le Wi-Fi du robot. Ou un écran sur le port HDMI du Control Hub | Oui, rien à changer dans le code. **À essayer sur DeDe** |
| FTC Dashboard : la vidéo dans un navigateur, sur un ordinateur relié au Wi-Fi du robot | Ajouter la bibliothèque au projet, donc compiler avec Android Studio | Non |


## Étape 7 : vérifier la distance au ruban

**Pourquoi** : la distance n'est juste que si la taille du tag est juste.

1. Mesurer à la règle le côté du **carré noir** d'un tag imprimé (bord extérieur). Le mettre dans `TAILLE_TAG_CM`, puis recompiler.
2. Poser un tag à **50 cm** puis à **100 cm** de l'objectif, bien en face.
3. Comparer avec la distance affichée.

**Ça a marché si** l'écart est de quelques centimètres.

<details markdown="block">
<summary>😕 Ça marche pas ?</summary>

| Ce que je vois | Pourquoi | Quoi faire |
|---|---|---|
| Distance toujours fausse du même facteur (×2…) | Mauvaise taille de tag dans le code | Remesurer le carré **noir**, pas la feuille |
| Distance fausse, et de façon irrégulière | Webcam sans réglage (calibration) connu du SDK | Prendre une C270 ou une C920 ; sinon, la calibrer |
| La distance saute | Tag de biais, ou mal éclairé | Tag bien à plat, face à la caméra |

</details>

## Étape 8 : arrêter

Le bouton **■** (STOP). La caméra se libère.

---

**Bravo !** Le robot voit. Suite : [Tutoriel 3 : les fichiers Blocks](ftc-3-fichiers-blocks.md), avec ce même test en Blocks.
