.asm 3
.arch jsc:x86
.start Corpus.DrawnCorpus console

.class Corpus.DrawnCorpus
.field static Window window
.field static TextGrid grid
.field static Label status

.method static void Main() slots 4
    ldstr   "Drawn"
    ldc.i4  320
    ldc.i4  200
    newobj  Window(string, int, int)
    stsfld  Corpus.DrawnCorpus.window
    ldsfld  Corpus.DrawnCorpus.window
    dup
    ldfld   Window.OnResize
    ldnull
    ldfn    Corpus.DrawnCorpus.Fitted() -> void
    call    Delegate.Combine(Action, Action) -> Action
    stfld   Window.OnResize
    ldsfld  Corpus.DrawnCorpus.window
    ldnull
    ldfn    Corpus.DrawnCorpus.Pressed(int) -> void
    call    Window.OnKey(Action<int>) -> void
    ldsfld  Corpus.DrawnCorpus.window
    dup
    ldfld   Window.OnClose
    ldnull
    ldfn    Corpus.DrawnCorpus.Closed() -> void
    call    Delegate.Combine(Action, Action) -> Action
    stfld   Window.OnClose
    ldc.i4  40
    ldc.i4  12
    newobj  TextGrid(int, int)
    stsfld  Corpus.DrawnCorpus.grid
    ldsfld  Corpus.DrawnCorpus.grid
    dup
    ldfld   TextGrid.OnClick
    ldnull
    ldfn    Corpus.DrawnCorpus.Touched() -> void
    call    Delegate.Combine(Action, Action) -> Action
    stfld   TextGrid.OnClick
    ldsfld  Corpus.DrawnCorpus.grid
    ldc.i4  0
    call    TextGrid.Clear(int) -> void
    ldsfld  Corpus.DrawnCorpus.grid
    ldc.i4  0
    ldc.i4  0
    ldc.i4  40
    ldc.i4  1
    ldc.i4  170
    call    TextGrid.Fill(int, int, int, int, int) -> void
    ldsfld  Corpus.DrawnCorpus.grid
    ldc.i4  1
    ldc.i4  0
    ldstr   "SCORE"
    ldc.i4  16777215
    ldc.i4  170
    call    TextGrid.Put(int, int, string, int, int) -> void
    ldsfld  Corpus.DrawnCorpus.grid
    ldc.i4  1
    ldc.i4  2
    ldstr   "ready"
    ldc.i4  5635925
    call    TextGrid.Put(int, int, string, int) -> void
    ldsfld  Corpus.DrawnCorpus.grid
    ldc.i4  1
    call    TextGrid.Scroll(int) -> void
    ldsfld  Corpus.DrawnCorpus.grid
    call    TextGrid.Present() -> void
    ldc.i4  64
    ldc.i4  32
    newobj  Canvas(int, int)
    stloc   0
    ldloc   0
    ldc.i4  1
    stfld   Canvas.Monospaced
    ldstr   "notes"
    newobj  TextArea(string)
    stloc   1
    ldloc   1
    ldc.i4  1
    stfld   TextArea.Monospaced
    newobj  LogView()
    stloc   2
    ldloc   2
    ldc.i4  1
    stfld   LogView.Monospaced
    ldstr   "ready"
    newobj  Label(string)
    stsfld  Corpus.DrawnCorpus.status
    ldsfld  Corpus.DrawnCorpus.status
    ldc.i4  1
    stfld   Label.Monospaced
    newobj  Column()
    stloc   3
    ldloc   3
    ldsfld  Corpus.DrawnCorpus.grid
    call    Column.Add(Widget) -> void
    ldloc   3
    ldloc   0
    call    Column.Add(Widget) -> void
    ldloc   3
    ldloc   1
    call    Column.Add(Widget) -> void
    ldloc   3
    ldloc   2
    call    Column.Add(Widget) -> void
    ldloc   3
    ldsfld  Corpus.DrawnCorpus.status
    call    Column.Add(Widget) -> void
    ldsfld  Corpus.DrawnCorpus.window
    ldloc   3
    stfld   Window.Content
    ldsfld  Corpus.DrawnCorpus.window
    call    Window.Show() -> void
    ret

.method static void Fitted() slots 0
    ldsfld  Corpus.DrawnCorpus.status
    ldsfld  Corpus.DrawnCorpus.window
    ldfld   Window.RoomWidth
    ldstr   " by "
    call    string.Concat(int, string) -> string
    ldsfld  Corpus.DrawnCorpus.window
    ldfld   Window.RoomHeight
    call    string.Concat(string, int) -> string
    ldstr   ", "
    call    string.Concat(string, string) -> string
    ldsfld  Corpus.DrawnCorpus.grid
    ldfld   TextGrid.Columns
    call    string.Concat(string, int) -> string
    ldstr   " by "
    call    string.Concat(string, string) -> string
    ldsfld  Corpus.DrawnCorpus.grid
    ldfld   TextGrid.Rows
    call    string.Concat(string, int) -> string
    stfld   Label.Text
    ret

.method static void Pressed(int) slots 1
    ldsfld  Corpus.DrawnCorpus.status
    ldsfld  Corpus.DrawnCorpus.window
    ldloc   0
    call    Window.IsDown(int) -> bool
    brfalse L1
    ldstr   "held"
    br      L2
L1: ldstr   "pressed"
L2: stfld   Label.Text
    ret

.method static void Touched() slots 0
    ldsfld  Corpus.DrawnCorpus.grid
    ldsfld  Corpus.DrawnCorpus.grid
    ldfld   TextGrid.ClickX
    ldsfld  Corpus.DrawnCorpus.grid
    ldfld   TextGrid.ClickY
    ldstr   "*"
    ldc.i4  16777045
    call    TextGrid.Put(int, int, string, int) -> void
    ldsfld  Corpus.DrawnCorpus.grid
    call    TextGrid.Present() -> void
    ret

.method static void Closed() slots 0
    ldc.i4  0
    call    Program.Exit(int) -> void
    ret
