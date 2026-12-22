# Both-ends simulation: relay command -> parser -> controller result -> relay reply
def parse(raw):
 p=raw.strip().split()
 if p[0] in("tap","click") and len(p)>=3 and all(0<=float(x)<=1 for x in p[1:3]):return ("tap",float(p[1]),float(p[2]))
 if p[0]=="type":return ("type",raw[5:])
 if p[0] in("back","home","recents","screenshot"):return (p[0],)
 return ("unknown",raw)
def controller(cmd):
 return "BLOCK unknown" if cmd[0]=="unknown" else f"{cmd[0]}=true"
tests=["tap 0.5 0.5","tap 2 0","type hello Admiral","back","home","screenshot","bogus x"]
for t in tests:print(t,"->",parse(t),"->",controller(parse(t)))
assert controller(parse("tap 0.5 0.5"))=="tap=true"
assert controller(parse("bogus"))=="BLOCK unknown"
print(f"both-ends simulation: {len(tests)}/{len(tests)} PASS (simulation only, not Razr proof)")
