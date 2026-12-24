---
section: openbsd_install_steps
order: 402
---
# Instalando o OpenBSD, pergunta por pergunta

O instalador do OpenBSD faz as perguntas dele no terminal, uma embaixo da outra, e você responde digitando e apertando Enter. A resposta que aparece entre colchetes é a que vale se você apertar Enter sem digitar nada.

Coloque o CD do OpenBSD numa unidade ligada ao computador e ligue o computador por ele ([](jsc:boot_menu)). A primeira pergunta é (I)nstalar, (U)pgrade, (A)utoinstalação ou (S)hell?: digite i.

```drawing jsc:installer 97 A primeira pergunta do instalador, do jeito que aparece na tela.
{"system":"jsc:openbsd","page":"welcome","zoom":1.7}
```

Table: As perguntas que ele faz

| Pergunta | O que a sua resposta faz |
| --- | --- |
| `Nome do sistema?` | Dá um nome ao computador. |
| `Iniciar o sshd(8) por padrão?` | Deixa outros computadores acessarem este, ou não. |
| `Você pretende rodar o X Window System?` | Diz se este computador vai ter uma área de trabalho. |
| `...seja iniciado pelo xenodm(1)?` | Abre a área de trabalho junto com o computador. O padrão é não, e aí ele fica no terminal. |
| `Qual disco é o disco raiz?` | Escolhe o disco em que o sistema vai: wd0 num disco IDE, sd0 num SATA. |
| `Usar o disco inteiro, (W)hole, ou (E)ditar o MBR?` | w usa o disco inteiro; e coloca o OpenBSD no espaço livre, do lado do que já está no disco. |
| `Local dos sets?` | O CD, cd0, ou http, para buscar no Mirror da rede. |
| `Nome(s) do(s) set(s)?` | Quais sets instalar; done começa a cópia. |

A rede, a senha e o fuso horário já vêm respondidos, porque o computador ainda não tem conta para proteger e o mundo tem um relógio só. Como o disco é dividido está na próxima página ([](jsc:openbsd_install_disk)).

## Escolhendo os sets

Na pergunta dos sets, o instalador lista todos eles, com uma marca do lado de cada um que vai copiar ([](jsc:openbsd_getting_it)). Digite -man\* para deixar o manual de fora, o nome de um set para trazer ele de volta, ou all para trazer todos. O bsd e o base75.tgz vão sempre. Quando estiver do seu gosto, digite done, e a cópia começa.

```drawing jsc:installer 97 Os sets sendo copiados, com uma barra para cada um.
{"system":"jsc:openbsd","page":"copy","at":60,"zoom":1.5}
```

No fim da cópia, ele pergunta Sair para o (S)hell, (H)alt ou (R)eboot?. Responda r e tire o CD. Deu certo se o computador ligar pelo próprio disco e parar num prompt de login ([](jsc:openbsd_first_login)).

## Se algo der errado

> [!PROBLEM] O instalador diz que o disco é pequeno demais.
> O OpenBSD precisa de 1.024 MB. Escolha um disco maior, ou responda w para usar o disco inteiro.

> [!PROBLEM] O instalador diz que não é uma escolha válida.
> Digite o nome do disco do jeito que a pergunta mostra, como wd0.

> [!PROBLEM] Os sets por http não são encontrados.
> O computador não está numa rede com um Mirror. Responda cd0, e os sets vêm do CD.

> [!SEE] jsc:installing, jsc:openbsd_install_disk, jsc:openbsd_boot_prompt
