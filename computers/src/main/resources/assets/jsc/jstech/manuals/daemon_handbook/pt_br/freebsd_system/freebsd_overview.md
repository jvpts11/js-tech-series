---
section: freebsd_system
order: 332
---
# O FreeBSD neste computador

O FreeBSD é um sistema no estilo UNIX, feito pela Daemon Foundation, para o computador que precisa fazer o trabalho gastando o mínimo. Ele usa menos memória que o Ubuntu, o Debian ou o Fedora, então num servidor ou numa máquina antiga sobra mais para os programas. E é nele que você pode compilar os programas no próprio computador, mais leves que os prontos ([](jsc:ports_build)). Ele abre num prompt de texto, e a área de trabalho é um pacote que você coloca depois, se quiser.

Ele se instala pela própria mídia: um CD-ROM, que aparece nas construções abandonadas da era Legacy e também é vendido pelo Programador ([](jsc:installing)).

> [!DEFINE] Sistema de terminal
> Um sistema que abre num prompt de texto. A área de trabalho é um pacote opcional.

O FreeBSD pede hardware Legacy ou mais novo, então num computador Vintage ele não entra. Instalado, ele ocupa 2.048 MB de disco e gasta 16 MB de memória.

> [!DEFINE] Era de hardware
> A geração das peças de um computador, da Vintage à Singularity. A Legacy é a primeira em que o FreeBSD roda.

```table
{"caption": "O FreeBSD em resumo", "rows": [[{"words": "Era mínima do hardware"}, {"words": "Legacy"}], [{"words": "Espaço em disco do sistema instalado"}, {"amount": 2048, "unit": "MB"}], [{"words": "Memória enquanto roda"}, {"amount": 16, "unit": "MB"}], [{"words": "Kernel"}, {"words": "FreeBSD 14.1-RELEASE GENERIC"}], [{"words": "Shell"}, {"words": "sh"}], [{"words": "Gerenciador de pacotes"}, {"words": "pkg"}], [{"words": "Console"}, {"words": "ttyv0"}]]}
```

## O que aparece quando ele liga

Quando o prompt abre, o FreeBSD cumprimenta você com as linhas abaixo. A primeira diz a arquitetura: IA-32, a de 32 bits da Intel, num computador de 32 bits, e vel64 num de 64.

```session
{"lines": [{"text": "FreeBSD/vel64 (<hostname>) (ttyv0)"}, {"text": ""}, {"text": "login: <your name>"}, {"text": "FreeBSD 14.1-RELEASE (GENERIC)"}, {"text": ""}, {"text": "Welcome to FreeBSD, <your name>."}, {"text": "  Find a command by what it does:"}, {"text": "    apropos <word>"}, {"text": "  Learn the system:"}, {"text": "    man intro"}, {"text": "  See every command here:"}, {"text": "    Tab, twice"}, {"text": ""}, {"text": "Tip: pkg info lists every package installed here."}], "look": "jsc:guide/terminal/sh", "title": "FreeBSD"}
```

Com o jogo em português, ele diz "Bem-vindo ao FreeBSD" e o resto também sai traduzido. A saudação ensina três jeitos de se achar no sistema: apropos, man intro e a tecla Tab. A última seção deste capítulo explica cada um ([](jsc:freebsd_help)).

## Áreas de trabalho no FreeBSD

Você coloca uma depois, com pkg install e o nome dela ([](jsc:pkg)), ou já escolhe durante a instalação. Ela só é oferecida quando o Mirror da rede responde e tem ela guardada, e quando o seu hardware é novo o bastante.

> [!DEFINE] Mirror
> O servidor de pacotes da rede: um Mirror Server rodando num dos computadores dela.

```drawing jsc:desktop 97 O GNOME no FreeBSD, com o daemon no papel de parede.
{"system":"jsc:freebsd","desktop":"jsc:gnome"}
```

Table: Áreas de trabalho no FreeBSD

| Área de trabalho | Comando | Precisa de pelo menos |
| --- | --- | --- |
| KDE Plasma | `kde-plasma` | Era Legacy, 256 MB de disco, 80 MB de memória |
| GNOME | `gnome` | Era Legacy, 192 MB de disco, 72 MB de memória |
| CDE | `cde` | Era Legacy, 32 MB de disco, 8 MB de memória |
| Cinnamon | `cinnamon` | Era Standard, 160 MB de disco, 224 MB de memória |

A memória é a de um computador da era que está na tabela, e num mais novo elas gastam mais. A página das [Áreas de trabalho](jsc:desktops) explica cada uma.

## Se algo der errado

> [!PROBLEM] O instalador diz "O FreeBSD precisa de hardware da era Legacy ou mais recente; esta máquina é da era Vintage."
> Instale num computador Legacy ou mais novo.

> [!PROBLEM] O computador diz "Nenhum disco está instalado para colocar FreeBSD nele."
> Coloque um disco num dos slots do computador.

> [!PROBLEM] Nenhum disco tem espaço para ele.
> Use um disco maior, ou apague um na página Particionamento ([](jsc:bsdinstall)).

> [!PROBLEM] Ele abre num prompt, e você esperava janelas.
> É assim que o FreeBSD vem. Coloque uma área de trabalho e digite reboot ([](jsc:install_a_desktop)).

> [!SEE] jsc:the_systems, jsc:installing, jsc:bsdinstall
