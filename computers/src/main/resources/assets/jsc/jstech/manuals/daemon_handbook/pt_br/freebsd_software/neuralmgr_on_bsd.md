---
section: freebsd_software
order: 339
---
# O Neural Manager e o passwd nos BSDs e no UNIX

O Neural Manager é o programa que treina e roda os modelos de inteligência artificial da sua rede ([](jsc:neural_manager)). No prompt, digite `neuralmgr` e ele ocupa a tela inteira. Os modelos ficam numa caixa, cada um com a base dele, o que ele sabe, o tamanho e onde está carregado, e embaixo vêm os treinos, as máquinas e o registro. As setas andam pelos modelos. [[F4]], [[F5]] e [[F6]] começam uma linha TRAIN, SAMPLE ou INFER, que você termina e manda com [[Enter]], e [[F10]] devolve o terminal.

Num servidor, `passwd --admin` e uma senha definem a senha que um Gerenciador de Cluster precisa dar para gerenciar ele, e `passwd --admin` sem nada apaga ela ([](jsc:server_groups)). Digitando só passwd, você fica sabendo se o servidor tem uma.

```command
id: jsc:command/freebsd/neuralmgr
```

```command
id: jsc:command/freebsd/passwd
```

## Computadores quânticos

Num computador da era Exa com o Quizkit instalado, pelo Mirror, `quizkit backends` lista os computadores quânticos da rede, `quizkit jobs` diz no que eles estão trabalhando, e `quizkit shor` com o endereço de uma carteira procura a chave dela ([](jsc:quizkit)).

```command
id: jsc:command/freebsd/quizkit
```

> [!SEE] jsc:neural_manager, jsc:server_groups
