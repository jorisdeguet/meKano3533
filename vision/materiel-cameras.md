---
title: "Matériel caméras"
parent: "Vision"
nav_order: 2
---
# Pistes matérielles : plusieurs caméras et réseau Ethernet

_Préparé le 2026-11-28, avant l'achat de nouvelles caméras Limelight. Contrainte de départ : la radio actuelle n'a que **2 ports Ethernet**, et sur Lulu ils sont déjà pris._

À lire avec la [note caméra](camera-driver-station.md) (débit vers le Driver Station, webcams). La décision d'achat est suivie dans la [roadmap](../ROADMAP.md#achat-de-caméras-limelight-prévu).

## Les pistes

| Piste | Matériel | Pour | Contre |
|---|---|---|---|
| **A. 2 ou 3 Limelight + un switch** | Limelight (avant, arrière, côté) et un switch Ethernet 5 ports alimenté en 12 V | Tout est prêt : AprilTags, couleur, MegaTag2. Le code ne change presque pas (une table par caméra). | Prix des caméras. Le switch est une pièce de plus qui peut lâcher. |
| **B. 1 Limelight + webcams USB** | La Limelight actuelle, plus 1 ou 2 webcams sur un coprocesseur (PhotonVision) | Moins cher. Grand angle possible. | Deux systèmes de vision à régler. Il faut quand même un port Ethernet pour le coprocesseur. |
| **C. Que des webcams** | Un coprocesseur (Orange Pi 5 ou Raspberry Pi 5) et 2 à 4 webcams USB | Le moins cher par caméra. **Un seul** port Ethernet, quel que soit le nombre de caméras. | Calibrer chaque caméra. Le coprocesseur doit être bien alimenté. |
| **D. Attendre le SystemCore de Limelight** | Le futur contrôleur | Moins de boîtiers si la vision tourne dessus | ⚠️ Inconnu : à vérifier dans `exemples/externes/systemcore-testing/` avant d'acheter |

Les pistes A, B et C ont toutes besoin d'un **switch** dès qu'on a plus d'un appareil réseau en plus du roboRIO.

## Schéma Ethernet conseillé (piste A)

La radio ne sert plus qu'à une chose : relier le robot au Driver Station. **Tout passe par le switch.** Le deuxième port de la radio reste libre pour brancher un portable à l'atelier.

```
              Driver Station (Wi-Fi, ou câble à l'atelier)
                          │
                ┌─────────┴─────────┐
                │ Radio 10.35.33.1  │  2 ports
                └──┬─────────────┬──┘
           port 1  │             │  port 2 : libre (portable à l'atelier)
                   │
        ┌──────────┴───────────────────────────┐
        │ Switch 5 ports, 12 V, non administré  │  (pas d'adresse IP)
        └─┬──────────┬──────────┬──────────┬───┘
          │          │          │          │
     roboRIO     Limelight   Limelight   Limelight
     10.35.33.2  avant .11   arrière .12 côté .13
```

**Variante** : laisser le roboRIO directement sur la radio (port 1) et mettre le switch sur le port 2. Si le switch lâche, le robot reste pilotable, mais on perd les caméras. En contrepartie, il n'y a plus de prise libre pour le portable.

## Adresses et noms

| Appareil | Nom | Adresse fixe |
|---|---|---|
| Radio | — | `10.35.33.1` |
| roboRIO | `roborio-3533-frc` | `10.35.33.2` |
| Limelight avant | `limelight-<robot>-avant` | `10.35.33.11` |
| Limelight arrière | `limelight-<robot>-arriere` | `10.35.33.12` |
| Limelight côté | `limelight-<robot>-cote` | `10.35.33.13` |
| Coprocesseur (pistes B et C) | `photon-<robot>` | `10.35.33.14` |

Toutes les caméras en **IP fixe** : en match, on ne compte pas sur le DHCP. Aujourd'hui, la Limelight de Lulu est en DHCP à `.52`.

## Alimentation

- **Switch** : 12 V. Soit par un fusible du PDH ou du PDP, soit par la sortie 12 V d'un VRM ou d'un module d'alimentation radio. Un switch « industriel » (entrée 5 à 30 V, sur rail DIN) supporte mieux les chutes de tension quand les moteurs tirent fort.
- **Limelight** : 12 V sur ses bornes, avec **un fusible par caméra** sur le PDH. Les LED vertes consomment beaucoup : on les éteint quand on ne vise pas.
- **Coprocesseur** : 5 V propre, avec un régulateur 12 V → 5 V d'au moins 5 A. Un Raspberry Pi qui redémarre en match, c'est une vision perdue.

## Débit vers le Driver Station

Chaque Limelight a son propre flux vidéo (port 5800 à sa propre adresse). En match, on **n'affiche qu'une seule caméra** au pilote, en petite résolution. Les autres ne servent qu'à calculer : seuls leurs résultats (angles, position) passent par NetworkTables. Détails et mesures : [note caméra](camera-driver-station.md#le-débit).

## Montage

- Noter pour chaque caméra sa **position** (avant/arrière et gauche/droite, hauteur) et son **angle**, en mètres et en degrés. Le code en a besoin pour MegaTag2.
- Fixation rigide : une caméra qui bouge de 2° fausse la position du robot de plusieurs centimètres à 5 m.
- Câbles Ethernet **courts, sertis proprement et attachés**. Sur Lulu, un câble défectueux a déjà causé 62 % de pertes.

## Liste d'achat type (piste A, un robot)

- [ ] 2 caméras Limelight (modèle à choisir, compatible SystemCore)
- [ ] 1 switch Ethernet 5 ports, 12 V
- [ ] 4 câbles Ethernet courts (30 à 50 cm)
- [ ] Supports de caméra et visserie
- [ ] Fusibles pour le PDH

## Questions ouvertes

- [ ] Quel modèle de Limelight ? Est-il compatible avec le SystemCore ?
- [ ] La future radio (VH-109, obligatoire en compétition) a-t-elle aussi 2 ports ? Le schéma reste le même.
- [ ] Combien de robots équiper : Lulu seulement, ou HankLeTank aussi ?
