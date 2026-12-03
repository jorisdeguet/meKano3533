// Éditeur du robot pour le labo VR : caméras fixes, pièces mobiles, moteurs reliés aux commandes.
// La description du robot est gardée dans le navigateur (localStorage) et peut être exportée
// en JSON ou en constantes Java (Transform3d des caméras, IDs CAN des moteurs).
//
// Repère des valeurs saisies : celui de WPILib, centre du robot au sol.
//   x = vers l'avant, y = vers la gauche, z = vers le haut (mètres) ;
//   lacet = rotation vers la gauche (degrés) ; inclinaison = vers le haut (degrés).
import * as THREE from 'three';

// Entrées disponibles pour les pièces. Manettes Meta Quest 2 (WebXR « xr-standard ») et touches
// du clavier pour essayer sans casque. Les entrées réservées au pilotage ne sont pas proposées :
// sticks (conduite), A (swerve ↔ tank), B (changer de place), gâchette droite (aide à la visée).
export const ENTREES = [
  { id: 'gauche.gachette', nom: 'Gâchette gauche', touche: 'Digit1', main: 'left', bouton: 0 },
  { id: 'gauche.poignee', nom: 'Poignée gauche', touche: 'Digit2', main: 'left', bouton: 1 },
  { id: 'droite.poignee', nom: 'Poignée droite', touche: 'Digit3', main: 'right', bouton: 1 },
  { id: 'gauche.X', nom: 'Bouton X', touche: 'Digit4', main: 'left', bouton: 4 },
  { id: 'gauche.Y', nom: 'Bouton Y', touche: 'Digit5', main: 'left', bouton: 5 },
  { id: 'gauche.clic', nom: 'Clic du stick gauche', touche: 'Digit6', main: 'left', bouton: 3 },
  { id: 'droite.clic', nom: 'Clic du stick droit', touche: 'Digit7', main: 'right', bouton: 3 },
];
const nomEntree = id => { const e = ENTREES.find(x => x.id === id); return e ? `${e.nom} (touche ${e.touche.slice(5)})` : '—'; };

const TYPES = {
  bras: { nom: 'Bras (pivot)', unite: '°', vitesse: '°/s' },
  ascenseur: { nom: 'Ascenseur', unite: 'm', vitesse: 'm/s' },
  rouleaux: { nom: 'Rouleaux d’intake', unite: '', vitesse: 'tr/s' },
};
const CONTROLEURS = ['SPARK MAX', 'SPARK Flex', 'Talon FX', 'Victor SPX'];

const PAR_DEFAUT = {
  nom: 'Mon robot',
  cameras: [
    { nom: 'limelight', x: 0.30, y: 0, z: 0.45, lacet: 0, inclinaison: -10, champ: 63 },
  ],
  pieces: [
    { nom: 'bras', type: 'bras', x: -0.10, y: 0, z: 0.35, longueur: 0.60, min: -10, max: 100, vitesse: 90,
      controleur: 'SPARK MAX', can: 9, plus: 'droite.poignee', moins: 'gauche.poignee' },
    { nom: 'intake', type: 'rouleaux', x: 0.47, y: 0, z: 0.10, longueur: 0.55, min: 0, max: 0, vitesse: 3,
      controleur: 'SPARK MAX', can: 11, plus: 'gauche.gachette', moins: 'gauche.X' },
  ],
};
const CLE = 'labo-vr-robot-v1';
const rad = THREE.MathUtils.degToRad, deg = THREE.MathUtils.radToDeg;
const arrondi = (v, n = 2) => Math.round(v * 10 ** n) / 10 ** n;
const versLocal = (x, y, z) => new THREE.Vector3(x, z, -y);   // WPILib → repère du groupe robot (three.js)
const nomJava = s => s.normalize('NFD').replace(/[̀-ͯ]/g, '').replace(/[^A-Za-z0-9]+/g, '_').replace(/^_|_$/g, '').toUpperCase() || 'X';

export class Editeur {
  constructor({ scene, robot, mat, panneau }) {
    Object.assign(this, { scene, robot, mat, panneau });
    this.cfg = this.charger();
    this.cameras = [];          // { cfg, cam, aide }
    this.pieces = [];           // { cfg, racine, mobile, etat, dir }
    this.etats = {};            // position des pièces, gardée d'une reconstruction à l'autre
    this.atelier = false;
    this.saisies = new Map();   // manette → objet saisi
    this.reconstruire();
    this.dessinerPanneau();
  }

  // --- Sauvegarde ------------------------------------------------------------------
  charger() {
    try { const s = JSON.parse(localStorage.getItem(CLE)); if (s && Array.isArray(s.cameras)) return s; } catch {}
    return structuredClone(PAR_DEFAUT);
  }
  sauver() { localStorage.setItem(CLE, JSON.stringify(this.cfg)); }

  // --- Construction des objets 3D ----------------------------------------------------
  reconstruire() {
    for (const c of this.cameras) { this.robot.remove(c.cam); this.scene.remove(c.aide); }
    for (const p of this.pieces) this.robot.remove(p.racine);
    this.cameras = this.cfg.cameras.map(cfg => this.creerCamera(cfg));
    this.pieces = this.cfg.pieces.map(cfg => this.creerPiece(cfg));
    this.montrerAides(this.atelier);
  }
  creerCamera(cfg) {
    const cam = new THREE.PerspectiveCamera(cfg.champ, 4 / 3, .05, 100);
    cam.position.copy(versLocal(cfg.x, cfg.y, cfg.z));
    cam.rotation.set(rad(cfg.inclinaison), -Math.PI / 2 + rad(cfg.lacet), 0, 'YXZ');   // une caméra three.js regarde vers −z
    const boitier = new THREE.Mesh(new THREE.BoxGeometry(.10, .07, .06), this.mat(0x1f2329));
    boitier.position.z = .03; cam.add(boitier);
    const objectif = new THREE.Mesh(new THREE.CylinderGeometry(.015, .015, .02, 12), this.mat(0x2fd27a, { emissive: 0x2fd27a, emissiveIntensity: .6 }));
    objectif.rotation.x = Math.PI / 2; objectif.position.z = -.002; cam.add(objectif);
    const court = new THREE.PerspectiveCamera(cfg.champ, 4 / 3, .02, .9);   // seulement pour dessiner le champ de vision
    cam.add(court);
    const aide = new THREE.CameraHelper(court);
    this.scene.add(aide);
    this.robot.add(cam);
    return { cfg, cam, aide };
  }
  creerPiece(cfg) {
    const racine = new THREE.Group();
    racine.position.copy(versLocal(cfg.x, cfg.y, cfg.z));
    const mobile = new THREE.Group();
    racine.add(mobile);
    const couleur = { bras: 0xff8c1a, ascenseur: 0x8a63d2, rouleaux: 0x2fb6c9 }[cfg.type] ?? 0xcccccc;
    let etat = this.etats[cfg.nom] ?? (cfg.type === 'rouleaux' ? 0 : THREE.MathUtils.clamp(0, cfg.min, cfg.max));
    if (cfg.type === 'bras') {
      const barre = new THREE.Mesh(new THREE.BoxGeometry(cfg.longueur, .05, .06), this.mat(couleur));
      barre.position.x = cfg.longueur / 2; mobile.add(barre);
      const axe = new THREE.Mesh(new THREE.CylinderGeometry(.03, .03, .1, 12), this.mat(0x444444));
      axe.rotation.x = Math.PI / 2; racine.add(axe);
    } else if (cfg.type === 'ascenseur') {
      const h = Math.max(cfg.max, .1) + .15;
      for (const dz of [-.12, .12]) {
        const rail = new THREE.Mesh(new THREE.BoxGeometry(.04, h, .04), this.mat(0x6b737c));
        rail.position.set(0, h / 2, dz); racine.add(rail);
      }
      const chariot = new THREE.Mesh(new THREE.BoxGeometry(.18, .07, .3), this.mat(couleur));
      chariot.position.y = .05; mobile.add(chariot);
    } else {
      const rouleau = new THREE.Mesh(new THREE.CylinderGeometry(.04, .04, cfg.longueur, 16), this.mat(couleur));
      rouleau.rotation.x = Math.PI / 2; mobile.add(rouleau);
      for (let i = 0; i < 4; i++) {          // ailettes, pour voir tourner
        const a = new THREE.Mesh(new THREE.BoxGeometry(.11, .012, cfg.longueur * .95), this.mat(0x1f2329));
        a.rotation.z = i * Math.PI / 4; mobile.add(a);
      }
    }
    this.robot.add(racine);
    const p = { cfg, racine, mobile, etat, dir: 0 };
    this.appliquerEtat(p);
    return p;
  }
  appliquerEtat(p) {
    if (p.cfg.type === 'bras') p.mobile.rotation.z = rad(p.etat);
    if (p.cfg.type === 'ascenseur') p.mobile.position.y = p.etat;
  }
  montrerAides(oui) {
    this.atelier = oui;
    for (const c of this.cameras) c.aide.visible = oui;
  }

  // --- Commandes ---------------------------------------------------------------------
  /** Entrées actives : touches du clavier et boutons des manettes du casque. */
  entreesActives(touches, session) {
    const actives = new Set();
    for (const e of ENTREES) if (touches.has(e.touche)) actives.add(e.id);
    if (session) for (const s of session.inputSources) {
      if (!s.gamepad) continue;
      for (const e of ENTREES) if (e.main === s.handedness && s.gamepad.buttons[e.bouton]?.pressed) actives.add(e.id);
    }
    return actives;
  }
  /** Fait bouger les pièces selon les entrées. `bloquees` : entrées utilisées par l'atelier. */
  maj(dt, actives, bloquees = new Set()) {
    const a = id => actives.has(id) && !bloquees.has(id);
    for (const p of this.pieces) {
      const c = p.cfg;
      p.dir = (a(c.plus) ? 1 : 0) - (a(c.moins) ? 1 : 0);
      if (c.type === 'rouleaux') p.mobile.rotation.z -= p.dir * c.vitesse * 2 * Math.PI * dt;
      else p.etat = THREE.MathUtils.clamp(p.etat + p.dir * c.vitesse * dt, c.min, c.max);
      this.etats[c.nom] = p.etat;
      this.appliquerEtat(p);
    }
  }
  /** Rouleaux en marche, avec leur position dans la scène (pour ramasser ou rejeter les balles). */
  rouleaux() {
    return this.pieces.filter(p => p.cfg.type === 'rouleaux' && p.dir !== 0)
      .map(p => ({ pos: p.racine.getWorldPosition(new THREE.Vector3()), dir: p.dir, largeur: p.cfg.longueur }));
  }

  // --- Atelier VR : saisir une caméra ou une pièce avec la poignée, la poser ailleurs --------
  saisir(manette) {
    const pm = manette.getWorldPosition(new THREE.Vector3());
    let meilleur = null, dmin = .35;
    const objets = [...this.cameras.map(c => ({ obj: c.cam, cfg: c.cfg, sorte: 'camera' })),
                    ...this.pieces.map(p => ({ obj: p.racine, cfg: p.cfg, sorte: 'piece' }))];
    for (const o of objets) {
      const d = o.obj.getWorldPosition(new THREE.Vector3()).distanceTo(pm);
      if (d < dmin) { dmin = d; meilleur = o; }
    }
    if (!meilleur) return false;
    manette.attach(meilleur.obj);           // garde la position dans le monde
    this.saisies.set(manette, meilleur);
    return true;
  }
  lacher(manette) {
    const s = this.saisies.get(manette);
    if (!s) return;
    this.saisies.delete(manette);
    this.robot.attach(s.obj);
    const p = s.obj.position;
    Object.assign(s.cfg, { x: arrondi(p.x), y: arrondi(-p.z), z: arrondi(Math.max(0, p.y)) });
    if (s.sorte === 'camera') {
      const f = new THREE.Vector3(0, 0, -1).applyQuaternion(s.obj.quaternion);   // direction de visée, repère robot
      s.cfg.lacet = Math.round(deg(Math.atan2(-f.z, f.x)));
      s.cfg.inclinaison = Math.round(deg(Math.asin(THREE.MathUtils.clamp(f.y, -1, 1))));
    }
    this.changer();
  }
  /** Ajoute une caméra ; si `positionMonde` est donnée (main du joueur), elle y est posée. */
  ajouterCamera(positionMonde) {
    const c = { nom: this.nomLibre('limelight'), x: 0, y: 0, z: .5, lacet: 0, inclinaison: 0, champ: 63 };
    if (positionMonde) {
      const p = this.robot.worldToLocal(positionMonde.clone());
      Object.assign(c, { x: arrondi(p.x), y: arrondi(-p.z), z: arrondi(Math.max(0, p.y)) });
    }
    this.cfg.cameras.push(c);
    this.changer(true);
  }
  /** Retire la caméra la plus proche de la main (atelier VR). */
  retirerCameraProche(positionMonde) {
    let k = -1, dmin = .35;
    this.cameras.forEach((c, i) => { const d = c.cam.getWorldPosition(new THREE.Vector3()).distanceTo(positionMonde); if (d < dmin) { dmin = d; k = i; } });
    if (k >= 0) { this.cfg.cameras.splice(k, 1); this.changer(true); }
  }
  nomLibre(base) {
    const noms = new Set([...this.cfg.cameras, ...this.cfg.pieces].map(o => o.nom));
    if (!noms.has(base)) return base;
    for (let i = 2; ; i++) if (!noms.has(`${base}-${i}`)) return `${base}-${i}`;
  }
  changer(redessiner = false) {
    this.sauver();
    this.reconstruire();
    if (redessiner) this.dessinerPanneau(); else this.majAvertissements();
  }

  // --- Panneau d'édition (écran, ou navigateur du casque avant d'entrer en VR) ---------------
  dessinerPanneau() {
    const cfg = this.cfg, P = this.panneau;
    const champ = (chemin, v, etiquette, attrs = 'type="number" step="0.01"') =>
      `<label>${etiquette}<input data-k="${chemin}" ${attrs} value="${String(v).replace(/"/g, '&quot;')}"></label>`;
    const choix = (chemin, v, options, etiquette) =>
      `<label>${etiquette}<select data-k="${chemin}">${options.map(([val, txt]) => `<option value="${val}"${val === v ? ' selected' : ''}>${txt}</option>`).join('')}</select></label>`;
    const entrees = [['', '—'], ...ENTREES.map(e => [e.id, nomEntree(e.id)])];
    P.innerHTML = `
      <h2>Éditeur du robot</h2>
      <p class="petit">Repère WPILib : x avant, y gauche, z haut, en mètres depuis le centre du robot au sol. Les changements sont gardés dans ce navigateur.</p>
      ${champ('nom', cfg.nom, 'Nom', 'type="text"')}
      <h3>Caméras fixes</h3>
      ${cfg.cameras.map((c, i) => `<fieldset><legend>Caméra ${i + 1}</legend>
        ${champ(`cameras.${i}.nom`, c.nom, 'Nom (table NetworkTables)', 'type="text"')}
        <div class="grille">${champ(`cameras.${i}.x`, c.x, 'x')}${champ(`cameras.${i}.y`, c.y, 'y')}${champ(`cameras.${i}.z`, c.z, 'z')}
        ${champ(`cameras.${i}.lacet`, c.lacet, 'Lacet °', 'type="number" step="1"')}${champ(`cameras.${i}.inclinaison`, c.inclinaison, 'Inclinaison °', 'type="number" step="1"')}${champ(`cameras.${i}.champ`, c.champ, 'Champ vertical °', 'type="number" step="1"')}</div>
        <button data-retirer="cameras.${i}">Retirer</button></fieldset>`).join('')}
      <button data-ajouter="camera">+ Ajouter une caméra</button>
      <h3>Pièces mobiles et moteurs</h3>
      ${cfg.pieces.map((p, i) => { const t = TYPES[p.type]; return `<fieldset><legend>${p.nom}</legend>
        ${champ(`pieces.${i}.nom`, p.nom, 'Nom', 'type="text"')}
        ${choix(`pieces.${i}.type`, p.type, Object.entries(TYPES).map(([k, v]) => [k, v.nom]), 'Type')}
        <div class="grille">${champ(`pieces.${i}.x`, p.x, 'x')}${champ(`pieces.${i}.y`, p.y, 'y')}${champ(`pieces.${i}.z`, p.z, 'z')}
        ${champ(`pieces.${i}.longueur`, p.longueur, p.type === 'rouleaux' ? 'Largeur m' : 'Longueur m')}
        ${p.type === 'rouleaux' ? '' : champ(`pieces.${i}.min`, p.min, `Min ${t.unite}`) + champ(`pieces.${i}.max`, p.max, `Max ${t.unite}`)}
        ${champ(`pieces.${i}.vitesse`, p.vitesse, `Vitesse ${t.vitesse}`)}</div>
        <div class="grille">${choix(`pieces.${i}.controleur`, p.controleur, CONTROLEURS.map(c => [c, c]), 'Contrôleur')}${champ(`pieces.${i}.can`, p.can, 'ID CAN', 'type="number" step="1" min="0" max="62"')}</div>
        ${choix(`pieces.${i}.plus`, p.plus, entrees, p.type === 'rouleaux' ? 'Commande : aspirer' : 'Commande : monter / sortir')}
        ${choix(`pieces.${i}.moins`, p.moins, entrees, p.type === 'rouleaux' ? 'Commande : rejeter' : 'Commande : descendre / rentrer')}
        <button data-retirer="pieces.${i}">Retirer</button></fieldset>`; }).join('')}
      <button data-ajouter="bras">+ Bras</button> <button data-ajouter="ascenseur">+ Ascenseur</button> <button data-ajouter="rouleaux">+ Rouleaux</button>
      <div id="avertissements"></div>
      <h3>Exporter / importer</h3>
      <button data-action="java">Constantes Java</button> <button data-action="json">JSON</button>
      <button data-action="importer">Importer le JSON collé</button> <button data-action="defaut">Revenir au robot de départ</button>
      <textarea id="sortie" rows="9" spellcheck="false" placeholder="L’export apparaît ici. Pour importer, coller un JSON puis « Importer »."></textarea>`;
    P.oninput = e => {
      const k = e.target.dataset.k; if (!k) return;
      const morceaux = k.split('.'); let o = this.cfg;
      for (const m of morceaux.slice(0, -1)) o = o[m];
      const cle = morceaux.at(-1);
      o[cle] = e.target.type === 'number' ? Number(e.target.value) : e.target.value;
      this.changer(e.target.tagName === 'SELECT' && cle === 'type');
    };
    P.onclick = e => {
      const b = e.target;
      if (b.dataset.retirer) { const [liste, i] = b.dataset.retirer.split('.'); this.cfg[liste].splice(Number(i), 1); this.changer(true); }
      if (b.dataset.ajouter === 'camera') this.ajouterCamera();
      if (TYPES[b.dataset.ajouter]) {
        const t = b.dataset.ajouter, ids = this.idsCan();
        let can = 9; while (ids.has(can)) can++;
        this.cfg.pieces.push({ nom: this.nomLibre(t), type: t, x: 0, y: 0, z: .3, longueur: t === 'rouleaux' ? .5 : .5,
          min: 0, max: t === 'bras' ? 90 : t === 'ascenseur' ? .8 : 0, vitesse: t === 'bras' ? 90 : t === 'ascenseur' ? .5 : 3,
          controleur: 'SPARK MAX', can, plus: '', moins: '' });
        this.changer(true);
      }
      const sortie = P.querySelector('#sortie');
      if (b.dataset.action === 'json') sortie.value = JSON.stringify(this.cfg, null, 2);
      if (b.dataset.action === 'java') sortie.value = this.java();
      if (b.dataset.action === 'importer') {
        try { const c = JSON.parse(sortie.value); if (!Array.isArray(c.cameras) || !Array.isArray(c.pieces)) throw 0; this.cfg = c; this.changer(true); }
        catch { sortie.value = 'JSON non reconnu : il faut un objet avec « cameras » et « pieces ».\n\n' + sortie.value; }
      }
      if (b.dataset.action === 'defaut') { this.cfg = structuredClone(PAR_DEFAUT); this.etats = {}; this.changer(true); }
    };
    this.majAvertissements();
  }
  idsCan() { return new Set(this.cfg.pieces.map(p => Number(p.can))); }
  majAvertissements() {
    const av = [], vus = new Map();
    for (const p of this.cfg.pieces) {
      if (vus.has(p.can)) av.push(`ID CAN ${p.can} utilisé deux fois (${vus.get(p.can)} et ${p.nom}).`);
      vus.set(p.can, p.nom);
      if (p.can >= 1 && p.can <= 8) av.push(`ID CAN ${p.can} (${p.nom}) : sur Lulu, 1 à 8 sont les moteurs des roues.`);
      if (p.can === 10) av.push(`ID CAN 10 (${p.nom}) : c’est le Pigeon 2 sur Lulu.`);
    }
    const entrees = new Map();
    for (const p of this.cfg.pieces) for (const e of [p.plus, p.moins]) {
      if (!e) continue;
      if (entrees.has(e)) av.push(`« ${nomEntree(e)} » commande deux choses (${entrees.get(e)} et ${p.nom}).`);
      entrees.set(e, p.nom);
    }
    const noms = this.cfg.cameras.map(c => c.nom);
    if (new Set(noms).size !== noms.length) av.push('Deux caméras ont le même nom : leurs tables NetworkTables se mélangeront.');
    const zone = this.panneau.querySelector('#avertissements');
    if (zone) zone.innerHTML = av.length ? '<h3>À vérifier</h3><ul>' + av.map(a => `<li>${a}</li>`).join('') + '</ul>' : '';
  }

  // --- Export Java ---------------------------------------------------------------------
  java() {
    const f = v => Number(v).toFixed(3);
    const l = [];
    l.push('package frc.robot;', '', 'import edu.wpi.first.math.geometry.Rotation3d;', 'import edu.wpi.first.math.geometry.Transform3d;',
      'import edu.wpi.first.math.geometry.Translation3d;', '',
      `/** Généré par l'éditeur du labo VR, robot « ${this.cfg.nom} », le ${new Date().toISOString().slice(0, 10)}. À relire avant usage. */`,
      'public final class RobotConfig {', '  private RobotConfig() {}', '',
      '  // Caméras : du centre du robot (au sol) vers l\'objectif. Repère WPILib : x avant, y gauche, z haut (m).',
      '  // Rotation3d(roulis, tangage, lacet) en radians ; tangage positif = caméra qui regarde vers le BAS.');
    for (const c of this.cfg.cameras) {
      l.push(`  public static final String CAMERA_${nomJava(c.nom)}_NOM = "${c.nom}";`,
        `  public static final Transform3d CAMERA_${nomJava(c.nom)} = new Transform3d(`,
        `      new Translation3d(${f(c.x)}, ${f(c.y)}, ${f(c.z)}),`,
        `      new Rotation3d(0, Math.toRadians(${-c.inclinaison}), Math.toRadians(${c.lacet})));`,
        `  // Interface Limelight : avant ${f(c.x)} m, gauche ${f(c.y)} m, haut ${f(c.z)} m, inclinaison ${c.inclinaison}° vers le haut, lacet ${c.lacet}° (vérifier les signes dans la doc Limelight).`, '');
    }
    l.push('  // Moteurs des pièces mobiles.');
    for (const p of this.cfg.pieces) {
      const n = nomJava(p.nom), t = TYPES[p.type];
      l.push(`  public static final int CAN_${n} = ${p.can}; // ${p.controleur}, ${t.nom} ; commande : ${nomEntree(p.plus)} (+) / ${nomEntree(p.moins)} (−)`);
      if (p.type !== 'rouleaux') l.push(`  public static final double ${n}_MIN = ${p.min}, ${n}_MAX = ${p.max}; // ${t.unite}`);
    }
    l.push('}');
    return l.join('\n');
  }
}
