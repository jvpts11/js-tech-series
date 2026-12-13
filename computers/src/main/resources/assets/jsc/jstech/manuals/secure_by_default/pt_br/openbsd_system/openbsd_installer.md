---
section: openbsd_install_steps
order: 402
---
# Instalando o OpenBSD, pergunta por pergunta

O instalador do OpenBSD faz as suas perguntas no terminal, uma embaixo da outra, e você responde cada uma digitando e apertando Enter. A resposta entre colchetes é a que o Enter escolhe quando você não digita nada.

Ponha o CD do OpenBSD num drive ligado ao computador e inicie o computador por ele ([](jsc:boot_menu)). A primeira pergunta é (I)nstall, (U)pgrade, (A)utoinstall or (S)hell?: digite i.

```drawing jsc:installer 97 A primeira pergunta do instalador, como a tela a mostra.
{"system":"jsc:openbsd","page":"welcome","zoom":1.7}
```

Table: As perguntas que ele faz

| Pergunta | O que a sua resposta faz |
| --- | --- |
| `System hostname?` | Dá nome ao computador. |
| `Start sshd(8) by default?` | Deixa outros computadores alcançarem este, ou não. |
| `Do you expect to run the X Window System?` | Diz se uma área de trabalho vai rodar aqui. |
| `...started by xenodm(1)?` | Inicia a área de trabalho com o computador. Não, o padrão, o deixa no terminal. |
| `Which disk is the root disk?` | Escolhe o disco onde o sistema vai: wd0 num disco IDE, sd0 num SATA. |
| `Use (W)hole disk or (E)dit the MBR?` | w usa o disco inteiro; e põe o OpenBSD no espaço livre ao lado do que o disco guarda. |
| `Location of sets?` | O CD, cd0, ou http para buscá-los no Mirror da rede. |
| `Set name(s)?` | Quais sets instalar; done inicia a cópia. |

A rede, a senha e o fuso horário já vêm respondidos: o computador ainda não tem conta a proteger, e o mundo tem um relógio só. Como o disco é dividido está na página seguinte ([](jsc:openbsd_install_disk)).

## Escolhendo os sets

Em Set name(s)? o instalador lista os sets com uma marca ao lado de cada um que vai copiar ([](jsc:openbsd_getting_it)). Digite -man\* para deixar o manual de fora, e o nome de um set para trazê-lo de volta; all traz todos de volta. bsd e base75.tgz vão sempre. Digite done para iniciar a cópia.

```drawing jsc:installer 97 Os sets sendo copiados, uma barra para cada um.
{"system":"jsc:openbsd","page":"copy","at":60,"zoom":1.5}
```

Quando a cópia termina, responda Exit to (S)hell, (H)alt or (R)eboot? com r, e tire o CD.

## Se algo der errado

> [!PROBLEM] O instalador diz que o disco é pequeno demais.
> O OpenBSD precisa de 1.024 MB. Escolha um disco maior, ou responda w para usar o disco inteiro.

> [!PROBLEM] O instalador diz que não é uma escolha válida.
> Digite o nome do disco como a pergunta o lista, como wd0.

> [!PROBLEM] Os sets por http não são encontrados.
> O computador não está numa rede cujo Mainframe roda o Mirror. Responda cd0, e os sets vêm do CD.

> [!SEE] jsc:installing, jsc:openbsd_install_disk, jsc:openbsd_boot_prompt
