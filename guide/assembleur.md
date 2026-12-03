---
title: "Guide assembleur"
parent: "Guides"
nav_order: 4
---
# Guide assembleur

[← Accueil](../index.md)

## Le schéma de Lulu

**[Ouvrir le schéma interactif](../robots/lulu/schema/index.html)** : vue de dessus, les trois circuits (puissance, CAN, Ethernet), l'ordre de montage, les photos et ce qu'elles montrent à corriger.

## Les trois circuits

| Circuit | Couleur | Règle d'or |
|---|---|---|
| **Puissance** | Rouge (+) et noir (−) | Batterie → disjoncteur principal 120 A → PDH → un fusible par contrôleur. On serre bien les cosses et on tire dessus pour vérifier. |
| **CAN** | Jaune et vert | Une seule chaîne, du roboRIO jusqu'au PDH (qui termine le bus). Jamais en étoile, jamais de connecteur à moitié enfoncé. |
| **Ethernet** | Câble réseau | Radio → roboRIO, plus la Limelight. Un câble douteux = des pertes de communication (vécu sur Lulu le 28/11). |

## Les IDs CAN de Lulu

| CAN | Rôle | Contrôleur et moteur |
|---:|---|---|
| 1 à 4 | Propulsion : arrière gauche, arrière droite, avant droite, avant gauche | SPARK Flex + Vortex |
| 5 à 8 | Orientation, dans le même ordre | SPARK MAX + NEO 550 |
| 10 | Gyroscope | Pigeon 2 |

Détail complet : [inventaire](../robots/lulu/inventaire.md#bus-can). **Remplacer un contrôleur** : le nouveau doit recevoir le **même ID CAN**, à régler avec REV Hardware Client sur un PC Windows.

## Lire les voyants des SPARK

| Voyant | Sens |
|---|---|
| Magenta ou cyan clignotant | Pas de CAN : vérifier le câble jaune et vert |
| Orange ou bleu fixe | OK, robot désactivé (orange = frein, bleu = roue libre) |
| Vert ou rouge | Le moteur tourne |

## Vérifier après un montage

1. Le robot est éteint pendant le montage. On rebranche la batterie en dernier.
2. Tous les SPARK ont un voyant fixe (pas magenta) une fois le robot allumé.
3. Un codeur lance le **test moteurs** (un bouton = un moteur, robot sur cales) : chaque moteur doit tourner, dans le bon sens. Voir le [manuel](../robots/lulu/test-moteurs/MANUEL_MAC.md#3-faire-tourner-les-moteurs).
4. On note le résultat dans l'[inventaire](../robots/lulu/inventaire.md).

## HankLeTank

**[Ouvrir le schéma de HankLeTank](../robots/hankletank/schema/index.html)** : 4 roues fixes, PDP CTRE (et non PDH REV), roboRIO 2, 4 SPARK MAX étiquetés 1 à 4. Les points à corriger (câble CAN qui pend, connecteur libre, disjoncteur tenu au ruban) sont dans l'[inventaire](../robots/hankletank/inventaire.md#ce-que-les-photos-montrent-à-corriger).

## À faire sur Lulu côté matériel

- Ajouter un **switch Ethernet** : il manque un port pour la Limelight et un portable. Schéma conseillé : [pistes matérielles](../vision/materiel-cameras.md#schéma-ethernet-conseillé-piste-a).
- Prévoir les supports des **nouvelles caméras Limelight** et noter leur position (hauteur, angle).
- Surveiller le **port de la radio** : un contact fatigué y est soupçonné.

Voir la [roadmap](../ROADMAP.md).
