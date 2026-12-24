---
section: openbsd_basics
order: 401
---
# A máquina, o CD e os sets

O OpenBSD roda num Computador Pessoal, num servidor ou num Mainframe da era Legacy ou mais novo. A máquina precisa de um disco com 1.024 MB livres, de pelo menos 12 MB de memória e de uma Unidade de CD ligada a ela, para o instalador.

## De onde vem o CD

O OpenBSD vem num CD, como todo sistema da era Legacy. Quem vende é o Programador, um aldeão, que tem os sistemas de cada era, os da Legacy a partir do segundo nível dele ([](jsc:computer_villagers)). Só que cada Programador oferece um sistema sorteado entre os da era, então talvez você precise procurar em mais de uma vila. Nas construções abandonadas da era Legacy nem adianta procurar: o sistema que elas guardam é o Frames XP. Em compensação, um CD só instala quantos computadores você quiser.

Talvez você nem precise do CD: numa rede em que o Mirror tenha a imagem de boot do sistema, o computador abre o instalador pela própria rede ([](jsc:network_boot)).

## Os sets

O sistema vem dividido em cinco sets, que são os arquivos que o instalador copia para o disco. O CD traz todos, mas o instalador também sabe buscar no Mirror da rede em que o computador está.

Table: Os sets

| Set | O que tem nele | Se ficar de fora |
| --- | --- | --- |
| `bsd` | O kernel. | É sempre instalado. |
| `bsd.rd` | O kernel que conserta um sistema. | Economiza o espaço dele. |
| `base75.tgz` | O sistema base. | É sempre instalado. |
| `comp75.tgz` | O compilador e as ferramentas dele. | Economiza o espaço dele, e você fica sem o make. |
| `man75.tgz` | As páginas do manual. | Economiza o espaço dele, e você fica sem o man e o apropos. |

> [!DEFINE] Set
> Um dos arquivos que formam uma instalação do OpenBSD: o kernel, o sistema base, o compilador, o manual. É você que escolhe quais o instalador copia.

> [!SEE] jsc:installing, jsc:mirror, jsc:openbsd_installer
