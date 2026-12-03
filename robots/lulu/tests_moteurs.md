---
title: "Tester les moteurs de Lulu"
parent: "Lulu"
grand_parent: "Robots"
nav_order: 2
---
# Tests individuels — Lulu (équipe 3533) (roboRIO, code 2026)

On utilise le programme déjà présent sur le robot (`MAXSwerve-Java-Code 2026.jar`), piloté par **OpenDS** sur Mac avec la manette **Logitech F310** branchée en USB.

## 0. Sécurité (avant tout Enable)

- [ ] Robot **sur cales**, roues dans le vide.
- [ ] Personne à côté de l'intake ni du shooter.
- [ ] Une main près de la touche **Espace** : c'est l'arrêt d'urgence (E-Stop) d'OpenDS. **Entrée** désactive le robot.
- [ ] Batterie chargée, à plus de 12,5 V.

## 1. Lancer le Driver Station

Mettre l'interrupteur de la F310 **sur X** (et non sur D). Ensuite, dans un terminal :

```sh
cd ~/Documents/GitHub/meKano3533/outils/opends
java -jar open-ds-v0.3.1.jar
```

Dans OpenDS :
1. Numéro d'équipe : **3533**.
2. Vérifier les voyants : *Robot Comms* et *Robot Code* doivent être verts.
3. Onglet joysticks : la F310 doit être au **port 0**. Bouger les sticks pour vérifier.
4. Mode **TeleOp**, puis **Enable**.

> ⚠️ OpenDS n'est pas le Driver Station officiel. Il est interdit en compétition. Pour l'atelier, il fait l'affaire.

## 2. Tests par fonction (manette)

Les IDs CAN viennent de `inventaire.md`. Noter ✅ ou ❌ et ce qui a été observé.

| # | Commande | Moteurs concernés (CAN) | Attendu | Résultat |
|---|---|---|---|---|
| 1 | Stick gauche avant/arrière | 1, 2, 3, 4 (propulsion) | Les 4 roues tournent dans le même sens | |
| 2 | Stick gauche gauche/droite | 5, 6, 7, 8 (orientation) | Les 4 modules pivotent ensemble | |
| 3 | Stick droit | 1–8 | Les modules se mettent en rotation | |
| 4 | Start | 5–8 | Roues en X | |
| 5 | Back | — (Pigeon 10) | Remise à zéro du cap (rien ne bouge) | |
| 6 | Y | 20 (déploiement intake) | Le bras descend, puis s'arrête sur la fin de course DIO 1 | |
| 7 | Clic stick gauche | 20 | Le bras remonte, puis s'arrête sur la fin de course DIO 0 | |
| 8 | X (maintenu) | 21 (rouleaux intake) | Les rouleaux aspirent | |
| 9 | A (maintenu) | 21 et 30 | Rouleaux et convoyeur | |
| 10 | B (maintenu) | 21 et 30 | Rouleaux et convoyeur (sens inverse ?) | |
| 11 | Bumper droit (maintenu) | 32, puis 31 et 30 | Le shooter accélère, puis l'indexeur et le convoyeur alimentent | |

La correspondance des boutons a été lue dans le code compilé : elle est **à confirmer** pendant le test.

## 3. Si un moteur ne réagit pas

1. Regarder la LED du contrôleur.
   - Magenta ou cyan clignotant : pas de CAN.
   - Orange ou bleu fixe : OK, désactivé.
   - Vert ou rouge : il tourne.
2. Vérifier le câble CAN (jaune et vert) et l'alimentation sur le PDH.
3. Les IDs **1, 2, 3, 4, 20, 21, 31, 32** sont signalés comme « pas des SPARK MAX » (probablement des SPARK Flex). Si l'un d'eux se comporte bizarrement, c'est la première piste.

## 4. Pour tester moteur par moteur (étape suivante)

Il faut un petit programme de test qui fait tourner un seul ID CAN à la fois, à 10 %. Pour l'installer :
- Installer **WPILib 2026** sur le Mac (environ 2 Go).
- **Libérer de l'espace sur le roboRIO** avant de déployer : il ne reste que 4,7 Mo.
- Garder le programme actuel : il suffit de remettre `robotCommand` pour revenir en arrière.
