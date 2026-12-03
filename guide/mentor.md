---
title: "Guide mentor"
parent: "Guides"
nav_order: 1
---
# Guide mentor

[← Accueil](../index.md)

## Où on en est

Le plan complet, robot par robot, est dans la **[roadmap](../ROADMAP.md)**. En résumé :

| Robot | Étape | Prochaine action |
|---|---|---|
| Lulu | 3 sur 6, moteurs un par un | Tester les 4 moteurs de propulsion (boutons 1 à 4) avec une batterie chargée |
| HankLeTank | 1, connexion | Se connecter (Lulu éteinte), relever les IDs CAN, voir l'[inventaire](../robots/hankletank/inventaire.md#prochaine-session--se-connecter) |
| Robot 3 | 1, identification | Même chose, une fois Lulu au point |

## Ce qui bloque et attend une réponse

Les questions sont dans [questions-bastien-dionne.md](../questions-bastien-dionne.md). Les plus urgentes :
1. **Accès GitHub** au code 2026 et au dépôt de l'équipe.
2. **Batteries** : chargeur, procédure, testeur.
3. **Portable Windows** d'équipe : il faut le Driver Station officiel et REV Hardware Client.

## Décisions à prendre

- **SystemCore de Limelight** : quel robot le reçoit en premier ? Voir l'étape 6 de la [roadmap](../ROADMAP.md).
- **Caméras Limelight** : modèle, nombre par robot, switch Ethernet. Voir les [pistes matérielles et le schéma Ethernet](../vision/materiel-cameras.md).
- **Caméra dans le Driver Station** : demandée par le coach. Faisable, avec un débit à surveiller. Voir [la note caméra](../vision/camera-driver-station.md).
- **Règles de code** : branches, relecture et pull requests, comme proposé dans le [workflow](../WORKFLOW.md#9-pull-request).

## Sécurité à l'atelier

- Aucun Enable sans : robot **sur cales**, personne à proximité des mécanismes, une personne sur **Espace** (arrêt d'urgence).
- Les programmes de test sont bridés : **10 % de puissance** par défaut, 30 % au maximum, et une limite de courant de 20 A.
- Batterie sous **12,5 V** : on ne teste pas, on charge.
- OpenDS (Driver Station sur Mac) est **interdit en compétition**. En match, on utilise seulement le Driver Station officiel sous Windows.

## Pour suivre le travail

- [Inventaire de Lulu](../robots/lulu/inventaire.md) : matériel, IDs CAN, problèmes relevés et réparés.
- [Exemples de code](../exemples/README.md) : sur quoi les codeurs s'appuient.
- [Workflow](../WORKFLOW.md) : comment le code passe de l'ordinateur au robot.
