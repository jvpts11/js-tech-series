---
section: dos_programs
order: 207
---
# O MSD e as teclas dele

O Midsoft Diagnostics (MSD) lê o hardware do computador e mostra do que ele é feito. Ele serve para conferir quais peças o computador encontrou, e também para desativar um aparelho que está numa das portas sem precisar tirar o cabo. Já vem com o sistema: digite msd no prompt e ele abre. O programa ocupa a tela inteira, e funciona no MC-DOS e no [MC-NET](jsc:mc_net).

A tela dele é sempre em inglês, então os nomes abaixo estão como aparecem nela. Para usar, você deve:

1. Digitar msd no prompt e apertar [[Enter]].
2. Andar pelos botões com as setas, e apertar [[Enter]] em LPT Ports... ou COM Ports... para abrir a lista de portas.
3. Escolher uma porta com as setas, e apertar [[E]] para ativar o aparelho dela ou [[D]] para desativar.
4. Apertar [[Enter]] ou [[Esc]] para fechar a lista, e [[F3]] na tela principal para voltar ao prompt.

A {{table}} mostra os botões da tela principal.

Table: Os botões da tela principal

| Botão | O que mostra |
| --- | --- |
| Computer... | O nome do primeiro processador. |
| Memory... | A memória convencional, 640K, e depois a memória acima de 1 MB, contada em K. |
| Video... | O nome da primeira placa de vídeo, ou (none) se não houver. |
| Network... | O cabo da primeira placa de rede, ou (none) se não houver. |
| OS Version... | O nome do sistema. |
| Disk Drives... | As letras das unidades que a máquina enxerga, como C: D:. |
| LPT Ports... | Quantas portas paralelas existem, ou zero. Abre a lista. |
| COM Ports... | Quantas portas seriais existem. Abre a lista. |

Só LPT Ports... e COM Ports... abrem alguma coisa. Os outros botões já mostram do lado o que encontraram, e o [[Enter]] não faz nada neles. Portas seriais e paralelas são coisa de placa-mãe Vintage: numa mais nova as duas contas dão zero, e a lista mostra as portas que aquela placa tem.

A {{table}} mostra as colunas da lista de portas:

Table: As colunas da lista de portas

| Coluna | O que mostra |
| --- | --- |
| Port | O nome da porta, como COM1 ou LPT1. As portas de um hub aparecem embaixo dele. |
| Attached | O aparelho que está na porta, ou (none) quando não tem nada nela. |
| Status | On, ligado, ou Off (disabled) quando você desativou o aparelho. |

Estas são as teclas do MSD:

Table: As teclas

| Tela | Tecla | O que faz |
| --- | --- | --- |
| Tela principal | `Setas` | Andam entre os botões. |
| Tela principal | `Enter` | Abre o botão escolhido. |
| Tela principal | `L` | Abre a lista nas portas LPT. |
| Tela principal | `C` | Abre a lista nas portas COM. |
| Tela principal | `Esc ou F3` | Sai do programa. |
| Lista de portas | `Cima e Baixo` | Escolhem uma porta. |
| Lista de portas | `E` | Ativa o aparelho da porta escolhida. |
| Lista de portas | `D` | Desativa o aparelho da porta escolhida. Ele continua com a porta, mas o computador não lê nem grava nele. |
| Lista de portas | `Enter ou Esc` | Fecha a lista. |

O mouse também funciona: dá para clicar num botão, numa porta, e nos botões Enable e Disable embaixo da lista.

> [!DEFINE] Midsoft Diagnostics (MSD)
> O programa que lê o hardware do computador e conta o que encontrou.

> [!DEFINE] Porta LPT
> Uma porta paralela, onde normalmente vai uma impressora.

> [!DEFINE] Porta COM
> Uma porta serial, onde ia um modem ou um mouse da época.

```command
id: jsc:command/mc_dos/msd
```

O DEFRAG também ocupa a tela inteira, e serve para consertar um disco corrompido ([](jsc:corruption_and_the_defrag)).

```command
id: jsc:command/mc_dos/defrag
```

## Se algo der errado

> [!PROBLEM] A tela diz "msd: não há máquina para ler".
> O msd não achou um computador para ler. Digite msd no prompt de um computador.

> [!PROBLEM] Uma porta mostra (none) em Attached.
> Não tem nada nessa porta, então não há o que ativar nem desativar. Ligue o aparelho ao computador com um cabo periférico ([](jsc:peripheral_cables)).

> [!PROBLEM] Uma unidade ou uma impressora parou de funcionar, e a porta dela mostra Off (disabled) em Status.
> Você desativou esse aparelho. Escolha a porta e aperte [[E]] para ativar de novo.

> [!SEE] jsc:printers, jsc:dos_help
