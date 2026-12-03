#!/bin/bash
# Compile et lance le Control Hub simulé (aucune dépendance : juste Java 17 ou plus).
# Usage : ./lancer.sh                                   (on choisit l'OpMode dans la page)
#         ./lancer.sh --demarrer "Auto : tir dans la ruche"   (INIT puis START automatiques)
cd "$(dirname "$0")"
rm -rf build && mkdir -p build
javac -encoding UTF-8 -d build $(find src -name '*.java') || exit 1
exec java -cp build labo.Simulateur "$@"
