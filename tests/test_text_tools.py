# Mirror tests for deterministic transforms (Kotlin logic replicated for CI without emulator)
import re
def clean(s):
 t=re.sub(r"\s+"," ",s.strip());t=re.sub(r"\s+([,.!?;:])",r"\1",t)
 if t:t=t[0].upper()+t[1:]
 if t and t[-1] not in ".!?":t+="."
 return t
assert clean("  hello   world ")== "Hello world."
assert clean("wait , what ?")=="Wait, what?"
print("text tools mirror: 2/2 PASS")
