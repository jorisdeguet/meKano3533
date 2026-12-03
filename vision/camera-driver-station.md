---
title: "Caméra dans le Driver Station"
parent: "Vision"
nav_order: 1
---
# Voir la caméra du robot dans le Driver Station

_Question du coach, 2026-11-28 : peut-on voir l'image de la caméra du robot sur l'ordinateur du pilote ? Est-ce faisable, et quel débit faut-il ? Plus une piste : **plusieurs webcams simples à la place d'une Limelight**._

## Réponse courte

**Oui, c'est faisable**, et c'est courant en FRC. La seule vraie contrainte est le **débit** : en match, la bande passante de chaque robot est limitée. On règle donc la caméra en **petite image** (320 × 240), **peu d'images par seconde** (15 à 20) et en **compression JPEG** forte.

## Le débit

- **En match**, chaque équipe a un débit limité par la règle **R704** du manuel 2026. La doc WPILib parle de **7 Mbit/s** par robot (c'était 4 Mbit/s avant). ⚠️ À vérifier dans le manuel du jeu de l'année. Voir [Mesurer la bande passante (WPILib)](https://docs.wpilib.org/fr/stable/docs/networking/networking-introduction/measuring-bandwidth-usage.html).
- Ce débit sert à **tout** : commandes du Driver Station, NetworkTables, tableau de bord **et** vidéo. On vise donc **moins de 3 Mbit/s** pour la vidéo, toutes caméras comprises.
- Ordres de grandeur pour un flux MJPEG, **à mesurer chez nous** :

| Image | Images/s | Débit approximatif | En match ? |
|---|---:|---:|---|
| 160 × 120 | 15 | 0,3 à 0,5 Mbit/s | ✅ large marge |
| 320 × 240 | 15 | 1 à 2 Mbit/s | ✅ le bon compromis |
| 320 × 240 | 30 | 2 à 4 Mbit/s | ⚠️ limite, une seule caméra |
| 640 × 480 | 30 | 8 Mbit/s et plus | ❌ trop |

- À l'atelier, en Wi-Fi ou en Ethernet, il n'y a pas de limite. Il faut quand même **tester avec les réglages de match**, sinon on aura une surprise en compétition.
- En match, seuls certains **ports réseau** sont ouverts. Il faut utiliser les ports prévus pour les caméras, sans changer ceux des outils (Limelight, CameraServer). Liste dans la section réseau du manuel.

## Les trois façons de faire

| Solution | Comment on voit l'image | Pour | Contre |
|---|---|---|---|
| **Limelight** (Lulu) | Flux MJPEG sur le port 5800 (`http://10.35.33.52:5800`), à mettre dans Shuffleboard ou Elastic. La Limelight a un réglage de débit du flux et un mode image dans l'image (`LimelightHelpers.setStreamMode`). | Rien à coder, la vision tourne sur la caméra | Une caméra coûte cher, un seul angle de vue |
| **Webcam USB sur le roboRIO** | `CameraServer.startAutomaticCapture()` : une ligne de code. Voir l'exemple `quickvision`. | Pas cher, tout de suite | Le roboRIO 1 est lent : juste regarder, ou un AprilTag à faible cadence (`apriltagsvision`) |
| **Webcams USB + coprocesseur** (PhotonVision) | Chaque caméra a son flux, et PhotonVision en choisit la taille | Plusieurs caméras, AprilTags **et** blobs de couleur, aide à la visée | Il faut un coprocesseur (Orange Pi 5 ou Raspberry Pi 5) et calibrer chaque caméra |

Exemples téléchargés : voir [exemples/](../exemples/README.md#vision-avec-des-webcams-photonvision-ou-roborio).

## Plusieurs webcams au lieu d'une Limelight

**L'idée tient la route.** Beaucoup d'équipes utilisent **PhotonVision** sur un coprocesseur avec 2 à 4 caméras USB.

- **Ce qu'on gagne** : plusieurs angles de vue (avant, arrière, côtés), donc une meilleure position sur le terrain grâce aux AprilTags. Chaque caméra coûte beaucoup moins cher. On choisit l'objectif (grand angle).
- **Ce qu'on perd** : il faut un coprocesseur, son alimentation et un switch Ethernet. Il faut aussi **calibrer** chaque caméra (une feuille en damier, 10 minutes chacune). Plus de pièces veut dire plus de pannes possibles.
- **Le type de webcam** :
  - pour les **AprilTags en mouvement**, une caméra à **obturateur global** (*global shutter*, capteur OV9281 en noir et blanc) donne une image nette ;
  - pour les **blobs de couleur**, il faut une caméra **couleur** : une webcam ordinaire suffit.
- **Débit** : on n'envoie pas toutes les caméras au Driver Station. On en affiche **une seule** (celle du pilote). Les autres travaillent sans flux vidéo : seuls les résultats (angles, position) passent par NetworkTables, et ça ne pèse presque rien.
- **SystemCore de Limelight** : il a plus de puissance et des ports USB. Est-ce que PhotonVision ou la vision tournera directement dessus ? Réponse dans `exemples/externes/systemcore-testing/`. ⚠️ À vérifier avant d'acheter un coprocesseur.

## Plan d'essai (prochaine session)

1. **Lulu, Limelight** : ouvrir `http://10.35.33.52:5800` sur le Mac. Mesurer le débit pendant 10 secondes :
   ```bash
   curl -s --max-time 10 -o /dev/null -w '%{size_download}\n' http://10.35.33.52:5800/
   ```
   Le nombre affiché est en octets pour 10 s. Multiplier par 8 et diviser par 10 donne des bits par seconde.
2. **Une webcam USB sur le roboRIO** (HankLeTank est un bon banc d'essai) : déployer `quickvision`, régler 320 × 240 à 15 images/s et mesurer de la même façon (port 1181).
3. **Sur le Mac, sans robot** : brancher 2 webcams et tester les primitives de [vision/](README.md) (AprilTags, couleur) pour comparer les images.
4. Noter les débits mesurés ici, puis décider : Limelight seule, webcams, ou les deux.

> Résultats : _à remplir_
