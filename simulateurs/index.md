---
title: Simulateurs 3D et VR
nav_order: 5
has_children: true
---

# Simulateurs 3D et VR

Conduire un robot, viser, essayer du code, **sans robot**. Tout s'ouvre dans un navigateur, et aussi dans un casque **Meta Quest** (WebXR).

| Simulateur | Ouvrir | Ce qu'on y fait |
|---|---|---|
| **Terrain FTC** (BIOBUZZ 2026-27) | [Ouvrir](../labo-vr/ftc/) | Conduire un robot mecanum, viser et tirer. Avec le Mac : piloter le robot avec du **vrai code Java d'OpMode** |
| **Terrain FRC** (2026) | [Ouvrir](../labo-vr/) | Terrain complet, 32 AprilTags, 6 robots, swerve ou tank. Avec le Mac : relié au **code WPILib** en simulation |
| **Entraînement de visée** | [Ouvrir](../labo-vr/entrainement-visee.html) | Jeu de 60 secondes : viser des cibles avec les manettes du Quest |

Modes d'emploi détaillés : [simulateurs FRC](../labo-vr/README.md), [terrain FTC et code Java simulé](../labo-vr/ftc/README.md).

## Dans le casque Meta Quest

1. Dans le Quest, ouvrir le navigateur (**Browser**).
2. Taper l'adresse : `jorisdeguet.github.io/meKano3533/labo-vr/ftc/` (ou `/labo-vr/` pour le FRC).
3. Attendre que la scène s'affiche, puis toucher **ENTER VR**.
4. Les manettes apparaissent dans tes mains. Le stick gauche fait rouler le robot.

Pas besoin d'ordinateur ni de routeur : le site est en HTTPS, ce que le casque exige pour la VR.

<details markdown="block">
<summary>😕 Ça marche pas ? (casque)</summary>

| Ce que je vois | Pourquoi | Quoi faire |
|---|---|---|
| Pas de bouton ENTER VR | Page ouverte en `http://` et non `https://` : la VR exige HTTPS | Taper l'adresse avec `https://`, ou passer par le site |
| Les manettes n'apparaissent pas | Manettes en veille ou piles vides | Appuyer sur un bouton de chaque manette ; changer la pile AA |
| Le robot ne bouge pas avec les manettes (FTC) | Le panneau « Control Hub simulé » est branché, mais aucun OpMode n'est démarré : le code a la main | Démarrer un OpMode (INIT puis START), ou arrêter le hub sur le Mac |
| Écran noir ou très lent | Casque à court de batterie, ou trop d'onglets | Charger, fermer les autres onglets |
| Pas d'Internet au labo | — | Plan B : le Mac sert le site sur un petit routeur. Voir [le mode d'emploi](../labo-vr/README.md) et la [checklist du labo](../checklist-labo.md) |

</details>

## Avec du vrai code (Mac ou PC)

Le simulateur seul suffit pour conduire. Pour que **ton code** pilote le robot simulé, il faut un ordinateur qui fait tourner le code :

| Terrain | Sur l'ordinateur | Ensuite |
|---|---|---|
| FTC | `labo-vr/ftc/code-sim/lancer.sh` (Mac, Linux) ou `lancer.bat` (Windows) : un **Control Hub simulé** fait tourner les OpModes Java | Ouvrir le terrain FTC **depuis l'ordinateur** : le panneau passe à « Branché ». Choisir l'OpMode, INIT, START |
| FRC | La simulation WPILib de `labo-vr/robot-sim` | Ouvrir le terrain FRC depuis l'ordinateur : il se relie par NetworkTables |

Le code Java va dans `labo-vr/ftc/code-sim/src/org/firstinspires/ftc/teamcode/`, comme sur un vrai robot.

<details markdown="block">
<summary>😕 Ça marche pas ? (code simulé)</summary>

| Ce que je vois | Pourquoi | Quoi faire |
|---|---|---|
| Panneau « Control Hub simulé : débranché » | Le hub Java ne tourne pas, ou la page vient du site GitHub (elle ne peut pas joindre ton ordinateur) | Lancer `lancer.sh`, puis ouvrir la page **sur l'ordinateur** : `http://localhost:8123/labo-vr/ftc/` |
| Le relais du Mac répond 502 sur `/echange` | Le casque passe par `serve-https.sh`, mais le hub Java est arrêté | Lancer `lancer.sh` sur le Mac |
| Erreur de compilation au lancement | Erreur Java dans un OpMode | Lire le message : fichier et ligne. Même règle que sur le Control Hub |
| Le casque ne joint pas le Mac (plan B routeur) | Isolation des clients du routeur, mauvaise adresse, ou l'adresse du Mac a changé après un redémarrage | Lire l'adresse affichée par `serve-https.sh` ; désactiver « AP isolation » |
| Avertissement de certificat dans le casque | Certificat fait maison de `serve-https.sh` | Advanced → Proceed. C'est normal en local |

</details>
