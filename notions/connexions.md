---
title: Connexions
parent: Notions de base
nav_order: 3
---

# Connexions : qui parle à qui

Avant de coder, il faut **joindre le robot**. Chaque robot a son schéma : quel câble (USB ou Ethernet), quel Wi-Fi (son nom, le **SSID**), et quelle adresse.

{: .astuce }
Les mots de passe Wi-Fi ne sont **jamais** sur ce site : ils sont dans le Teams de l'équipe.

## La règle à retenir

| Famille | Contrôleur | Pour coder, on se branche… | Le pilote parle au robot par… |
|---|---|---|---|
| **FTC (REV)** : DeDe | Control Hub | Plutôt en **USB** (câble USB-A → USB-C sur le Control Hub), ou sur son Wi-Fi | Le Wi-Fi du Control Hub, avec le **Driver Hub** |
| **FRC** : Lulu (et HankLeTank, démonté) | roboRIO + radio | Plutôt en **Ethernet** (câble RJ45 sur la radio), ou sur le Wi-Fi de la radio | La radio : Wi-Fi à l'atelier, réseau du terrain en compétition |
| **FRC, bientôt** | SystemCore de Limelight | **USB-C, Ethernet ou Wi-Fi intégré** : à confirmer quand on l'aura | Driver Station 2027 |

Pourquoi pas l'USB en FRC ? Le roboRIO a bien un port USB-B, mais **macOS n'a pas son pilote**, et par l'USB on ne voit que le roboRIO, pas la Limelight. L'Ethernet marche partout et voit tout le robot.

## Les types de liens

| Dans les schémas | Ce que c'est | Prise |
|---|---|---|
| Trait plein, « USB » | Câble USB. Attention aux câbles qui ne font que **charger** | USB-A (rectangle), USB-C (ovale), USB-B (carré, roboRIO) |
| Trait plein, « Ethernet » | Câble réseau RJ45 | Prise à clip. Sur Mac : adaptateur USB-C → Ethernet |
| Pointillé, « Wi-Fi » | Sans fil. Le nom entre « » est le SSID à choisir | — |
| « CAN » | Bus de fils **jaune et vert** qui relie les contrôleurs de moteurs, en chaîne | Connecteurs CAN |

## DeDe (FTC, REV)

```mermaid
flowchart TB
  PC["💻 Ordinateur<br/>REV Hardware Client 2<br/>ou navigateur"]
  CH["🟧 Control Hub (sur DeDe)<br/>crée le Wi-Fi « FTC-K4kY »<br/>192.168.43.1"]
  DH["🟩 Driver Hub<br/>INIT · START · STOP<br/>télémétrie, caméra"]
  MAN["🎮 Manettes"]
  ROB["⚙️ Moteurs, servos (fils)<br/>webcams (USB-A)<br/>IMU (dans le Hub)"]
  PC -- "A : câble USB-A → USB-C" --> CH
  PC -. "B : Wi-Fi « FTC-K4kY »<br/>adresse 192.168.43.1:8080" .-> CH
  CH <-. "Wi-Fi « FTC-K4kY »" .-> DH
  MAN -- "USB-A" --> DH
  CH --- ROB
```

- **A** : la méthode d'Isaac et de la doc REV. L'ordinateur garde Internet. Pas à pas : [tutoriel FTC 1](../tutoriels/ftc-1-premier-programme.md#méthode-a--câble-usb-et-rev-hardware-client).
- **B** : sans logiciel, mais l'ordinateur perd Internet.
- Pour les codeurs, il y a aussi `adb` par le Driver Hub : voir la [page de DeDe](../robots/dede/index.md#se-connecter).

## Lulu (FRC, swerve)

```mermaid
flowchart TB
  PC["💻 Ordinateur<br/>Driver Station, VS Code<br/>adresse 10.35.33.x"]
  MAN["🎮 Manette F310 (mode D)"]
  R["📡 Radio<br/>10.35.33.1<br/>Wi-Fi « 3533 »"]
  RIO["roboRIO<br/>10.35.33.2<br/>WPILib 2026"]
  LL["📷 Limelight<br/>limelight-oofcam<br/>10.35.33.52"]
  MOT["4 SPARK Flex (Vortex)<br/>4 SPARK MAX (NEO 550)<br/>Pigeon 2, PDH"]
  MAN -- USB --> PC
  PC -- "Ethernet (RJ45)" --> R
  PC -. "ou Wi-Fi « 3533 »" .-> R
  R -- Ethernet --> RIO
  R -- Ethernet --> LL
  RIO -- "bus CAN" --> MOT
```

Détails et problèmes : [page de Lulu](../robots/lulu/index.md#se-connecter). Avec plusieurs caméras, il faudra un switch : [schéma conseillé](../vision/materiel-cameras.md#schéma-ethernet-conseillé-piste-a).

## HankLeTank (FRC, tank)

{: .note }
HankLeTank a été démonté le 2026-12-03. Le schéma reste valable pour tout robot FRC à roboRIO.

```mermaid
flowchart TB
  PC["💻 Ordinateur<br/>Driver Station, VS Code<br/>adresse 10.35.33.x"]
  MAN["🎮 Manette F310 (mode D)"]
  R["📡 Radio OpenMesh<br/>10.35.33.1 (à vérifier)<br/>Wi-Fi : nom à noter"]
  RIO["roboRIO<br/>10.35.33.2 (à vérifier)"]
  MOT["4 SPARK MAX<br/>(4 roues fixes)"]
  MAN -- USB --> PC
  PC -- "Ethernet (RJ45)" --> R
  PC -. "ou Wi-Fi" .-> R
  R -- Ethernet --> RIO
  RIO -- "bus CAN" --> MOT
  PC -. "USB-B : Windows seulement<br/>172.22.11.2" .-> RIO
```

{: .attention }
Lulu et HankLeTank ont sans doute **les mêmes adresses**. On n'en allume qu'un seul à la fois.

## Bientôt : le SystemCore de Limelight

Le SystemCore remplacera le roboRIO (WPILib 2027). D'après la doc WPILib 2027 et les dépôts de test, encore en préparation :
- il a son **propre Wi-Fi** (SSID `SYSTEMCORE`, adresse `172.30.0.1`) ;
- un port **USB-C** pour l'ordinateur (`172.29.0.1` sur Mac et Linux, `172.28.0.1` sur Windows) ;
- de l'**Ethernet**, des ports USB-A, et des bus **CAN** ;
- une nouvelle **Driver Station 2027**.

```mermaid
flowchart LR
  PC["💻 Ordinateur<br/>Driver Station 2027<br/>WPILib 2027"]
  SC["SystemCore de Limelight<br/>Wi-Fi « SYSTEMCORE »<br/>172.30.0.1"]
  MOT["Moteurs, capteurs (CAN)<br/>caméras (USB ou Ethernet)"]
  PC -- "USB-C" --> SC
  PC -- "Ethernet" --> SC
  PC -. "Wi-Fi « SYSTEMCORE »" .-> SC
  SC -- "CAN, USB, Ethernet" --> MOT
```

{: .note }
À revoir quand on aura le SystemCore : l'USB redeviendra peut-être la façon simple de se brancher, comme en FTC. Rien de tout ça n'est encore essayé chez nous. Sources : [doc WPILib 2027](https://docs.wpilib.org/en/2027/docs/software/systemcore-info/systemcore-introduction.html), [dépôt de test WPILib](https://github.com/wpilibsuite/SystemcoreTesting).

<details markdown="block">
<summary>😕 Ça marche pas ?</summary>

| Ce que je vois | Pourquoi | Quoi faire |
|---|---|---|
| Le câble est branché, rien ne se passe | Câble USB qui ne fait que charger | Prendre un câble de données (souvent plus épais), étiqueté |
| Le Wi-Fi du robot n'apparaît pas | Robot éteint, encore en démarrage, ou radio pas alimentée | Attendre 1 minute ; regarder les LED |
| Je suis sur le Wi-Fi du robot et je n'ai plus Internet | Normal : le robot n'a pas Internet | FTC : méthode A (USB). FRC : Ethernet pour le robot, Wi-Fi pour Internet |
| FRC : rien ne répond à `10.35.33.2` | L'ordinateur n'a pas d'adresse `10.35.33.x`, ou deux robots sont allumés | Un seul robot allumé ; vérifier l'adresse de l'ordinateur |
| FRC sur Mac : roboRIO invisible en USB | Pas de pilote sur macOS | Passer par l'Ethernet |
| Sur Mac, Java ou Python : « No route to host » | Permission macOS « Réseau local » | Voir le [manuel Mac](../robots/lulu/test-moteurs/MANUEL_MAC.md) |

</details>
