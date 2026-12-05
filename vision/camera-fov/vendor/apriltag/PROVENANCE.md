# Provenance

- `apriltag_wasm.js` et `apriltag_wasm.wasm` : bibliothèque AprilTag officielle (famille 36h11) compilée en WebAssembly.
- Source : <https://github.com/arenaxr/apriltag-js-standalone>, dossier `html/`, commit `1c1eb8856e14b3e14516c935b1438c68abc6ae0c` (2026-11-17).
- Licence : BSD 3 clauses (`LICENSE`).
- Copié le 2026-12-05. Le petit `apriltag-worker.js` du dossier parent remplace leur `apriltag.js`, qui chargeait Comlink depuis Internet.
