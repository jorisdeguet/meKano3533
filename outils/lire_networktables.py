import ntcore, time
inst = ntcore.NetworkTableInstance.getDefault()
inst.startClient4("claude-lecture")
inst.setServer("10.35.33.2")
sub = ntcore.MultiSubscriber(inst, ["/"])
for _ in range(75):
    if inst.isConnected(): break
    time.sleep(0.2)
time.sleep(8)
print("connecté:", inst.isConnected())
for t in sorted(inst.getTopics(), key=lambda t: t.getName()):
    n = t.getName()
    if n.startswith("/FMSInfo") or "/.schema" in n: continue
    v = inst.getEntry(n).getValue()
    val = v.value() if v.isValid() else None
    if isinstance(val, (list, tuple)) and len(val) > 6: val = f"[{len(val)} valeurs]"
    print(f"{n} = {val}")
inst.stopClient()
