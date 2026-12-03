"""Primitives de vision pour le robot 3533.

Deux familles :
  1. Objets ronds colorés : conversion en HSV, seuil sur la teinte, contours, circularité.
  2. AprilTags (famille FRC 36h11) : détection, centre, coins, pose 3D optionnelle.

Toutes les fonctions prennent une image BGR (format OpenCV) et renvoient des
données simples (dataclasses), sans rien afficher. `dessiner_*` sert au débogage.

Échelle de teinte OpenCV : H va de 0 à 179 (degrés / 2), S et V vont de 0 à 255.
"""
from __future__ import annotations

from dataclasses import dataclass, field
import math

import cv2
import numpy as np

# ---------------------------------------------------------------------------
# 1. Couleur -> masque
# ---------------------------------------------------------------------------

@dataclass(frozen=True)
class PlageHSV:
    """Plage de couleur. Si h_min > h_max, la plage traverse 0 (cas du rouge)."""
    h_min: int
    h_max: int
    s_min: int = 80
    s_max: int = 255
    v_min: int = 60
    v_max: int = 255


# Points de départ à régler sur place avec `outil_reglage.py` (l'éclairage change tout).
COULEURS = {
    "rouge":  PlageHSV(170, 8),     # traverse 0
    "orange": PlageHSV(8, 22),
    "jaune":  PlageHSV(22, 35),
    "vert":   PlageHSV(40, 85),
    "bleu":   PlageHSV(95, 130),
    "violet": PlageHSV(130, 160),
}


def en_hsv(image_bgr: np.ndarray, flou: int = 5) -> np.ndarray:
    """BGR -> HSV, avec un léger flou pour réduire le bruit du capteur."""
    if flou and flou > 1:
        image_bgr = cv2.GaussianBlur(image_bgr, (flou | 1, flou | 1), 0)
    return cv2.cvtColor(image_bgr, cv2.COLOR_BGR2HSV)


def teinte_en_degres(h_opencv: float) -> float:
    """Teinte OpenCV (0-179) -> degrés (0-359)."""
    return float(h_opencv) * 2.0


def masque_couleur(hsv: np.ndarray, plage: PlageHSV, nettoyage: int = 5) -> np.ndarray:
    """Masque binaire (0/255) des pixels dans la plage, gère le rouge qui boucle."""
    bas = (plage.s_min, plage.v_min)
    haut = (plage.s_max, plage.v_max)
    if plage.h_min <= plage.h_max:
        m = cv2.inRange(hsv, (plage.h_min, *bas), (plage.h_max, *haut))
    else:
        m = cv2.inRange(hsv, (plage.h_min, *bas), (179, *haut)) | cv2.inRange(hsv, (0, *bas), (plage.h_max, *haut))
    if nettoyage and nettoyage > 1:
        k = cv2.getStructuringElement(cv2.MORPH_ELLIPSE, (nettoyage, nettoyage))
        m = cv2.morphologyEx(m, cv2.MORPH_OPEN, k)   # enlève les points isolés
        m = cv2.morphologyEx(m, cv2.MORPH_CLOSE, k)  # bouche les petits trous
    return m


def teinte_dominante(hsv: np.ndarray, masque: np.ndarray | None = None) -> float | None:
    """Teinte médiane (0-179) des pixels assez saturés, utile pour calibrer."""
    sel = (hsv[..., 1] > 60) & (hsv[..., 2] > 60)
    if masque is not None:
        sel &= masque > 0
    h = hsv[..., 0][sel]
    if h.size == 0:
        return None
    # moyenne circulaire pour ne pas casser le rouge (0 ~ 179)
    ang = h.astype(np.float64) * (2 * math.pi / 180.0)
    moy = math.atan2(np.sin(ang).mean(), np.cos(ang).mean())
    return (moy * 180.0 / (2 * math.pi)) % 180.0


# ---------------------------------------------------------------------------
# 2. Masque -> objets ronds
# ---------------------------------------------------------------------------

@dataclass
class ObjetRond:
    cx: float              # centre en pixels
    cy: float
    rayon: float           # pixels
    aire: float            # pixels² du contour
    circularite: float     # 1.0 = cercle parfait (4πA/P²)
    remplissage: float     # aire contour / aire cercle englobant
    contour: np.ndarray = field(repr=False)

    def angles(self, largeur: int, hauteur: int, hfov_deg: float, vfov_deg: float) -> tuple[float, float]:
        """Angles (tx, ty) en degrés depuis le centre optique, comme la Limelight."""
        return angle_pixel(self.cx, self.cy, largeur, hauteur, hfov_deg, vfov_deg)

    def distance(self, diametre_reel_m: float, focale_px: float) -> float:
        """Distance approx. par taille apparente : D = f * diamètre / diamètre_px."""
        return focale_px * diametre_reel_m / max(2.0 * self.rayon, 1e-6)


def objets_ronds(masque: np.ndarray, aire_min: float = 150.0, circularite_min: float = 0.70,
                 remplissage_min: float = 0.60) -> list[ObjetRond]:
    """Contours du masque filtrés sur la rondeur, triés du plus gros au plus petit."""
    contours, _ = cv2.findContours(masque, cv2.RETR_EXTERNAL, cv2.CHAIN_APPROX_SIMPLE)
    res: list[ObjetRond] = []
    for c in contours:
        a = cv2.contourArea(c)
        if a < aire_min:
            continue
        p = cv2.arcLength(c, True)
        if p <= 0:
            continue
        circ = 4 * math.pi * a / (p * p)
        (x, y), r = cv2.minEnclosingCircle(c)
        remp = a / (math.pi * r * r) if r > 0 else 0.0
        if circ >= circularite_min and remp >= remplissage_min:
            res.append(ObjetRond(x, y, r, a, circ, remp, c))
    res.sort(key=lambda o: o.aire, reverse=True)
    return res


def cercles_hough(gris: np.ndarray, r_min: int = 8, r_max: int = 200, sensibilite: float = 30.0) -> list[tuple[float, float, float]]:
    """Alternative par transformée de Hough (objets partiellement cachés). Renvoie (x, y, r)."""
    g = cv2.medianBlur(gris, 5)
    c = cv2.HoughCircles(g, cv2.HOUGH_GRADIENT, dp=1.2, minDist=max(r_min * 2, 10),
                         param1=100, param2=sensibilite, minRadius=r_min, maxRadius=r_max)
    return [] if c is None else [tuple(map(float, v)) for v in c[0]]


def trouver_balles(image_bgr: np.ndarray, couleur: str | PlageHSV, **filtres) -> list[ObjetRond]:
    """Raccourci : image -> HSV -> masque -> objets ronds."""
    plage = COULEURS[couleur] if isinstance(couleur, str) else couleur
    return objets_ronds(masque_couleur(en_hsv(image_bgr), plage), **filtres)


# ---------------------------------------------------------------------------
# 3. AprilTags (FRC : famille 36h11, côté 6,5 po = 0,1651 m depuis 2024)
# ---------------------------------------------------------------------------

TAILLE_TAG_FRC_M = 0.1651


@dataclass
class Tag:
    id: int
    coins: np.ndarray       # 4x2, ordre OpenCV : haut-gauche, haut-droit, bas-droit, bas-gauche
    cx: float
    cy: float
    rvec: np.ndarray | None = None   # rotation caméra -> tag (Rodrigues)
    tvec: np.ndarray | None = None   # translation en mètres (x droite, y bas, z devant)

    @property
    def distance(self) -> float | None:
        return None if self.tvec is None else float(np.linalg.norm(self.tvec))

    @property
    def taille_px(self) -> float:
        return float(np.mean([np.linalg.norm(self.coins[i] - self.coins[(i + 1) % 4]) for i in range(4)]))


def creer_detecteur_tags(famille: int = cv2.aruco.DICT_APRILTAG_36h11) -> cv2.aruco.ArucoDetector:
    params = cv2.aruco.DetectorParameters()
    params.cornerRefinementMethod = cv2.aruco.CORNER_REFINE_APRILTAG
    return cv2.aruco.ArucoDetector(cv2.aruco.getPredefinedDictionary(famille), params)


_DETECTEUR: cv2.aruco.ArucoDetector | None = None


def detecter_tags(image_bgr: np.ndarray, detecteur: cv2.aruco.ArucoDetector | None = None,
                  camera: np.ndarray | None = None, distorsion: np.ndarray | None = None,
                  taille_m: float = TAILLE_TAG_FRC_M) -> list[Tag]:
    """Détecte les AprilTags. Avec la matrice caméra, calcule aussi la pose (solvePnP)."""
    global _DETECTEUR
    if detecteur is None:
        _DETECTEUR = _DETECTEUR or creer_detecteur_tags()
        detecteur = _DETECTEUR
    gris = image_bgr if image_bgr.ndim == 2 else cv2.cvtColor(image_bgr, cv2.COLOR_BGR2GRAY)
    coins, ids, _ = detecteur.detectMarkers(gris)
    tags: list[Tag] = []
    if ids is None:
        return tags
    demi = taille_m / 2
    # Ordre imposé par SOLVEPNP_IPPE_SQUARE (repère du tag : y vers le haut)
    objet = np.array([[-demi, demi, 0], [demi, demi, 0], [demi, -demi, 0], [-demi, -demi, 0]], dtype=np.float64)
    for c, i in zip(coins, ids.flatten()):
        pts = c.reshape(4, 2).astype(np.float64)
        t = Tag(int(i), pts, float(pts[:, 0].mean()), float(pts[:, 1].mean()))
        if camera is not None:
            ok, rvec, tvec = cv2.solvePnP(objet, pts, camera, distorsion if distorsion is not None else np.zeros(5),
                                          flags=cv2.SOLVEPNP_IPPE_SQUARE)
            if ok:
                t.rvec, t.tvec = rvec.ravel(), tvec.ravel()
        tags.append(t)
    tags.sort(key=lambda t: t.taille_px, reverse=True)
    return tags


# ---------------------------------------------------------------------------
# 4. Géométrie caméra
# ---------------------------------------------------------------------------

def matrice_camera(largeur: int, hauteur: int, hfov_deg: float) -> np.ndarray:
    """Matrice intrinsèque approximative à partir du champ de vision (sans calibration)."""
    f = (largeur / 2) / math.tan(math.radians(hfov_deg) / 2)
    return np.array([[f, 0, largeur / 2], [0, f, hauteur / 2], [0, 0, 1]], dtype=np.float64)


def angle_pixel(x: float, y: float, largeur: int, hauteur: int, hfov_deg: float, vfov_deg: float) -> tuple[float, float]:
    """Pixel -> (tx, ty) en degrés. tx > 0 à droite, ty > 0 en haut (convention Limelight)."""
    fx = (largeur / 2) / math.tan(math.radians(hfov_deg) / 2)
    fy = (hauteur / 2) / math.tan(math.radians(vfov_deg) / 2)
    tx = math.degrees(math.atan((x - largeur / 2) / fx))
    ty = -math.degrees(math.atan((y - hauteur / 2) / fy))
    return tx, ty


def distance_par_angle(ty_deg: float, hauteur_cam_m: float, hauteur_cible_m: float, inclinaison_cam_deg: float) -> float:
    """Distance au sol vers une cible de hauteur connue (méthode classique FRC)."""
    a = math.radians(inclinaison_cam_deg + ty_deg)
    return (hauteur_cible_m - hauteur_cam_m) / math.tan(a)


# ---------------------------------------------------------------------------
# 5. Débogage
# ---------------------------------------------------------------------------

def dessiner_objets(image: np.ndarray, objets: list[ObjetRond], couleur=(0, 255, 0)) -> np.ndarray:
    out = image.copy()
    for o in objets:
        cv2.circle(out, (int(o.cx), int(o.cy)), int(o.rayon), couleur, 2)
        cv2.putText(out, f"c={o.circularite:.2f}", (int(o.cx - o.rayon), int(o.cy - o.rayon - 6)),
                    cv2.FONT_HERSHEY_SIMPLEX, 0.5, couleur, 1)
    return out


def dessiner_tags(image: np.ndarray, tags: list[Tag], couleur=(255, 0, 255)) -> np.ndarray:
    out = image.copy()
    for t in tags:
        cv2.polylines(out, [t.coins.astype(np.int32)], True, couleur, 2)
        txt = f"id {t.id}" + (f"  {t.distance:.2f} m" if t.distance else "")
        cv2.putText(out, txt, (int(t.cx) - 30, int(t.cy)), cv2.FONT_HERSHEY_SIMPLEX, 0.6, couleur, 2)
    return out
