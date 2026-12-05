---
title: "Guide jeune"
parent: "Guides"
nav_order: 2
---
# Guide jeune : bienvenue dans l'équipe

[← Accueil](../index.md)

## Un robot FRC en 5 morceaux

| Morceau | À quoi il sert | Sur Lulu |
|---|---|---|
| 🔋 **Batterie et PDH** | La batterie 12 V alimente tout. Le PDH distribue le courant, avec un fusible par circuit. | Batterie 12 V, PDH REV |
| 🧠 **Contrôleur** | L'ordinateur du robot : il exécute notre programme Java. | roboRIO (bientôt remplacé par le SystemCore de Limelight) |
| 📡 **Radio** | Le Wi-Fi du robot. L'ordinateur du pilote s'y connecte. | Radio à l'adresse `10.35.33.1` |
| ⚙️ **Moteurs et contrôleurs moteur** | Chaque moteur a son petit contrôleur (SPARK). Ils parlent tous au contrôleur par un fil jaune et vert, le **bus CAN**. | 8 moteurs : 4 pour avancer (Vortex), 4 pour tourner les roues (NEO 550) |
| 👁️ **Capteurs** | Gyroscope (dans quelle direction le robot regarde) et caméra (où sont les cibles). | Pigeon 2 et Limelight |

Le schéma de Lulu, avec ses trois circuits (puissance en rouge, CAN en jaune et vert, Ethernet) : [schéma de Lulu](../robots/lulu/schema/index.html).

## C'est quoi, un « swerve » ?

Chaque roue peut **avancer** et **pivoter** toute seule, avec 2 moteurs par roue, donc 8 en tout. Le robot peut ainsi glisser de côté sans tourner, comme un chariot de supermarché bien huilé.

## Et un « tank » ?

**HankLeTank** a 4 roues fixes : aucune ne pivote. Pour tourner, il fait tourner ses roues de gauche et de droite à des vitesses différentes, comme un char d'assaut. C'est plus simple qu'un swerve, mais il ne peut pas glisser de côté. Voir le [schéma de HankLeTank](../robots/hankletank/schema/index.html).

## Comment je peux aider ?

| J'aime… | Je rejoins… | Je commence par… |
|---|---|---|
| bricoler, visser, câbler | les **assembleurs** | le [guide assembleur](assembleur.md) |
| programmer, les ordinateurs | les **codeurs** | le [guide codeur](codeur.md) |
| les caméras, l'image | la **vision** | le [guide codeur](codeur.md#vision), section vision, et le [testeur de caméra](../vision/testeur-camera.md) |
| organiser, documenter | tout le monde ! | proposer une correction à ces pages |

## Les règles de l'atelier

1. On ne touche pas un robot **activé**. Le voyant clignote vite quand il est actif.
2. Avant un test : **robot sur cales**, et quelqu'un garde la main sur **Espace** (arrêt d'urgence).
3. Lunettes de sécurité pour percer, couper ou riveter.
4. Une batterie se porte par sa poignée, jamais par ses fils.
5. Si quelque chose sent le brûlé ou chauffe : **Espace**, puis on coupe le disjoncteur principal.

## Petit lexique

| Mot | Sens |
|---|---|
| **Enable / Disable** | Autoriser ou interdire au robot de bouger |
| **TeleOp / Autonome** | Le robot est piloté à la manette, ou se déplace tout seul |
| **CAN ID** | Le numéro de chaque contrôleur moteur sur le bus CAN |
| **Déployer** | Envoyer notre programme sur le robot |
| **AprilTag** | Une sorte de code QR posé sur le terrain, que la caméra reconnaît |
| **Driver Station** | Le logiciel du pilote, qui active le robot et lit la manette |
