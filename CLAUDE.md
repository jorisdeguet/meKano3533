# Consignes pour Claude — meKano3533 (équipes 3533 FRC et 24698 FTC)

Ce dépôt **public** documente les robots de l'équipe et sert de **site** (GitHub Pages, <https://jorisdeguet.github.io/meKano3533/>). C'est la référence depuis le 2026-12-03 (l'ancien `lp_ftc` n'est plus tenu). Le but premier est l'**arrivée des nouveaux** : des pages claires, avec tous les problèmes possibles. Claude s'y occupe des tâches répétitives : mettre la doc à jour, ranger les exemples, tenir la roadmap. Tout est écrit **en français**, en phrases courtes, pour des jeunes et des mentors.

## Structure

| Emplacement | Contenu |
|---|---|
| `index.md`, `commencer.md`, `problemes.md` | Accueil, parcours des nouveaux, tous les problèmes connus. `_config.yml` configure Jekyll (thème Just the Docs). |
| `notions/` | Notions de base communes à tous les robots : `code-des-robots.md`, `boucle-robot.md`, `erreurs-classiques.md`, `connexions.md` (un schéma par robot), `modes-de-conduite.md`. |
| `tutoriels/` | Tutoriels FTC pas à pas (`ftc-1…`, `ftc-2…`, `ftc-3…`) et leurs copies d'écran dans `tutoriels/images/`. |
| `guide/{mentor,jeune,codeur,assembleur}.md` | Un guide par public. |
| `ftc/` | Code du REV Control Hub : `teamcode/` (Java, SDK FTC 12) et `blocks/` (`.blk` et leur générateur). |
| `ROADMAP.md` | Plan par robot, en 6 étapes : connexion, inventaire, moteurs, conduite, vision, SystemCore. |
| `WORKFLOW.md` | Cloner, coder, déployer, committer, sous Windows et Mac. |
| `robots/<nom>/` | Un dossier par robot : `inventaire.md`, `schema/`, programmes de test. `index.md` = la page du robot. **DeDe** (FTC 24698, `robots/dede/`, copie de son code dans `code-AAAA-MM-JJ/`), **Lulu** (swerve) et **HankLeTank** (`robots/hankletank/`, 4 roues fixes, « tank »). |
| `exemples/` | `README.md` (catalogue) et `recuperer.sh`. `exemples/externes/` est téléchargé et **jamais versionné**. |
| `vision/` | Primitives Python et OpenCV (prototype sur ordinateur). `camera-fov/` : testeur de caméra web (image, champ de vision, balle, AprilTags avec `vendor/apriltag` en WebAssembly) ; mode d'emploi et diagnostic dans `testeur-camera.md` ; résultats C270 dans `camera-c270.md`. |
| `labo-vr/` | **Public**, relié depuis `simulateurs/index.md` : simulateur VR d'un terrain FRC avec three.js et WebXR, relié au code WPILib en simulation (`labo-vr/robot-sim`, NetworkTables). Le terrain **FTC** (BIOBUZZ, REV Control Hub, code Java simulé dans `labo-vr/ftc/code-sim`) est à part : `labo-vr/ftc/README.md`. Garder FRC et FTC séparés. Mode d'emploi : `labo-vr/README.md`. |
| `outils/` | OpenDS, scripts NetworkTables. |
| `questions-bastien-dionne.md` | Questions en attente pour le mentor. |

## Quand on met la doc à jour

- **Après un test sur le robot** : noter le résultat (date, ✅ ou ❌, valeurs mesurées) dans `robots/<nom>/index.md` (journal) ou `inventaire.md`, cocher la case dans `ROADMAP.md`, et mettre à jour le tableau « Les robots » de `index.md` si l'état change.
- **Nouveau robot** : créer `robots/<nom>/index.md` (en-tête `parent: Robots`), puis l'ajouter dans `README.md`, `index.md`, `robots/index.md`, `ROADMAP.md` et `guide/assembleur.md`.
- **Schémas** (connexions, boucles, réseau) : en **Mermaid** (bloc ```mermaid), pas en SVG ni en caractères, pour que l'équipe les modifie. Un schéma de connexion dit le type de lien (USB-A/USB-C/USB-B, Ethernet, Wi-Fi avec son SSID, CAN). Les dessins du robot lui-même restent en image.
- **Chaque problème rencontré** : un bloc repliable « 😕 Ça marche pas ? » (`<details markdown="block">`, tableau Ce que je vois / Pourquoi / Quoi faire) sous l'étape concernée, **et** une ligne dans `problemes.md`.
- **Chaque page du site** a un en-tête (`title`, `parent`, `nav_order`) pour le menu de Just the Docs.
- **Nouveau document** : lui donner un en-tête, le relier depuis sa section et depuis le guide ou le parcours concerné (`commencer.md`).
- **Réponse de Bastien** : la reporter sous la question, puis répercuter la décision dans la roadmap.
- Dates **absolues** (2026-11-28), jamais « hier » ni « la semaine prochaine ».
- Toujours terminer en vérifiant les liens relatifs (fichiers et ancres) de tous les `.md`, hors `exemples/externes` et `vision/.venv`.

## Le code reste celui des jeunes

- Le code des robots est **la responsabilité des jeunes**. Claude ne met pas de programmes complets ou « finis » dans le dépôt.
- Claude fournit des **briques de base** (un exemple minimal, une fonction de calcul, un gabarit à compléter) et des **outils** (simulateurs, testeur de caméra, scripts de diagnostic, vérification des liens).
- Un exemple montre une seule idée, en peu de lignes, et laisse le reste à écrire. En cas de doute, demander à Joris avant d'ajouter du code d'OpMode.

## Vocabulaire fixe

- Le futur contrôleur s'appelle **« SystemCore de Limelight »**. Il n'est pas fait par NI. Aujourd'hui, les robots sont sur roboRIO avec WPILib 2026.
- Sur Lulu, les moteurs **1 à 4 sont des SPARK Flex** (Vortex) et les moteurs **5 à 8 des SPARK MAX** (NEO 550).
- Le deuxième robot s'appelle **HankLeTank** (4 roues fixes, conduite différentielle). **Démonté le 2026-12-03** (pièces pour un autre projet) : sa page reste comme archive.
- Manette F310 en **mode D** : les boutons 5 à 8 sont LB, RB, LT et RT.

## Secrets

- **Jamais de mot de passe Wi-Fi** (radios FRC, Control Hub, routeur) dans le dépôt : écrire « dans le Teams de l'équipe ». `secrets.txt` est ignoré par git.
- Avant chaque push : chercher `mot de passe|password|passphrase` dans les changements.

## Sécurité (à ne jamais enfreindre)

- Claude **n'active jamais de moteurs**. C'est un humain qui fait l'Enable dans le Driver Station (FRC) ou INIT/START sur le Driver Hub (FTC), robot sur cales.
- Claude peut lire le robot (ssh, NetworkTables en lecture) et déployer un programme quand on le lui demande. Le robot reste désactivé.
- Les programmes de test restent bridés : 10 % de puissance par défaut, 30 % au maximum, et une limite de courant basse.

## Particularités du Mac (un seul codeur sur Mac)

- Java et Python lancés depuis Claude peuvent être bloqués par la permission macOS « Réseau local » (`No route to host`). `ssh` et `scp` passent : déployer avec `scp`, et lire NetworkTables par un tunnel `ssh -L 15810:127.0.0.1:5810`. Voir `robots/lulu/test-moteurs/MANUEL_MAC.md`.
- Pas de téléchargement quand on est à l'atelier : le Mac passe par le partage de connexion d'un téléphone. On attend d'être à la maison.

## Site

- Jekyll côté GitHub, thème **Just the Docs** (`remote_theme`). Aucune installation locale. Le lien « Modifier cette page » vient de `gh_edit_link`.
- Les blocs repliables ont leur style dans `_sass/custom/custom.scss`.
- Les liens `.md` sont convertis en pages HTML automatiquement.
- Ce qui ne doit pas être publié va dans `exclude` de `_config.yml`.
