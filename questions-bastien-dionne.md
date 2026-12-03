---
title: "Questions pour Bastien"
parent: "Organisation"
nav_order: 4
---
# Questions pour Bastien Dionne

_Préparées le 2026-11-28 après le diagnostic de **Lulu**. Les réponses peuvent être notées directement sous chaque question._

## Les trois demandes principales

### 1. Mot de passe du Wi-Fi « 3533 »
Quel est le mot de passe du réseau Wi-Fi diffusé par la radio du robot ? Les trois robots ont-ils chacun une radio et un mot de passe différents ?

> Réponse : obtenu le 2026-11-28. Gardé hors du dépôt : voir le Teams de l’équipe.

### 2. Charger les batteries
- Quel chargeur utiliser, et où se trouve-t-il ?
- Quelle procédure suivre : réglages du chargeur, durée, tension visée ?
- Comment savoir qu'une batterie est pleine ou en fin de vie ? Avez-vous un testeur, type Battery Beak ?
- Y a-t-il des règles de sécurité ou un endroit dédié à la charge ?

Pour info : la batterie « 2023 n° 2 » était à **11,4 V** sur Lulu, ce qui est trop bas pour tester les moteurs.

> Réponse : FAIT

### 3. Accès GitHub
- Quelle est l'organisation ou quels sont les dépôts de l'équipe ?
- Où se trouve le **code source de 2026** (projet `MAXSwerve-Java-Code`) ?
- **Me donner un accès en écriture avec mon compte GitHub `jorisdeguet`** : sur le dépôt, Settings › Collaborators, ou bien en m'ajoutant à l'organisation de l'équipe.

> Réponse :

## Autres points relevés pendant le diagnostic

- **Moteurs des roues de Lulu** : les IDs CAN 1 à 4 sont-ils bien des **SPARK Flex avec moteurs Vortex** ? Le code les déclare en SPARK MAX, et le robot affiche une alerte à chaque démarrage.
- **Limelight** : son nom est `limelight-oofcam`, mais le code lit la table `limelight`. Lequel des deux faut-il changer ? Peut-on lui mettre une IP fixe (`10.35.33.11`) ?
- **Logs du roboRIO** : le disque est plein à 99 %. Peut-on supprimer les journaux du **26 mars 2026** (environ 104 Mo de `.hoot`) et les deux vieux `.jar` (`FRC2026A-Imported`, `MAXSwerve-Java-Template`) ?
- **Switch Ethernet** : l'équipe en a-t-elle un petit en 12 V, pour brancher la Limelight et un portable en même temps ?
- **Driver Station** : y a-t-il un portable Windows d'équipe avec le Driver Station officiel ?
- **Les deux autres robots** : quels sont leurs noms, leur état, et le contrôleur de chacun (roboRIO ou SystemCore) ?

FUTUR matériel SystemCore de LimeLight
