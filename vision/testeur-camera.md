---
title: "Tester une caméra, trouver une panne"
parent: "Vision"
nav_order: 3
---

# Tester une caméra et trouver la pièce en panne

Quand « la caméra ne marche pas » sur le robot, la panne peut être à 8 endroits. On ne devine pas : **on vérifie chaque maillon, dans l'ordre**, et on s'arrête au premier qui rate.

**L'outil** : le [testeur de caméra](camera-fov/index.html). C'est une page web, sans rien à installer. Elle marche dans **Chrome ou Safari**, sur n'importe quel ordinateur. Le navigateur demande la permission d'utiliser la caméra : répondre **Autoriser**.

## La chaîne, de la caméra au Driver Hub

```mermaid
flowchart LR
  subgraph M["🔧 Matériel"]
    A["1. Caméra"] --> B["2. Câble USB"] --> C["3. Port USB<br/>du Control Hub"]
  end
  subgraph L["💻 Logiciel"]
    D["4. Scan :<br/>le Control Hub la voit"] --> E["5. Configuration active<br/>(son nom)"] --> F["6. OpMode<br/>VisionPortal"] --> G["7. Processeur<br/>AprilTag ou couleur"] --> H["8. Télémétrie<br/>et Camera Stream"]
  end
  C --> D
```

Le testeur vérifie les maillons **1 et 2** seuls, sans le robot. Si la caméra passe le testeur, la panne est plus loin : dans le robot ou dans le code.

## Partie A : la caméra seule, sur un ordinateur

Brancher la caméra (avec **son** câble, celui du robot) sur l'ordinateur. Ouvrir le [testeur](camera-fov/index.html). Il a 4 étapes, et un **bilan** en haut qui se remplit : ⬜ pas fait, ✅ réussi, ⚠️ à surveiller, ❌ raté.

### Étape 1 : l'image

**Pourquoi** : vérifier que la caméra et le câble donnent une image vivante.

Choisir la caméra dans la liste (la webcam USB, pas celle de l'ordinateur), puis **Démarrer**. Bouger la main devant l'objectif.

**Ça a marché si** les 5 lignes sont ✅ : le nom de la caméra, la taille de l'image (640 × 480 pour une C270), environ 30 images par seconde, une luminosité entre 40 et 215, et « l'image change ».

<details markdown="block">
<summary>😕 Ça marche pas ?</summary>

| Ce que je vois | Pourquoi | Quoi faire |
|---|---|---|
| « Aucune caméra trouvée » | Câble mal branché ou abîmé, ou caméra morte | Autre port USB, puis autre câble. Si une autre webcam marche, c'est la caméra |
| Seulement la caméra de l'ordinateur dans la liste | La webcam USB n'est pas reconnue | Débrancher, rebrancher, recharger la page |
| Permission refusée | On a cliqué « Bloquer » | Cliquer sur le cadenas à gauche de l'adresse, autoriser la caméra, recharger |
| Moins de 15 images par seconde | Pièce sombre (la caméra allonge sa pose), ou hub USB partagé | Éclairer ; brancher directement sur l'ordinateur |
| « Image figée » | La caméra a planté | Débrancher, rebrancher. Si ça revient souvent : câble ou caméra |
| Luminosité sous 40 | Cache sur l'objectif, ou pièce noire | Enlever le cache, allumer |

</details>

### Étape 2 : le champ de vision

**Pourquoi** : savoir ce que la caméra voit, en largeur et en hauteur. Sur le robot, c'est ce qui dit si un tag ou une balle peut entrer dans l'image.

Caméra face à un mur, bien droite, à une distance mesurée au ruban. Mesurer au ruban la largeur et la hauteur du mur visibles d'un bord à l'autre de l'image, et les entrer.

**Ça a marché si** les angles sont proches de ceux de la fiche de la caméra. Pour une C270 : environ 46° en largeur et 36° en hauteur (mesuré le 2026-12-05, voir [Caméra C270](camera-c270.md)).

<details markdown="block">
<summary>😕 Ça marche pas ?</summary>

| Ce que je vois | Pourquoi | Quoi faire |
|---|---|---|
| Angles très différents de la fiche | Mesure au ruban imprécise, ou caméra penchée | Refaire à une autre distance (50 cm, puis 150 cm) et comparer |
| Image en 16:9 (1280 × 720) | La caméra recadre son capteur | Revenir en 640 × 480, comme sur le robot |

</details>

### Voir l'image en H, S ou V

Les boutons **« Voir l'image en »**, sous les étapes, changent l'affichage. C'est la technique classique pour régler une détection de couleur :

- **H : teinte**. Chaque pixel prend sa couleur pure (0° rouge, 60° jaune, 120° vert, 240° bleu). Le gris veut dire « presque pas de couleur » : le blanc, le noir, le gris n'ont pas de vraie teinte.
- **S : saturation**. Blanc = couleur vive, noir = grisâtre. Un plancher de bois ou un mur sont sombres ici, même s'ils ont la même teinte qu'une balle.
- **V : valeur**. La luminosité : blanc = clair, noir = sombre. Les ombres se voient tout de suite.

En passant la souris sur l'image, la page donne la couleur du pixel en RGB et en HSV. Elle donne aussi H divisé par 2, comme dans OpenCV et le SDK FTC (de 0 à 180), et S et V de 0 à 255.

Essai du 2026-12-05 sur les balles au sol : les balles de tennis sont à H 67 à 79° et S 50 à 65 %. Les deux grosses balles sont à H 49 à 54° et S 90 %. Le plancher est à H 42° et S 30 %. La teinte sépare les deux sortes de balles, et la saturation écarte le plancher.

### Étape 3 : la balle

**Pourquoi** : vérifier que la caméra rend bien les couleurs. Une caméra qui voit tout jaune ou tout bleu ratera les éléments de jeu.

Poser une balle de tennis devant la caméra.

**Ça a marché si** la balle est entourée en bleu clair, avec une distance proche de la vraie.

<details markdown="block">
<summary>😕 Ça marche pas ?</summary>

| Ce que je vois | Pourquoi | Quoi faire |
|---|---|---|
| Rien en magenta | Couleur hors des seuils (lumière jaune, ombre) | Baisser « Saturation min », élargir la teinte |
| Taches orange, pas de cercle | Bonne couleur, mais pas ronde : deux balles collées, ou un objet | Séparer les balles |
| Balle au soleil vue trop loin | Le côté éclairé sort des seuils | Voir les [pièges](camera-c270.md#les-pièges-vus) |

</details>

### Étape 4 : les AprilTags

**Pourquoi** : c'est ce que le robot fait vraiment. Si l'ordinateur lit le tag avec cette caméra, la caméra est bonne pour les tags.

Imprimer un tag 36h11 (ou l'autocollant de la ruche du manuel BIOBUZZ). Mesurer au ruban le côté du **carré noir** et l'entrer (8,26 cm pour les tags BIOBUZZ). Montrer le tag à la caméra, à une distance mesurée au ruban.

**Ça a marché si** le tag est encadré en vert avec son numéro, et si la distance affichée est proche de celle du ruban (à quelques centimètres près).

Le tableau donne aussi le « range » que **DeDe annoncerait** : le SDK FTC calcule avec une focale de 822 px, alors que notre C270 mesure environ 747 px. Il annonce donc environ 10 % de trop. Ça sert à comparer avec la télémétrie du robot.

<details markdown="block">
<summary>😕 Ça marche pas ?</summary>

| Ce que je vois | Pourquoi | Quoi faire |
|---|---|---|
| Pas de tag vu | Trop petit (moins de 20 px de côté), flou, reflet, ou pas la bonne famille | Approcher ; choisir « fine » ; éclairer sans reflet ; vérifier que c'est du **36h11** |
| Tag vu, mais pas toujours | Bordure blanche coupée, ou tag plié | Garder une marge blanche autour ; coller le tag à plat |
| Distance fausse d'un même pourcentage partout | Mauvaise taille de tag, ou mauvaise focale | Remesurer le carré noir ; refaire l'étape 2, puis choisir « Celle mesurée à l'étape 2 » |
| « Détecteur impossible à lancer » | Page ouverte comme fichier | L'ouvrir par son adresse Internet |

</details>

### Essai du 2026-12-05

Une C270 sur le Mac, dans Chrome, face à l'autocollant de la ruche rouge (tags 30 à 33) :

![Le testeur lit les tags 30 à 33 à environ 2,8 m, à côté de 5 balles de tennis](images/testeur-tags-2026-12-05.jpg)

| ID | Distance (focale 747 px) | Ce que DeDe annoncerait (822 px) | Direction |
|---|---|---|---|
| 30 | 280 cm | 307 cm | 3,9° à droite |
| 31 | 282 cm | 309 cm | 5,8° à droite |
| 32 | 285 cm | 312 cm | 8,6° à droite |
| 33 | 285 cm | 312 cm | 10,5° à droite |

- Image : 640 × 480, 29 images par seconde. Analyse : 7 ms par image.
- **Les écarts entre tags sont justes** : 9,5, 14 et 9,2 cm, contre 9,5, 14 et 9,5 cm dans le manuel (figure 9-17).
- La distance n'a **pas encore été comparée au ruban**. C'est la prochaine mesure : elle dira qui a raison, 747 ou 822 px.

## Partie B : sur le robot, maillon par maillon

La caméra a passé le testeur ? On la rebranche sur le robot et on suit la chaîne. Le [tutoriel FTC 2](../tutoriels/ftc-2-camera-apriltag.md) détaille chaque étape.

| Maillon | Comment le vérifier | Si ça rate |
|---|---|---|
| 1-2. Caméra et câble | Le testeur, partie A | Changer la caméra ou le câble |
| 3. Port USB du Control Hub | Brancher sur l'**autre** port USB du Control Hub | Port mort : le noter dans la page du robot |
| 4. Le Control Hub la voit | Configure Robot → **Scan** : une « Webcam » apparaît | Pas de hub USB ni de rallonge ; une seule caméra pour l'essai |
| 5. Configuration active | Le nom de la webcam (par exemple `CAM` sur DeDe) est dans la configuration **active**, enregistrée | Le code doit utiliser **exactement** ce nom, majuscules comprises |
| 6. OpMode | Après INIT, la télémétrie dit `STREAMING` | Erreur rouge au INIT : lire le message ; souvent le nom de la webcam |
| 7. Processeur | Les tags sont listés dans la télémétrie | Taille de tag, famille 36h11, ou tag absent de la bibliothèque |
| 8. Affichage | ⋮ → Camera Stream pendant INIT, toucher l'image | Pas de Camera Stream après START : faire STOP, puis INIT |

### Trois règles pour trouver une panne

1. **Une seule pièce change à la fois.** Si on change la caméra et le câble en même temps, on ne sait pas lequel était en panne.
2. **Comparer avec une pièce qui marche.** Une caméra qui passe le testeur, un programme qui a déjà marché (`DiagnosticCameras`), un port USB qui a déjà marché.
3. **Noter ce qu'on a vu**, avec la date, dans la page du robot. La prochaine personne gagnera du temps.

Tous les problèmes déjà rencontrés : [Problèmes connus](../problemes.md).
