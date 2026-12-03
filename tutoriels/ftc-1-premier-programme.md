---
title: "1. Premier programme sur le Control Hub"
parent: Tutoriels FTC
nav_order: 1
---

# Tutoriel FTC 1 : mettre un premier programme sur le Control Hub

**But** : écrire un tout petit OpMode qui affiche un message sur le Driver Hub, le compiler et le lancer. Aucun moteur ne bouge.

**Il faut** :
- un robot avec un **Control Hub** REV et sa batterie chargée (plus de 12,5 V) ;
- un **Driver Hub** REV appairé au robot ;
- un ordinateur (Mac, Windows, Chromebook) avec un navigateur.

Rien à installer pour la méthode B ; REV Hardware Client 2 pour la méthode A.

**Durée** : 30 minutes.

## Comment ça marche

```mermaid
flowchart LR
  PC["💻 Ordinateur<br/>REV Hardware Client 2<br/>ou navigateur"]
  CH["🟧 Control Hub (sur le robot)<br/>192.168.43.1<br/>garde et compile le code<br/>fait tourner l'OpMode"]
  DH["🟩 Driver Hub<br/>choisir l'OpMode, INIT, START<br/>lire la télémétrie"]
  PC -- "A : câble USB-A → USB-C" --> CH
  PC -. "B : Wi-Fi du robot (FTC-…)" .-> CH
  CH <-. "Wi-Fi du robot" .-> DH
```

Tous les schémas de connexion, robot par robot : [Connexions](../notions/connexions.md).

- Le **Control Hub** est le cerveau du robot. Il crée son propre réseau Wi-Fi.
- Le **code** s'écrit dans un navigateur, sur une page servie par le Control Hub : la **Robot Controller Console**.
- Le **Driver Hub** ne garde pas de code. Il dit au Control Hub quel OpMode lancer, et il affiche ce que l'OpMode envoie (la **télémétrie**).

---

## Étape 1 : allumer le robot

**Pourquoi** : le Control Hub démarre Android, puis l'application Robot Controller. Il faut environ une minute.

1. Brancher la batterie et allumer le robot.
2. Allumer le Driver Hub et ouvrir l'application **Driver Station**.

**Ça a marché si** le haut de l'écran du Driver Hub est vert, avec **« Robot Connected »** et le nom du réseau (par exemple `Network: FTC-K4kY`).

<details markdown="block">
<summary>😕 Ça marche pas ?</summary>

| Ce que je vois | Pourquoi | Quoi faire |
|---|---|---|
| « Robot Disconnected » en rouge | Le Control Hub démarre encore | Attendre une minute |
| Toujours « Robot Disconnected » | Le Driver Hub n'est pas sur le Wi-Fi du robot, ou il est appairé à un autre robot | Driver Hub : ⋮ → **Settings** → **Pair with Robot Controller**, choisir le réseau du robot |
| La tension affichée est sous 12,5 V | Batterie faible | La mettre en charge, en prendre une autre |
| Le Control Hub ne s'allume pas | Interrupteur, câble XT30 ou batterie | Vérifier le câble XT30 entre l'interrupteur et le Control Hub |

</details>

## Étape 2 : relier l'ordinateur au Control Hub

**Pourquoi** : la console du robot, où l'on écrit le code, est servie par le Control Hub. Il y a deux façons de la joindre.

```mermaid
flowchart LR
  PC["💻 Ordinateur"]
  CH["🟧 Control Hub<br/>192.168.43.1"]
  DH["🟩 Driver Hub"]
  PC -- "A : câble USB-A → USB-C<br/>+ REV Hardware Client 2 → Open Console<br/>(l'ordinateur garde Internet)" --> CH
  PC -. "B : Wi-Fi « FTC-… » + navigateur<br/>adresse 192.168.43.1:8080<br/>(l'ordinateur perd Internet)" .-> CH
  CH <-. "Wi-Fi du robot" .-> DH
```

| | **A. Câble + REV Hardware Client** (méthode d'Isaac, recommandée par REV) | **B. Wi-Fi du robot** |
|---|---|---|
| Il faut | Un câble USB-A → USB-C (REV-11-1232) et **REV Hardware Client 2** installé | Rien d'autre qu'un navigateur |
| L'ordinateur garde Internet | ✅ | ❌ |
| Sert aussi à mettre à jour les hubs | ✅ | ❌ |

### Méthode A : câble USB et REV Hardware Client

1. Installer **REV Hardware Client 2** (une fois, à la maison) : <https://rhc2.revrobotics.com/download/download.html>. Windows 10 ou 11, macOS 15 ou plus, ou Linux.
2. Brancher le câble entre l'ordinateur et le port **USB-C du Control Hub**, robot allumé.
3. Ouvrir REV Hardware Client 2. Le Control Hub apparaît dans **Connected Devices** (onglet Hardware) : le choisir.
4. Sous **Program & Manage**, cliquer **Open Console**. La console s'ouvre : passer à l'étape 3.

<details markdown="block">
<summary>😕 Ça marche pas ? (méthode A)</summary>

| Ce que je vois | Pourquoi | Quoi faire |
|---|---|---|
| Aucun appareil dans REV Hardware Client | Câble qui ne fait que charger, ou branché sur un hub ou sur le port de charge d'un dock | Un câble de données, branché directement sur l'ordinateur |
| On voit le **Driver Hub**, pas le Control Hub | Le câble est sur le Driver Hub : d'après la doc REV, on peut alors le mettre à jour, mais pas ouvrir la console du robot | Brancher le câble sur le **Control Hub** (ou passer par la méthode B) |
| Le Control Hub apparaît, mais pas de bouton « Open Console » | Application Robot Controller arrêtée, ou trop ancienne | Attendre la fin du démarrage ; mettre à jour le Control Hub depuis REV Hardware Client |
| REV Hardware Client refuse les appareils | Le logiciel demande un firmware récent (26.x ou plus) | Faire la mise à jour proposée, à la maison (il faut Internet) |
| Ne s'installe pas sur Mac | macOS plus ancien que 15 | Méthode B, ou un autre ordinateur |

</details>

### Méthode B : le Wi-Fi du robot

1. Trouver le nom du réseau : il est en haut du Driver Hub (`Network: …`).
2. Le **mot de passe** est dans le Teams de l'équipe. On le trouve aussi sur le Driver Hub (⋮ → **Program & Manage**) ou sur l'étiquette du Control Hub.
3. Sur l'ordinateur : menu Wi-Fi → ce réseau.
4. Dans le navigateur, ouvrir <http://192.168.43.1:8080>.

**Ça a marché si** l'ordinateur est connecté, avec la mention « pas d'Internet ». C'est normal : le robot ne donne pas Internet.

<details markdown="block">
<summary>😕 Ça marche pas ? (méthode B)</summary>

| Ce que je vois | Pourquoi | Quoi faire |
|---|---|---|
| Le réseau n'apparaît pas | Le Control Hub est éteint, ou c'est un réseau 5 GHz que l'ordinateur ne voit pas | Vérifier le Driver Hub ; s'approcher du robot |
| L'ordinateur se reconnecte tout seul à un autre réseau | Il préfère un réseau qui a Internet | Désactiver la connexion automatique de l'autre réseau, le temps de la séance |
| La page ne charge pas | L'ordinateur n'est pas sur le Wi-Fi du robot | Vérifier le Wi-Fi de l'ordinateur |
| Le navigateur cherche sur Internet | `https://` au lieu de `http://`, ou adresse mal tapée | Taper exactement `http://192.168.43.1:8080` |

</details>

## Étape 3 : la console du robot

**Pourquoi** : c'est là qu'on écrit et compile le code.

On voit la **Robot Controller Console**, avec les onglets **Blocks**, **OnBot Java** et **Manage** en haut.

**Ça a marché si** la page s'affiche avec ces onglets.

<details markdown="block">
<summary>😕 Ça marche pas ?</summary>

| Ce que je vois | Pourquoi | Quoi faire |
|---|---|---|
| Page blanche dans un vieux navigateur | Navigateur trop ancien | Chrome, Edge, Firefox ou Safari à jour |
| La page se fige | Le robot a été éteint, ou le câble a bougé | Rebrancher, puis recharger la page |

</details>

## Étape 4 : écrire l'OpMode

**Pourquoi** : un OpMode est un programme que le Driver Hub peut lancer. Celui-ci affiche seulement du texte.

### En Java (OnBot Java)

1. Onglet **OnBot Java** → le **+** (New File).
2. Nom du fichier : `Bonjour`. Dossier : `org/firstinspires/ftc/teamcode`. Valider.
3. Remplacer tout le contenu par :

```java
package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@TeleOp(name = "Bonjour", group = "Tutoriel")
public class Bonjour extends LinearOpMode {
  @Override
  public void runOpMode() {
    telemetry.addLine("Bonjour ! J'attends START.");
    telemetry.update();
    waitForStart();

    while (opModeIsActive()) {
      telemetry.addData("Temps depuis START", "%.1f s", getRuntime());
      telemetry.addData("Stick gauche Y", gamepad1.left_stick_y);
      telemetry.update();
    }
  }
}
```

- `@TeleOp(name = …)` : le nom affiché dans la liste du Driver Hub.
- `waitForStart()` : le programme attend qu'on appuie sur START.
- `telemetry` : le texte envoyé au Driver Hub.
- `while (opModeIsActive())` : **la boucle du robot**, qui tourne environ 50 fois par seconde. Voir [La boucle du robot](../notions/boucle-robot.md).

⚠️ Le nom de la classe (`Bonjour`) doit être **exactement** le nom du fichier.

### Ou en Blocks

1. Onglet **Blocks** → **Create New OpMode**. Nom : `Bonjour`. Sample : `BasicOpMode_Linear`. OK.
2. Dans la boucle `repeat while opModeIsActive`, glisser un bloc **telemetry.addData** (catégorie *Utilities* → *Telemetry*). Clé : `Bonjour`, valeur : un bloc texte.
3. **Save OpMode**.

Pour savoir ce qu'il y a dans le fichier : [tutoriel 3](ftc-3-fichiers-blocks.md).

## Étape 5 : compiler

**Pourquoi** : le Control Hub transforme le Java en programme. Blocks n'a pas besoin de cette étape.

1. Dans OnBot Java, la **clé à molette** (Build Everything), en bas à droite.
2. Attendre le message en bas.

**Ça a marché si** le message dit **« Build SUCCEEDED! »**.

<details markdown="block">
<summary>😕 Ça marche pas ?</summary>

OnBot Java compile **tous les fichiers ensemble**. Une erreur dans **n'importe quel** fichier empêche tout le reste. Lire la liste des erreurs : chaque ligne donne le fichier et la ligne (par exemple `Test.java(8:24)`).

| Message | Pourquoi | Quoi faire |
|---|---|---|
| `class X is public, should be declared in a file named X.java` | Le nom de la classe et le nom du fichier diffèrent | Renommer le fichier, ou la classe |
| `unclosed string literal`, `reached end of file while parsing` | Un guillemet ou une accolade manque, souvent un collage raté | Ouvrir le fichier à la ligne donnée ; enlever ce qui a été collé par erreur |
| `package org.firstinspires.ftc.vision.tfod does not exist` | TensorFlow (TFOD) a été **retiré du SDK 12** | Mettre ce fichier de côté (le déplacer hors de `teamcode`), le récrire sans TFOD |
| `cannot find symbol … variable id`, `metadata`, `center` (AprilTag) | Depuis le SDK 12, ces champs sont dans `AprilTagSingleDetection` | Voir le [tutoriel 2](ftc-2-camera-apriltag.md#avec-le-sdk-12) |
| L'erreur est dans un fichier qu'on n'a pas touché | Fichier d'une autre personne, ou exemple ancien | Le mettre de côté (pas l'effacer), compiler, prévenir son auteur |

</details>

## Étape 6 : lancer l'OpMode

**Pourquoi** : le Driver Hub dit au Control Hub de démarrer le programme.

1. Sur le Driver Hub, toucher la **flèche de la liste TeleOp** (à droite), et choisir **« Bonjour »**.
2. Toucher **INIT**. La télémétrie affiche « Bonjour ! J'attends START. »
3. Toucher **START** (le triangle). La télémétrie affiche le temps et le stick gauche : bouger le stick pour le voir changer.
4. Toucher **STOP** (le carré) pour arrêter.

**Ça a marché si** le temps augmente et la valeur du stick change.

<details markdown="block">
<summary>😕 Ça marche pas ?</summary>

| Ce que je vois | Pourquoi | Quoi faire |
|---|---|---|
| « Bonjour » n'est pas dans la liste | La compilation a échoué, ou la liste n'est pas à jour | Refaire l'étape 5 ; sur le Driver Hub, ⋮ → **Restart Robot** |
| Il est dans la liste Autonomous, pas TeleOp | `@Autonomous` au lieu de `@TeleOp` | Changer l'annotation, recompiler |
| Le stick reste à 0 | La manette n'est pas « gamepad1 » | Sur la manette : **Start + A** pour la déclarer comme gamepad1 (Start + B pour gamepad2) |
| La manette n'est pas reconnue | Elle n'est pas branchée sur le Driver Hub | Les manettes se branchent sur le **Driver Hub** (USB-A), pas sur le Control Hub |
| « Version mismatch » entre Driver Station et Robot Controller | Les deux applications n'ont pas la même version | Mettre les deux à jour avec **REV Hardware Client 2** (voir le [code FTC](../ftc/README.md#le-matériel-rev-des-équipes-ftc)) |

</details>

---

**Bravo !** Tu sais maintenant mettre du code sur un robot FTC. Suite : [Tutoriel 2 : brancher une caméra et lire un AprilTag](ftc-2-camera-apriltag.md).
