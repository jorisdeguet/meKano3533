---
title: "Workflow : cloner, coder, déployer"
parent: "Organisation"
nav_order: 2
---
# Workflow code du robot : cloner, coder, déployer, committer

_Version du 2026-11-28, pour le **roboRIO avec WPILib 2026**. Le passage au futur matériel, le **SystemCore de Limelight**, avec WPILib 2027, changera surtout l'étape « Déployer » : à revoir à ce moment-là._

L'équipe est presque entièrement sur **Windows**. Sur **Mac**, la même chaîne marche avec quelques détours (voir la colonne Mac).

> Le dépôt GitHub de l'équipe n'est pas encore connu (voir [les questions](questions-bastien-dionne.md)). Dans ce document, `<URL_DU_DEPOT>` est à remplacer par son adresse, par exemple `https://github.com/<organisation>/<depot>.git`.

## Vue d'ensemble

```
1. Installer (une fois) → 2. Cloner (une fois) → 3. Créer une branche → 4. Coder → 5. Compiler → 6. Déployer sur le robot → 7. Tester → 8. Committer et pousser → 9. Pull request
```

## 1. Installer (une fois par ordinateur)

| Outil | Windows | Mac |
|---|---|---|
| **WPILib 2026** (VS Code, JDK 17, Gradle, extensions) | Installateur WPILib, « Install for this user » | Installateur WPILib pour macOS (arm64 pour les puces Apple). Sinon : un JDK 17 ou 21 (Corretto) et `./gradlew`, qui suffisent. |
| **Git** | [Git for Windows](https://git-scm.com/download/win), ou GitHub Desktop | Déjà présent (`git --version`). Sinon : `xcode-select --install` |
| **Driver Station** | **FRC Game Tools de NI** : Driver Station officiel, obligatoire en compétition | ❌ Pas de version officielle. On utilise **OpenDS** (`outils/opends/`), pour l'atelier seulement. |
| **REV Hardware Client** (firmware des SPARK) | ✅ | ❌ Windows seulement : passer par un PC de l'équipe |
| **Phoenix Tuner X** (Pigeon 2) | ✅ | Version web ou mobile, ou un PC |
| Permissions système | Rien de spécial. Accepter le pare-feu Windows au premier lancement du Driver Station. | **Réseau local** et **Surveillance de l'entrée** pour Terminal. Voir [MANUEL_MAC.md](robots/lulu/test-moteurs/MANUEL_MAC.md#1-permissions-macos-à-faire-une-seule-fois-par-mac) |

Les « vendordeps » (REVLib, Phoenix 6, PathPlanner) sont dans le dépôt (`vendordeps/*.json`). Gradle les télécharge tout seul à la première compilation, il faut une connexion Internet.

## 2. Cloner (une fois)

Avec **Internet** (pas sur le Wi-Fi du robot) :

```bash
cd ~/Documents/GitHub && git clone <URL_DU_DEPOT>
```

Sous Windows, ça marche dans « Git Bash » ou PowerShell, ou avec GitHub Desktop : *File → Clone repository*.

Puis : **VS Code → File → Open Folder** sur le dossier du projet (celui qui contient `build.gradle`).

## 3. Créer une branche

On ne travaille jamais directement sur `main`.

```bash
git switch main && git pull && git switch -c lulu/test-roues
```

Nommer la branche `robot/sujet`, par exemple `lulu/vision-limelight` ou `hankletank/inventaire`.

## 4. Coder

- Le code est dans `src/main/java/frc/robot/`.
- Avant de toucher le robot, compiler à la maison avec Internet, pour que Gradle ait tout téléchargé.

## 5. Compiler

| | Windows | Mac |
|---|---|---|
| VS Code | Ctrl+Shift+P → **WPILib: Build Robot Code** | Cmd+Shift+P → **WPILib: Build Robot Code** |
| Terminal | `.\gradlew.bat build` | `./gradlew build` |

Sur Mac sans WPILib installé, il faut indiquer le JDK :

```bash
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./gradlew build
```

## 6. Déployer sur le robot

1. Se brancher au robot : **Ethernet sur la radio** (adresse `10.35.33.x`), ou le Wi-Fi « 3533 ». Sous Windows, on peut aussi passer par **l'USB du roboRIO** ; sur Mac, ça ne marche pas.
2. Le numéro d'équipe vient de `.wpilib/wpilib_preferences.json` (`"teamNumber": 3533`).

| | Windows | Mac |
|---|---|---|
| VS Code | Ctrl+Shift+P → **WPILib: Deploy Robot Code** | Cmd+Shift+P → **WPILib: Deploy Robot Code** |
| Terminal | `.\gradlew.bat deploy` | `JAVA_HOME=$(/usr/libexec/java_home -v 21) ./gradlew deploy` |
| Si « Target roborio could not be found » | Vérifier le câble ou le Wi-Fi, désactiver le pare-feu tiers, essayer l'USB | Permission « Réseau local » manquante. Solution de secours par `scp` dans [MANUEL_MAC.md §5](robots/lulu/test-moteurs/MANUEL_MAC.md#5-redéployer-le-programme-de-test) |

⚠️ Un déploiement **remplace le programme du robot**. Pour revenir au programme 2026 de Lulu, voir [test-moteurs/README.md](robots/lulu/test-moteurs/README.md#revenir-au-programme-2026).

## 7. Tester

Robot **sur cales**, une main sur l'arrêt d'urgence.

| | Windows | Mac |
|---|---|---|
| Driver Station | **FRC Driver Station** : Team 3533, onglet USB pour la manette, TeleOp, Enable | **OpenDS** : voir [MANUEL_MAC.md](robots/lulu/test-moteurs/MANUEL_MAC.md). ⚠️ Renseigner le Team Number. |
| Arrêt d'urgence | **Espace** | **Espace** |
| Désactiver | **Entrée** | **Entrée** |
| Voir les valeurs | Shuffleboard, AdvantageScope ou Glass (installés avec WPILib) | AdvantageScope ou Glass. En cas de blocage réseau : `outils/suivre_test_moteurs.py` par tunnel SSH. |

## 8. Committer et pousser

On revient sur un réseau avec **Internet** : le Wi-Fi du robot n'en a pas. Sur Mac, mettre le Wi-Fi avant l'Ethernet dans l'ordre des services pour garder les deux.

```bash
git status
```

```bash
git add src/ vendordeps/ build.gradle && git commit -m "Lulu : test des roues, sens des moteurs 1-4 corrigé"
```

```bash
git push -u origin lulu/test-roues
```

- Ne pas committer `build/`, `.gradle/`, les logs `.hoot` ni les fichiers `.class` : ils doivent être dans `.gitignore`.
- Un message de commit dit **quel robot** et **ce qui change**.
- Avant de pousser, `git pull --rebase origin main` pour récupérer le travail des autres.

## 9. Pull request

Sur GitHub : **Compare & pull request** → décrire ce qui a été testé sur le robot → demander une relecture à un mentor (Bastien Dionne) → fusion dans `main`.

Règle d'équipe proposée : **seul ce qui est dans `main` va sur le robot en compétition.**

## Résumé : ce qui diffère sur Mac

1. Pas de Driver Station officiel : il faut **OpenDS**, interdit en compétition.
2. Deux permissions macOS à donner à Terminal : « Réseau local » et « Surveillance de l'entrée ».
3. Pas d'USB vers le roboRIO : on passe par l'**Ethernet**.
4. Pas de REV Hardware Client : les firmwares SPARK se font sur un PC.
5. Dans OpenDS, **remplir le Team Number**.

Pour la compétition et pour mettre à jour les firmwares, il faut donc un **portable Windows d'équipe**.
