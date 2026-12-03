---
title: "Mode d’emploi des simulateurs"
parent: "Simulateurs 3D et VR"
nav_order: 1
---
# Labo VR : terrain FRC simulé et code WPILib

_Le terrain **FTC** est à part, à une autre échelle et avec un autre contrôleur (REV Control Hub) : voir [ftc/README.md](ftc/README.md)._

_En ligne : <https://jorisdeguet.github.io/meKano3533/labo-vr/>. Le site est en HTTPS, donc le casque peut l'ouvrir directement._

| Fichier | Rôle |
|---|---|
| `index.html` | Le simulateur : terrain 2026, 32 AprilTags, 6 robots, vues, casque (WebXR), three.js |
| `terrain-2026.json` | Taille du terrain et position des tags, produit par `generer_terrain.py` à partir du fichier officiel WPILib |
| `nt4.js` | Petit client NetworkTables 4 : relie la page au code WPILib |
| `editeur.js` | Éditeur du robot : caméras fixes, pièces mobiles, moteurs et commandes, export Java |
| `humains.js` | Personnages de 1,70 m (pilotes, arbitres, gradins) pour donner l'échelle. Aussi utilisé par le terrain FTC |
| `ftc/` | Terrain FTC, à part : [ftc/README.md](ftc/README.md) |
| `entrainement-visee.html` | Petit jeu de visée de 60 s (viser des cibles avec les manettes du Quest), le tout premier essai WebXR |
| `serve-https.sh` | Sert le dépôt en HTTPS pour le Quest par le Wi-Fi (crée `cert.pem` et `key.pem`, jamais versionnés) |
| `robot-sim/` | Programme WPILib 2026 d'un robot « tank » (comme HankLeTank), **simulation seulement** |

## 1. Ouvrir le simulateur seul

La page doit être servie par un petit serveur web. Elle ne marche pas en double-cliquant sur le fichier.

```bash
python3 -m http.server 8123 --bind 127.0.0.1
```

Puis ouvrir <http://localhost:8123/labo-vr/>. Sur Claude Code, la configuration `site-statique` de `.claude/launch.json` fait la même chose.

Commandes au clavier :

| Touche | Action |
|---|---|
| Z/Q/S/D ou W/A/S/D | Déplacer |
| Flèches ← → | Tourner |
| T | Swerve ↔ tank |
| G | Swerve relatif au robot ↔ relatif au terrain |
| V | Changer de vue : tribune, pilote, 1re personne, derrière le robot, atelier, pit |
| F (maintenu) | Suivi (voir plus bas) |
| C | Caméra suivante (s'il y en a plusieurs) |
| E | Ouvrir ou fermer l'éditeur du robot |
| 1 à 7 | Pièces mobiles, selon l'éditeur |
| H | Montrer ou cacher les humains |
| R | Revenir au départ |

## 2. S'entraîner au suivi d'un AprilTag

Le panneau d'aide propose deux cibles. Le suivi s'active en maintenant **F** au clavier, ou la gâchette droite au casque :
- **centrer le tag** : le robot tourne jusqu'à `tx = 0` ;
- **viser un point décalé du tag** : le point est donné comme on le voit en se tenant face au tag (devant, droite, haut, en mètres). Il est dessiné par une boule rose. Exemple : le centre d'un panier situé 0,6 m derrière le tag donne devant = −0,6.

Avec « s'approcher », le robot avance jusqu'à la distance demandée.

L'incrustation affiche les tags vus, leur `tx` et leur distance, puis le `tx` et la distance du point.

La page calcule le point avec la même formule que [`SuiviTag.java`](robot-sim/src/main/java/frc/robot/SuiviTag.java), à partir de `targetpose_cameraspace`. On peut ainsi vérifier la primitive à la main, puis dans le code.

## 3. Éditeur du robot

Ouvrir avec **E**, ou passer en vue **atelier** (le robot s'arrête et le champ de chaque caméra est dessiné en jaune).
- **Caméras fixes** : nom (c'est aussi le nom de sa table NetworkTables), position x/y/z, lacet, inclinaison et champ. On peut en mettre plusieurs : chacune publie sa propre table.
- **Pièces mobiles** : bras (pivot), ascenseur ou rouleaux d'intake. Pour chacune : position, course, vitesse, contrôleur, ID CAN, et les deux commandes (+ et −) choisies parmi les boutons libres du Quest 2 (et les touches 1 à 7).
- Les rouleaux **ramassent les balles** qu'ils touchent, et les rejettent avec la commande −.
- **Avertissements** : un ID CAN en double, ou qui tombe sur les roues de Lulu (1 à 8) ou son Pigeon (10) ; un bouton qui commande deux pièces.
- **Export** : constantes Java (un `Transform3d` par caméra, un ID CAN par moteur) ou JSON. Un JSON collé dans la zone de texte peut être réimporté. Le robot est gardé dans le navigateur.

## 4. Faire rouler du code WPILib dans le simulateur

Le code tourne sur l'ordinateur (`simulateJava`), pas sur un robot. Tout reste en local (port 5810), donc la permission macOS « Réseau local » ne gêne pas.

```bash
cd labo-vr/robot-sim
./gradlew simulateJava
```

1. Ouvrir la page (étape 1). La ligne « Code WPILib » passe à **connecté : le robot 3533 suit le code**.
2. Dans la fenêtre **Sim GUI** : glisser « Keyboard 0 » sur « Joystick 0 », puis choisir **Teleoperated** ou **Autonomous**.
3. Téléop : W/S pour avancer, A/D pour tourner. Z (bouton 1) maintenu centre le tag. X (bouton 2) maintenu suit le point décalé (`OFFSET_…` dans `Robot.java`) jusqu'à `DISTANCE_CIBLE`. Autonome : le robot cherche un tag, le centre, puis s'en approche.

Essais sans toucher à la fenêtre :
- `SIM_AUTONOME=1 ./gradlew simulateJava` lance l'autonome ;
- `SIM_SUIVI=1 ./gradlew simulateJava` lance la téléop, bouton 2 maintenu.

### Ce qui passe entre le code et la page

| Sens | Sujet NetworkTables | Contenu |
|---|---|---|
| Code → page | `/SmartDashboard/Field/Robot` | Position du robot `[x, y, angle en degrés]`, publiée par un `Field2d` nommé « Field » |
| Page → code | `/limelight/tv`, `tx`, `ty`, `ta`, `tid` | Ce que voit la caméra du robot, **avec les mêmes noms qu'une Limelight** (une table par caméra, nommée dans l'éditeur) |
| Page → code | `/limelight/targetpose_cameraspace` | Position du tag dans le repère de la caméra : `[x droite, y bas, z devant, tangage, lacet, roulis]`. Lacet 0 = tag de face. ⚠️ Convention du simulateur, à comparer avec une vraie Limelight. |

Le code de visée écrit pour le simulateur lit donc la table `limelight` comme sur Lulu. Il reste à le tester sur le vrai robot, sur cales, avec un humain au Driver Station.

### Testé le 2026-11-28

- L'autonome trouve le tag 16, le centre (tx d'environ −2°) puis s'arrête à 0,7 m.
- **Point décalé** (0,5 m à droite du tag, approche à 1,5 m) : le code Java arrive à `tx` 0,2° et 1,51 m. La page, qui calcule de son côté, donne les mêmes valeurs.
- Piège trouvé : `DifferentialDrive` ignore les commandes de moins de 0,02, et le robot s'arrêtait à −3,3° du but. Correction : `setDeadband(0)`, une commande minimale de 0,03 et une tolérance (1°, 3 cm). **À retenir pour le vrai robot.**
- Premier réglage trop fort : le robot oscillait de ±30°. Le châssis simulé tourne vite (environ 300°/s à 0,3 de rotation), et le retard aller-retour était d'environ 100 à 200 ms. Il a fallu baisser le gain (`KP_VISEE` à 0,006, rotation bornée à 0,15) et envoyer les valeurs toutes les 20 ms. **La même prudence vaudra sur le vrai robot.**

### Limites

- Notre robot traverse les autres robots et les paniers quand c'est le code qui le pilote : la physique de WPILib ne connaît pas les obstacles.
- La « caméra » ne tient pas compte de ce qui cache un tag.
- Un seul robot est piloté par du code.

## 5. Casque Meta Quest 2

WebXR n'est permis que sur une page **sûre** : `https://…` ou `http://localhost`. Une adresse comme `http://192.168.x.x` ne suffit pas.

- **Simulateur seul** : ouvrir la page publiée sur GitHub Pages (`https`) dans le navigateur du Quest, puis appuyer sur **ENTER VR**.
- **Avec le code WPILib** : brancher le Quest au Mac en USB-C (mode développeur activé), puis faire croire au casque que le Mac est `localhost` :
  ```bash
  adb reverse tcp:8123 tcp:8123
  ```
  ```bash
  adb reverse tcp:5810 tcp:5810
  ```
  Ouvrir ensuite `http://localhost:8123/labo-vr/` dans le casque. (`adb` vient des outils Android ; à installer à la maison.)
- **Par le Wi-Fi, sans câble** : lancer `labo-vr/serve-https.sh` à la racine du dépôt. Le script affiche `https://<adresse du Mac>:8443/labo-vr/` (et `/labo-vr/ftc/`). Dans le Quest, accepter l'avertissement de certificat (Advanced → Proceed). Le Wi-Fi de l'école bloque souvent les échanges entre appareils : dans ce cas, prendre le câble et `adb reverse tcp:8443 tcp:8443`, puis `https://localhost:8443/labo-vr/`. Le serveur relaie aussi le Control Hub simulé (FTC) : le code Java pilote le robot dans le casque, sans câble. La simulation WPILib (FRC) n'est pas relayée : pour elle, il faut le câble (`adb reverse`). Sans Internet (labo) : un petit routeur, voir [la checklist](../checklist-labo.md).

⚠️ Pas encore essayé sur le casque.

Commandes des manettes Touch (mapping « xr-standard » de WebXR, pas encore essayé sur le casque) :

| Manette | Commande | Sur le terrain | À l'atelier |
|---|---|---|---|
| Gauche | Stick | Déplacer le robot | — |
| Droite | Stick (gauche/droite) | Tourner | — |
| Droite | **A** | Swerve ↔ tank | idem |
| Droite | **B** | Changer de place : pilote, sur le robot, atelier, pit | idem |
| Droite | Gâchette | Suivi (maintenue) | — |
| Gauche et droite | Poignées | Pièces mobiles (selon l'éditeur) | **Saisir** une caméra ou une pièce, la poser ailleurs |
| Gauche | **X** | Pièce mobile (selon l'éditeur) | **Ajouter** une caméra dans la main gauche |
| Gauche | **Y** | Pièce mobile (selon l'éditeur) | **Retirer** la caméra proche de la main gauche |
| Gauche | Gâchette | Pièce mobile (par défaut : intake) | idem |
| Gauche, droite | Clic des sticks | Pièces mobiles (selon l'éditeur) | idem |

À l'atelier, on est rétréci de moitié à côté du robot, qui paraît donc deux fois plus grand. Quand on lâche une caméra, sa position et son orientation sont recopiées dans l'éditeur, arrondies au centimètre et au degré.
