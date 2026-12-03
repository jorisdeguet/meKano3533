---
title: "Roadmap"
parent: "Organisation"
nav_order: 1
---
# Roadmap — équipe 3533

_Mise à jour le 2026-11-28. Objectif actuel de l'équipe : **le mouvement (les roues) et la vision**._

Chaque robot suit les mêmes étapes, dans cet ordre. On ne passe à l'étape suivante que quand la précédente est validée.

1. **Connexion** : on joint le contrôleur depuis le Mac, et le Driver Station se connecte.
2. **Inventaire** : on connaît le matériel, les IDs CAN et l'état du code.
3. **Moteurs un par un** : chaque moteur tourne, dans le bon sens, robot sur cales.
4. **Conduite** : le swerve (ou le châssis) roule correctement au sol.
5. **Vision** : la caméra voit les AprilTags et les balles, et le robot s'aligne dessus.
6. **Migration vers le futur matériel, le SystemCore de Limelight (WPILib 2027)** : l'équipe va sans doute en recevoir un (annoncé le 2026-11-28 ; développé par Limelight Vision avec Raspberry Pi, voir [la doc WPILib](https://docs.wpilib.org/en/2027/docs/software/systemcore-info/systemcore-introduction.html)). À préparer :
   - [ ] Choisir le robot qui le recevra (Lulu ou un autre).
   - [ ] Vérifier que les SPARK Flex/MAX, le Pigeon 2 et la Limelight sont compatibles avec le SystemCore et WPILib 2027, et que les firmwares sont à jour.
   - [ ] Porter `test-moteurs` vers WPILib 2027 : c'est un bon premier programme pour valider le nouveau contrôleur.
   - [ ] Vérifier comment le Mac s'y connecte (Driver Station, déploiement) : la procédure de [MANUEL_MAC.md](robots/lulu/test-moteurs/MANUEL_MAC.md) est propre au roboRIO.

---

## Prérequis communs (bloquent tous les robots)

- [x] **Permissions macOS « Réseau local » et « Surveillance de l'entrée »** pour Terminal, voir [MANUEL_MAC.md](robots/lulu/test-moteurs/MANUEL_MAC.md). Sans elle, ni OpenDS ni `gradlew deploy` ne peuvent parler au robot (`No route to host`), alors que `ping` et `ssh` fonctionnent.
  Réglages Système → Confidentialité et sécurité → Réseau local : activer **Terminal**, **Claude** et **java** s'ils apparaissent, puis relancer ces apps.
- [ ] **Charger les batteries** (procédure et chargeur : voir [les questions](questions-bastien-dionne.md)). Il faut plus de 12,5 V pour les tests moteurs.
- [x] **Mot de passe Wi-Fi** de la radio de Lulu : obtenu le 2026-11-28 (dans le Teams de l’équipe, jamais sur ce site). Celui de HankLeTank reste à confirmer.
- [ ] **Accès GitHub** au code source 2026 (`MAXSwerve-Java-Code`).
- [ ] **Driver Station** : portable Windows d'équipe ou OpenDS sur Mac (atelier seulement).
- USB vers le roboRIO : ne fonctionne pas sur Mac (pilote CDC-EEM non chargé). On reste en Ethernet.

---

## Lulu (roboRIO 1, swerve REV MAXSwerve, Limelight)

Dossier : [robots/lulu/](robots/lulu/)

### ✅ Fait
- Connexion Ethernet, câble radio ↔ roboRIO remplacé (0 % de perte).
- Inventaire complet : [inventaire.md](robots/lulu/inventaire.md).
- Disque du roboRIO nettoyé (99 % → 72 %).
- Les 8 contrôleurs des roues répondent sur le CAN (firmware v25.0.4, aucun défaut).
- Programme de test « un bouton = un moteur » installé et redémarré le 2026-11-28 : [test-moteurs/](robots/lulu/test-moteurs/README.md).

### En cours : étape 3, moteurs un par un
- [x] Permissions macOS et connexion OpenDS : marche le 28/11, voir [MANUEL_MAC.md](robots/lulu/test-moteurs/MANUEL_MAC.md).
- [x] Moteurs 5 à 8 (orientation) : ✅ environ 1000 tr/min à 10 %.
- [ ] Moteurs 1 à 4 (propulsion), boutons 1 à 4 : à tester avec une batterie chargée.
- [ ] Robot sur cales, manette en mode **D**, Enable en TeleOp, boutons 1 à 8 : noter ✅ ou ❌ et le sens de chaque moteur.
- [ ] Vérifier le sens des roues et l'orientation des modules par rapport aux offsets du code.
- [ ] Mettre le firmware des SPARK à jour (2026 ?) avec REV Hardware Client.

### Ensuite : étape 4, conduite
- [ ] Récupérer le code source 2026, passer les IDs 1 à 4 en `SparkFlex`, retirer l'intake et le shooter démontés.
- [ ] Remettre le programme 2026 (commande dans le README du test) et tester la conduite sur cales, puis au sol.
- [ ] Vérifier le Pigeon 2 (cap) et l'odométrie.

### Étape 5, vision
- [ ] Switch Ethernet avec plus de ports, pour brancher la Limelight et un portable en même temps.
- [ ] Nom NT : `limelight-oofcam` dans la caméra, `limelight` dans le code. Aligner les deux.
- [ ] IP fixe pour la Limelight (`10.35.33.11`).
- [ ] Porter les primitives de [vision/](vision/README.md) (balles par couleur, AprilTags 36h11) en pipelines Limelight, puis tester l'alignement.
- [ ] Exemples de départ : `limelight-lib-java`, puis `limelight-examples`, puis `limelight-megatag2-tuto`, voir [exemples/](exemples/README.md).

---

## Achat de caméras Limelight (prévu)

L'équipe vise l'achat d'autres caméras Limelight. Pistes (plusieurs Limelight, webcams, switch) et **schéma Ethernet** : [vision/materiel-cameras.md](vision/materiel-cameras.md). Avant de commander :
- [ ] Choisir le modèle, et vérifier sa compatibilité avec le **SystemCore de Limelight** (voir `exemples/externes/systemcore-testing/LimelightVision.md`).
- [ ] Combien par robot ? Avec plusieurs caméras (avant et arrière), la position sur le terrain est meilleure grâce aux AprilTags (MegaTag2).
- [ ] Prévoir un **switch Ethernet** : il manque déjà un port sur Lulu.
- [ ] Convention de nommage et d'adresses : `limelight-<robot>-<position>`, IP fixes `10.35.33.11`, `.12`, `.13`…
- [ ] Prévoir les supports de montage et noter la position exacte de chaque caméra (hauteur, angle) : le code en a besoin.

---

## HankLeTank (châssis « tank »)

**Démonté le 2026-12-03** : les pièces servent à un autre projet. Le plan ci-dessous est en pause ; il resservira pour un prochain robot tank.

4 roues fixes, conduite différentielle, roboRIO 2, PDP CTRE, 4 SPARK MAX. Documenté le 2026-11-28 d'après des photos : voir l'[inventaire](robots/hankletank/inventaire.md) et le [schéma](robots/hankletank/schema/index.html).

### Étape 1, connexion (prochaine session)
- [ ] **Lulu éteinte** : les deux robots ont sans doute les mêmes adresses 10.35.33.x.
- [ ] `ping 10.35.33.2`, puis `ssh admin@10.35.33.2`. Noter l'image, le programme installé et le disque libre.
- [ ] Mot de passe Wi-Fi de sa radio (OpenMesh, OM5P-AC ?).

### Étape 2, inventaire
- [ ] Relever les IDs CAN des 4 SPARK MAX, et lesquels sont à gauche ou à droite.
- [ ] Compter les NEO : 2 visibles, sans doute 4.
- [ ] Trouver la source d'alimentation de la radio. Suivre le câble CAN qui pend et le connecteur blanc libre.

### Étapes 3 à 5
- [ ] Adapter `test-moteurs` : copier le projet de Lulu et mettre 4 `SparkMax` dans la liste `MOTEURS`.
- [ ] Conduite : `DifferentialDrive` de WPILib (arcade ou tank), à 10 % puis plus.
- [ ] Vision : le banc d'essai idéal pour les **webcams USB** (voir [la note caméra](vision/camera-driver-station.md)).

---

## Robot 3 (à identifier)

Même plan que HankLeTank. À commencer une fois que Lulu roule, pour réutiliser la procédure et le programme de test.

- [ ] Identifier le robot et son contrôleur.
- [ ] Inventaire dans `robots/<nom>/`.
- [ ] Test moteurs, conduite, vision.
- [ ] Si c'est un **SystemCore** : en faire le banc d'essai de la migration WPILib 2027.
