/* Détecteur AprilTag 36h11 (bibliothèque officielle en WebAssembly), dans un worker pour ne pas
   bloquer l'image. Messages reçus :
     { config: { fx, fy, cx, cy, tailleM, decimation } }   réglages (taille du tag en mètres)
     { image: Uint8Array (gris), w, h }                      une image à analyser
   Messages envoyés : { pret: true }, puis { detections: [...], ms } pour chaque image. */
importScripts('vendor/apriltag/apriltag_wasm.js');

let M = null, fn = {}, config = null;

AprilTagWasm({ locateFile: p => 'vendor/apriltag/' + p }).then(module => {
  M = module;
  fn.init = M.cwrap('atagjs_init', 'number', []);
  fn.options = M.cwrap('atagjs_set_detector_options', 'number', ['number', 'number', 'number', 'number', 'number', 'number', 'number']);
  fn.camera = M.cwrap('atagjs_set_pose_info', 'number', ['number', 'number', 'number', 'number']);
  fn.buffer = M.cwrap('atagjs_set_img_buffer', 'number', ['number', 'number', 'number']);
  fn.taille = M.cwrap('atagjs_set_tag_size', null, ['number', 'number']);
  fn.detect = M.cwrap('atagjs_detect', 'number', []);
  fn.init();
  if (config) appliquer(config);
  postMessage({ pret: true });
}).catch(e => postMessage({ erreur: String(e) }));

function appliquer(c) {
  /* décimation, flou, fils, bords affinés, pas de maximum, pose oui, solutions non */
  fn.options(c.decimation || 2, 0, 1, 1, 0, 1, 0);
  fn.camera(c.fx, c.fy, c.cx, c.cy);
  for (let id = 0; id < 600; id++) fn.taille(id, c.tailleM);
}

onmessage = e => {
  const d = e.data;
  if (d.config) { config = d.config; if (M) appliquer(config); return; }
  if (!d.image || !M) return;
  const t0 = performance.now();
  const ptr = fn.buffer(d.w, d.h, d.w);
  M.HEAPU8.set(d.image, ptr);
  const res = fn.detect();
  const n = M.getValue(res, 'i32');
  let detections = [];
  if (n > 0) {
    const s = M.getValue(res + 4, 'i32');
    detections = JSON.parse(new TextDecoder().decode(M.HEAPU8.slice(s, s + n)));
  }
  postMessage({ detections, ms: performance.now() - t0 });
};
