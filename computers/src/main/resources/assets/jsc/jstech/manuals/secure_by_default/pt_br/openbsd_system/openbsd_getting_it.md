---
section: openbsd_basics
order: 401
---
# A máquina, o CD e os sets

O OpenBSD roda num Personal Computer, num servidor ou num Mainframe da era Legacy ou mais nova. A máquina precisa de um disco com 1.024 MB livres, de pelo menos 12 MB de memória, e de um CD Drive ligado a ela para o instalador.

## De onde vem o CD

O OpenBSD vem num CD, como os sistemas da Legacy. Um aldeão programador vende os sistemas de cada era, os da Legacy a partir do segundo nível das suas trocas ([](jsc:computer_villagers)), e os prédios abandonados da Legacy os guardam nos seus baús ([](jsc:abandoned_buildings)).

## Os sets

O sistema vem em cinco sets: arquivos que o instalador copia para o disco. O CD traz todos; o instalador também pode buscá-los no Mirror da rede onde o computador está.

Table: Os sets

| Set | O que guarda | Deixado de fora |
| --- | --- | --- |
| `bsd` | O kernel. | Sempre instalado. |
| `bsd.rd` | O kernel que conserta um sistema. | Poupa o seu espaço. |
| `base75.tgz` | O sistema base. | Sempre instalado. |
| `comp75.tgz` | O compilador e as suas ferramentas. | Poupa o seu espaço, e o make vai junto. |
| `man75.tgz` | As páginas do manual. | Poupa o seu espaço, e o man e o apropos vão junto. |

> [!DEFINE] Set
> Um dos arquivos de que uma instalação do OpenBSD é feita: o kernel, o sistema base, o compilador, o manual. Você escolhe quais o instalador copia.

> [!SEE] jsc:installing, jsc:mirror, jsc:openbsd_installer
