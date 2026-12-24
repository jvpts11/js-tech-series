---
section: shell_software
order: 261
---
# Sigma at the prompt

Sigma and Sigma# are the programming languages of these computers. With them you write programs of your own, which watch the network, move items or draw windows. Their tools are commands at the prompt, once you install their packages. The Book of Sigma teaches the languages themselves ([](jsc:sigma_two_languages)).

You need the packages of the table below and a text editor ([](jsc:editors_overview)). You install a package by its name, from the Mirror, with your system's package manager, or from its disc with install ([](jsc:software_commands)). All of them need a computer of the Legacy era or newer, except scc, which runs on a Vintage one too.

Table: The commands of Sigma

| Command | Comes with the package | What it does |
| --- | --- | --- |
| `scc` | `scc` | Compiles a Sigma file, which ends in .sg, into a listing that ends in .asm. |
| `sgsc` | `sgsc` | Compiles a Sigma# file, which ends in .sgs, into a listing. |
| `sigma` | `sigma` | Runs a listing with sigma run, builds a program from its source with sigma build, stops one with sigma stop, and lists what runs with sigma ps. |
| `sgpack` | `sigma` | Starts a package, builds it, and puts it on the Mirror or takes it back. |
| `sgdb` | `sgsc` | Debugs a listing built with sgsc --debug, a line at a time. |

1. Install the packages you need, such as sgsc and sigma.
2. Write your program in a file that ends in .sgs, such as hello.sgs.
3. Type sgsc hello.sgs to compile it. The compiler writes hello.asm beside it, and says how to run it.
4. Type sigma run hello.asm to run the listing.

When the program goes on by itself, sigma ps shows its number, and sigma stop and that number end it. On a Vintage computer with UNIX System V, which has no Sigma Runtime, a program that scc compiled runs by its own name instead: ./hello.

```command
id: jsc:command/linux/scc
```

```command
id: jsc:command/linux/sgsc
```

```command
id: jsc:command/linux/sigma
```

```command
id: jsc:command/linux/sgpack
```

```command
id: jsc:command/linux/sgdb
```

## If something goes wrong

> [!PROBLEM] The prompt says it does not know sgsc, scc, sigma or sgpack.
> Install the package that brings the command, as the table shows, then type it again.

> [!PROBLEM] The package manager says it could not resolve mirror://.
> Put the computer on a network with a Mirror ([](jsc:mirror)), or install from the disc.

> [!PROBLEM] The compiler says how many errors there are, and that nothing was written.
> Each line above it names a place in your file and what is wrong there. Correct it and compile again. The Book of Sigma explains each error ([](jsc:sigma_compile_errors)).

> [!SEE] jsc:sigma_installing, jsc:sigma_compile, jsc:sigma_run
