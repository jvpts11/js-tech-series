.asm 3
.arch jsc:x86
.start Corpus.AiCorpus console

.class Corpus.AiCorpus

.method static void Main() slots 5
    ldstr   "minecraft:diamond"
    ldc.i4  64
    conv.i8
    ldstr   "C:/data/diamonds.ds"
    call    Operations.Sample(string, long, string) -> AskResult
    stloc   0
    ldstr   "forge"
    ldstr   "C:/data/diamonds.ds"
    call    Operations.Train(string, string) -> AskResult
    stloc   1
    ldstr   "minecraft:diamond"
    ldc.i4  16
    conv.i8
    call    Operations.Infer(string, long) -> AskResult
    stloc   2
    ldstr   "forge"
    ldstr   "ai-1"
    call    Operations.Load(string, string) -> AskResult
    stloc   3
    ldstr   "forge"
    ldstr   "ai-1"
    call    Operations.Unload(string, string) -> AskResult
    stloc   4
    ldstr   ""
    ldloc   0
    ldfld   AskResult.Ok
    call    string.Concat(string, bool) -> string
    ldloc   1
    ldfld   AskResult.Ok
    call    string.Concat(string, bool) -> string
    ldloc   2
    ldfld   AskResult.Ok
    call    string.Concat(string, bool) -> string
    ldloc   3
    ldfld   AskResult.Ok
    call    string.Concat(string, bool) -> string
    ldloc   4
    ldfld   AskResult.Ok
    call    string.Concat(string, bool) -> string
    call    Console.PrintLine(string) -> void
    ldloc   0
    ldfld   AskResult.Id
    ldloc   1
    ldfld   AskResult.Message
    call    string.Concat(string, string) -> string
    ldloc   2
    ldfld   AskResult.Id
    call    string.Concat(string, string) -> string
    ldloc   3
    ldfld   AskResult.Message
    call    string.Concat(string, string) -> string
    ldloc   4
    ldfld   AskResult.Id
    call    string.Concat(string, string) -> string
    call    Console.PrintLine(string) -> void
    ret
