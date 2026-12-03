"""Génère labo-vr/terrain-2026.json pour le simulateur VR.

Source des positions : disposition officielle WPILib des AprilTags du jeu 2026 (REBUILT),
fichier 2026-rebuilt-welded.json de allwpilib v2026.2.2 (licence BSD de WPILib),
téléchargé par exemples/recuperer.sh. Les motifs 36h11 viennent d'OpenCV (cv2.aruco).

Lancer depuis la racine du dépôt :  vision/.venv/bin/python labo-vr/generer_terrain.py
"""
import json
from pathlib import Path

import cv2

RACINE = Path(__file__).resolve().parent.parent
SOURCE = (RACINE / "exemples/externes/wpilib-exemples-2026/apriltag/src/main/native/resources"
          / "edu/wpi/first/apriltag/2026-rebuilt-welded.json")

dico = cv2.aruco.getPredefinedDictionary(cv2.aruco.DICT_APRILTAG_36h11)
d = json.loads(SOURCE.read_text())
tags = []
for t in d["tags"]:
    img = cv2.aruco.generateImageMarker(dico, t["ID"], 8)  # 8 × 8 cases, bordure noire comprise
    bits = "".join("1" if v > 127 else "0" for v in img.flatten())  # 1 = case blanche
    p, q = t["pose"]["translation"], t["pose"]["rotation"]["quaternion"]
    tags.append({"id": t["ID"], "x": p["x"], "y": p["y"], "z": p["z"],
                 "q": [q["W"], q["X"], q["Y"], q["Z"]], "bits": bits})
sortie = {
    "source": "WPILib 2026-rebuilt-welded.json (allwpilib v2026.2.2), motifs tag36h11 d'OpenCV",
    "repere": "WPILib : origine au coin de l'alliance bleue, x vers les rouges, y vers la gauche, z vers le haut",
    "terrain": d["field"],
    "tailleTag": 0.1651,
    "tags": tags,
}
(Path(__file__).parent / "terrain-2026.json").write_text(json.dumps(sortie, ensure_ascii=False))
print(len(tags), "tags,", d["field"])
