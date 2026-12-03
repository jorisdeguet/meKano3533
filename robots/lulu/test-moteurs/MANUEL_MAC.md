---
title: "Tester les moteurs depuis un Mac"
parent: "Lulu"
grand_parent: "Robots"
nav_order: 3
---
# Manuel : tester les moteurs de Lulu depuis un Mac

Procédure qui a marché le 2026-11-28. Elle suit l'ordre des pièges rencontrés ce jour-là.

## 0. Avant de commencer

- Robot **sur cales**, roues dans le vide, personne à côté.
- Batterie au-dessus de **12,5 V** (le 28/11, environ 12,5 V au début du test).
- Mac relié à la radio du robot par **câble Ethernet** (adaptateur USB-Ethernet). Le Mac doit recevoir une adresse `10.35.33.x`.
- Manette **Logitech F310**, interrupteur à l'arrière sur **D**, branchée en USB **avant** de lancer OpenDS.
- ❌ **L'USB direct vers le roboRIO ne marche pas sur Mac**, car macOS ne charge pas le pilote. On passe toujours par l'Ethernet.

Pour vérifier le réseau :

```bash
ping -c 3 10.35.33.2
```

## 1. Permissions macOS (à faire une seule fois par Mac)

Réglages Système → **Confidentialité et sécurité** :

| Réglage | App à cocher | Sans lui |
|---|---|---|
| **Réseau local** | **Terminal** (et Claude si on déploie depuis Claude) | Java ne joint pas le robot (`No route to host`), alors que `ping` et `ssh` marchent. OpenDS ne se connecte pas et `gradlew deploy` échoue. |
| **Surveillance de l'entrée** | **Terminal** | OpenDS ne voit pas la manette. Le Terminal affiche en boucle `Couldn't create plugin for device interface`. |

⚠️ Après avoir coché une case, **quitter puis relancer** l'app (Cmd+Q). La permission ne compte qu'au lancement suivant. Une mise à jour de Java peut faire perdre la permission « Réseau local ».

## 2. Lancer OpenDS

```bash
cd ~/Documents/GitHub/meKano3533/outils/opends && java -jar open-ds-v0.3.1.jar
```

Dans la fenêtre OpenDS :

1. **Team Number : `3533`**, puis **Entrée**. ⚠️ C'est le piège principal : si le champ est vide, OpenDS cherche le robot à une adresse bidon et rien ne marche.
2. Ne pas cocher « Use USB ».
3. Onglet **Joysticks** : la manette apparaît au port 0 (sous le nom « Logitech Dual Action »).
4. Les voyants et la tension peuvent rester vides : OpenDS les affiche mal. Pour savoir si le robot est connecté, regarder l'onglet **Log**. Des lignes `Utilization %… Bus Off: 0.0` qui défilent veulent dire que le robot parle.

## 3. Faire tourner les moteurs

1. Onglet **Control** : **Teleoperated**, puis cocher **Enable**.
2. Maintenir un bouton = un moteur à 10 % de puissance. On relâche, il s'arrête.
3. **Espace** = arrêt d'urgence. Il faut ensuite redémarrer le code du robot avec « Restart Robot Code ». **Entrée** désactive simplement le robot.

### Boutons de la F310 en mode D

| Bouton (numéro reçu) | Sur la manette | Moteur | Testé le 28/11 |
|---:|---|---|---|
| 1 | X *(à confirmer)* | Propulsion arrière gauche (CAN 1) | pas encore |
| 2 | A *(à confirmer)* | Propulsion arrière droite (CAN 2) | pas encore |
| 3 | B *(à confirmer)* | Propulsion avant droite (CAN 3) | pas encore |
| 4 | Y *(à confirmer)* | Propulsion avant gauche (CAN 4) | pas encore |
| 5 | Bumper gauche LB | Orientation arrière gauche (CAN 5) | ✅ ~1000 tr/min |
| 6 | Bumper droit RB | Orientation arrière droite (CAN 6) | ✅ ~1000 tr/min |
| 7 | Gâchette gauche LT | Orientation avant droite (CAN 7) | ✅ ~1030 tr/min |
| 8 | Gâchette droite RT | Orientation avant gauche (CAN 8) | ✅ ~1060 tr/min |
| 9 ou 10 (en plus) | Back / Start | Inverse le sens | pas encore |

## 4. Voir ce que reçoit le robot (facultatif)

Ce script affiche en direct : robot activé ou non, boutons reçus, moteurs qui tournent et leur vitesse. Python est lui aussi bloqué par « Réseau local » : on passe donc par un **tunnel SSH** (`ssh` est un outil d'Apple, il n'est pas bloqué).

Une seule fois, pour installer la bibliothèque :

```bash
python3 -m venv ~/.venv-nt && ~/.venv-nt/bin/pip install pyntcore
```

Ensuite, dans un premier Terminal (laisser ouvert) :

```bash
ssh -N -L 15810:127.0.0.1:5810 admin@10.35.33.2
```

Puis dans un deuxième Terminal (affiche pendant 2 minutes) :

```bash
~/.venv-nt/bin/python ~/Documents/GitHub/meKano3533/outils/suivre_test_moteurs.py
```

Le mot de passe `admin` est vide : appuyer sur Entrée s'il est demandé.

## 5. Redéployer le programme de test

Normalement :

```bash
cd ~/Documents/GitHub/meKano3533/robots/lulu/test-moteurs && JAVA_HOME=$(/usr/libexec/java_home -v 21) ./gradlew deploy
```

Si gradle répond `Target roborio could not be found` / `No route to host`, c'est la permission « Réseau local » (étape 1). En attendant, on peut compiler, puis copier avec `scp` :

```bash
cd ~/Documents/GitHub/meKano3533/robots/lulu/test-moteurs && JAVA_HOME=$(/usr/libexec/java_home -v 21) ./gradlew jar && scp build/libs/test-moteurs.jar admin@10.35.33.2:/home/lvuser/test-moteurs.jar && ssh admin@10.35.33.2 'chown lvuser /home/lvuser/test-moteurs.jar; sync; . /etc/profile.d/natinst-path.sh; /usr/local/frc/bin/frcKillRobot.sh -t -r'
```

Ça ne marche que si le programme de test a déjà été installé une fois (la bibliothèque REV est alors sur le roboRIO). Le message `FRC_ConsoleTee: command not found` est sans gravité.

## 6. Ranger

1. Décocher **Enable**, puis fermer OpenDS.
2. Éteindre le robot (disjoncteur principal).
3. **Mettre la batterie en charge.**
