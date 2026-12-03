.asm 3
.arch jsc:x86
.start Corpus.CreateCorpus console

.class Corpus.CreateCorpus

.method static void Main() slots 8
    ldstr   "North lift"
    call    Rotation.Named(string) -> Rotation
    stloc   0
    ldloc   0
    ldnull
    ceq
    ldc.i4  0
    ceq
    brfalse L2
    ldloc   0
    ldc.i4  64
    ldc.i4  2048
    conv.i8
    call    Rotation.Drive(int, long) -> Rotation
    call    Rotation.Read() -> Rotation
    pop
    ldloc   0
    ldfld   Rotation.Name
    ldloc   0
    ldfld   Rotation.Speed
    call    Convert.ToString(object) -> string
    call    string.Concat(string, string) -> string
    call    Console.PrintLine(string) -> void
    ldloc   0
    ldfld   Rotation.Stress
    call    Convert.ToString(object) -> string
    ldstr   "/"
    call    string.Concat(string, string) -> string
    ldloc   0
    ldfld   Rotation.Capacity
    call    Convert.ToString(object) -> string
    call    string.Concat(string, string) -> string
    call    Console.PrintLine(string) -> void
    ldloc   0
    ldfld   Rotation.Overstressed
    brfalse L2
    ldstr   "overstressed"
    call    Console.PrintLine(string) -> void
L2: ldstr   "South lift"
    call    Rotation.Named(string) -> Rotation
    stloc   1
    ldstr   "Mill"
    call    Scanner.Named(string) -> Scanner
    stloc   2
    ldloc   2
    ldnull
    ceq
    ldc.i4  0
    ceq
    brfalse L4
    ldloc   1
    ldnull
    ceq
    br      L5
L4: ldc.i4  0
L5: brfalse L6
    ldloc   2
    ldfld   Scanner.Name
    ldloc   2
    ldfld   Scanner.Blocks
    call    Convert.ToString(object) -> string
    call    string.Concat(string, string) -> string
    ldloc   2
    ldfld   Scanner.Speed
    call    Convert.ToString(object) -> string
    call    string.Concat(string, string) -> string
    call    Console.PrintLine(string) -> void
    ldloc   2
    ldfld   Scanner.Stress
    call    Convert.ToString(object) -> string
    ldstr   "/"
    call    string.Concat(string, string) -> string
    ldloc   2
    ldfld   Scanner.Capacity
    call    Convert.ToString(object) -> string
    call    string.Concat(string, string) -> string
    call    Console.PrintLine(string) -> void
    ldloc   2
    ldfld   Scanner.Overstressed
    brfalse L6
    ldstr   "overstressed"
    call    Console.PrintLine(string) -> void
L6: ldstr   "Press line"
    call    Scanner.Named(string) -> Scanner
    stloc   3
    ldstr   "Ore Express"
    call    Train.Named(string) -> Train
    stloc   4
    ldloc   4
    ldnull
    ceq
    ldc.i4  0
    ceq
    brfalse L8
    ldloc   3
    ldnull
    ceq
    br      L9
L8: ldc.i4  0
L9: brfalse L15
    ldloc   4
    call    Train.Hold() -> Train
    call    Train.Release() -> Train
    pop
    ldloc   4
    ldfld   Train.AtPlatform
    brfalse L13
    ldloc   4
    ldfld   Train.Held
    ldc.i4  0
    ceq
    br      L14
L13: ldc.i4  0
L14: brfalse L11
    ldloc   4
    call    Train.Send() -> bool
    br      L12
L11: ldc.i4  0
L12: brfalse L10
    ldloc   4
    ldfld   Train.Name
    ldloc   4
    ldfld   Train.Eta
    call    Convert.ToString(object) -> string
    call    string.Concat(string, string) -> string
    ldloc   4
    ldfld   Train.Carriages
    call    Convert.ToString(object) -> string
    call    string.Concat(string, string) -> string
    call    Console.PrintLine(string) -> void
L10: ldloc   4
    ldc.i4  2
    ldstr   "Smeltery"
    call    Train.Destination(int, string) -> bool
    brfalse L15
    ldstr   "rerouted"
    call    Console.PrintLine(string) -> void
L15: ldstr   "Coal Runner"
    call    Train.Named(string) -> Train
    stloc   5
    ldstr   "Depot uplink"
    call    Uplink.Named(string) -> Uplink
    stloc   6
    ldloc   6
    ldnull
    ceq
    ldc.i4  0
    ceq
    brfalse L17
    ldloc   5
    ldnull
    ceq
    br      L18
L17: ldc.i4  0
L18: brfalse L19
    ldloc   6
    ldc.i4  64
    conv.i8
    call    Uplink.Keep(long) -> Uplink
    pop
    ldloc   6
    ldstr   "minecraft:copper_ingot"
    ldc.i4  64
    conv.i8
    call    Uplink.Order(string, long) -> bool
    brfalse L19
    ldloc   6
    ldfld   Uplink.Name
    ldloc   6
    ldstr   "minecraft:copper_ingot"
    call    Uplink.Stock(string) -> long
    call    Convert.ToString(object) -> string
    call    string.Concat(string, string) -> string
    call    Console.PrintLine(string) -> void
L19: ldstr   "Yard uplink"
    call    Uplink.Named(string) -> Uplink
    stloc   7
    ldloc   7
    ldnull
    ceq
    ldc.i4  0
    ceq
    brfalse L20
    ldloc   7
    ldfld   Uplink.Name
    call    Console.PrintLine(string) -> void
L20: ret
