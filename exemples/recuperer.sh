#!/bin/sh
# Télécharge (ou met à jour) les exemples FRC dans exemples/externes/.
# Ce dossier n'est pas versionné : chaque dépôt garde sa licence d'origine.
cd "$(dirname "$0")" && mkdir -p externes && cd externes
prendre() { # nom url branche
  if [ -d "$1/.git" ]; then git -C "$1" pull -q --ff-only; else git clone -q --depth 1 -b "$3" "$2" "$1"; fi && echo "ok  $1"
}
prendre_partiel() { # nom url branche dossier... (seulement ces dossiers d'un gros dépôt)
  n=$1 u=$2 b=$3; shift 3
  if [ ! -d "$n/.git" ]; then git clone -q --depth 1 --filter=blob:none --sparse -b "$b" "$u" "$n" || return; fi
  git -C "$n" sparse-checkout set "$@" && { git -C "$n" symbolic-ref -q HEAD >/dev/null && git -C "$n" pull -q --ff-only || true; } && echo "ok  $n (partiel)"
}
prendre rev-maxswerve-template        https://github.com/REVrobotics/MAXSwerve-Java-Template      main
prendre rev-starterbot-2026-maxswerve https://github.com/REVrobotics/2026-REV-ION-FRC-StarterBot MaxSwerve
prendre limelight-examples            https://github.com/LimelightVision/limelight-examples      main
prendre limelight-lib-java            https://github.com/LimelightVision/limelightlib-wpijava    main
prendre limelight-megatag2-tuto       https://github.com/Roobotics-FRC/Tutorial_LL               main
prendre yagsl-example                 https://github.com/BroncBotz3481/YAGSL-Example             main
prendre systemcore-testing            https://github.com/wpilibsuite/SystemcoreTesting           main

# Vision : AprilTags, visée, navigation, plusieurs caméras (ajouté le 2026-11-28)
prendre_partiel photonvision-exemples https://github.com/PhotonVision/photonvision main photonlib-java-examples
W=wpilibjExamples/src/main/java/edu/wpi/first/wpilibj/examples
prendre_partiel wpilib-exemples-2026 https://github.com/wpilibsuite/allwpilib v2026.2.2 \
  $W/apriltagsvision $W/intermediatevision $W/quickvision $W/differentialdrivebot $W/differentialdriveposeestimator $W/arcadedrive $W/tankdrive
