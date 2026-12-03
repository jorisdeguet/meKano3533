// Petit client NetworkTables 4 (WebSocket) pour la page VR. Sans dépendance.
// Protocole : https://github.com/wpilibsuite/allwpilib/blob/main/ntcore/doc/networktables4.adoc
// Il sait : s'abonner à des sujets, publier des double, synchroniser l'horloge avec le serveur.

const TYPES = { boolean: 0, double: 1, int: 2, float: 3, string: 4, 'boolean[]': 16, 'double[]': 17, 'int[]': 18, 'float[]': 19, 'string[]': 20 };

// --- MessagePack minimal --------------------------------------------------------
function encoder(valeurs) {
  const octets = [];
  const dv = new DataView(new ArrayBuffer(8));
  const pousser = n => { for (let i = 0; i < n; i++) octets.push(dv.getUint8(i)); };
  const enc = v => {
    if (Array.isArray(v)) { octets.push(0x90 | v.length); v.forEach(enc); }
    else if (typeof v === 'boolean') octets.push(v ? 0xc3 : 0xc2);
    else if (typeof v === 'number' && Number.isInteger(v) && v >= 0 && v < 128) octets.push(v);
    else if (typeof v === 'number' && Number.isInteger(v) && v >= -32 && v < 0) octets.push(v & 0xff);
    else if (typeof v === 'bigint' || (typeof v === 'number' && Number.isInteger(v) && Math.abs(v) > 2 ** 31)) {
      octets.push(0xd3); dv.setBigInt64(0, BigInt(v)); pousser(8);
    } else if (typeof v === 'number' && Number.isInteger(v)) { octets.push(0xd2); dv.setInt32(0, v); pousser(4); }
    else { octets.push(0xcb); dv.setFloat64(0, v); pousser(8); }
  };
  valeurs.forEach(enc);
  return new Uint8Array(octets);
}

function decoder(buf) {
  const dv = new DataView(buf), u8 = new Uint8Array(buf);
  let i = 0;
  const td = new TextDecoder();
  const lire = () => {
    const b = u8[i++];
    if (b < 0x80) return b;
    if (b >= 0xe0) return b - 256;
    if ((b & 0xf0) === 0x90) return tableau(b & 0x0f);
    if ((b & 0xf0) === 0x80) return dico(b & 0x0f);
    if ((b & 0xe0) === 0xa0) return texte(b & 0x1f);
    switch (b) {
      case 0xc0: return null;
      case 0xc2: return false;
      case 0xc3: return true;
      case 0xc4: { const n = u8[i]; i += 1 + n; return null; }
      case 0xc5: { const n = dv.getUint16(i); i += 2 + n; return null; }
      case 0xc6: { const n = dv.getUint32(i); i += 4 + n; return null; }
      case 0xca: { const v = dv.getFloat32(i); i += 4; return v; }
      case 0xcb: { const v = dv.getFloat64(i); i += 8; return v; }
      case 0xcc: return u8[i++];
      case 0xcd: { const v = dv.getUint16(i); i += 2; return v; }
      case 0xce: { const v = dv.getUint32(i); i += 4; return v; }
      case 0xcf: { const v = Number(dv.getBigUint64(i)); i += 8; return v; }
      case 0xd0: return dv.getInt8(i++);
      case 0xd1: { const v = dv.getInt16(i); i += 2; return v; }
      case 0xd2: { const v = dv.getInt32(i); i += 4; return v; }
      case 0xd3: { const v = Number(dv.getBigInt64(i)); i += 8; return v; }
      case 0xd9: return texte(u8[i++]);
      case 0xda: { const n = dv.getUint16(i); i += 2; return texte(n); }
      case 0xdb: { const n = dv.getUint32(i); i += 4; return texte(n); }
      case 0xdc: { const n = dv.getUint16(i); i += 2; return tableau(n); }
      case 0xdd: { const n = dv.getUint32(i); i += 4; return tableau(n); }
      case 0xde: { const n = dv.getUint16(i); i += 2; return dico(n); }
      default: throw new Error('msgpack : octet inconnu 0x' + b.toString(16));
    }
  };
  const tableau = n => { const a = []; for (let k = 0; k < n; k++) a.push(lire()); return a; };
  const dico = n => { const o = {}; for (let k = 0; k < n; k++) { const c = lire(); o[c] = lire(); } return o; };
  const texte = n => { const s = td.decode(u8.subarray(i, i + n)); i += n; return s; };
  const res = [];
  while (i < u8.length) res.push(lire());
  return res;
}

// --- Client ---------------------------------------------------------------------
export class ClientNT4 {
  /** hote : « localhost » ; abonnements : liste de sujets ; surValeur(sujet, valeur) */
  constructor(hote, abonnements, surValeur, surEtat = () => {}) {
    Object.assign(this, { hote, abonnements, surValeur, surEtat });
    this.sujets = new Map();      // id serveur → nom
    this.publies = new Map();     // nom → pubuid
    this.decalage = null;         // horloge serveur − horloge locale (µs)
    this.connecte = false;
    this.ouvrir();
  }
  maintenantUs() { return Math.round(performance.now() * 1000); }
  ouvrir() {
    const ws = new WebSocket(`ws://${this.hote}:5810/nt/labo-vr`,
      ['v4.1.networktables.first.wpi.edu', 'networktables.first.wpi.edu']);
    ws.binaryType = 'arraybuffer';
    this.ws = ws;
    ws.onopen = () => {
      this.connecte = true; this.surEtat(true);
      this.texte([{ method: 'subscribe', params: { topics: this.abonnements, subuid: 1, options: { periodic: 0.02 } } }]);
      this.publies.clear();   // les sujets seront ré-annoncés à la prochaine publication
      this.synchroniser();
      this.minuteur = setInterval(() => this.synchroniser(), 3000);
    };
    ws.onmessage = e => {
      if (typeof e.data === 'string') {
        for (const m of JSON.parse(e.data)) {
          if (m.method === 'announce') this.sujets.set(m.params.id, m.params.name);
          if (m.method === 'unannounce') this.sujets.delete(m.params.id);
        }
        return;
      }
      const vals = decoder(e.data);
      for (const [id, ts, , valeur] of vals.map(v => v)) {
        if (id === -1) {                // réponse de synchronisation : [−1, heure serveur, type, heure client]
          const rtt = this.maintenantUs() - valeur;
          this.decalage = ts + rtt / 2 - this.maintenantUs();
          continue;
        }
        const nom = this.sujets.get(id);
        if (nom) this.surValeur(nom, valeur);
      }
    };
    ws.onclose = () => {
      clearInterval(this.minuteur);
      if (this.connecte) this.surEtat(false);
      this.connecte = false; this.decalage = null; this.sujets.clear();
      setTimeout(() => this.ouvrir(), 2000);   // on réessaie : le code peut démarrer après la page
    };
    ws.onerror = () => {};
  }
  texte(msgs) { if (this.ws.readyState === 1) this.ws.send(JSON.stringify(msgs)); }
  synchroniser() { if (this.ws.readyState === 1) this.ws.send(encoder([[-1, 0, TYPES.int, this.maintenantUs()]])); }
  annoncer(nom, type = 'double') {
    const pubuid = this.publies.size + 1;
    this.publies.set(nom, pubuid);
    this.texte([{ method: 'publish', params: { name: nom, pubuid, type, properties: {} } }]);
    return pubuid;
  }
  /** Publie un tableau de double (ex. targetpose_cameraspace). */
  publierTableau(nom, valeurs) {
    if (!this.connecte || this.decalage === null) return;
    const ts = Math.max(1, Math.round(this.maintenantUs() + this.decalage));
    const id = this.publies.get(nom) ?? this.annoncer(nom, 'double[]');
    this.ws.send(encoder([[id, ts, TYPES['double[]'], valeurs.map(Number)]]));
  }
  /** Publie plusieurs double d'un coup : { '/limelight/tx': 3.2, … } */
  publier(valeurs) {
    if (!this.connecte || this.decalage === null) return;
    const ts = Math.max(1, Math.round(this.maintenantUs() + this.decalage));
    const msgs = [];
    for (const [nom, v] of Object.entries(valeurs)) {
      const id = this.publies.get(nom) ?? this.annoncer(nom);
      msgs.push([id, ts, TYPES.double, Number(v)]);
    }
    this.ws.send(encoder(msgs));
  }
}
