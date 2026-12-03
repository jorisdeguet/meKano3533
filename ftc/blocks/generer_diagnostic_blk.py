#!/usr/bin/env python3
"""Fabrique DiagnosticCameras.blk : la version Blocks de teamcode/DiagnosticCameras.java.

Un fichier .blk est du XML Blockly, suivi d'un 2e document XML <Extra> (la sorte d'OpMode).
Les noms des blocs viennent des exemples officiels du SDK FTC 12.0 (ConceptAprilTag*.blk,
pris dans l'application Robot Controller du Control Hub de DeDe le 2026-12-03).

Usage : python3 generer_diagnostic_blk.py   (écrit DiagnosticCameras.blk à côté)
"""
from pathlib import Path
from xml.sax.saxutils import escape

TAILLE_TAG_CM = 16.51          # côté du carré noir des tags imprimés : À MESURER
DERNIER_ID = 586               # famille 36h11 : IDs 0 à 586
NOM_WEBCAM = "Webcam 1"        # nom de la webcam dans la configuration active (CAM sur la config de match de DeDe)

# --- Variables (Blockly les relie par un identifiant) ---------------------------------------
VARIABLES = {
    "tailleTagCm": None,
    "numeroTag": None,
    "bibliotheque": "AprilTagLibrary.Builder",
    "constructeurTags": "AprilTagProcessor.Builder",
    "constructeurPortail": "VisionPortal.Builder",
    "detecteurTags": None,
    "portail": None,
    "tagsVus": None,
    "tag": None,
}
IDS = {nom: f"var_{nom}" for nom in VARIABLES}


def var_field(nom, champ="VAR"):
    t = VARIABLES[nom]
    vt = f' variabletype="{t}"' if t else ""
    return f'<field name="{champ}" id="{IDS[nom]}"{vt}>{nom}</field>'


# --- Petites briques XML -------------------------------------------------------------------
def bloc(type_, *, champs="", valeurs=None, instructions=None, mutation="", attrs=""):
    v = "".join(f'<value name="{k}">{x}</value>' for k, x in (valeurs or {}).items())
    s = "".join(f'<statement name="{k}">{x}</statement>' for k, x in (instructions or {}).items())
    return f'<block type="{type_}"{attrs}>{mutation}{champs}{v}{s}</block>'


def suite(*blocs):
    """Enchaîne des blocs instruction (chaque bloc dans le <next> du précédent)."""
    xml = ""
    for b in reversed(blocs):
        if xml:
            b = b[: -len("</block>")] + f"<next>{xml}</next></block>"
        xml = b
    return xml


def texte(s):
    return f'<block type="text"><field name="TEXT">{escape(s)}</field></block>'


def ombre_texte(s):
    return f'<shadow type="text"><field name="TEXT">{escape(s)}</field></shadow>'


def nombre(n):
    return f'<shadow type="math_number"><field name="NUM">{n}</field></shadow>'


def vrai():
    return bloc("logic_boolean", champs='<field name="BOOL">TRUE</field>')


def lire(nom):
    return bloc("variables_get", champs=var_field(nom))


def mettre(nom, valeur):
    return bloc("variables_set", champs=var_field(nom), valeurs={"VALUE": valeur})


def commentaire(s):
    return bloc("comment", champs=f'<field name="COMMENT">{escape(s)}</field>')


def joindre(*morceaux):
    vals = {f"ADD{i}": (texte(m) if isinstance(m, str) else m) for i, m in enumerate(morceaux)}
    return bloc("text_join", mutation=f'<mutation items="{len(morceaux)}"/>', valeurs=vals)


def formater(valeur, decimales=1):
    return bloc("misc_formatNumber", valeurs={"NUMBER": nombre(0) + valeur, "PRECISION": nombre(decimales)})


def donnee(cle, valeur):
    return bloc("telemetry_addTextData_All", valeurs={"KEY": ombre_texte(cle), "TEXT": ombre_texte("") + valeur})


def ligne(valeur):
    return bloc("telemetry_addLine", valeurs={"TEXT": ombre_texte("") + valeur})


def pose(prop):
    return bloc("aprilTagDetection2_getProperty_Number", champs=f'<field name="PROP">{prop}</field>',
                valeurs={"APRIL_TAG_DETECTION": lire("tag")})


def tag_seul(prop):
    return bloc("aprilTagSingleDetection_getProperty_Number", champs=f'<field name="PROP">{prop}</field>',
                valeurs={"APRIL_TAG_SINGLE_DETECTION": lire("tag")})


def si(condition, alors, sinon=None):
    instr = {"DO0": alors}
    if sinon:
        instr["ELSE"] = sinon
    return bloc("controls_if", mutation='<mutation else="1"/>' if sinon else "",
                valeurs={"IF0": condition}, instructions=instr)


def appel(nom):
    return bloc("procedures_callnoreturn", mutation=f'<mutation name="{nom}"/>')


# --- runOpMode ----------------------------------------------------------------------------
def B(type_, champ_var, nom, **kw):
    return bloc(type_, champs=var_field(nom, champ_var), **kw)


LIB = ("APRIL_TAG_LIBRARY_BUILDER", "bibliotheque")
PROC = ("APRIL_TAG_PROCESSOR_BUILDER", "constructeurTags")
PORT = ("VISION_PORTAL_BUILDER", "constructeurPortail")

run = suite(
    commentaire("Diagnostic caméras et AprilTags (version Blocks de DiagnosticCameras.java). Aucun moteur."),
    commentaire("Côté du carré NOIR des tags imprimés, en cm. À MESURER à la règle : la distance en dépend."),
    mettre("tailleTagCm", nombre(TAILLE_TAG_CM)),
    commentaire("1. La liste des tags connus : ceux du jeu, puis nos tags imprimés à leur taille."),
    B("aprilTagLibraryBuilder_create_assign", *LIB),
    B("aprilTagLibraryBuilder_setAllowOverwrite", *LIB, valeurs={"ALLOW_OVERWRITE": vrai()}),
    B("aprilTagLibraryBuilder_addTags", *LIB,
      valeurs={"APRIL_TAG_LIBRARY": bloc("aprilTagGameDatabase_getCurrentGameTagLibrary")}),
    bloc("controls_for", champs=var_field("numeroTag"),
         valeurs={"FROM": nombre(0), "TO": nombre(DERNIER_ID), "BY": nombre(1)},
         instructions={"DO": B("aprilTagLibraryBuilder_addTag_withoutPoseInfo", *LIB, valeurs={
             "ID": lire("numeroTag"),
             "NAME": joindre("Imprimé ", lire("numeroTag")),
             "TAG_SIZE": lire("tailleTagCm"),
             "DISTANCE_UNIT": '<shadow type="navigation_typedEnum_distanceUnit">'
                              '<field name="DISTANCE_UNIT">CM</field></shadow>'})}),
    commentaire("2. Le détecteur de tags : notre liste, les cadres et les axes dessinés, des cm et des degrés."),
    B("aprilTagProcessorBuilder_create_assign", *PROC),
    B("aprilTagProcessorBuilder_setTagLibrary", *PROC,
      valeurs={"APRIL_TAG_LIBRARY": B("aprilTagLibraryBuilder_build", *LIB)}),
    B("aprilTagProcessorBuilder_setDrawTagOutline", *PROC, valeurs={"DRAW_OUTLINE": vrai()}),
    B("aprilTagProcessorBuilder_setDrawAxes", *PROC, valeurs={"DRAW_AXES": vrai()}),
    B("aprilTagProcessorBuilder_setOutputUnits", *PROC, valeurs={
        "DISTANCE_UNIT": '<shadow type="navigation_typedEnum_distanceUnit"><field name="DISTANCE_UNIT">CM</field></shadow>',
        "ANGLE_UNIT": '<shadow type="navigation_typedEnum_angleUnit"><field name="ANGLE_UNIT">DEGREES</field></shadow>'}),
    mettre("detecteurTags", B("aprilTagProcessorBuilder_build", *PROC)),
    commentaire("3. Le portail de vision : la webcam (son nom dans la configuration active) et le détecteur."),
    B("visionPortalBuilder_create_assign", *PORT),
    B("visionPortalBuilder_setCamera", *PORT, valeurs={
        "CAMERA": bloc("navigation_webcamName", champs=f'<field name="WEBCAM_NAME">{escape(NOM_WEBCAM)}</field>')}),
    B("visionPortalBuilder_addProcessor", *PORT, valeurs={"VISION_PROCESSOR": lire("detecteurTags")}),
    mettre("portail", B("visionPortalBuilder_build", *PORT)),
    commentaire("4. Afficher, pendant INIT et après START, jusqu'à STOP. Image : ⋮ → Camera Stream pendant INIT."),
    bloc("controls_whileUntil", champs='<field name="MODE">UNTIL</field>',
         valeurs={"BOOL": bloc("linearOpMode_isStopRequested")},
         instructions={"DO": suite(appel("afficher"),
                                   bloc("linearOpMode_sleep_Number", valeurs={"MILLISECONDS": nombre(50)}))}),
    bloc("visionPortal_close", valeurs={"VISION_PORTAL": lire("portail")}),
)

# --- afficher ------------------------------------------------------------------------------
connu = suite(
    ligne(joindre("ID ", formater(tag_seul("id"), 0), " : distance ", formater(pose("ftcPose.range")),
                  " cm, cap ", formater(pose("ftcPose.bearing")), "°, hauteur ",
                  formater(pose("ftcPose.elevation")), "°")),
    ligne(joindre("    x ", formater(pose("ftcPose.x")), "  y ", formater(pose("ftcPose.y")),
                  "  z ", formater(pose("ftcPose.z")), " cm   lacet ", formater(pose("ftcPose.yaw")), "°")),
)
inconnu = ligne(joindre("ID ", formater(tag_seul("id"), 0), " : inconnu (pas dans la liste), centre à (",
                        formater(tag_seul("center.x"), 0), ", ", formater(tag_seul("center.y"), 0), ") px"))

afficher = suite(
    donnee("Caméra", bloc("visionPortal_getCameraState", valeurs={"VISION_PORTAL": lire("portail")})),
    donnee("Images par seconde", formater(bloc("visionPortal_getFps", valeurs={"VISION_PORTAL": lire("portail")}))),
    donnee("Taille des tags", joindre(formater(lire("tailleTagCm"), 2), " cm (à vérifier à la règle)")),
    mettre("tagsVus", bloc("aprilTagProcessor_getDetections", valeurs={"APRIL_TAG_PROCESSOR": lire("detecteurTags")})),
    donnee("Tags vus", bloc("lists_length", valeurs={"VALUE": lire("tagsVus")})),
    bloc("controls_forEach", champs=var_field("tag"), valeurs={"LIST": lire("tagsVus")}, instructions={
        "DO": si(bloc("aprilTagDetection2_getProperty_Boolean", champs='<field name="PROP">isSingleDetection</field>',
                      valeurs={"APRIL_TAG_DETECTION": lire("tag")}),
                 si(bloc("aprilTagSingleDetection_getProperty_IsNotNull", champs='<field name="PROP">metadata</field>',
                         valeurs={"APRIL_TAG_SINGLE_DETECTION": lire("tag")}),
                    connu, inconnu))}),
    ligne(texte("cap = vers la gauche +, hauteur = vers le haut +, y = distance devant la caméra")),
    bloc("telemetry_update"),
)

variables = "".join(
    f'<variable{f" type={chr(34)}{t}{chr(34)}" if t else ""} id="{IDS[n]}">{n}</variable>'
    for n, t in VARIABLES.items())
programme = (
    '<xml xmlns="https://developers.google.com/blockly/xml">'
    f"<variables>{variables}</variables>"
    '<block type="procedures_defnoreturn" deletable="false" x="25" y="25">'
    f'<field name="NAME">runOpMode</field><statement name="STACK">{run}</statement></block>'
    '<block type="procedures_defnoreturn" x="25" y="1100">'
    f'<field name="NAME">afficher</field><statement name="STACK">{afficher}</statement></block>'
    "</xml>\n"
    "<?xml version='1.0' encoding='UTF-8' standalone='yes' ?>\n"
    "<Extra>\n"
    '<OpModeMeta flavor="TELEOP" group="Labo" />\n'
    '<Enabled value="true" />\n'
    "</Extra>\n"
)
sortie = Path(__file__).with_name("DiagnosticCameras.blk")
sortie.write_text(programme, encoding="utf-8")
print(f"écrit {sortie} ({len(programme)} octets)")
