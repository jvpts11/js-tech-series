---
section: after_the_reboot
order: 333
---
# O Neural Manager, o Slurry e o passwd num sistema feito à mão

Digite `neuralmgr` no prompt e o Neural Manager toma a tela inteira ([](jsc:neural_manager)): os modelos da sua rede ficam numa caixa, cada um com aquilo em que é construído, o que sabe, o tamanho e onde está carregado, sobre os treinos, as máquinas e o log. As setas andam pelos modelos; [[F4]], [[F5]] e [[F6]] começam uma linha de TRAIN, SAMPLE ou INFER para você completar e enviar com [[Enter]]; [[F10]] devolve o terminal.

Numa rede com supercomputador, o Slurry recebe os trabalhos do seu prompt ([](jsc:slurry)): `sbatch` envia um, `squeue` lista a fila e `scancel` com o número do trabalho cancela um.

Num servidor, `passwd --admin` e uma senha definem a senha que um Cluster Manager tem de dar para geri-lo, e `passwd --admin` sozinho apaga-a ([](jsc:server_groups)); digitado sozinho, o passwd diz a você qual das duas o servidor tem.

```command
id: jsc:command/linux/neuralmgr
```

```command
id: jsc:command/linux/sbatch
```

```command
id: jsc:command/linux/squeue
```

```command
id: jsc:command/linux/scancel
```

```command
id: jsc:command/linux/passwd
```

## Computadores quânticos

Num computador da era Exa, depois de instalar o Quizkit dos Mirrors, `quizkit backends` lista os computadores quânticos da sua rede, `quizkit jobs` diz em que eles trabalham, e `quizkit shor` com o endereço de uma carteira procura a chave dela ([](jsc:quizkit)).

```command
id: jsc:command/linux/quizkit
```

> [!SEE] jsc:neural_manager, jsc:slurry, jsc:server_groups
