#!/bin/bash
# Compile et lance le Control Hub simulé (aucune dépendance : juste Java 17 ou plus).
# Usage : ./lancer.sh                                   (on choisit l'OpMode dans la page)
#         ./lancer.sh --demarrer "Auto : tir dans la ruche"   (INIT puis START automatiques)
#         ./lancer.sh --code ../../../ftc/teamcode/DiagnosticCameras.java   (ajoute du code d'équipe : fichiers ou dossiers)
cd "$(dirname "$0")"
extra=()
args=()
while [ $# -gt 0 ]; do
  if [ "$1" = "--code" ] && [ -n "$2" ]; then
    if [ -d "$2" ]; then while IFS= read -r f; do extra+=("$f"); done < <(find "$2" -name '*.java'); else extra+=("$2"); fi
    shift 2
  else
    args+=("$1"); shift
  fi
done
rm -rf build && mkdir -p build
javac -encoding UTF-8 -d build $(find src -name '*.java') "${extra[@]}" || exit 1
exec java -cp build labo.Simulateur "${args[@]}"
