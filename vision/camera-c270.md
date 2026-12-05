---
title: "Caméra C270 : champ de vision et balles"
parent: "Vision"
nav_order: 5
---

# Caméra Logitech C270 : champ de vision et détection de balles

La webcam de [DeDe](../robots/dede/index.md) est une **Logitech C270** (USB `046d:0825`). Le 2026-12-05, on a branché le même modèle sur le Mac pour mesurer ce qu'elle voit vraiment, et pour essayer de détecter des balles de tennis.

**L'outil** : le [testeur de caméra](camera-fov/index.html) ([mode d'emploi](testeur-camera.md)). C'est une page web, sans rien à installer. Elle marche dans **Chrome ou Safari**, sur n'importe quel ordinateur avec une webcam. Le navigateur demande la permission d'utiliser la caméra.

## Ce qu'elle voit : le champ de vision

**Méthode** : caméra face à un mur, à une distance mesurée. On mesure au ruban la largeur et la hauteur du mur visibles d'un bord à l'autre de l'image.

```mermaid
flowchart LR
  C["📷 C270"] -- "84 cm" --> M["Mur : 72 cm visibles en largeur,<br/>55 cm en hauteur"]
```

Angle = 2 × arctan( (taille visible ÷ 2) ÷ distance ).

| En 640 × 480 | Horizontal | Vertical | Diagonal |
|---|---|---|---|
| **Mesuré le 2026-12-05** (72 × 55 cm à 84 cm) | **46,4°** | **36,3°** | 56,7° |
| Fiche Logitech | — | — | 55° |
| Calibration du SDK FTC pour la C270 (focale 822 px) | 42,5° | 32,5° | 51,9° |

- **Elle voit plus large que haut** : 46° contre 36°, soit un rapport de 1,31, presque celui de l'image (640 ÷ 480 = 1,33).
- **Focale mesurée : environ 740 px** en 640 × 480 (747 en largeur, 733 en hauteur). C'est le nombre qui transforme une taille en pixels en distance.
- **Le SDK FTC suppose 822 px**, environ 11 % de plus. Si notre mesure est juste, le SDK annonce des distances d'AprilTag **trop grandes d'environ 11 %** : un tag à 1 m serait annoncé à 1,11 m. Les 214 à 216 cm vus sur DeDe le 2026-12-03 seraient alors environ 195 cm en vrai. **À vérifier** sur DeDe avec un tag à une distance mesurée au ruban (voir plus bas).

{: .note }
Les mesures au ruban ont été faites vite (« je crois »). Une deuxième mesure, à une autre distance (par exemple 50 cm et 150 cm), rendrait la focale plus sûre.

### Les résolutions

Sur le Mac, dans Chrome, la C270 donne **au plus 640 × 480**, à 30 images par seconde. Elle accepte aussi 640 × 360, 352 × 288, 320 × 240 et 160 × 120. Le SDK FTC utilise 640 × 480 par défaut : c'est la bonne résolution pour comparer.

Pas encore vérifié : en 640 × 360, l'image est-elle **coupée** en haut et en bas (même largeur, moins de hauteur) ou réduite ? À refaire devant une scène immobile.

## Détecter une balle de tennis

**Méthode** : on garde les pixels de la **couleur** de la balle (teinte, saturation, luminosité : le modèle HSV), on regroupe les pixels voisins en **taches**, et on garde les taches **rondes**. Le diamètre en pixels donne la distance :

distance = focale × diamètre réel ÷ diamètre en pixels = 740 × 6,7 cm ÷ diamètre en pixels

### Ce qui a marché (2026-12-05, salon, 5 balles au sol)

- ✅ **Les 5 balles trouvées** à chaque image, à environ 1,4 à 1,9 m, avec leur angle à gauche ou à droite du centre.
- ✅ **Aucune fausse détection** une fois les seuils réglés : ni le plancher, ni les bouteilles vertes.
- ✅ Rapide : environ 4 ms par image dans le navigateur.

**Les seuils qui marchent** (teinte de 0 à 360°) :

| | Teinte | Saturation | Luminosité |
|---|---|---|---|
| Balle de tennis (mesurée) | 62 à 82 | 0,45 à 0,75 | 0,5 à 0,8 |
| Plancher en bois | 35 à 48 | 0,3 à 0,4 | — |
| **Seuils retenus** | **50 à 90** | **au moins 0,45** | **au moins 0,35** |

{: .attention }
Dans OpenCV et dans le SDK FTC, la teinte va de **0 à 180** (la moitié) : 50 à 90 devient **25 à 45**.

### Les pièges vus

| Ce qu'on voit | Pourquoi | Quoi faire |
|---|---|---|
| Le plancher et ses reflets sont pris pour des balles | Seuils trop larges : le bois clair a presque la même teinte | Monter la saturation minimale (0,45) ; exiger une tache assez grosse et **ronde** |
| Une balle au soleil paraît **plus loin** que les autres | Son côté éclairé devient presque blanc : il sort des seuils, la tache rétrécit | Éviter le soleil direct ; mesurer la **largeur** plutôt que la surface ; essayer `ColorBlobLocatorProcessor` avec un cercle ajusté |
| Deux balles qui se touchent ne forment qu'une tache, rejetée car « pas ronde » | Les pixels se touchent | Séparer les taches (cercles de Hough en OpenCV), ou viser simplement la plus grosse tache |
| La distance saute de ± 10 % | À 1,5 m, la balle ne fait que 30 px : 2 px d'erreur font 10 cm | Moyenner sur plusieurs images ; ne faire confiance qu'au-dessous de 1,5 m environ |
| Le goulot vert d'une bouteille est pris pour une balle | Même couleur, petite tache presque ronde | Taille minimale (au moins 200 pixels en 640 × 480) |

## Pour DeDe

- **Viser une balle** : l'angle horizontal suffit pour tourner vers elle. Il ne dépend presque pas de la focale, donc il est fiable.
- **Sur le robot**, le SDK 12 a `ColorBlobLocatorProcessor` : mêmes idées (couleur, tache, filtre sur la taille et la forme). Les seuils ci-dessus sont un bon départ.
- **Corriger les distances AprilTag** si la vérification confirme 740 px : dans `AprilTagProcessor.Builder`, ajouter `.setLensIntrinsics(747, 733, 320, 240)`.

## À faire

- [ ] Poser une balle et un AprilTag à **1,00 m mesuré** de la caméra de DeDe, et comparer avec la distance annoncée. Confirme (ou non) la focale de 740 px.
- [ ] Refaire la mesure du mur à une deuxième distance.
- [ ] Vérifier si 640 × 360 coupe l'image.
- [ ] Essayer `ColorBlobLocatorProcessor` sur DeDe avec les seuils de cette page.

<details markdown="block">
<summary>😕 Ça marche pas ? (l'outil caméra)</summary>

| Ce que je vois | Pourquoi | Quoi faire |
|---|---|---|
| Page noire, pas d'image | La permission caméra a été refusée | Cliquer l'icône caméra dans la barre d'adresse → Autoriser, puis recharger |
| Ce n'est pas la bonne caméra | L'ordinateur en a plusieurs | Choisir « USB Camera » ou « C270 » dans la liste |
| Rien dans le navigateur intégré de Claude | Il n'a pas accès aux caméras | Ouvrir la page dans Chrome ou Safari |
| Sur Mac, `ffmpeg` ou Python lancés par Claude restent bloqués | Permission Caméra de macOS | Passer par la page dans Chrome |
| Résolution refusée (800 × 600, 1280 × 720) | Sur Mac, Chrome ne reçoit pas ces modes de la C270 | Rester en 640 × 480 |
| Aucune balle trouvée | Seuils de couleur trop serrés pour la lumière du moment | Baisser la saturation minimale, élargir la teinte |

</details>
