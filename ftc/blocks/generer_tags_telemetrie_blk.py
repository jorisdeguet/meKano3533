#!/usr/bin/env python3
"""Fabrique TagsTelemetrie.blk : le plus petit programme Blocks qui lit les AprilTags
et les affiche dans la télémétrie. Une seule webcam (le règlement en permet une seule), aucun moteur.
Les groupes de tags (« cluster » du SDK 12) sont ignorés : on n'affiche que les tags seuls.

Basé sur l'exemple officiel ConceptAprilTagEasy.blk du SDK FTC 12.0 (mêmes types de blocs).
Usage : python3 generer_tags_telemetrie_blk.py   (écrit TagsTelemetrie.blk à côté)
"""
from pathlib import Path
from xml.sax.saxutils import escape

NOM_WEBCAM = "CAM"   # nom exact de la webcam dans la configuration active de DeDe

VARS = ["detecteurTags", "portail", "tagsVus", "tag"]


def v(nom):
    return f'<field name="VAR" id="var_{nom}">{nom}</field>'


def bloc(t, champs="", valeurs=None, instr=None, mutation=""):
    val = "".join(f'<value name="{k}">{x}</value>' for k, x in (valeurs or {}).items())
    st = "".join(f'<statement name="{k}">{x}</statement>' for k, x in (instr or {}).items())
    return f'<block type="{t}">{mutation}{champs}{val}{st}</block>'


def suite(*blocs):
    xml = ""
    for b in reversed(blocs):
        if xml:
            b = b[: -len("</block>")] + f"<next>{xml}</next></block>"
        xml = b
    return xml


def texte(s): return f'<block type="text"><field name="TEXT">{escape(s)}</field></block>'
def ombre(s): return f'<shadow type="text"><field name="TEXT">{escape(s)}</field></shadow>'
def num(n): return f'<shadow type="math_number"><field name="NUM">{n}</field></shadow>'
def lire(n): return bloc("variables_get", v(n))
def mettre(n, x): return bloc("variables_set", v(n), {"VALUE": x})
def note(s): return bloc("comment", f'<field name="COMMENT">{escape(s)}</field>')
def ligne(x): return bloc("telemetry_addLine", valeurs={"TEXT": ombre("") + x})
def donnee(k, x): return bloc("telemetry_addTextData_All", valeurs={"KEY": ombre(k), "TEXT": ombre("") + x})


def joindre(*m):
    return bloc("text_join", mutation=f'<mutation items="{len(m)}"/>',
                valeurs={f"ADD{i}": x if x.startswith("<block") else texte(x) for i, x in enumerate(m)})


def arrondi(x, dec=0):
    return bloc("misc_formatNumber", valeurs={"NUMBER": num(0) + x, "PRECISION": num(dec)})


def seul(prop):
    return bloc("aprilTagSingleDetection_getProperty_Number", f'<field name="PROP">{prop}</field>',
                {"APRIL_TAG_SINGLE_DETECTION": lire("tag")})


def pose(prop):
    return bloc("aprilTagDetection2_getProperty_Number", f'<field name="PROP">{prop}</field>',
                {"APRIL_TAG_DETECTION": lire("tag")})


connu = ligne(joindre("Tag ", arrondi(seul("id")), " : ", arrondi(pose("ftcPose.range")),
                      " po, cap ", arrondi(pose("ftcPose.bearing")), "°"))
inconnu = ligne(joindre("Tag ", arrondi(seul("id")), " : inconnu, centre à x ",
                        arrondi(seul("center.x")), " px"))

boucle = suite(
    mettre("tagsVus", bloc("aprilTagProcessor_getDetections", valeurs={"APRIL_TAG_PROCESSOR": lire("detecteurTags")})),
    donnee("Tags vus", bloc("lists_length", valeurs={"VALUE": lire("tagsVus")})),
    bloc("controls_forEach", v("tag"), {"LIST": lire("tagsVus")}, {
        "DO": bloc("controls_if", valeurs={"IF0": bloc(
            "aprilTagDetection2_getProperty_Boolean", '<field name="PROP">isSingleDetection</field>',
            {"APRIL_TAG_DETECTION": lire("tag")})}, instr={"DO0": bloc("controls_if", mutation='<mutation else="1"/>',
                   valeurs={"IF0": bloc("aprilTagSingleDetection_getProperty_IsNotNull",
                                        '<field name="PROP">metadata</field>',
                                        {"APRIL_TAG_SINGLE_DETECTION": lire("tag")})},
                   instr={"DO0": connu, "ELSE": inconnu})})}),
    bloc("telemetry_update"),
    bloc("linearOpMode_sleep_Number", valeurs={"MILLISECONDS": num(50)}),
)

run = suite(
    note("Lire les AprilTags avec la webcam et les afficher. Aucun moteur."),
    note("1. Le détecteur de tags, réglages par défaut (tags du jeu, distances en pouces)."),
    mettre("detecteurTags", bloc("aprilTagProcessor_easyCreateWithDefaults")),
    note("2. La webcam : son nom EXACT dans la configuration active."),
    mettre("portail", bloc("visionPortal_easyCreateWithDefaults_oneProcessor", valeurs={
        "CAMERA": f'<shadow type="navigation_webcamName"><field name="WEBCAM_NAME">{escape(NOM_WEBCAM)}</field></shadow>',
        "VISION_PROCESSOR": lire("detecteurTags")})),
    note("3. Afficher pendant INIT et après START, jusqu'à STOP. Image : ⋮ → Camera Stream pendant INIT."),
    bloc("controls_whileUntil", '<field name="MODE">UNTIL</field>',
         {"BOOL": bloc("linearOpMode_isStopRequested")}, {"DO": boucle}),
)

variables = "".join(f'<variable id="var_{n}">{n}</variable>' for n in VARS)
programme = (
    '<xml xmlns="https://developers.google.com/blockly/xml">'
    f"<variables>{variables}</variables>"
    '<block type="procedures_defnoreturn" deletable="false" x="25" y="25">'
    f'<field name="NAME">runOpMode</field><statement name="STACK">{run}</statement></block>'
    "</xml>\n"
    "<?xml version='1.0' encoding='UTF-8' standalone='yes' ?>\n"
    "<Extra>\n"
    '<OpModeMeta flavor="TELEOP" group="Labo" />\n'
    '<Enabled value="true" />\n'
    "</Extra>\n"
)
sortie = Path(__file__).with_name("TagsTelemetrie.blk")
sortie.write_text(programme, encoding="utf-8")
print(f"écrit {sortie} ({len(programme)} octets)")
