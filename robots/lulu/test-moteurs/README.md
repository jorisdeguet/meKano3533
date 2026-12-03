---
title: "Le programme de test des moteurs"
parent: "Lulu"
grand_parent: "Robots"
nav_order: 4
---
# Programme de test de Lulu : un bouton = un moteur

Installé sur le roboRIO le 2026-11-28. **Il remplace le programme 2026 tant qu'on n'y revient pas** (voir plus bas).

| Bouton (manette port 0, mode D) | Moteur | CAN | Contrôleur |
|---|---|---:|---|
| 1 | Propulsion arrière gauche | 1 | SPARK Flex + Vortex |
| 2 | Propulsion arrière droite | 2 | SPARK Flex + Vortex |
| 3 | Propulsion avant droite | 3 | SPARK Flex + Vortex |
| 4 | Propulsion avant gauche | 4 | SPARK Flex + Vortex |
| 5 | Orientation arrière gauche | 5 | SPARK MAX + NEO 550 |
| 6 | Orientation arrière droite | 6 | SPARK MAX + NEO 550 |
| 7 | Orientation avant droite | 7 | SPARK MAX + NEO 550 |
| 8 | Orientation avant gauche | 8 | SPARK MAX + NEO 550 |
| 9 ou 10 (en plus) | Inverse le sens | | |

**Résultat du 2026-11-28 :** les moteurs 5 à 8 (orientation) tournent tous à environ 1000 tr/min à 10 %. Ils sont commandés par les boutons 5 à 8, c'est-à-dire LB, RB, LT et RT en mode D. Les moteurs 1 à 4 (propulsion) restent à tester : il n'y avait plus de batterie.

- La vitesse est de 10 %. On peut la changer dans `SmartDashboard/Test/Vitesse`, avec un plafond de 30 % dans le code.
- La limite de courant est de 20 A. Rien n'est sauvegardé dans les contrôleurs.
- Les numéros de boutons du mode D ne correspondent pas aux lettres imprimées (A, B, X, Y). `Test/Boutons appuyés` affiche le numéro reçu par le robot.

## Lancer le test

➡️ **Sur Mac, suivre [MANUEL_MAC.md](MANUEL_MAC.md)** : permissions macOS, numéro d'équipe et correspondance des boutons.

Robot **sur cales**. Ensuite :

```sh
cd ~/Documents/GitHub/meKano3533/outils/opends && java -jar open-ds-v0.3.1.jar
```

Dans OpenDS : équipe 3533, mode TeleOp, puis Enable. **Espace** fait l'arrêt d'urgence.

## Compiler et installer

```sh
cd robots/lulu/test-moteurs
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./gradlew deploy
```

## Revenir au programme 2026

```sh
ssh admin@10.35.33.2 'echo "/usr/local/frc/JRE/bin/java -XX:+UseSerialGC -Djava.lang.invoke.stringConcat=BC_SB -Djava.library.path=/usr/local/frc/third-party/lib -jar \"/home/lvuser/MAXSwerve-Java-Code 2026.jar\" " > /home/lvuser/robotCommand && chown lvuser /home/lvuser/robotCommand && . /etc/profile.d/natinst-path.sh && /usr/local/frc/bin/frcKillRobot.sh -t -r'
```
