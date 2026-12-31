.asm 3
.arch jsc:x86
.start Corpus.GlassCorpus console

.class Corpus.GlassCorpus
.field static double[] cells

.method static void Main() slots 4
    ldc.i4  0
    stsfld  Console.CursorVisible
    ldsfld  ConsoleColor.White
    stsfld  Console.ForegroundColor
    ldsfld  ConsoleColor.Black
    stsfld  Console.BackgroundColor
    ldc.i4  0
    ldsfld  ConsoleColor.DarkBlue
    call    Corpus.GlassCorpus.Dot(int, string) -> void
    ldc.i4  1
    ldsfld  ConsoleColor.DarkGreen
    call    Corpus.GlassCorpus.Dot(int, string) -> void
    ldc.i4  2
    ldsfld  ConsoleColor.DarkCyan
    call    Corpus.GlassCorpus.Dot(int, string) -> void
    ldc.i4  3
    ldsfld  ConsoleColor.DarkRed
    call    Corpus.GlassCorpus.Dot(int, string) -> void
    ldc.i4  4
    ldsfld  ConsoleColor.DarkMagenta
    call    Corpus.GlassCorpus.Dot(int, string) -> void
    ldc.i4  5
    ldsfld  ConsoleColor.DarkYellow
    call    Corpus.GlassCorpus.Dot(int, string) -> void
    ldc.i4  6
    ldsfld  ConsoleColor.Gray
    call    Corpus.GlassCorpus.Dot(int, string) -> void
    ldc.i4  7
    ldsfld  ConsoleColor.DarkGray
    call    Corpus.GlassCorpus.Dot(int, string) -> void
    ldc.i4  8
    ldsfld  ConsoleColor.Blue
    call    Corpus.GlassCorpus.Dot(int, string) -> void
    ldc.i4  9
    ldsfld  ConsoleColor.Green
    call    Corpus.GlassCorpus.Dot(int, string) -> void
    ldc.i4  10
    ldsfld  ConsoleColor.Cyan
    call    Corpus.GlassCorpus.Dot(int, string) -> void
    ldc.i4  11
    ldsfld  ConsoleColor.Red
    call    Corpus.GlassCorpus.Dot(int, string) -> void
    ldc.i4  12
    ldsfld  ConsoleColor.Magenta
    call    Corpus.GlassCorpus.Dot(int, string) -> void
    ldc.i4  13
    ldsfld  ConsoleColor.Yellow
    call    Corpus.GlassCorpus.Dot(int, string) -> void
    ldc.i4  1
    ldc.i4  1
    call    Console.GotoXY(int, int) -> void
    ldc.i4  14
    call    Console.TextColor(int) -> void
    ldc.i4  1
    call    Console.TextBackground(int) -> void
    ldstr   ""
    ldsfld  Console.CursorLeft
    call    string.Concat(string, int) -> string
    ldstr   ","
    call    string.Concat(string, string) -> string
    ldsfld  Console.CursorTop
    call    string.Concat(string, int) -> string
    call    Console.PrintLine(string) -> void
    call    Console.ResetColor() -> void
    ldsfld  Console.KeyAvailable
    brtrue  L2
    call    Console.HasKey() -> bool
    br      L3
L2: ldc.i4  1
L3: brfalse L1
    ldstr   ""
    call    Console.ReadKey() -> int
    call    string.Concat(string, int) -> string
    call    Console.PrintLine(string) -> void
L1: call    Console.Clear() -> void
    ldc.i4  2
    ldc.i4  3
    call    Console.GotoXY(int, int) -> void
    ldc.i4  10
    call    Console.TextColor(int) -> void
    ldc.i4  0
    call    Console.TextBackground(int) -> void
    call    Console.HasKey() -> bool
    brfalse L4
    ldstr   ""
    call    Console.ReadKey() -> int
    call    string.Concat(string, int) -> string
    call    Console.PrintLine(string) -> void
L4: ldsfld  Math.PI
    ldc.r8  4.0
    div
    stloc   0
    ldloc   0
    call    Math.Sin(double) -> double
    ldloc   0
    call    Math.Cos(double) -> double
    add
    ldloc   0
    call    Math.Tan(double) -> double
    add
    ldc.r8  0.5
    call    Math.Asin(double) -> double
    add
    ldc.r8  0.5
    call    Math.Acos(double) -> double
    add
    ldc.r8  1.0
    call    Math.Atan(double) -> double
    add
    ldc.r8  1.0
    ldc.r8  2.0
    call    Math.Atan2(double, double) -> double
    add
    ldc.r8  1.0
    call    Math.Exp(double) -> double
    add
    ldc.r8  2.0
    call    Math.Log(double) -> double
    add
    ldc.r8  100.0
    call    Math.Log10(double) -> double
    add
    stloc   1
    ldloc   0
    call    Math.Sin(double) -> double
    ldloc   0
    call    Math.Cos(double) -> double
    add
    ldloc   0
    call    Math.Tan(double) -> double
    add
    ldc.r8  0.5
    call    Math.Asin(double) -> double
    add
    ldc.r8  0.5
    call    Math.Acos(double) -> double
    add
    ldc.r8  1.0
    call    Math.Atan(double) -> double
    add
    ldc.r8  1.0
    ldc.r8  2.0
    call    Math.Atan2(double, double) -> double
    add
    ldc.r8  1.0
    call    Math.Exp(double) -> double
    add
    ldc.r8  2.0
    call    Math.Log(double) -> double
    add
    ldc.r8  100.0
    call    Math.Log10(double) -> double
    add
    ldc.r8  1.5
    call    Math.Ceil(double) -> double
    add
    stloc   2
    ldstr   ""
    ldloc   1
    call    string.Concat(string, double) -> string
    ldstr   " "
    call    string.Concat(string, string) -> string
    ldloc   2
    call    string.Concat(string, double) -> string
    call    Console.PrintLine(string) -> void
    ldsfld  Gpu.Available
    brfalse L5
    ldsfld  Gpu.Name
    ldstr   " "
    call    string.Concat(string, string) -> string
    ldsfld  Gpu.Api
    call    string.Concat(string, string) -> string
    ldstr   " "
    call    string.Concat(string, string) -> string
    ldsfld  Gpu.Cores
    call    string.Concat(string, int) -> string
    call    Console.PrintLine(string) -> void
    ldsfld  Corpus.GlassCorpus.cells
    ldlen
    ldnull
    ldfn    Corpus.GlassCorpus.Fill(int) -> void
    call    Gpu.Run(int, Action<int>) -> void
    ldsfld  Corpus.GlassCorpus.cells
    ldlen
    ldnull
    ldfn    Corpus.GlassCorpus.Fill(int) -> void
    call    Gpu.Start(int, Action<int>) -> Thread
    stloc   3
    ldloc   3
    call    Thread.Join() -> void
L5: ldc.i4  1
    stsfld  Console.CursorVisible
    ret

.method static void Dot(int, string) slots 2
    ldloc   0
    ldsfld  Console.WindowWidth
    rem
    conv.i4
    ldsfld  Console.WindowHeight
    ldc.i4  1
    sub
    call    Console.SetCursorPosition(int, int) -> void
    ldloc   1
    stsfld  Console.ForegroundColor
    ldstr   "#"
    call    Console.Print(string) -> void
    ret

.method static void Fill(int) slots 3
    ldsfld  Corpus.GlassCorpus.cells
    stloc   1
    ldloc   0
    stloc   2
    ldloc   1
    ldloc   2
    ldloc   0
    conv.r8
    ldc.r8  0.1
    mul
    call    Math.Sin(double) -> double
    stelem
    ret

.method static void .cctor() slots 0
    ldc.i4  64
    newarr  double
    stsfld  Corpus.GlassCorpus.cells
    ret
