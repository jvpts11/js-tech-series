.asm 3
.arch jsc:x86
.start Corpus.StorageCorpus console

.class Corpus.StorageCorpus

.method static void Main() slots 19
    ldstr   ""
    ldsfld  Create.Present
    call    string.Concat(string, bool) -> string
    ldsfld  ComputerCraft.Present
    call    string.Concat(string, bool) -> string
    ldsfld  MeNetwork.Present
    call    string.Concat(string, bool) -> string
    ldsfld  RsNetwork.Present
    call    string.Concat(string, bool) -> string
    call    Console.PrintLine(string) -> void
    call    MeNetwork.Nearest() -> MeNetwork
    stloc   0
    ldloc   0
    ldnull
    ceq
    ldc.i4  0
    ceq
    brfalse L8
    ldloc   0
    ldstr   "minecraft:iron_ingot"
    call    MeNetwork.Count(string) -> long
    stloc   1
    ldloc   0
    ldstr   "minecraft:iron_ingot"
    ldc.i4  16
    call    MeNetwork.Insert(string, int) -> int
    stloc   2
    ldloc   0
    ldstr   "minecraft:iron_ingot"
    ldc.i4  8
    call    MeNetwork.Extract(string, int) -> int
    stloc   3
    ldstr   ""
    ldloc   1
    call    string.Concat(string, long) -> string
    ldloc   2
    call    string.Concat(string, int) -> string
    ldloc   3
    call    string.Concat(string, int) -> string
    ldloc   0
    ldfld   MeNetwork.Energy
    call    string.Concat(string, double) -> string
    call    Console.PrintLine(string) -> void
    ldloc   0
    call    MeNetwork.Items() -> List<MeStack>
    stloc   4
    ldc.i4  0
    stloc   5
L2: ldloc   5
    ldloc   4
    ldfld   List.Count
    bge     L4
    ldloc   4
    ldloc   5
    call    List.Get(int) -> MeStack
    stloc   6
    ldloc   6
    ldfld   MeStack.Item
    ldloc   6
    ldfld   MeStack.Amount
    call    string.Concat(string, long) -> string
    call    Console.PrintLine(string) -> void
L3: ldloc   5
    ldc.i4  1
    add
    stloc   5
    br      L2
L4: ldloc   0
    call    MeNetwork.CraftingCpus() -> List<MeCpu>
    stloc   7
    ldc.i4  0
    stloc   8
L5: ldloc   8
    ldloc   7
    ldfld   List.Count
    bge     L7
    ldloc   7
    ldloc   8
    call    List.Get(int) -> MeCpu
    stloc   9
    ldloc   9
    ldfld   MeCpu.Name
    ldloc   9
    ldfld   MeCpu.Busy
    call    string.Concat(string, bool) -> string
    ldloc   9
    ldfld   MeCpu.Bytes
    call    string.Concat(string, long) -> string
    call    Console.PrintLine(string) -> void
L6: ldloc   8
    ldc.i4  1
    add
    stloc   8
    br      L5
L7: ldloc   0
    ldstr   "minecraft:iron_block"
    ldc.i4  2
    call    MeNetwork.Craft(string, int) -> CraftJob
    stloc   10
    ldloc   10
    ldnull
    ceq
    ldc.i4  0
    ceq
    brfalse L8
    ldstr   ""
    ldloc   10
    ldfld   CraftJob.Id
    call    string.Concat(string, long) -> string
    ldloc   10
    ldfld   CraftJob.Item
    call    string.Concat(string, string) -> string
    ldloc   10
    ldfld   CraftJob.Amount
    call    string.Concat(string, long) -> string
    ldloc   10
    ldfld   CraftJob.Done
    call    string.Concat(string, bool) -> string
    ldloc   10
    ldfld   CraftJob.Brought
    call    string.Concat(string, long) -> string
    ldloc   10
    ldfld   CraftJob.Failure
    call    string.Concat(string, string) -> string
    call    Console.PrintLine(string) -> void
L8: call    RsNetwork.Nearest() -> RsNetwork
    stloc   11
    ldloc   11
    ldnull
    ceq
    ldc.i4  0
    ceq
    brfalse L13
    ldloc   11
    ldstr   "minecraft:gold_ingot"
    call    RsNetwork.Count(string) -> long
    stloc   12
    ldloc   11
    ldstr   "minecraft:gold_ingot"
    ldc.i4  4
    call    RsNetwork.Insert(string, int) -> int
    stloc   13
    ldloc   11
    ldstr   "minecraft:gold_ingot"
    ldc.i4  2
    call    RsNetwork.Extract(string, int) -> int
    stloc   14
    ldstr   ""
    ldloc   12
    call    string.Concat(string, long) -> string
    ldloc   13
    call    string.Concat(string, int) -> string
    ldloc   14
    call    string.Concat(string, int) -> string
    ldloc   11
    ldfld   RsNetwork.Energy
    call    string.Concat(string, double) -> string
    call    Console.PrintLine(string) -> void
    ldloc   11
    call    RsNetwork.Items() -> List<RsStack>
    stloc   15
    ldc.i4  0
    stloc   16
L10: ldloc   16
    ldloc   15
    ldfld   List.Count
    bge     L12
    ldloc   15
    ldloc   16
    call    List.Get(int) -> RsStack
    stloc   17
    ldloc   17
    ldfld   RsStack.Item
    ldloc   17
    ldfld   RsStack.Amount
    call    string.Concat(string, long) -> string
    call    Console.PrintLine(string) -> void
L11: ldloc   16
    ldc.i4  1
    add
    stloc   16
    br      L10
L12: ldloc   11
    ldstr   "minecraft:gold_block"
    ldc.i4  1
    call    RsNetwork.Craft(string, int) -> RsCraftJob
    stloc   18
    ldloc   18
    ldnull
    ceq
    ldc.i4  0
    ceq
    brfalse L13
    ldstr   ""
    ldloc   18
    ldfld   RsCraftJob.Id
    call    string.Concat(string, long) -> string
    ldloc   18
    ldfld   RsCraftJob.Item
    call    string.Concat(string, string) -> string
    ldloc   18
    ldfld   RsCraftJob.Amount
    call    string.Concat(string, long) -> string
    ldloc   18
    ldfld   RsCraftJob.Done
    call    string.Concat(string, bool) -> string
    ldloc   18
    ldfld   RsCraftJob.Brought
    call    string.Concat(string, long) -> string
    ldloc   18
    ldfld   RsCraftJob.Failure
    call    string.Concat(string, string) -> string
    call    Console.PrintLine(string) -> void
L13: ret
