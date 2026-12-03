---
title: HankLeTank
parent: Robots
nav_order: 3
has_children: true
---

# HankLeTank : le robot « tank » (FRC)

Châssis à **4 roues fixes** : aucune roue ne pivote. Il tourne **comme un tank**, en faisant tourner la gauche et la droite à des vitesses différentes. Dans WPILib, c'est une **conduite différentielle** (`DifferentialDrive`). Contrôleur **roboRIO 2**, distribution **PDP CTRE**, **4 SPARK MAX**.

- [Schéma interactif](schema/index.html) : vue de dessus, comment tourne un tank, câblage, photos.
- [Inventaire complet](inventaire.md) : tout ce qu'on a vu sur les photos du 2026-11-28, et ce qui est à corriger.

{: .attention }
**Démonté le 2026-12-03** : ses pièces servent à un autre projet. Il n'a jamais été connecté. Cette page reste comme archive : tout vient des photos du 2026-11-28, et la procédure ci-dessous resservira pour un prochain robot tank.

## Première connexion

1. Batterie au-dessus de 12,5 V, et **Lulu éteinte** : les deux robots ont sans doute les mêmes adresses.
2. Ordinateur en Ethernet sur la radio, puis `ping 10.35.33.2`.
3. `ssh admin@10.35.33.2` (mot de passe vide). Noter l'image du roboRIO, le programme dans `/home/lvuser` et le disque libre.
4. Relever les IDs CAN et chercher les fins de course.
5. Ensuite seulement, un test moteur, un bouton = un moteur, **robot sur cales avec les 4 roues dans le vide**.

<details markdown="block">
<summary>😕 Ça marche pas ? (première connexion)</summary>

| Ce que je vois | Pourquoi | Quoi faire |
|---|---|---|
| Une réponse, mais c'est Lulu | Lulu est allumée avec les mêmes adresses | Éteindre Lulu |
| Rien ne répond | Radio pas alimentée : elle a une fiche ronde, sans VRM visible | Vérifier la LED de la radio et d'où vient son alimentation |
| Les moteurs ne répondent pas sur CAN | Résistance de fin de chaîne : interrupteur « TERM RES » du PDP, ou câble CAN qui pend | Vérifier l'interrupteur et suivre la chaîne jaune et verte |
| `No route to host` sur Mac | Permission « Réseau local » | Voir le bloc de [Lulu](../lulu/index.md#se-connecter) |

</details>

## À faire

Voir la [roadmap](../../ROADMAP.md) et le tableau « Ce que les photos montrent à corriger » de l'[inventaire](inventaire.md).
