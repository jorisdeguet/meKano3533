---
title: Lulu
parent: Robots
nav_order: 2
has_children: true
---

# Lulu : le robot swerve (FRC)

Châssis **swerve REV MAXSwerve** : chaque roue tourne sur elle-même, le robot peut aller dans toutes les directions sans tourner. Contrôleur **roboRIO 1** (WPILib 2026), gyro **Pigeon 2**, caméra **Limelight**.

- [Schéma interactif](schema/index.html) : vue de dessus, câblage, photos.
- [Inventaire complet](inventaire.md) : réseau, IDs CAN, capteurs, manette, fichiers sur le roboRIO.

## En bref

| Élément | Détail |
|---|---|
| Moteurs des roues | **1 à 4 : SPARK Flex** avec moteurs Vortex (propulsion). **5 à 8 : SPARK MAX** avec NEO 550 (orientation). Les 8 répondent (2026-11-28) |
| Gyro | Pigeon 2, CAN 10 |
| Caméra | Limelight `limelight-oofcam`, `10.35.33.52` (DHCP) |
| Réseau | Radio `10.35.33.1`, roboRIO `10.35.33.2` |
| Ancien code 2026 | `MAXSwerve-Java-Code 2026.jar` sur le roboRIO. L'intake et le shooter ont été démontés |

```
Ordinateur / Driver Station ──Ethernet ou Wi-Fi──► Radio 10.35.33.1 (2 ports)
                                   ├── roboRIO 10.35.33.2 ──CAN──► 8 contrôleurs de roues + Pigeon 2 (10) + PDH
                                   └── Limelight 10.35.33.52
```

## Se connecter

| Méthode | Sur Mac ? | Remarque |
|---|---|---|
| Ethernet sur la radio | ✅ | L'ordinateur reçoit une adresse `10.35.33.x` |
| Wi-Fi de la radio (« 3533 ») | ✅ | Mot de passe dans le Teams de l'équipe |
| USB sur le roboRIO (`172.22.11.2`) | ❌ | Le pilote de macOS ne se charge pas. Sur Windows, ça marche |

```bash
ping roborio-3533-frc.local
ssh admin@10.35.33.2
```

Le mot de passe `admin` est vide : appuyer sur Entrée.

<details markdown="block">
<summary>😕 Ça marche pas ? (connexion)</summary>

| Ce que je vois | Pourquoi | Quoi faire |
|---|---|---|
| `ping` passe, mais OpenDS, Java ou Python affichent `No route to host` | Sur Mac, la permission **Réseau local** bloque ces programmes (pas `ping` ni `ssh`) | Réglages Système → Confidentialité et sécurité → Réseau local : activer Terminal et java, puis les relancer. Voir le [manuel Mac](test-moteurs/MANUEL_MAC.md) |
| Rien ne répond à `10.35.33.2` | Le Mac a une autre adresse, ou HankLeTank est allumé aussi (mêmes adresses) | Un seul robot allumé. Vérifier que le Mac a une adresse `10.35.33.x` |
| Les copies de fichiers bloquent, NetworkTables se déconnecte | Câble ou port radio ↔ roboRIO fatigué (vu le 2026-11-28 : 62 % de pertes) | `ping -s 1400 10.35.33.2` : s'il perd des paquets, changer le câble ou le port |
| Plus de place pour déployer | Disque du roboRIO plein (99 % le 2026-11-28) | Supprimer les vieux `.jar` et `logs/` dans `/home/lvuser`, voir l'[inventaire](inventaire.md) |
| Le roboRIO en USB n'apparaît pas sur Mac | Pilote CDC-EEM absent sur macOS | Passer par l'Ethernet |

</details>

## Tester les moteurs

[Procédure de test](tests_moteurs.md) avec le programme `test-moteurs` (un bouton = un moteur) et le [manuel pour Mac](test-moteurs/MANUEL_MAC.md). Toujours **robot sur cales**, 10 % de puissance, et un humain fait l'Enable.

<details markdown="block">
<summary>😕 Ça marche pas ? (moteurs)</summary>

| Ce que je vois | Pourquoi | Quoi faire |
|---|---|---|
| Rien ne bouge après Enable | Batterie trop basse (11,4 V vu le 2026-11-28), ou pas de code robot | Batterie au-dessus de 12,5 V. Vérifier « Robot Code » dans le Driver Station |
| Alerte « not a SPARK MAX » | Le code déclare `SparkMax` alors que c'est un SPARK Flex (IDs 1 à 4) | Déclarer `SparkFlex` dans le code |
| Une roue tourne à l'envers | Sens du moteur | Inverser ce moteur dans le code, pas le câblage |

</details>

## À faire

Voir la [roadmap](../../ROADMAP.md) et la liste « À vérifier » de l'[inventaire](inventaire.md#à-vérifier).
