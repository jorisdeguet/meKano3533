"""Réglage HSV en direct : webcam (ou une image) + curseurs, affiche le masque et les balles.

    .venv/bin/python outil_reglage.py              # webcam 0
    .venv/bin/python outil_reglage.py photo.jpg    # image fixe
Touches : t = basculer détection AprilTags, p = afficher la plage, q = quitter.
"""
import sys

import cv2

import primitives as P

FEN = "reglage"
cv2.namedWindow(FEN)
for nom, val, maxi in [("H min", 95, 179), ("H max", 130, 179), ("S min", 80, 255),
                       ("S max", 255, 255), ("V min", 60, 255), ("V max", 255, 255),
                       ("circ min %", 70, 100)]:
    cv2.createTrackbar(nom, FEN, val, maxi, lambda _v: None)

source = sys.argv[1] if len(sys.argv) > 1 else 0
fixe = cv2.imread(source) if isinstance(source, str) else None
cap = None if fixe is not None else cv2.VideoCapture(source)
tags_on = True

while True:
    img = fixe.copy() if fixe is not None else cap.read()[1]
    if img is None:
        break
    g = lambda n: cv2.getTrackbarPos(n, FEN)
    plage = P.PlageHSV(g("H min"), g("H max"), g("S min"), g("S max"), g("V min"), g("V max"))
    masque = P.masque_couleur(P.en_hsv(img), plage)
    balles = P.objets_ronds(masque, circularite_min=g("circ min %") / 100)
    vue = P.dessiner_objets(img, balles)
    if tags_on:
        vue = P.dessiner_tags(vue, P.detecter_tags(img))
    cv2.imshow(FEN, vue)
    cv2.imshow("masque", masque)
    k = cv2.waitKey(30) & 0xFF
    if k == ord("q"):
        break
    if k == ord("t"):
        tags_on = not tags_on
    if k == ord("p"):
        print(plage)

if cap is not None:
    cap.release()
cv2.destroyAllWindows()
