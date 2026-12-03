import ntcore, time
inst = ntcore.NetworkTableInstance.getDefault()
inst.startClient4("claude-suivi")
inst.setServer("127.0.0.1", 15810)  # via le tunnel SSH (voir MANUEL_MAC.md)
sub = ntcore.MultiSubscriber(inst, ["/"])
time.sleep(2)
def g(n):
    v = inst.getEntry(n).getValue(); return v.value() if v.isValid() else None
dernier = None
fin = time.time() + 120
while time.time() < fin:
    cw = g("/FMSInfo/FMSControlData") or 0
    etat = ("ACTIVÉ" if cw & 1 else "désactivé") + (" ESTOP" if cw & 8 else "") + ("" if cw & 32 else " pas-de-DS")
    b = g("/SmartDashboard/Test/Boutons appuyés")
    sorties = []
    for i,nom in enumerate(["1 propulsion arrière gauche","2 propulsion arrière droite","3 propulsion avant droite","4 propulsion avant gauche","5 orientation arrière gauche","6 orientation arrière droite","7 orientation avant droite","8 orientation avant gauche"],1):
        s = g(f"/SmartDashboard/Test/{nom}/Sortie") or 0
        if abs(s) > 0.01: sorties.append(f"M{i}={s:+.2f} {g(f'/SmartDashboard/Test/{nom}/Vitesse tr/min') or 0:.0f}tr/min")
    ligne = f"{etat} | boutons=[{b}] | {' '.join(sorties) or 'moteurs à 0'}"
    if ligne != dernier:
        print(time.strftime("%H:%M:%S"), ligne, flush=True); dernier = ligne
    time.sleep(0.2)
