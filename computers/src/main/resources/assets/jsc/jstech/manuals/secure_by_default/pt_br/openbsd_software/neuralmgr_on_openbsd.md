---
section: openbsd_programs
order: 412
---
# O Neural Manager e o passwd no OpenBSD

Digite `neuralmgr` no prompt, e o Neural Manager ocupa a tela inteira ([](jsc:neural_manager)). Os modelos da sua rede ficam numa caixa, cada um com a arquitetura, o que ele sabe, o tamanho e onde está carregado, e embaixo vêm os treinos, as máquinas e o log. As setas passam pelos modelos. [[F4]], [[F5]] e [[F6]] começam uma linha de TRAIN, de SAMPLE ou de INFER, para você completar e mandar com [[Enter]], e [[F10]] devolve o terminal.

Num servidor, `passwd --admin` seguido de uma senha define a senha que um Gerenciador de Cluster precisa dar para cuidar dele, e `passwd --admin` sozinho apaga essa senha ([](jsc:server_groups)). O passwd sozinho, sem mais nada, diz se o servidor tem uma ou não.

```command
id: jsc:command/openbsd/neuralmgr
```

```command
id: jsc:command/openbsd/passwd
```

## Computadores quânticos

Num computador da era Exa, depois de instalar o Quizkit a partir do Mirror, `quizkit backends` lista os computadores quânticos da sua rede, `quizkit jobs` diz no que eles estão trabalhando, e `quizkit shor`, com o endereço de uma carteira, procura a chave dela ([](jsc:quizkit)).

```command
id: jsc:command/openbsd/quizkit
```

> [!SEE] jsc:neural_manager, jsc:server_groups
