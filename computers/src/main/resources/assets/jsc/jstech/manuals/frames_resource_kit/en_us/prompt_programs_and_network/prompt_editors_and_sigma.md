---
section: prompt_programs_and_network
order: 247
---
# Editors and Sigma at the prompt

Some programs work inside the Command Prompt instead of opening a window of their own. Two editors, vim and emacs, take over the prompt while you change a file, and the tools of Sigma compile and run the programs you write. Not one of them comes with MC-DOS or Frames, so install the ones you want first ([](jsc:software_verbs)): from their disc with install, or from the Mirror with pckmgr install.

On a Frames desktop you need neither editor for a short note: notepad opens the Editor in a window ([](jsc:programs_by_name)).

## vim and emacs

Type vim or emacs, a space and the name of a file. The editor takes the whole prompt, and gives it back when you leave. The file does not have to exist: it is made when you first save it.

Table: Saving and leaving

| Editor | To save | To leave |
| --- | --- | --- |
| `vim` | Press Esc, then type :w and press Enter. | Press Esc, then type :q and press Enter. :wq saves and leaves at once. |
| `emacs` | Press Ctrl+X, then Ctrl+S. | Press Ctrl+X, then Ctrl+C. |

vim starts in normal mode, where a letter is a command. Press i to type into the file, and Esc to stop typing. The Linux Desk Reference lists every key of both editors ([](jsc:vim), [](jsc:emacs)).

```command
id: jsc:command/mc_dos/vim
```

```command
id: jsc:command/mc_dos/emacs
```

## Sigma

Sigma and Sigma# are the programming languages of these computers. The Book of Sigma teaches them ([](jsc:sigma_two_languages)). A compiler turns the file you write into a listing, which is what the computer runs.

{{table}} shows the verbs of Sigma.

Table: The verbs of Sigma

| Verb | Comes with the package | What it does |
| --- | --- | --- |
| `scc` | `scc` | Compiles a Sigma file, which ends in .sg, into a listing that ends in .asm. |
| `sgsc` | `sgsc` | Compiles a Sigma# file, which ends in .sgs, into a listing. |
| `sigma` | `sigma` | Runs a program with sigma run, builds one for several instruction sets with sigma build, stops one with sigma stop, and lists what runs with sigma ps. |
| `sgpack` | `sigma` | Starts a package, builds it, and puts it on the Mirror or takes it back. |
| `sgdb` | `sgsc` | Debugs a listing built with sgsc --debug, a line at a time. |

The Sigma# compiler and the runtime need a Legacy computer or later, and on Frames they need Frames XP or later. So MC-DOS on a Vintage computer and Frames 95 take the Sigma compiler alone ([](jsc:sigma_installing)).

1. Install the compiler of your language, such as sgsc.
2. Write your program in a file that ends in .sgs, such as hello.sgs.
3. Type sgsc hello.sgs to compile it. The compiler writes the listing hello.asm beside it, or says what is wrong and in which line.
4. Type hello to run it by its name.

You need no runtime for that. The package sigma is worth having all the same: with it, sigma run gives a program more memory, and sigma ps shows what is running ([](jsc:sigma_run)).

```command
id: jsc:command/mc_dos/scc
```

```command
id: jsc:command/mc_dos/sgsc
```

```command
id: jsc:command/mc_dos/sigma
```

```command
id: jsc:command/mc_dos/sgpack
```

```command
id: jsc:command/mc_dos/sgdb
```

## If something goes wrong

> [!PROBLEM] The prompt says it does not know vim, emacs or a verb of Sigma.
> Install the program or the package that brings it, then type it again.

> [!PROBLEM] In vim, the keys do strange things instead of writing.
> vim is in normal mode. Press i to write. To leave without saving, press Esc, then type :q! and press Enter.

> [!PROBLEM] The compiler says how many errors there are, and "nothing was written".
> The file has mistakes. Correct the lines it names, then compile again ([](jsc:sigma_compile)).

> [!PROBLEM] pckmgr says it could not resolve mirror://.
> Put the computer on a network with a Mirror ([](jsc:mirror)).

> [!SEE] jsc:software_verbs, jsc:editors_overview, jsc:sigma_installing, jsc:sigma_compile
