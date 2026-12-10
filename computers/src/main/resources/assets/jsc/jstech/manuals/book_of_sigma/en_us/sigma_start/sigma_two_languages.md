---
section: sigma_start
order: 405
---
# Two languages, one family

Sigma and Sigma# are the two programming languages of the computers here. They are one family: they share a library and a runtime, and their listings run on the same machines. But they are written in two ways. Sigma is written in functions: functions at the top of the file, structs, pointers, and text kept in arrays of characters. Sigma# is written in classes: classes, objects, text of its own and the whole library.

> [!DEFINE] Sigma
> The smaller of the two programming languages, written in functions and structs. Its source files end in .sg, and its compiler is scc.

> [!DEFINE] Sigma#
> The full programming language, written in classes and objects. Its source files end in .sgs, and its compiler is sgsc.

Table: The two languages

| Language | Compiler | Source file ending |
| --- | --- | --- |
| Sigma | `scc` | `.sg` |
| Sigma# | `sgsc` | `.sgs` |

Each compiler builds its own language and nothing else: scc refuses a .sgs file, sgsc refuses a .sg file, and each says which compiler builds it. Sigma keeps a function, a struct, an array, a pointer, a loop and a call. Sigma# adds classes and what comes with them, such as threads, collections, interfaces and generics. The page [](jsc:sigma_c_programs) shows what a Sigma program is made of.

Which one should you choose? Your computer decides first. A Vintage computer can hold only the Sigma compiler, so Sigma is its only language. A Legacy computer or later holds the whole toolchain, and then Sigma# gives you the full library.

A compiler turns a source file into a listing: the assembly text that a computer runs, in a file that ends in .asm. Each listing is built for one instruction set.

> [!DEFINE] compiler
> A program that turns source text into a listing. When the source has an error, it prints the errors and writes nothing.

> [!DEFINE] listing
> The assembly text a compiler writes, in a file that ends in .asm.

> [!DEFINE] source file
> A text file that holds a program in Sigma or Sigma#, written before it is compiled.

> [!DEFINE] project
> A folder that holds the source files of one program, and the settings that build it.

The runtime runs the listings. It is a package of its own, and once it is installed it gives the computer the sigma command ([](jsc:sigma_installing)).

> [!DEFINE] runtime
> The program that runs listings on a computer, and that gives the computer the sigma command.

Each computer runs one instruction set (ISA): the basic operations its processor knows. A listing is built for one set, and a computer runs it only if its processor knows that set. This mod has three: IA-16, x86 and x86-64.

> [!DEFINE] instruction set (ISA)
> The basic operations a processor knows. A listing is built for one set, and a computer runs it only if its processor knows that set.

{{table}} shows the three instruction sets.

Table: The three instruction sets

| Name | Width | Runs listings built for |
| --- | --- | --- |
| `IA-16` | 16 bits | IA-16 only |
| `x86` | 32 bits | x86 and IA-16 |
| `x86-64` | 64 bits | x86-64, x86 and IA-16 |

A program built for the oldest instruction set keeps working on every newer one. That is why IA-16 listings run everywhere, and x86-64 listings run only on x86-64 machines.

Every computer also has an era, its hardware generation: Vintage, Legacy, Transition, Standard, Advanced, Exa or Singularity. The era decides which instruction set the computer has, and which software it can install. The eras are explained in [](jsc:eras).

> [!DEFINE] era
> The hardware generation of a computer. The era decides its instruction set and which software it can install.

Table: The instruction set of each era

| Era | Instruction set |
| --- | --- |
| Vintage | `IA-16` |
| Legacy | `x86` |
| Transition, Standard, Advanced, Exa and Singularity | `x86-64` |

When you do not choose an instruction set, the build takes the oldest one the language runs on: IA-16 for Sigma, and x86 for Sigma#. So a Sigma# program built by default runs from a Legacy computer up, and never on a Vintage one.

Sigma has a smaller library than Sigma#, brought in with `use standard;`. Most of it is functions with short names, such as printf, strcpy and calloc, and the rest is the library's own types, such as Console and File. The chapter [](jsc:sigma_library) lists what each one does.

Table: The same things in the two languages

| In Sigma | In Sigma# |
| --- | --- |
| `use standard;` | `using System.IO.*;` |
| `int main(void) { ... }` | `class Tool { static void Main() { ... } }` |
| `void on_tick(void) { ... }` | `class Tool : IScript { public void OnTick() { ... } }` |
| `struct stock { char name[32]; int amount; };` | `class Stock { public string Name; public int Amount; }` |
| `char name[32]; strcpy(name, "iron");` | `string name = "iron";` |
| `struct stock *list = calloc(64, sizeof(struct stock));` | `List<Stock> list = new List<Stock>();` |
| `typedef int (*counter)(int n);` | `delegate int Counter(int n);` |
| `return -1;` and `last_error()` | `throw new Exception("why");` |

## If something goes wrong

> [!PROBLEM] scc says "this is the old Σ, written with classes: rename the file to .sgs and build it with sgsc, as Σ#".
> The file was written in the Sigma of before, with namespaces and classes. That is Sigma# now: rename it to end in .sgs, and build it with sgsc.

> [!PROBLEM] The compiler says a file is of the other language, and names the compiler that builds it.
> Build each file with its own compiler: a .sg file with scc, and a .sgs file with sgsc.

> [!PROBLEM] The build stops with "IA-16 runs Σ only; write it in Σ, in a Σ project".
> Write the program in Sigma, in a Sigma project. Or set its platform target to x86 or x86-64.

> [!PROBLEM] A listing is refused: "built for x86; this machine is IA-16".
> The computer is a Vintage one, which runs only IA-16 listings. Build with scc, which builds for IA-16, or run the listing on a Legacy computer or later.

> [!SEE] jsc:sigma_language
