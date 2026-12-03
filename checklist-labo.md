---
title: "Checklist d’une séance au labo"
parent: "Organisation"
nav_order: 3
---
# Checklist : une après-midi au labo (Mac, Quest, robots)

_Écrite le 2026-12-03, pour la sortie du jour : diagnostic de HankLeTank, démo des simulateurs aux équipes FTC et FRC, webcams et AprilTags sur le Control Hub. Réutilisable : cocher sur une copie. Ce fichier n'est pas publié sur le site._

**Principe** : au labo, on ne compte pas sur le Wi-Fi ni sur Internet. Un petit routeur fait un réseau local entre le Mac et le Quest. Le robot FRC passe par le câble Ethernet.

## 1. À la maison, avant de partir (c'est là qu'on peut télécharger)

### Matériel à charger et à emporter

- [ ] **Quest** chargé à 100 %, avec son chargeur et un câble USB-C assez long (plan B : casque branché au Mac).
- [ ] **Manettes du Quest** : 2 piles AA (une par manette), plus **2 piles de rechange**.
- [ ] **Mac** chargé, avec son chargeur.
- [ ] **Adaptateur USB-C → Ethernet** et un **câble Ethernet** (pour la radio de HankLeTank).
- [ ] **Routeur** avec son bloc d'alimentation (et une rallonge ou une multiprise).
- [ ] Manette F310 ou Xbox (pour piloter les simulateurs sur le Mac).
- [ ] **AprilTags imprimés**, ruban adhésif, **ruban à mesurer** (pour vérifier les distances).
- [ ] Webcams USB, si ce ne sont pas celles du labo.
- [ ] Cales pour mettre les robots roues dans le vide.

### Préparer le routeur (à faire et à essayer à la maison)

_Fait le 2026-12-03 : routeur D-Link WBR-2310, Wi-Fi `pipo` en WPA2-AES (mot de passe dans le Teams de l’équipe), adresses `192.168.50.x`, réglages sur <http://192.168.50.1>. Le Mac branché en Ethernet a reçu `192.168.50.101` : l'adresse peut changer, `serve-https.sh` affiche la bonne._

- [ ] Brancher le routeur **sans câble Internet**. Il n'en a pas besoin pour faire un réseau local.
- [ ] Dans sa page de réglages : un nom de Wi-Fi (par exemple `labo3533`), un mot de passe WPA2, et le DHCP activé.
- [ ] Adresses en `192.168.50.x` ou `192.168.1.x`. **Pas** `10.35.33.x`, qui est celle des robots FRC, ni `192.168.43.x`, celle du Control Hub FTC.
- [ ] Désactiver « l'isolation des clients » (*AP isolation* ou *client isolation*) si l'option existe. Sinon, le Quest ne voit pas le Mac.
- [ ] Mac et Quest sur le Wi-Fi `labo3533`. Le Quest dira « pas d'Internet » : choisir de **rester connecté**.
- [ ] Sur le Mac, à la racine du dépôt :

  ```bash
  labo-vr/serve-https.sh
  ```

  La première fois, macOS demande si Python peut recevoir des connexions : répondre **Autoriser**.
- [ ] Dans le navigateur du Quest, ouvrir l'adresse affichée (`https://192.168.x.x:8443/labo-vr/`), puis accepter l'avertissement de certificat (Advanced → Proceed). Ensuite, **ENTER VR**.
- [ ] Essayer aussi `/labo-vr/ftc/` et `/labo-vr/entrainement-visee.html`.

### Préparer le Mac

- [x] three.js et les modèles des manettes du Quest sont copiés dans `labo-vr/vendor/` : les pages marchent sans Internet (vérifié le 2026-12-03).
- [x] La simulation WPILib compile hors ligne (`./gradlew build --offline`, vérifié le 2026-12-03).
- [ ] Plan B casque par câble : brancher le Quest au Mac, accepter « Autoriser le débogage USB » dans le casque, puis vérifier que `adb devices` le montre.
- [x] `scrcpy` 5.0.1 installé le 2026-12-03 (voir l'écran du Control Hub sur le Mac, `ftc/README.md`).
- [x] REV Hardware Client 2 (1.5.0) installé le 2026-12-03 : mises à jour du Control Hub et du Driver Hub depuis le Mac (voir `ftc/README.md`).
- [ ] Facultatif : le mot de passe Wi-Fi de HankLeTank, s'il est connu (sinon, on passe par l'Ethernet).

## 2. Au labo : démo des simulateurs

- [ ] Brancher le routeur. Mac et Quest sur `labo3533`, puis lancer `labo-vr/serve-https.sh` sur le Mac.

| Démo | Sur le Mac | Dans le Quest |
|---|---|---|
| Terrain FTC, conduite libre | — | `https://<Mac>:8443/labo-vr/ftc/` |
| Terrain FTC piloté par le **code Java** | `labo-vr/ftc/code-sim/lancer.sh` | Même adresse : le panneau « Control Hub simulé » passe à « Branché ». Choisir l'OpMode, puis INIT et START |
| Terrain FRC, conduite et suivi d'AprilTag | — | `https://<Mac>:8443/labo-vr/` |
| Terrain FRC piloté par le **code WPILib** | Simulation WPILib (voir `labo-vr/README.md`, section 4) | **Sur l'écran du Mac** seulement. Dans le casque, il faut le câble : `adb reverse` des ports 8123 et 5810, puis `http://localhost:8123/labo-vr/` |
| Entraînement de visée | — | `https://<Mac>:8443/labo-vr/entrainement-visee.html` |

- Montrer aux FTC :
  - l'OpMode **« Téléop : modes de conduite »** : changer de mode avec la croix gauche / droite, ou les touches `[` et `]` au clavier ;
  - l'**« Auto : tir dans la ruche »**.

## 3. Au labo : HankLeTank (diagnostic)

Suivre « Prochaine session : se connecter » dans `robots/hankletank/inventaire.md`. En résumé :

- [ ] **Lulu éteinte** : les deux robots ont sans doute les mêmes adresses.
- [ ] Batterie au-dessus de 12,5 V, et **robot sur cales** avec les 4 roues dans le vide.
- [ ] Mac en Ethernet sur la radio. Le Wi-Fi peut rester sur le routeur : ce sont deux réseaux différents.
- [ ] `ping 10.35.33.2`, puis `ssh admin@10.35.33.2`.
- [ ] Relever l'image du roboRIO, le programme dans `/home/lvuser`, les IDs CAN, les fins de course. Remplir les « ? » de l'inventaire.
- [ ] Rappel : pas de connexion USB au roboRIO depuis le Mac (le pilote de macOS ne se charge pas).
- [ ] Un test moteur seulement avec un humain au Driver Station, robot sur cales, à 10 % de puissance.

## 4. Au labo : Control Hub FTC, webcams et AprilTags

Tout est dans `ftc/README.md` et, pas à pas avec copies d'écran, dans [le tutoriel FTC 2](tutoriels/ftc-2-camera-apriltag.md). En résumé :

- [ ] Brancher les webcams sur le Control Hub. Driver Hub → Configure Robot → Scan, puis les nommer `Webcam 1` et `Webcam 2`.
- [ ] Mesurer le carré noir d'un tag imprimé.
- [ ] Mac sur le Wi-Fi du Control Hub, puis ouvrir <http://192.168.43.1:8080> → OnBot Java. Le Mac quitte alors le routeur : faire les démos VR avant ou après.
- [ ] D'abord l'exemple `ConceptAprilTagEasy`, puis `DiagnosticCameras.java`, avec la bonne taille de tag.
- [ ] Driver Hub, pendant INIT : ⋮ → Camera Stream. Noter les FPS, les IDs vus, et la distance mesurée à 50 cm et à 100 cm.
- [ ] DeDe (robot mecanum) : `TeleOpModesConduite` avec ses noms de moteurs, **sur cales**, avec `PUISSANCE_MAX` à 0,3.

## 5. Avant de partir du labo

- [ ] Noter les résultats, avec la date, dans `robots/hankletank/inventaire.md` et dans `ftc/README.md`.
- [ ] Batteries des robots à la recharge, robots éteints.
- [ ] Ramasser le routeur, les câbles, les piles et les tags.
