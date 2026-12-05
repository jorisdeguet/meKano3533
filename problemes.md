---
title: Problèmes connus
nav_order: 6
---

# Problèmes connus (et leurs solutions)

Tout ce qui a déjà coincé, rangé par sujet. Astuce : la **recherche** en haut du site trouve un message d'erreur collé tel quel.

Un nouveau problème ? Ajoute-le ici avec le lien « ✏️ Modifier cette page » en bas, sous la forme : ce que je vois / pourquoi / quoi faire, et la date.
{: .astuce }

<details markdown="block">
<summary>📶 Wi-Fi et connexion à un robot FTC</summary>

| Ce que je vois | Pourquoi | Quoi faire |
|---|---|---|
| <http://192.168.43.1:8080> ne répond pas | L'ordinateur n'est pas sur le Wi-Fi du robot (souvent : resté sur le partage de connexion d'un téléphone) | Menu Wi-Fi → le réseau du robot (`FTC-…`). On perd Internet : c'est normal |
| Le Driver Hub affiche « Robot Disconnected » | Control Hub éteint, encore en démarrage (1 minute), ou batterie vide | Attendre ; vérifier la batterie (plus de 12,5 V) |
| Toujours « Robot Disconnected » | Driver Hub appairé à un autre robot | ⋮ → Settings → **Pair with Robot Controller** |
| L'ordinateur repasse tout seul sur un autre Wi-Fi | Il préfère un réseau avec Internet | Couper la connexion automatique de l'autre réseau |
| On veut garder Internet | — | Méthode A : câble USB sur le **Control Hub** + REV Hardware Client 2 → Open Console. Voir le [tutoriel FTC 1](tutoriels/ftc-1-premier-programme.md#méthode-a--câble-usb-et-rev-hardware-client) |
| REV Hardware Client ne montre que le Driver Hub | Le câble est sur le Driver Hub | Brancher le câble sur le **Control Hub** |
| `adb devices` vide avec le Driver Hub en USB-C | Câble qui ne fait que charger, ou branché sur le port de charge (PD) d'un dock (2026-12-03) | Câble de données, branché directement sur l'ordinateur ; `adb kill-server` |
| `localhost:15555 offline` dans `adb devices` | Le relais du Driver Hub est tombé (câble bougé, mise à jour) | Relancer le relais et `adb connect localhost:15555` |

</details>

<details markdown="block">
<summary>🛠️ Compiler du code FTC (OnBot Java)</summary>

**Règle d'or** : OnBot Java compile **tous les fichiers ensemble**. Une erreur dans n'importe quel fichier bloque tout, même le code des autres.

| Message | Pourquoi | Quoi faire |
|---|---|---|
| `class X is public, should be declared in a file named X.java` | Le nom de la classe et celui du fichier diffèrent (`ftc.java` sur DeDe) | Renommer le fichier ou la classe |
| `unclosed string literal`, `reached end of file while parsing` | Un collage raté (`Test.java` sur DeDe, 2026-12-03) | Ouvrir le fichier à la ligne indiquée, enlever ce qui est en trop |
| `package org.firstinspires.ftc.vision.tfod does not exist`, `TfodProcessor` | TensorFlow (TFOD) est **retiré du SDK 12** | Mettre le fichier de côté ; récrire avec `ColorBlobLocatorProcessor` ou des AprilTags |
| `cannot find symbol … variable id` / `metadata` / `center` sur un AprilTag | SDK 12 : ces champs sont dans `AprilTagSingleDetection` | Voir le [tutoriel 2](tutoriels/ftc-2-camera-apriltag.md#avec-le-sdk-12) |
| L'erreur est dans un fichier qu'on n'a pas touché | Fichier d'un autre, ou ancien exemple de FIRST | Le **mettre de côté** (le déplacer hors de `teamcode`), sans l'effacer, et prévenir son auteur |
| On développe aussi avec Android Studio | Un déploiement Android Studio peut remplacer le code OnBot Java | Choisir l'un ou l'autre pour un robot |

</details>

<details markdown="block">
<summary>🎮 Lancer un OpMode, manettes, Driver Hub</summary>

| Ce que je vois | Pourquoi | Quoi faire |
|---|---|---|
| L'OpMode n'est pas dans la liste | La compilation a échoué, ou la liste n'est pas à jour | Recompiler ; ⋮ → **Restart Robot** |
| Il est dans Autonomous au lieu de TeleOp | `@Autonomous` au lieu de `@TeleOp` (ou `flavor` dans un `.blk`) | Changer, recompiler ou resauver |
| Le stick reste à 0 | La manette n'est pas déclarée gamepad1 | **Start + A** sur la manette (Start + B pour gamepad2) |
| Le robot se fige un moment, un moteur tremble, ne s'arrête pas, ou un mode saute plusieurs crans | Une erreur classique dans la boucle (`sleep`, deux valeurs pour un même moteur…) | Voir [Erreurs classiques](notions/erreurs-classiques.md) |
| Manette pas reconnue | Branchée sur le Control Hub | Les manettes vont sur le **Driver Hub** |
| « Version mismatch » | Driver Station et Robot Controller de versions différentes | Les mettre à jour ensemble avec REV Hardware Client 2 |

</details>

<details markdown="block">
<summary>📷 Caméra et AprilTags (FTC)</summary>

| Ce que je vois | Pourquoi | Quoi faire |
|---|---|---|
| « Aucune webcam dans la configuration active » | La webcam est dans une autre configuration | Configure Robot → la bonne → **Activate** |
| La webcam n'apparaît pas au **Scan** | Câble, port, ou hub USB | Brancher directement sur le Control Hub, essayer l'autre port |
| Deux webcams branchées, une seule vue (DeDe, 2026-12-03) | Faux contact ou alimentation USB | Une par port ; refaire Scan. **Pas encore résolu** |
| Un exemple FIRST plante sur `Webcam 1` | La webcam a un autre nom (`CAM` sur DeDe) | Renommer, ou changer le nom dans le code |
| `OPENING_CAMERA_DEVICE` qui ne change pas | Webcam occupée ou mal branchée | STOP, débrancher et rebrancher, INIT |
| Pas de **Camera Stream** dans le menu ⋮ | On a fait START, ou la caméra n'est pas prête | STOP, INIT, attendre `STREAMING` |
| Image figée | Elle se rafraîchit au toucher | Toucher l'image |
| Tag vu mais « inconnu », sans distance | ID hors de la liste du programme | Élargir la liste (`DERNIER_ID`) |
| Distance fausse d'un facteur constant | Mauvaise taille de tag dans le code | Mesurer le carré **noir** |
| Distance fausse et irrégulière | Webcam sans calibration connue | C270 ou C920, sinon la calibrer |
| Distance environ 10 % trop grande avec une C270 | Le SDK suppose une focale de 822 px ; mesurée à environ 740 px le 2026-12-05 (à confirmer) | Comparer à une distance mesurée au ruban ; voir [Caméra C270](vision/camera-c270.md#pour-dede) |
| L'outil caméra n'a pas d'image | Permission caméra refusée, ou navigateur intégré de Claude | Ouvrir le [testeur de caméra](vision/camera-fov/index.html) dans Chrome ou Safari et autoriser la caméra |
| La caméra ne marche pas sur le robot, sans savoir pourquoi | La panne peut être la caméra, le câble, le port, la configuration ou le code | Vérifier [maillon par maillon](vision/testeur-camera.md), en commençant par le testeur sur un ordinateur |
| Balle au soleil vue plus loin qu'elle n'est | Le côté éclairé sort des seuils de couleur | Voir les [pièges de la détection de balle](vision/camera-c270.md#les-pièges-vus) |
| Aucun tag vu | Trop loin, flou, reflet, autre famille | Approcher, éclairer ; tags **36h11** |

</details>

<details markdown="block">
<summary>🏁 Robots FRC (roboRIO, Lulu, HankLeTank)</summary>

| Ce que je vois | Pourquoi | Quoi faire |
|---|---|---|
| `ping` passe mais OpenDS, Java ou Python : `No route to host` | macOS, permission **Réseau local** | Réglages Système → Confidentialité → Réseau local : activer Terminal et java. Voir le [manuel Mac](robots/lulu/test-moteurs/MANUEL_MAC.md) |
| Le roboRIO en USB n'apparaît pas sur Mac | Pilote CDC-EEM absent sur macOS | Passer par l'Ethernet de la radio |
| On joint le mauvais robot | Lulu et HankLeTank ont les mêmes adresses | **Un seul robot allumé** |
| Pertes de paquets, copies qui bloquent | Câble ou port radio ↔ roboRIO fatigué (Lulu, 2026-11-28) | `ping -s 1400 10.35.33.2` ; changer le câble ou le port |
| Le déploiement échoue faute de place | Disque du roboRIO plein | Nettoyer `/home/lvuser` (vieux `.jar`, `logs/`) |
| `ssh admin@…` demande un mot de passe | Il est vide par défaut | Appuyer sur Entrée |
| Rien ne bouge après Enable | Batterie sous 12,5 V, ou pas de code robot | Charger ; vérifier « Robot Code » |
| Alerte « not a SPARK MAX » | Le code déclare `SparkMax` pour un SPARK Flex | Déclarer `SparkFlex` (Lulu : IDs 1 à 4) |
| Le Driver Station officiel ne s'installe pas sur Mac | Il est pour Windows seulement | OpenDS sur Mac, à l'atelier seulement (interdit en compétition) |
| Un téléchargement à l'atelier est très lent | Le Mac passe par le téléphone | Télécharger à la maison |

</details>

<details markdown="block">
<summary>🥽 Simulateurs et casque Meta Quest</summary>

| Ce que je vois | Pourquoi | Quoi faire |
|---|---|---|
| Pas de bouton ENTER VR | Page en `http://` : la VR exige HTTPS | Ouvrir depuis le site (`https://`) |
| Avertissement de certificat (plan B avec le Mac) | Certificat fait maison | Advanced → Proceed |
| Les manettes ne font rien (FTC) | Le hub Java est branché mais aucun OpMode ne tourne | Démarrer un OpMode, ou arrêter le hub |
| Manettes invisibles | Veille ou piles AA vides | Appuyer sur un bouton ; changer la pile |
| Le casque ne voit pas le Mac (routeur du labo) | Isolation des clients, ou l'adresse du Mac a changé | Lire l'adresse affichée par `serve-https.sh` ; couper « AP isolation » |
| Relais `/echange` : erreur 502 | Le hub Java (`lancer.sh`) est arrêté | Le lancer sur le Mac |
| « Control Hub simulé : débranché » sur le site | La page du site ne peut pas joindre ton ordinateur | Ouvrir la page servie par l'ordinateur : `http://localhost:8123/labo-vr/ftc/` |

</details>
