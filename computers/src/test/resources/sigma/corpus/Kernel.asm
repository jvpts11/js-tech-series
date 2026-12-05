.asm 4
.arch jsc:x86
.start Corpus.KernelCorpus system

.class Corpus.KernelCorpus : KernelBase
.source Kernel.sgs

.method void OnBoot() slots 2
.line 9
    call    Hardware.DiskLabel() -> string
    call    Hardware.NetName() -> string
    call    string.Concat(string, string) -> string
    call    Hardware.MemoryKb() -> long
    call    string.Concat(string, long) -> string
    call    Hardware.DiskMb() -> long
    call    string.Concat(string, long) -> string
    call    Console.PrintLine(string) -> void
.line 10
    ldc.i4  96
    ldc.i4  100
    call    Hardware.In(int) -> int
    call    Hardware.Out(int, int) -> void
.line 11
    ldc.i4  97
    call    Hardware.TtyPush(char) -> void
.line 12
    ldstr   "C:\\shell.asm"
    call    Hardware.Spawn(string) -> int
    stloc   0
.line 13
    ldloc   0
    call    Hardware.Focus(int) -> void
.line 14
    ldc.i4  0
    stloc   1
L1: ldloc   1
    call    Hardware.TaskCount() -> int
    clt
    brfalse L3
.line 15
    ldstr   ""
    ldloc   1
    call    Hardware.TaskPid(int) -> int
    call    string.Concat(string, int) -> string
    call    Console.PrintLine(string) -> void
.line 14
L2: ldloc   1
    dup
    ldc.i4  1
    add
    stloc   1
    pop
    br      L1
.line 17
L3: ldstr   ""
    ldc.i4  1
    ldc.i4  2
    ldc.i4  3
    ldc.i4  4
    call    Hardware.Syscall(int, int, int, int) -> int
    call    string.Concat(string, int) -> string
    call    Console.PrintLine(string) -> void
.line 18
    call    Corpus.KernelCorpus.Texts() -> void
.line 19
    ldc.i4  100
    call    Hardware.BootProgress(int) -> void
    call    Hardware.BootDone() -> void
    ret

.method int OnSlice(int) slots 1
.line 23
    ldloc   0
    ret

.method void OnKey() slots 0
    ret

.method int OnSyscall(int, int, int, int) slots 4
.line 30
    ldloc   0
    ldloc   1
    add
    ldloc   2
    add
    ldloc   3
    add
    ret

.method static void Texts() slots 8
.line 34
    ldstr   "lamp"
    call    Memory.PutText(string) -> char*
    stloc   0
.line 35
    ldc.i4  64
    conv.i8
    call    Memory.Alloc(long) -> void*
    stloc   1
.line 36
    ldloc   1
    ldstr   "oil "
    ldc.i4  64
    conv.i8
    call    Memory.CopyText(char*, string, long) -> void
.line 37
    ldloc   1
    ldloc   0
    call    Memory.TextJoin(char*, char*) -> char*
    stloc   1
.line 38
    ldc.i4  64
    conv.i8
    call    Memory.Alloc(long) -> void*
    stloc   2
.line 39
    ldloc   2
    ldloc   1
    call    Memory.TextCopy(char*, char*) -> char*
    stloc   2
.line 40
    ldloc   2
    ldloc   0
    ldc.i4  2
    call    Memory.TextCopyN(char*, char*, int) -> char*
    stloc   2
.line 41
    ldloc   1
    ldloc   0
    call    Memory.TextFind(char*, char*) -> char*
    stloc   3
.line 42
    ldloc   2
    ldstr   "wick"
    call    Memory.WriteText(char*, string) -> int
    stloc   4
.line 43
    ldloc   3
    call    Memory.ReadText(char*) -> string
    ldloc   1
    call    Memory.TextLength(char*) -> int
    call    string.Concat(string, int) -> string
    ldloc   4
    call    string.Concat(string, int) -> string
    call    Console.PrintLine(string) -> void
.line 44
    ldstr   "notes.txt"
    ldstr   "r"
    call    File.Open(string, string) -> FILE
    stloc   5
.line 45
    ldloc   5
    ldnull
    ceq
    ldc.i4  0
    ceq
    brfalse L2
    ldloc   2
    ldc.i4  64
    ldloc   5
    call    Memory.ReadLineInto(char*, int, FILE) -> char*
    conv.i8
    ldc.i8  0
    ceq
    ldc.i4  0
    ceq
    br      L3
L2: ldc.i4  0
L3: brfalse L1
.line 46
    ldloc   2
    call    Memory.ReadText(char*) -> string
    call    Console.PrintLine(string) -> void
.line 48
L1: ldc.i4  256
    conv.i8
    call    Memory.Alloc(long) -> void*
    stloc   6
.line 49
    ldloc   6
    ldc.i4  4
    ldc.i4  40
    ldc.i4  0
    ldc.i4  32
    ldc.i4  32
    ldc.i4  8
    call    Network.Stock() -> List<StockInfo>
    call    Memory.PutStock(void*, int, int, int, int, int, int, List<StockInfo>) -> int
    stloc   7
.line 50
    ldstr   ""
    ldloc   7
    call    string.Concat(string, int) -> string
    call    Console.PrintLine(string) -> void
    ret

.class Exception
.field string Message
.field string File
.field int Line
.field string[] Trace
.field Exception Inner

.method void .ctor() slots 0
    ret

.method void .ctor(string) slots 1
    ldthis
    ldloc   0
    stfld   Message
    ret

.method void .ctor(string, Exception) slots 2
    ldthis
    ldloc   0
    stfld   Message
    ldthis
    ldloc   1
    stfld   Inner
    ret

.class NullReferenceException : Exception

.method void .ctor() slots 0
    ldthis
    call    Exception..ctor() -> void
    ret

.method void .ctor(string) slots 1
    ldthis
    ldloc   0
    call    Exception..ctor(string) -> void
    ret

.method void .ctor(string, Exception) slots 2
    ldthis
    ldloc   0
    ldloc   1
    call    Exception..ctor(string, Exception) -> void
    ret

.class InvalidOperationException : Exception

.method void .ctor() slots 0
    ldthis
    call    Exception..ctor() -> void
    ret

.method void .ctor(string) slots 1
    ldthis
    ldloc   0
    call    Exception..ctor(string) -> void
    ret

.method void .ctor(string, Exception) slots 2
    ldthis
    ldloc   0
    ldloc   1
    call    Exception..ctor(string, Exception) -> void
    ret

.class ObjectDisposedException : InvalidOperationException

.method void .ctor() slots 0
    ldthis
    call    InvalidOperationException..ctor() -> void
    ret

.method void .ctor(string) slots 1
    ldthis
    ldloc   0
    call    InvalidOperationException..ctor(string) -> void
    ret

.method void .ctor(string, Exception) slots 2
    ldthis
    ldloc   0
    ldloc   1
    call    InvalidOperationException..ctor(string, Exception) -> void
    ret

.class DivideByZeroException : Exception

.method void .ctor() slots 0
    ldthis
    call    Exception..ctor() -> void
    ret

.method void .ctor(string) slots 1
    ldthis
    ldloc   0
    call    Exception..ctor(string) -> void
    ret

.method void .ctor(string, Exception) slots 2
    ldthis
    ldloc   0
    ldloc   1
    call    Exception..ctor(string, Exception) -> void
    ret

.class IndexOutOfRangeException : Exception

.method void .ctor() slots 0
    ldthis
    call    Exception..ctor() -> void
    ret

.method void .ctor(string) slots 1
    ldthis
    ldloc   0
    call    Exception..ctor(string) -> void
    ret

.method void .ctor(string, Exception) slots 2
    ldthis
    ldloc   0
    ldloc   1
    call    Exception..ctor(string, Exception) -> void
    ret

.class ArgumentException : Exception

.method void .ctor() slots 0
    ldthis
    call    Exception..ctor() -> void
    ret

.method void .ctor(string) slots 1
    ldthis
    ldloc   0
    call    Exception..ctor(string) -> void
    ret

.method void .ctor(string, Exception) slots 2
    ldthis
    ldloc   0
    ldloc   1
    call    Exception..ctor(string, Exception) -> void
    ret

.class ArgumentOutOfRangeException : ArgumentException

.method void .ctor() slots 0
    ldthis
    call    ArgumentException..ctor() -> void
    ret

.method void .ctor(string) slots 1
    ldthis
    ldloc   0
    call    ArgumentException..ctor(string) -> void
    ret

.method void .ctor(string, Exception) slots 2
    ldthis
    ldloc   0
    ldloc   1
    call    ArgumentException..ctor(string, Exception) -> void
    ret

.class FormatException : Exception

.method void .ctor() slots 0
    ldthis
    call    Exception..ctor() -> void
    ret

.method void .ctor(string) slots 1
    ldthis
    ldloc   0
    call    Exception..ctor(string) -> void
    ret

.method void .ctor(string, Exception) slots 2
    ldthis
    ldloc   0
    ldloc   1
    call    Exception..ctor(string, Exception) -> void
    ret

.class IOException : Exception

.method void .ctor() slots 0
    ldthis
    call    Exception..ctor() -> void
    ret

.method void .ctor(string) slots 1
    ldthis
    ldloc   0
    call    Exception..ctor(string) -> void
    ret

.method void .ctor(string, Exception) slots 2
    ldthis
    ldloc   0
    ldloc   1
    call    Exception..ctor(string, Exception) -> void
    ret

.class FileNotFoundException : IOException

.method void .ctor() slots 0
    ldthis
    call    IOException..ctor() -> void
    ret

.method void .ctor(string) slots 1
    ldthis
    ldloc   0
    call    IOException..ctor(string) -> void
    ret

.method void .ctor(string, Exception) slots 2
    ldthis
    ldloc   0
    ldloc   1
    call    IOException..ctor(string, Exception) -> void
    ret

.class NetworkException : Exception

.method void .ctor() slots 0
    ldthis
    call    Exception..ctor() -> void
    ret

.method void .ctor(string) slots 1
    ldthis
    ldloc   0
    call    Exception..ctor(string) -> void
    ret

.method void .ctor(string, Exception) slots 2
    ldthis
    ldloc   0
    ldloc   1
    call    Exception..ctor(string, Exception) -> void
    ret

.class AccessViolationException : Exception

.method void .ctor() slots 0
    ldthis
    call    Exception..ctor() -> void
    ret

.method void .ctor(string) slots 1
    ldthis
    ldloc   0
    call    Exception..ctor(string) -> void
    ret

.method void .ctor(string, Exception) slots 2
    ldthis
    ldloc   0
    ldloc   1
    call    Exception..ctor(string, Exception) -> void
    ret
