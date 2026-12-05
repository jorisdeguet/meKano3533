// Caméra du robot pour le terrain FTC : un encadré qui montre ce que voit la webcam du robot,
// avec les AprilTags (détecteur officiel, celui du testeur de caméra) et les balles dessinés dessus.
// Source au choix : le rendu simulé (une C270 posée sur le robot) ou la vraie webcam de l'ordinateur.
// Les détections partent aussi vers le Control Hub simulé (code-sim), pour le VisionPortal du code Java.
import * as THREE from 'three';

// C270 mesurée le 2026-12-05 (vision/camera-c270.md) : 640 x 480, 36,3° en hauteur, focale ≈ 740 px.
const W = 640, H = 480, VFOV = 36.3, F = (H / 2) / Math.tan(THREE.MathUtils.degToRad(VFOV / 2));
const PERIODE = 1 / 12;          // images par seconde de la caméra simulée (le rendu coûte cher)
const TAILLE_TAG_M = 0.0826;     // tags BIOBUZZ 3,25 po, pour la distance affichée dans l'encadré

export function creerCameraRobot({ renderer, scene, robotMesh, I, cacher = [] }) {
  // --- La caméra simulée, fixée au robot [GUESS : position et angle, à mesurer sur DeDe] ---
  const montage = { avant: I(8), hauteur: I(10), cote: 0, inclinaison: 35 };   // degrés vers le haut : les tags des ruches sont à 1,1 m du sol
  const cam = new THREE.PerspectiveCamera(VFOV, W / H, 0.02, 30);
  cam.rotation.order = 'YXZ';
  robotMesh.add(cam);
  function placer() {
    cam.position.set(montage.avant, montage.hauteur, montage.cote);
    cam.rotation.set(THREE.MathUtils.degToRad(montage.inclinaison), -Math.PI / 2, 0);   // robot : +x devant
  }
  placer();
  const cible = new THREE.WebGLRenderTarget(W, H);
  cible.texture.colorSpace = THREE.SRGBColorSpace;
  const brut = new Uint8Array(W * H * 4);

  // --- L'encadré ---
  const boite = document.createElement('div');
  boite.id = 'camRobot';
  boite.innerHTML = `
    <div class="t">CAMÉRA DU ROBOT <span class="dim">(O : cacher)</span></div>
    <div class="src"><label><input type="radio" name="camSrc" value="sim" checked> simulée</label>
      <label><input type="radio" name="camSrc" value="webcam"> vraie webcam</label></div>
    <canvas width="${W}" height="${H}"></canvas>
    <pre></pre>`;
  document.body.appendChild(boite);
  const style = document.createElement('style');
  style.textContent = `
    #camRobot { position: absolute; right: 12px; bottom: 56px; width: 340px; font-size: 12px; background: rgba(10,14,11,.86);
      border: 1px solid #3b4a32; border-radius: 10px; padding: 8px 10px; color: #e8eadf; }
    #camRobot .t { font-weight: 700; color: #f2b134; letter-spacing: .06em; }
    #camRobot .dim { color: #9aa58f; font-weight: 400; letter-spacing: 0; }
    #camRobot canvas { width: 320px; height: 240px; display: block; margin-top: 4px; background: #000; border-radius: 4px; }
    #camRobot pre { margin: 4px 0 0; white-space: pre-wrap; font: 11.5px ui-monospace, Menlo, monospace; color: #cfe8c4; }
    #camRobot label { margin-right: 10px; cursor: pointer; }`;
  document.head.appendChild(style);
  const ecran = boite.querySelector('canvas'), ectx = ecran.getContext('2d', { willReadFrequently: true });
  const texte = boite.querySelector('pre');
  addEventListener('keydown', e => { if (e.code === 'KeyO') boite.hidden = !boite.hidden; });

  // --- Source : rendu simulé ou vraie webcam ---
  let source = 'sim', video = null, flux = null, msgWebcam = '';
  boite.querySelectorAll('input[name=camSrc]').forEach(r => r.onchange = () => choisirSource(r.value));
  async function choisirSource(s) {
    source = s; msgWebcam = '';
    if (s === 'webcam' && !flux) {
      try {
        flux = await navigator.mediaDevices.getUserMedia({ video: { width: W, height: H } });
        video = document.createElement('video'); video.muted = true; video.playsInline = true;
        video.srcObject = flux; await video.play();
      } catch (e) { msgWebcam = '❌ Webcam : ' + e.message; flux = null; }
    }
    configurerDetecteur();
  }

  // --- Détecteur AprilTag (le même que le testeur de caméra) ---
  let worker = null, pret = false, occupe = false, tags = [], msTags = 0;
  try {
    worker = new Worker('../../vision/camera-fov/apriltag-worker.js');
    worker.onmessage = e => {
      const d = e.data;
      if (d.erreur) { msgWebcam = '❌ Détecteur : ' + d.erreur; return; }
      if (d.pret) { pret = true; configurerDetecteur(); return; }
      tags = d.detections; msTags = d.ms; occupe = false;
    };
  } catch (e) { msgWebcam = '❌ Détecteur AprilTag impossible à lancer'; }
  function configurerDetecteur() {
    if (!worker) return;
    // Taille 1 m : la pose est « par mètre de tag ». On multiplie ensuite par la vraie taille (ici ou dans le code Java).
    const f = source === 'webcam' ? 747 : F;
    worker.postMessage({ config: { fx: f, fy: f, cx: W / 2, cy: H / 2, tailleM: 1, decimation: 2 } });
  }

  // --- Détection de balles par couleur (comme le testeur, simplifiée) ---
  const COULEURS = [
    { nom: 'jaune', teinte: h => h >= 40 && h <= 90, trait: '#ffe14d' },     // POLLEN, balle de tennis
    { nom: 'rouge', teinte: h => h <= 12 || h >= 340, trait: '#ff4d5e' },   // NECTAR rouge
    { nom: 'bleu', teinte: h => h >= 205 && h <= 240, trait: '#4d8dff' },   // NECTAR bleu
  ];
  function chercherBalles(px) {
    const k = 4, w = W / k, h = H / k, classe = new Int8Array(w * h).fill(-1);
    for (let y = 0; y < h; y++) for (let x = 0; x < w; x++) {
      const i = 4 * ((y * k) * W + x * k), r = px[i], g = px[i + 1], b = px[i + 2];
      const max = Math.max(r, g, b), min = Math.min(r, g, b), d = max - min;
      if (max < 70 || d / max < 0.45) continue;
      let t = max === r ? ((g - b) / d) % 6 : max === g ? (b - r) / d + 2 : (r - g) / d + 4;
      t = (t * 60 + 360) % 360;
      classe[y * w + x] = COULEURS.findIndex(c => c.teinte(t));
    }
    const vu = new Uint8Array(w * h), balles = [];
    for (let i = 0; i < w * h; i++) {
      if (classe[i] < 0 || vu[i]) continue;
      const c = classe[i], pile = [i]; vu[i] = 1;
      let n = 0, x0 = w, x1 = 0, y0 = h, y1 = 0;
      while (pile.length) {
        const j = pile.pop(), x = j % w, y = (j / w) | 0; n++;
        x0 = Math.min(x0, x); x1 = Math.max(x1, x); y0 = Math.min(y0, y); y1 = Math.max(y1, y);
        if (x > 0 && !vu[j - 1] && classe[j - 1] === c) { vu[j - 1] = 1; pile.push(j - 1); }
        if (x < w - 1 && !vu[j + 1] && classe[j + 1] === c) { vu[j + 1] = 1; pile.push(j + 1); }
        if (y > 0 && !vu[j - w] && classe[j - w] === c) { vu[j - w] = 1; pile.push(j - w); }
        if (y < h - 1 && !vu[j + w] && classe[j + w] === c) { vu[j + w] = 1; pile.push(j + w); }
      }
      const bw = x1 - x0 + 1, bh = y1 - y0 + 1, rond = bw / bh;
      const rempli = n / (bw * bh);   // un disque remplit π/4 ≈ 0,79 de son cadre ; un rectangle, presque 1
      if (n < 6 || rond < 0.6 || rond > 1.6 || rempli < 0.55 || rempli > 0.9) continue;
      balles.push({ couleur: COULEURS[c], cx: (x0 + x1 + 1) / 2 * k, cy: (y0 + y1 + 1) / 2 * k, d: Math.max(bw, bh) * k });
    }
    return balles;
  }

  // --- Une image : rendu ou webcam, détection, dessin ---
  let attente = 0, balles = [], images = 0, ips = 0, tIps = 0;
  const etat = { source: () => source, tags: () => tags, balles: () => balles, montage, cam, F };
  function mettreAJour(dt, enCasque) {
    attente -= dt; tIps += dt;
    if (tIps >= 1) { ips = images / tIps; images = 0; tIps = 0; }
    if (boite.hidden || enCasque || attente > 0) return;
    attente = PERIODE;
    if (source === 'sim') {
      robotMesh.updateMatrixWorld(true);
      const avant = renderer.getRenderTarget();
      renderer.setRenderTarget(cible);
      const visibles = cacher.map(o => o.visible);        // tableau de score, aide : pas sur un vrai terrain
      cacher.forEach(o => { o.visible = false; });
      renderer.render(scene, cam);
      cacher.forEach((o, i) => { o.visible = visibles[i]; });
      renderer.readRenderTargetPixels(cible, 0, 0, W, H, brut);
      renderer.setRenderTarget(avant);
      const img = ectx.createImageData(W, H);
      for (let y = 0; y < H; y++) img.data.set(brut.subarray((H - 1 - y) * W * 4, (H - y) * W * 4), y * W * 4);   // l'image GPU est à l'envers
      ectx.putImageData(img, 0, 0);
    } else if (video && video.readyState >= 2) {
      ectx.drawImage(video, 0, 0, W, H);
    } else { texte.textContent = msgWebcam || 'Webcam : en attente de la permission…'; return; }
    images++;
    const px = ectx.getImageData(0, 0, W, H).data;
    if (pret && !occupe) {
      const g = new Uint8Array(W * H);
      for (let i = 0, j = 0; j < g.length; i += 4, j++) g[j] = (px[i] * 77 + px[i + 1] * 150 + px[i + 2] * 29) >> 8;
      occupe = true; worker.postMessage({ image: g, w: W, h: H }, [g.buffer]);
    }
    balles = chercherBalles(px);
    dessiner();
  }

  function dessiner() {
    ectx.lineWidth = 3;
    for (const b of balles) {
      ectx.strokeStyle = b.couleur.trait; ectx.beginPath(); ectx.arc(b.cx, b.cy, b.d / 2 + 2, 0, 7); ectx.stroke();
    }
    ectx.font = 'bold 26px system-ui'; ectx.textAlign = 'center';
    for (const t of tags) {
      const c = t.corners;
      ectx.strokeStyle = '#00e676'; ectx.beginPath(); ectx.moveTo(c[0].x, c[0].y);
      for (const p of [c[1], c[2], c[3], c[0]]) ectx.lineTo(p.x, p.y);
      ectx.stroke();
      ectx.fillStyle = '#00e676'; ectx.fillText(String(t.id), t.center.x, t.center.y - 14);
    }
    ectx.textAlign = 'start';
    const lignes = [`${source === 'sim' ? 'Simulée' : 'Webcam'} 640 × 480, ${ips.toFixed(0)} img/s, tags en ${msTags.toFixed(0)} ms`];
    for (const t of tags) {
      if (!t.pose) continue;
      const [x, y, z] = t.pose.t.map(v => v * TAILLE_TAG_M);
      lignes.push(`ID ${t.id} : ${(Math.hypot(x, z) * 100).toFixed(0)} cm, cap ${(-Math.atan2(x, z) * 180 / Math.PI).toFixed(1)}°`);
    }
    const parCouleur = COULEURS.map(c => [c.nom, balles.filter(b => b.couleur === c).length]).filter(([, n]) => n);
    lignes.push(parCouleur.length ? 'Balles : ' + parCouleur.map(([n, k]) => `${k} ${n}${k > 1 ? 's' : ''}`).join(', ') : 'Balles : aucune');
    if (msgWebcam) lignes.push(msgWebcam);
    texte.textContent = lignes.join('\n');
  }

  // Pour le Control Hub simulé : une ligne « vision=… ». Pose par mètre de tag, repère caméra
  // (x à droite, y en bas, z devant), plus le centre en pixels et le lacet du tag.
  function ligneHub() {
    if (boite.hidden) return 'vision=off';
    const parts = tags.filter(t => t.pose).map(t => {
      const R = t.pose.R, lacet = Math.atan2(R[0][2], R[2][2]) * 180 / Math.PI;
      return [t.id, t.center.x.toFixed(1), t.center.y.toFixed(1), ...t.pose.t.map(v => v.toFixed(4)), lacet.toFixed(2)].join(',');
    });
    return `vision=${source};${ips.toFixed(1)};${parts.join(';')}`;
  }

  return { mettreAJour, ligneHub, etat, placer };
}
