---
title: "3. Les fichiers Blocks"
parent: Tutoriels FTC
nav_order: 3
---

# Tutoriel FTC 3 : à quoi ressemblent les fichiers Blocks

**But** : comprendre ce que le Control Hub garde quand on sauve un programme Blocks, et charger notre test des AprilTags **en Blocks**.

**Il faut** : avoir fait les tutoriels [1](ftc-1-premier-programme.md) et [2](ftc-2-camera-apriltag.md).

**Durée** : 20 minutes.

## Ce qu'il y a sur le Control Hub

Chaque programme Blocks est rangé dans `/sdcard/FIRST/blocks/` sous forme de **deux fichiers** :

| Fichier | Contenu | Qui l'écrit |
|---|---|---|
| `Mon programme.blk` | Les blocs : lesquels, où ils sont, ce qu'ils contiennent. C'est **la source** | L'éditeur Blocks, quand on sauve |
| `Mon programme.js` | Le même programme traduit en JavaScript, que le Control Hub exécute | L'éditeur Blocks, automatiquement |

On ne modifie jamais le `.js` à la main : il est refait à chaque sauvegarde. Pour garder ou partager un programme, c'est le `.blk` qui compte. La copie des programmes de DeDe est dans [robots/dede/code-2026-12-03/blocks/](../robots/dede/code-2026-12-03/blocks/24698%202026-2027%20TANK%20MOD.blk).

## Dans un `.blk`

C'est du **XML** : du texte avec des balises, comme du HTML. Il contient **deux documents** l'un après l'autre.

**1. Les blocs** (format Blockly, la bibliothèque de Google sur laquelle Blocks est construit). Chaque bloc est une balise `<block type="…">`. Ce qui se branche **dedans** est dans `<value>` ou `<statement>`. Le bloc **suivant** est dans `<next>`. Par exemple, « si on appuie sur la gâchette droite, mettre le servo à 1 » :

```xml
<block type="controls_if">
  <value name="IF0">
    <block type="gamepad_getProperty_Boolean">
      <field name="IDENTIFIER">gamepad1</field>
      <field name="PROP">RightTriggerPressed</field>
    </block>
  </value>
  <statement name="DO0">
    <block type="servo_setProperty_Number">
      <field name="IDENTIFIER">SERVO1AsServo</field>
      <field name="PROP">Position</field>
      <data>{"IDENTIFIER":"SERVO1"}</data>
      <value name="VALUE"><shadow type="math_number"><field name="NUM">1</field></shadow></value>
    </block>
  </statement>
</block>
```

- `type` : la sorte de bloc. `gamepad_…` est un bloc de la manette, `servo_…` un bloc de servo, `controls_if` le « si » de Blockly.
- `field` : une case qu'on choisit dans le bloc : la manette, le bouton, le servo… `<data>` garde le nom du servo dans la configuration (`SERVO1`).
- `shadow` : une valeur par défaut qu'on peut taper directement dans le bloc (ici le nombre 1).
- Les blocs ont aussi un `id` (des caractères au hasard) et une position `x`, `y` sur l'écran. On peut les ignorer.

**2. Les réglages de l'OpMode** :

```xml
<?xml version='1.0' encoding='UTF-8' standalone='yes' ?>
<Extra>
<OpModeMeta flavor="TELEOP" group="Labo" />
<Enabled value="true" />
</Extra>
```

`flavor` vaut `TELEOP` ou `AUTONOMOUS` : c'est la liste du Driver Hub où l'OpMode apparaît. `group` sert à les ranger.

{: .note }
Un `.blk` ressemble au `.java` équivalent, en beaucoup plus long : le test des AprilTags fait 130 lignes en Java et environ 21 000 caractères en Blocks. On ne l'écrit pas à la main : on le fait dans l'éditeur, ou avec un petit programme, comme ici.

---

## Le plus simple : lire les tags, les afficher

[`ftc/blocks/TagsTelemetrie.blk`](../ftc/blocks/TagsTelemetrie.blk) est le plus petit programme utile : une webcam, le détecteur de tags avec ses réglages par défaut, et la télémétrie. Une vingtaine de blocs. **Aucun moteur.** C'est une brique de départ, à copier et à agrandir.

```text
detecteurTags ← AprilTagProcessor.easyCreateWithDefaults
portail       ← VisionPortal.easyCreateWithDefaults(webcam named CAM, detecteurTags)
répéter jusqu'à STOP :
    tagsVus ← detecteurTags.getDetections
    télémétrie « Tags vus » = longueur de tagsVus
    pour chaque tag de tagsVus :
        si c'est un tag seul :
            si le tag est connu (metadata) : « Tag 31 : 54 po, cap -6° »
            sinon :                         « Tag 7 : inconnu, centre à x 320 px »
    mettre à jour la télémétrie ; attendre 50 ms
```

- **Une seule webcam**, appelée `CAM` comme dans la configuration de DeDe. Le règlement n'en permet qu'une.
- Les réglages par défaut connaissent **les tags du jeu** de la version du SDK, et donnent les distances **en pouces** (1 po = 2,54 cm). Un tag qui n'est pas dans cette liste est « inconnu » : on voit son ID et sa position dans l'image, pas sa distance. Pour nos tags imprimés à une autre taille, prendre la version complète ci-dessous.
- Le chargement sur le Control Hub se fait comme pour la version complète : voir [Le charger sur le Control Hub](#le-charger-sur-le-control-hub).
- Vérifié le 2026-12-06 dans l'éditeur Blocks hors ligne : 59 blocs chargés, aucun avertissement, et le Java produit est juste. **Pas encore essayé sur DeDe.**
- Fabriqué par [`generer_tags_telemetrie_blk.py`](https://github.com/jorisdeguet/meKano3533/blob/main/ftc/blocks/generer_tags_telemetrie_blk.py).

## Le test des AprilTags en Blocks

[`ftc/blocks/DiagnosticCameras.blk`](../ftc/blocks/DiagnosticCameras.blk) fait la même chose que `DiagnosticCameras.java` du [tutoriel 2](ftc-2-camera-apriltag.md), avec les blocs du SDK 12.

{: .attention }
**Pas encore essayé sur un robot** (écrit le 2026-12-03). Chaque bloc a été vérifié contre les blocs du SDK 12.0. Le premier essai sur DeDe dira s'il manque quelque chose : noter le résultat ici.

### Ce que font les blocs

| Partie | Blocs | Équivalent Java |
|---|---|---|
| Taille des tags | `set tailleTagCm to 16.51` | `TAILLE_TAG_CM = 16.51` |
| 1. Liste des tags | `new AprilTagLibrary.Builder`, `setAllowOverwrite`, `addTags(getCurrentGameTagLibrary)`, puis une boucle `count with numeroTag from 0 to 586` avec `addTag(id, nom, taille, CM)` | `AprilTagLibrary.Builder` et la boucle `for` |
| 2. Détecteur | `new AprilTagProcessor.Builder`, `setTagLibrary`, `setDrawTagOutline`, `setDrawAxes`, `setOutputUnits(CM, DEGREES)`, `build` | `new AprilTagProcessor.Builder()…build()` |
| 3. Portail | `new VisionPortal.Builder`, `setCamera(webcam named Webcam 1)`, `addProcessor`, `build` | `new VisionPortal.Builder()…build()` |
| 4. Boucle | `repeat until isStopRequested` : appeler `afficher`, puis attendre 50 ms | `while (!isStopRequested())` |
| `afficher` | État de la caméra, images par seconde, nombre de tags, puis pour chaque tag : `isSingleDetection` ? `metadata` non vide ? → ID, distance, cap, hauteur, x, y, z, lacet ; sinon « inconnu » et la position en pixels | La méthode `afficher(…)` |

Différences avec la version Java :
- **Une seule webcam**, appelée `Webcam 1`. Sur la configuration de match de DeDe, elle s'appelle `CAM` : changer le nom dans le bloc `webcam named`.
- Pas de touches A et B pour changer de webcam.

### Le charger sur le Control Hub

1. Télécharger le fichier : [DiagnosticCameras.blk](https://github.com/jorisdeguet/meKano3533/raw/main/ftc/blocks/DiagnosticCameras.blk), qui s'enregistre dans Téléchargements.
2. Console du robot (<http://192.168.43.1:8080>) → onglet **Blocks** → **Upload OpMode** → choisir le fichier.
3. Ouvrir **DiagnosticCameras**. Vérifier le nom de la webcam dans le bloc `webcam named`, et la taille des tags.
4. **Save OpMode**. C'est là que le `.js` est fabriqué.
5. Sur le Driver Hub : liste TeleOp → **DiagnosticCameras** → **INIT** → ⋮ → **Camera Stream**, comme au tutoriel 2.

**Ça a marché si** la télémétrie est la même qu'au [tutoriel 2](ftc-2-camera-apriltag.md#étape-5--lire-la-télémétrie).

<details markdown="block">
<summary>😕 Ça marche pas ?</summary>

| Ce que je vois | Pourquoi | Quoi faire |
|---|---|---|
| « Upload OpMode » refuse le fichier | Fichier abîmé, ou enregistré en `.txt` ou `.xml` | Le retélécharger avec le lien « raw » ; il doit finir par `.blk` |
| Des blocs grisés ou en rouge, avec un point d'exclamation | Le bloc attend une pièce absente de la configuration (webcam d'un autre nom) | Choisir le bon nom dans la liste du bloc `webcam named` |
| Le bloc `webcam named` est vide | Aucune webcam dans la configuration active | [Tutoriel 2, étape 2](ftc-2-camera-apriltag.md#étape-2--mettre-la-webcam-dans-la-configuration) |
| Des blocs manquent ou ont une forme bizarre | Control Hub avec un SDK plus ancien que 12 | Mettre à jour avec REV Hardware Client 2 |
| L'OpMode n'apparaît pas sur le Driver Hub | Pas sauvé après l'upload, ou dans la liste Autonomous | **Save OpMode** ; regarder l'autre liste |
| Ça tourne, mais très lentement au démarrage | La boucle ajoute 587 tags à la liste | Normal : une ou deux secondes pendant INIT |

</details>

### Le refaire

Le fichier est fabriqué par [`ftc/blocks/generer_diagnostic_blk.py`](https://github.com/jorisdeguet/meKano3533/blob/main/ftc/blocks/generer_diagnostic_blk.py). Pour changer la taille des tags, le nom de la webcam ou le dernier ID, modifier les trois lignes du haut, puis :

```bash
python3 ftc/blocks/generer_diagnostic_blk.py
```

Le plus simple reste souvent de faire le changement **dans l'éditeur Blocks**, puis de sauver.

## Exporter un programme Blocks

- **Un programme** : dans l'onglet Blocks, cocher le programme dans la liste, puis le bouton de téléchargement (**Download**).
- **Tous les programmes d'un coup**, depuis un ordinateur branché au robot :

```bash
adb pull /sdcard/FIRST/blocks
```

C'est ce qui a servi à sauvegarder DeDe le 2026-12-03.

## Coder en Blocks à la maison, sans le robot

L'**éditeur Blocks hors ligne** est le même que celui du Control Hub : mêmes blocs, mêmes noms de moteurs, et « Show Java ». Il s'ouvre dans Chrome, sans Internet. Il ne fait pas rouler le robot : on écrit à la maison, puis on envoie le `.blk` au robot (bouton **Upload OpMode** de la console).

**Avec le robot (la façon normale)** : console du Control Hub → **Blocks** → **Download Offline Blocks Editor**. On obtient un zip à décompresser ; on ouvre `index.html`. Le zip contient la configuration active et tous les programmes Blocks du robot à ce moment-là.

**Sans le robot** (fait le 2026-12-05 pour DeDe) : l'émulateur Android du Mac joue le rôle du Control Hub.

1. Il faut Android Studio avec un appareil virtuel (ici un Pixel 8, Android 16, processeur arm64).
2. Installer l'appli Robot Controller sortie du Control Hub (même version du SDK que le robot, ici 12.0) : `adb install -r -g base.apk`.
3. Copier les configurations (`*.xml`) dans `/sdcard/FIRST/` et les programmes (`*.blk`, `*.js`) dans `/sdcard/FIRST/blocks/` avec `adb push`.
4. Dans l'appli : ⋮ → **Configure Robot** → **Activate** sur la configuration du robot.
5. `adb forward tcp:18080 tcp:8080`, puis télécharger <http://localhost:18080/offline_blocks_editor> : c'est le zip du bouton officiel.

Le zip de DeDe (configuration « 24698 2026-2027 », 19 programmes) est rangé sur le Mac de Joris, dans `~/Documents/FTC-24698-sauvegarde/editeur-blocks-hors-ligne-2026-12-05/`. Il n'est pas dans ce dépôt : ce sont des fichiers du SDK de FIRST et le code des jeunes.

**Essayer le programme dans le simulateur 3D** : **Download Java**, puis le lancer avec le Control Hub simulé. Voir [Un programme Blocks dans le simulateur](../labo-vr/ftc/README.md#un-programme-blocks-dans-le-simulateur).

<details markdown="block">
<summary>😕 Ça marche pas ?</summary>

| Ce que je vois | Pourquoi | Quoi faire |
|---|---|---|
| Mes changements ont disparu | L'éditeur garde les programmes dans le navigateur, séparément pour chaque façon de l'ouvrir (fichier ou adresse) | Toujours l'ouvrir de la même façon ; **Download OpMode** pour garder un `.blk` |
| Un moteur manque dans les menus | L'éditeur connaît la configuration du jour où il a été téléchargé | Retélécharger l'éditeur après un changement de configuration |
| Le robot refuse le programme | Version du SDK différente entre l'éditeur et le robot | Prendre l'appli Robot Controller de la même version que le robot |

</details>
