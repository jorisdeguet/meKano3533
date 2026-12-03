#!/bin/bash
# Sert tout le dépôt en HTTPS pour que le navigateur du Quest permette WebXR (« Enter VR »).
# Repris de ~/develop/quest-vr/serve.sh (2026-11-28).
# Usage : labo-vr/serve-https.sh [port]     (8443 par défaut)
cd "$(dirname "$0")"
if [ ! -f cert.pem ] || [ ! -f key.pem ]; then
  openssl req -x509 -newkey rsa:2048 -nodes -keyout key.pem -out cert.pem -days 365 -subj "/CN=quest-dev" 2>/dev/null
fi
CERT="$PWD/cert.pem"; KEY="$PWD/key.pem"
cd ..   # racine du dépôt, pour que /labo-vr/... et /labo-vr/ftc/ marchent
PORT=${1:-8443}
echo
# Toutes les adresses du Mac (Wi-Fi, Ethernet du routeur…) : prendre celle du même réseau que le Quest.
for IP in $(ifconfig 2>/dev/null | awk '/inet / && $2 != "127.0.0.1" {print $2}'); do
  echo "  Dans le Quest :  https://$IP:$PORT/labo-vr/          (FRC)"
  echo "                   https://$IP:$PORT/labo-vr/ftc/      (FTC)"
done
echo "  Avertissement de certificat : Advanced -> Proceed.   Ctrl+C pour arrêter."
echo
exec python3 - "$PORT" "$CERT" "$KEY" <<'PY'
import http.server, ssl, sys
port, cert, key = int(sys.argv[1]), sys.argv[2], sys.argv[3]
import urllib.request
class Relais(http.server.SimpleHTTPRequestHandler):
    """Sert les fichiers, et relaie POST /echange vers le Control Hub simulé (127.0.0.1:8124) :
    le casque peut ainsi piloter le robot FTC avec le code Java, par le Wi-Fi."""
    def do_POST(self):
        if self.path != '/echange':
            self.send_error(404); return
        corps = self.rfile.read(int(self.headers.get('Content-Length', 0)))
        try:
            with urllib.request.urlopen(urllib.request.Request('http://127.0.0.1:8124/echange', data=corps, method='POST'), timeout=2) as r:
                rep = r.read()
        except Exception:
            self.send_error(502, 'Control Hub simulé éteint (lancer labo-vr/ftc/code-sim/lancer.sh)'); return
        self.send_response(200)
        self.send_header('Content-Type', 'text/plain; charset=utf-8')
        self.send_header('Content-Length', str(len(rep)))
        self.end_headers()
        self.wfile.write(rep)
    def log_message(self, *a):
        if 'echange' not in str(a): super().log_message(*a)
srv = http.server.ThreadingHTTPServer(('0.0.0.0', port), Relais)
ctx = ssl.SSLContext(ssl.PROTOCOL_TLS_SERVER); ctx.load_cert_chain(cert, key)
srv.socket = ctx.wrap_socket(srv.socket, server_side=True)
srv.serve_forever()
PY
