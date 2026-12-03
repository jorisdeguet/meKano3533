"""Tests sur images synthétiques : `.venv/bin/python -m pytest -q` ou `python test_primitives.py`."""
import math

import cv2
import numpy as np

import primitives as P


def scene_balles():
    img = np.full((480, 640, 3), (60, 60, 60), np.uint8)
    cv2.circle(img, (150, 240), 50, (0, 0, 220), -1)        # rouge (BGR)
    cv2.circle(img, (350, 200), 35, (220, 80, 0), -1)       # bleu
    cv2.circle(img, (520, 330), 40, (0, 140, 255), -1)      # orange
    cv2.rectangle(img, (420, 60), (560, 120), (0, 0, 220), -1)  # rectangle rouge : ne doit pas compter
    return img


def test_rouge_traverse_zero():
    balles = P.trouver_balles(scene_balles(), "rouge")
    assert len(balles) == 1, balles
    b = balles[0]
    assert abs(b.cx - 150) < 3 and abs(b.cy - 240) < 3 and abs(b.rayon - 50) < 4
    assert b.circularite > 0.85


def test_bleu_et_orange():
    img = scene_balles()
    bleu = P.trouver_balles(img, "bleu")
    orange = P.trouver_balles(img, "orange")
    assert len(bleu) == 1 and abs(bleu[0].cx - 350) < 3
    assert len(orange) == 1 and abs(orange[0].cx - 520) < 3


def test_teinte_dominante_rouge():
    hsv = P.en_hsv(scene_balles())
    m = P.masque_couleur(hsv, P.COULEURS["rouge"])
    h = P.teinte_dominante(hsv, m)
    assert h is not None and (h < 8 or h > 170), h


def test_angles_centre():
    tx, ty = P.angle_pixel(320, 240, 640, 480, 63.3, 49.7)
    assert abs(tx) < 1e-9 and abs(ty) < 1e-9
    tx, _ = P.angle_pixel(640, 240, 640, 480, 63.3, 49.7)
    assert abs(tx - 63.3 / 2) < 1e-6


def scene_tag(tag_id=7, cote_px=160):
    dico = cv2.aruco.getPredefinedDictionary(cv2.aruco.DICT_APRILTAG_36h11)
    tag = cv2.aruco.generateImageMarker(dico, tag_id, cote_px)
    img = np.full((480, 640), 255, np.uint8)
    y0, x0 = 240 - cote_px // 2, 320 - cote_px // 2
    img[y0:y0 + cote_px, x0:x0 + cote_px] = tag
    return cv2.cvtColor(img, cv2.COLOR_GRAY2BGR)


def test_apriltag_id_et_pose():
    # Le motif généré inclut une bordure noire : le carré détecté = côté complet.
    cote = 160
    img = scene_tag(7, cote)
    K = P.matrice_camera(640, 480, 63.3)
    tags = P.detecter_tags(img, camera=K)
    assert [t.id for t in tags] == [7]
    t = tags[0]
    assert abs(t.cx - 320) < 2 and abs(t.cy - 240) < 2
    # distance attendue : f * taille / taille_px (tag de face, centré)
    attendu = K[0, 0] * P.TAILLE_TAG_FRC_M / cote
    assert abs(t.distance - attendu) / attendu < 0.05, (t.distance, attendu)


def test_aucun_tag():
    assert P.detecter_tags(scene_balles()) == []


if __name__ == "__main__":
    for nom, f in list(globals().items()):
        if nom.startswith("test_"):
            f()
            print("ok", nom)
