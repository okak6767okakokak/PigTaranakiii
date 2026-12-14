import math, random, wave, struct
from pathlib import Path
random.seed(18)
p=Path("app/src/main/res/raw/oink.wav")
p.parent.mkdir(parents=True,exist_ok=True)
rate=22050
phase=0
noise=0
out=bytearray()
for i in range(int(rate*1.35)):
 t=i/rate
 local=t if t<.58 else t-.69
 duration=.49 if t<.58 else .56
 env=max(0,min(1,local/.07,(duration-local)/.12))
 f=105+42*math.sin(5.5*local)+12*math.sin(39*local)
 phase+=2*math.pi*f/rate
 noise=.65*noise+.35*random.uniform(-1,1)
 v=env*(.32*math.sin(phase)+.17*math.sin(phase*2)+.09*math.sin(phase*3)+.05*math.sin(phase*5)+.28*noise)
 out.extend(struct.pack("<h",int(max(-1,min(1,v))*30000)))
with wave.open(str(p),"wb") as w:
 w.setnchannels(1);w.setsampwidth(2);w.setframerate(rate);w.writeframes(out)
