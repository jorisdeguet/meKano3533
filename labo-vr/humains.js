// Personnages simples de 1,70 m pour donner l'échelle autour d'un terrain.
// Sans dépendance : on passe le module three.js de la page (les deux simulateurs
// n'utilisent pas la même version).
//
//   const foule = creerFoule(THREE, [{ x, z, regard: [cx, cz], haut: 0xd1242f }, …]);
//   scene.add(foule);
//
// Proportions d'un adulte (en mètres) : jambes 0,80, tronc 0,58, cou et tête 0,32.

const PEAUX = [0xf1c27d, 0xe0ac69, 0xc68642, 0x8d5524, 0xffdbac];
const PANTALONS = [0x2b3442, 0x3a3a3a, 0x4a5a78, 0x5b4b3a];

let partage = null;   // géométries et matériaux communs à tous les personnages
function preparer(THREE, taille) {
  const k = taille / 1.70;
  const mat = c => new THREE.MeshStandardMaterial({ color: c, roughness: .8 });
  partage = {
    k, taille, mat,
    jambe: new THREE.CapsuleGeometry(.065 * k, .66 * k, 4, 8),
    tronc: new THREE.CapsuleGeometry(.17 * k, .34 * k, 4, 10),
    bras: new THREE.CapsuleGeometry(.045 * k, .52 * k, 4, 8),
    tete: new THREE.SphereGeometry(.105 * k, 16, 12),
    cou: new THREE.CylinderGeometry(.045 * k, .05 * k, .08 * k, 8),
    peaux: PEAUX.map(mat),
    pantalons: PANTALONS.map(mat),
    hauts: new Map(),
  };
}

/** Un personnage debout, les pieds en (0, 0, 0), qui regarde vers +z local. */
export function creerHumain(THREE, { haut = 0x6b737c, taille = 1.70, graine = 0 } = {}) {
  if (!partage || partage.taille !== taille) preparer(THREE, taille);
  const { k } = partage;
  if (!partage.hauts.has(haut)) partage.hauts.set(haut, partage.mat(haut));
  const peau = partage.peaux[graine % PEAUX.length];
  const pantalon = partage.pantalons[(graine * 7 + 3) % PANTALONS.length];
  const g = new THREE.Group();
  const piece = (geo, m, x, y, z = 0) => { const p = new THREE.Mesh(geo, m); p.position.set(x * k, y * k, z * k); g.add(p); return p; };
  piece(partage.jambe, pantalon, -.09, .40);
  piece(partage.jambe, pantalon, .09, .40);
  piece(partage.tronc, partage.hauts.get(haut), 0, 1.09);
  const bg = piece(partage.bras, partage.hauts.get(haut), -.23, 1.08);
  const bd = piece(partage.bras, partage.hauts.get(haut), .23, 1.08);
  bg.rotation.z = -.08; bd.rotation.z = .08;
  piece(partage.cou, peau, 0, 1.46);
  piece(partage.tete, peau, 0, 1.595);          // sommet de la tête : 1,70 m
  piece(partage.tete, peau, 0, 1.59, .1).scale.setScalar(.2);     // nez : montre où il regarde
  g.userData.taille = taille;
  return g;
}

/**
 * Plusieurs personnages. Chaque entrée : { x, z, y = 0, regard: [x, z] (point regardé),
 * haut: couleur du chandail, taille }.
 */
export function creerFoule(THREE, liste) {
  const foule = new THREE.Group();
  foule.name = 'humains';
  liste.forEach((p, i) => {
    const h = creerHumain(THREE, { haut: p.haut, taille: p.taille ?? 1.70, graine: i });
    h.position.set(p.x, p.y ?? 0, p.z);
    const [cx, cz] = p.regard ?? [0, 0];
    h.rotation.y = Math.atan2(cx - p.x, cz - p.z);
    foule.add(h);
  });
  return foule;
}

/**
 * Des gradins : des marches de 0,4 m et une rangée de spectateurs sur chacune.
 * Ils s'étendent de x0 à x1, la première rangée en z ; sens = +1 ou −1 : côté où montent les gradins.
 * Les spectateurs regardent vers le terrain (sens opposé).
 */
export function creerGradins(THREE, x0, x1, z, sens, rangees, pas = .6) {
  const couleurs = [0x4a6a8a, 0x8a4a4a, 0x5a7a4a, 0xb08a3a, 0x6a5a8a, 0xdddddd];
  const g = new THREE.Group();
  const beton = new THREE.MeshStandardMaterial({ color: 0x5a5f66, roughness: .95 });
  const liste = [];
  for (let r = 0; r < rangees; r++) {
    const zz = z + sens * r * .8;
    if (r > 0) {
      const m = new THREE.Mesh(new THREE.BoxGeometry(x1 - x0 + 1, r * .4, .8), beton);
      m.position.set((x0 + x1) / 2, r * .2, zz);
      g.add(m);
    }
    for (let x = x0 + (r % 2) * pas / 2; x <= x1 + 1e-6; x += pas)
      liste.push({ x, z: zz, y: r * .4, regard: [x, zz - sens * 10], haut: couleurs[liste.length % couleurs.length] });
  }
  g.add(creerFoule(THREE, liste));
  return g;
}
