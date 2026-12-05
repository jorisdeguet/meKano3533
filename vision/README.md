---
title: "Vision"
nav_order: 8
has_children: true
---
# Vision — primitives

{: .astuce }
**Tester une webcam sans rien installer** : le [testeur de caméra](camera-fov/index.html) (image, champ de vision, balle, AprilTags), son [mode d'emploi pour trouver une panne](testeur-camera.md), et les résultats pour la [C270 de DeDe](camera-c270.md).

Prototype Python/OpenCV, qui tourne sur Mac avec une webcam ou des photos, pour mettre au point la détection avant de la porter sur le robot.

| Fonction | Rôle |
|---|---|
| `en_hsv(img)` | BGR → HSV, avec un léger flou |
| `masque_couleur(hsv, PlageHSV)` | Seuil sur la teinte, la saturation et la valeur. Gère le **rouge qui traverse 0**. |
| `teinte_dominante(hsv, masque)` | Teinte moyenne circulaire, pour calibrer une couleur |
| `objets_ronds(masque)` | Contours filtrés sur la **circularité** (4πA/P²) et le remplissage |
| `cercles_hough(gris)` | Variante pour les objets partiellement cachés |
| `trouver_balles(img, "bleu")` | Enchaîne les étapes ci-dessus en un appel |
| `detecter_tags(img, camera=K)` | AprilTags **36h11** (famille FRC) : ID, coins, centre, plus la pose 3D si on donne la matrice caméra |
| `matrice_camera(w, h, hfov)` | Matrice caméra approximative, sans calibration |
| `angle_pixel(...)` | Pixel → `tx`/`ty` en degrés, avec les mêmes conventions que la Limelight |
| `distance_par_angle(...)` | Distance à une cible de hauteur connue |

## Utilisation

```sh
cd vision
python3 -m venv .venv && .venv/bin/pip install opencv-contrib-python numpy
.venv/bin/python test_primitives.py      # 6 tests sur images synthétiques
.venv/bin/python outil_reglage.py        # curseurs HSV en direct sur la webcam
```

Échelle des teintes dans OpenCV : **H va de 0 à 179** (c'est-à-dire des degrés divisés par 2), S et V vont de 0 à 255. Les plages de `COULEURS` sont des points de départ : il faut les régler sur place, sous l'éclairage réel.

## Sur le robot

La **Limelight** fait déjà ces deux détections elle-même : un pipeline « Color » avec un seuil HSV et un filtre de forme, et un pipeline « AprilTag ». Côté robot, il suffit de :
1. choisir le pipeline (`pipeline`) ;
2. lire `tv`, `tx`, `ty`, `ta` et `tid` (et `botpose` pour se localiser).

Ce prototype sert à trouver les bons réglages, puis à les recopier dans l'interface de la Limelight. Il pourra aussi tourner directement sur un coprocesseur ou sur SystemCore plus tard.

⚠️ Le code 2026 lit la table `limelight`, alors que la caméra s'appelle `limelight-oofcam`. Voir `../robots/lulu/inventaire.md`.

## Voir aussi

- [Pistes matérielles et schéma Ethernet](materiel-cameras.md) : plusieurs Limelight, webcams, switch.
- [Caméra dans le Driver Station et webcams multiples](camera-driver-station.md) : débit, PhotonVision, plan d'essai.
