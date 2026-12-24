---
section: after_the_reboot
order: 333
---
# O Neural Manager, o Slurry e o passwd em um sistema feito à mão

Pelo prompt do sistema que você montou, dá para comandar as máquinas grandes da rede: as que rodam a inteligência artificial, um supercomputador e um computador quântico. Cada uma tem um programa que você instala antes. Se um Mirror tem ele, é pacman -S e o nome no Arch Linux, ou emerge e o nome no Gentoo: neuralmgr, slurry ou quizkit. Se não tem, instale pelo disco do programa ([](jsc:programs)). O passwd já vem com o sistema.

Digite `neuralmgr` no prompt, e o Neural Manager ocupa a tela inteira ([](jsc:neural_manager)). Os modelos da sua rede aparecem em uma caixa, cada um com a base dele, o que ele sabe, o tamanho e onde está carregado. Embaixo ficam os treinos, as máquinas e o log. As setas passam de um modelo para outro. [[F4]], [[F5]] e [[F6]] começam uma linha de TRAIN, de SAMPLE ou de INFER, que você completa e envia com [[Enter]], e [[F10]] devolve o terminal.

Se a rede tem um supercomputador, você manda trabalhos para ele com o Slurry ([](jsc:slurry)). O `sbatch` manda um, como sbatch weather para uma previsão do tempo, o `squeue` lista a fila, e o `scancel` com o número do trabalho cancela ele.

Em um servidor, `passwd --admin` e uma senha definem a senha que um Gerenciador de Cluster precisa dar para gerenciar ele. Sem senha nenhuma depois, `passwd --admin` apaga a que existe ([](jsc:server_groups)). Já o passwd sozinho diz se o servidor tem uma.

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

Em um computador da era Exa, depois de instalar o Quizkit de um Mirror, o `quizkit backends` lista os computadores quânticos da sua rede, o `quizkit jobs` diz no que eles estão trabalhando, e o `quizkit shor` com o endereço de uma carteira procura a chave dela ([](jsc:quizkit)).

```command
id: jsc:command/linux/quizkit
```

> [!SEE] jsc:neural_manager, jsc:slurry, jsc:server_groups
