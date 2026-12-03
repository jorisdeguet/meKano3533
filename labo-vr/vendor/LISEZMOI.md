---
title: "Bibliothèques copiées (three.js)"
nav_exclude: true
---
# Bibliothèques copiées (pour le labo sans Internet)

Copiées le 2026-12-03 depuis cdn.jsdelivr.net, pour que les pages du labo VR marchent à l'atelier sans connexion.

| Dossier | Contenu | Licence |
|---|---|---|
| `three-0.160.0/`, `three-0.170.0/` | three.js : `three.module.js` et seulement les modules utilisés (VRButton, XRControllerModelFactory, OrbitControls et leurs dépendances) | MIT |
| `webxr-profiles/` | Modèles 3D des manettes (Quest 2 = `oculus-touch-v3`, Quest 3 = `meta-quest-touch-plus`), de `@webxr-input-profiles/assets` 1.0 | MIT |

Seule modification : dans les deux `XRControllerModelFactory.js`, `DEFAULT_PROFILES_PATH` pointe vers `webxr-profiles/` au lieu du CDN.

Pour ajouter un module three.js, le recopier depuis la même version (`https://cdn.jsdelivr.net/npm/three@<version>/examples/jsm/...`), avec ses imports relatifs.
