.asm 3
.arch jsc:x86
.start Telephone.Telephone console

.class Telephone.Telephone

.method static void Main() slots 8
    ldstr   "Telephone"
    ldc.i4  240
    ldc.i4  360
    newobj  Window(string, int, int)
    stloc   0
    ldloc   0
    call    Handset.Screen(Window) -> void
    ldstr   "may it: "
    ldstr   "location"
    call    Handset.Ask(string) -> int
    call    string.Concat(string, int) -> string
    call    Console.PrintLine(string) -> void
    ldsfld  Handset.X
    ldstr   " "
    call    string.Concat(int, string) -> string
    ldsfld  Handset.Y
    call    string.Concat(string, int) -> string
    ldstr   " "
    call    string.Concat(string, string) -> string
    ldsfld  Handset.Z
    call    string.Concat(string, int) -> string
    call    Console.PrintLine(string) -> void
    ldsfld  Handset.Dimension
    ldstr   " "
    call    string.Concat(string, string) -> string
    ldsfld  Handset.Biome
    call    string.Concat(string, string) -> string
    call    Console.PrintLine(string) -> void
    ldsfld  Handset.Model
    ldstr   " "
    call    string.Concat(string, string) -> string
    ldsfld  Handset.System
    call    string.Concat(string, string) -> string
    ldstr   " "
    call    string.Concat(string, string) -> string
    ldsfld  Handset.Owner
    call    string.Concat(string, string) -> string
    call    Console.PrintLine(string) -> void
    ldsfld  Handset.Battery
    ldstr   "% "
    call    string.Concat(int, string) -> string
    ldsfld  Handset.Width
    call    string.Concat(string, int) -> string
    ldstr   " by "
    call    string.Concat(string, string) -> string
    ldsfld  Handset.Height
    call    string.Concat(string, int) -> string
    call    Console.PrintLine(string) -> void
    ldsfld  Handset.Dark
    ldstr   " "
    call    string.Concat(bool, string) -> string
    ldsfld  Handset.Online
    call    string.Concat(string, bool) -> string
    ldstr   " "
    call    string.Concat(string, string) -> string
    ldsfld  Handset.Shown
    call    string.Concat(string, bool) -> string
    call    Console.PrintLine(string) -> void
    ldc.i4  32
    call    Handset.Veins(int) -> List<VeinInfo>
    stloc   1
    ldc.i4  0
    stloc   2
L1: ldloc   2
    ldloc   1
    ldfld   List.Count
    bge     L3
    ldloc   1
    ldloc   2
    call    List.Get(int) -> VeinInfo
    stloc   3
    ldloc   3
    ldfld   VeinInfo.Ore
    ldstr   " "
    call    string.Concat(string, string) -> string
    ldloc   3
    ldfld   VeinInfo.Distance
    call    string.Concat(string, int) -> string
    ldstr   " "
    call    string.Concat(string, string) -> string
    ldloc   3
    ldfld   VeinInfo.Direction
    call    string.Concat(string, string) -> string
    ldstr   " "
    call    string.Concat(string, string) -> string
    ldloc   3
    ldfld   VeinInfo.Strength
    call    string.Concat(string, int) -> string
    call    Console.PrintLine(string) -> void
L2: ldloc   2
    ldc.i4  1
    add
    stloc   2
    br      L1
L3: call    Handset.OpenCamera() -> bool
    brfalse L5
    ldsfld  Handset.CameraOpen
    ldc.i4  0
    ceq
    br      L6
L5: ldc.i4  0
L6: brfalse L4
    call    Handset.Photo() -> PhotoInfo
    stloc   4
    ldloc   4
    ldfld   PhotoInfo.Number
    ldstr   ": "
    call    string.Concat(int, string) -> string
    ldloc   4
    ldfld   PhotoInfo.Width
    call    string.Concat(string, int) -> string
    ldstr   " by "
    call    string.Concat(string, string) -> string
    ldloc   4
    ldfld   PhotoInfo.Height
    call    string.Concat(string, int) -> string
    call    Console.PrintLine(string) -> void
L4: ldstr   "Telephone"
    ldstr   "looked"
    call    Handset.Notify(string, string) -> bool
    pop
    ldstr   "last"
    ldstr   "now"
    call    Handset.Keep(string, string) -> bool
    brfalse L7
    ldstr   "last"
    call    Handset.Kept(string) -> string
    call    Console.PrintLine(string) -> void
L7: call    Handset.KeptKeys() -> List<string>
    stloc   5
    ldc.i4  0
    stloc   6
L8: ldloc   6
    ldloc   5
    ldfld   List.Count
    bge     L10
    ldloc   5
    ldloc   6
    call    List.Get(int) -> string
    stloc   7
    ldloc   7
    call    Handset.Forget(string) -> bool
    pop
L9: ldloc   6
    ldc.i4  1
    add
    stloc   6
    br      L8
L10: ldc.i4  0
    call    Handset.Background(bool) -> void
    call    Handset.Close() -> void
    ret
