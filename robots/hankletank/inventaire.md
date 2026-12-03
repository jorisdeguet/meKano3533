---
title: "Inventaire de HankLeTank"
parent: "HankLeTank"
grand_parent: "Robots"
nav_order: 1
---
# Inventaire matériel — HankLeTank (équipe 3533)

_Relevé le 2026-11-28 à l'atelier, **seulement d'après 5 photos**. On ne s'est pas encore connecté au robot : tout ce qui est marqué « ? » est à confirmer à la prochaine session.
Nom donné le 2026-11-28 : **HankLeTank**._

Schéma interactif : [schema/index.html](schema/index.html).

## En une phrase

Un châssis à **4 roues fixes** : aucune roue ne pivote. Le robot tourne **comme un tank**, en faisant tourner les roues de gauche et de droite à des vitesses différentes. Dans WPILib, ça s'appelle une **conduite différentielle** (`DifferentialDrive`).

## Orientation

Des flèches sont dessinées sur les plaques blanches des coins, et le coin avant droit porte « AVD ». Sur la photo vue de dessus, **l'avant est à droite**.

## Contrôleur et réseau

| Élément | Détail | État |
|---|---|---|
| Contrôleur | **roboRIO 2** (NI), étiquette « roboRIO 2 » visible | ✅ vu |
| Alimentation du roboRIO | Fils rouge et noir depuis le haut du PDP (sortie « Vbat CONTROLLER », fusible 10 A) | ✅ vu |
| Radio | Radio blanche OpenMesh (sans doute **OM5P-AC**), marquée « R5 » ? à la main, fixée par un collier sur une plaque à l'avant gauche | ? modèle à confirmer |
| Alimentation de la radio | Câble à fiche ronde (coudée) enroulé près du roboRIO | ? d'où vient ce câble (pas de VRM visible) |
| Ethernet | Un câble radio → roboRIO | ✅ vu |
| Adresse | Sans doute `10.35.33.2` (roboRIO) et `10.35.33.1` (radio), comme Lulu | ? à vérifier |
| Caméra | Aucune visible | — |
| Gyroscope | Aucun visible | — |

⚠️ **Lulu et HankLeTank ont sans doute les mêmes adresses** (10.35.33.x). On n'en allume **qu'un seul à la fois** quand on se connecte en Ethernet ou en Wi-Fi.

⚠️ Pour une **compétition**, FIRST demande maintenant la radio **VH-109** (Vivid-Hosting). L'OpenMesh convient pour l'atelier. À confirmer avec Bastien.

## Puissance

| Élément | Détail |
|---|---|
| Batterie | 12 V, étiquette « 2023 », sanglée à l'arrière gauche |
| Connecteur | Anderson SB50 rose |
| Disjoncteur principal | 120 A, sur le côté droit, maintenu avec du ruban rouge |
| Distribution | **PDP CTRE** (Cross The Road Electronics), 16 canaux |
| Disjoncteurs | 8 × **40 A** à réarmement automatique, sur les canaux 0 à 3 et 12 à 15. Canaux 4 à 11 vides. |
| Fusibles du haut | 10 A (roboRIO) et 20 A (VRM / PCM) |
| Terminaison CAN | Interrupteur « TERM RES ON/OFF » en bas du PDP : position à vérifier |
| Raccords moteurs | Connecteurs à levier (type Wago) orange et transparents |

## Moteurs et bus CAN

| N° écrit sur le SPARK | Contrôleur | Position sur la photo | CAN ID |
|---:|---|---|---|
| 1 | SPARK MAX | Avant droit, près du coin « AVD » | ? (sans doute 1) |
| 2 ? | SPARK MAX | Centre gauche, à côté du roboRIO, étiquette couverte de ruban | ? |
| 3 | SPARK MAX | Centre droit, sous le PDP | ? (sans doute 3) |
| 4 | SPARK MAX | Avant gauche, à côté de la radio | ? (sans doute 4) |

- **Moteurs** : 2 NEO sont visibles à l'arrière (un à gauche, un à droite), montés debout. Avec 4 SPARK MAX, il y a sans doute **4 NEO**, un par roue. Les deux autres seraient cachés sous les plaques avant. **À confirmer.**
- **Côté gauche ou droit** : on ne sait pas encore quels SPARK commandent la gauche et la droite. Ce sera le premier test.
- **CAN** : la chaîne jaune et verte part du roboRIO (connecteur « CAN L / H ») et finit au PDP.
- **Roues** : 4 roues blanches à moyeu noir, 2 par côté.
- **Fins de course (limit switches)** : il y en a peut-être. À chercher : ports **DIO** du roboRIO, et connecteur de données des SPARK MAX (entrées fin de course avant et arrière). Le connecteur blanc libre en est peut-être un.

## Ce que les photos montrent à corriger

| Point | Observation | Action |
|---|---|---|
| Câble CAN qui pend | Un câble jaune et vert sort du cadre sur le côté droit, avec un connecteur au bout. | Le suivre : est-ce une fin de chaîne ? Le ranger ou l'enlever. |
| Connecteur blanc libre | Un petit connecteur blanc (4 broches) traîne près du SPARK n° 1. | Trouver d'où il vient : capteur ou encodeur débranché ? |
| Étiquette du SPARK n° 2 | Couverte de ruban adhésif. | Ré-étiqueter avec son ID CAN. |
| Disjoncteur principal | Tenu par du ruban rouge. | Le visser sur une plaque, accessible. |
| Radio | Alimentation par fiche ronde, sans VRM visible. | Vérifier la source : la radio veut du 12 V stable. |
| Fils | Beaucoup de fils libres au-dessus de la plaque. | Attacher et étiqueter. |

## Prochaine session : se connecter

1. Brancher la batterie (au-dessus de 12,5 V), **Lulu éteinte**.
2. Brancher le Mac en Ethernet sur la radio, puis `ping 10.35.33.2`.
3. `ssh admin@10.35.33.2` : noter l'image du roboRIO, le programme présent dans `/home/lvuser`, le disque libre.
4. Regarder s'il y a des fins de course (DIO du roboRIO, connecteur des SPARK).
5. Relever les IDs CAN (code présent, ou REV Hardware Client sur Windows).
6. Remplir les « ? » de cette page.
7. Ensuite seulement : un test moteurs, un bouton = un moteur, **robot sur cales**, comme pour Lulu. Le robot est posé sur un tube alu sur la photo de la roue : vérifier que **les 4 roues** sont dans le vide.
