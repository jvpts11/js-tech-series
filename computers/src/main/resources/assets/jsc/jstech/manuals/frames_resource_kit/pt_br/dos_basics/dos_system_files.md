---
section: dos_basics
order: 205
---
# Os arquivos do próprio sistema

Com o MC-DOS instalado, o disco do sistema, o C:, mostra arquivos que você nunca colocou lá. Eles são o próprio sistema, mais uma pasta para cada programa instalado. O MC-DOS monta esses arquivos na hora, a partir do que está instalado, sempre que o disco é lido, e eles ficam na raiz do C: e na pasta DOS. O espaço deles já está contado nos 4 MB que o sistema ocupa e no que cada programa ocupa.

A {{table}} mostra os arquivos do disco do sistema.

Table: Os arquivos do disco do sistema

| Arquivo ou pasta | O que é |
| --- | --- |
| `DOS\` | A pasta com os arquivos do próprio sistema. |
| `TEMP\` | Uma pasta para o que você só vai guardar por um tempo. Começa vazia. |
| `AUTOEXEC.BAT` | O arquivo de inicialização, com a linha PATH. |
| `CONFIG.SYS` | O arquivo de configuração. As linhas dele não têm efeito neste sistema. |
| `COMMAND.COM` | O interpretador de comandos: o programa que lê o que você digita e executa. |
| `MCDOS.SYS` | O sistema em si. |
| `DOS\HIMEM.SYS` | O driver de memória do sistema. |
| `DOS\README.TXT` | As notas do sistema, que mandam digitar HELP para ver os comandos. |
| `DOS\*.COM, DOS\*.EXE` | As ferramentas do sistema, como EDIT.COM, FORMAT.COM e FDISK.EXE. |
| `PROGRAM\` | A pasta de um programa instalado, com um nome de até oito letras maiúsculas. |
| `PROGRAM\PROGRAM.EXE` | O programa em si. |
| `PROGRAM\README.TXT` | As notas desse programa. |

Os que são de texto você lê com o comando type, por exemplo type C:\\AUTOEXEC.BAT.

O AUTOEXEC.BAT tem três linhas: @ECHO OFF, PROMPT $P$G e uma linha PATH. Essa última traz primeiro a pasta DOS e depois a pasta de cada programa, na ordem em que você instalou. É por ela que o MC-DOS se guia quando você digita só o nome de um programa que compilou: ele procura na pasta em que você está e depois nas pastas da linha. Se o AUTOEXEC.BAT ou a linha PATH não existir, ele procura só na pasta DOS.

Já a linha PROMPT não muda nada. O prompt mostra sempre a pasta em que você está e um sinal de maior que ([](jsc:dos_prompt)).

O CONFIG.SYS tem as linhas DEVICE=C:\\DOS\\HIMEM.SYS, DOS=HIGH, FILES=30 e BUFFERS=20. Dá para ler o arquivo, mas neste sistema essas linhas não fazem nada.

## Se você apagar algum

Nada protege esses arquivos: o comando del apaga qualquer um, e ele só volta quando você instala o sistema ou o programa de novo. Com o computador ligado você nem percebe, porque o sistema já está na memória. O estrago aparece na próxima vez que ele ligar, como mostra a {{table}}.

Table: O que acontece sem cada arquivo

| Arquivo apagado | O que acontece |
| --- | --- |
| `MCDOS.SYS ou COMMAND.COM` | O computador não liga mais. |
| `DOS\HIMEM.SYS` | O MC-DOS só alcança 1 MB de memória, que ele usa inteiro para si, então nenhum programa abre. |
| Os arquivos de um programa | Voltam quando você instala esse programa de novo. |

> [!WARNING]
> Não apague o MCDOS.SYS nem o COMMAND.COM: sem eles o computador não liga até você consertar.

## Se algo der errado

> [!PROBLEM] O computador para em "Disco sem sistema ou erro de disco. Troque o disco e pressione qualquer tecla quando estiver pronto".
> O MCDOS.SYS ou o COMMAND.COM não está mais no disco do sistema. Ligue o computador pelo disquete do MC-DOS e instale por cima: os seus arquivos ficam ([](jsc:dos_install)).

> [!PROBLEM] Você digita o caminho de um programa instalado, como C:\\LITHO\\LITHO.EXE, e o prompt diz "comando não encontrado".
> Programa instalado se abre pelo comando dele, em qualquer pasta. Digite só o comando, como litho.

> [!PROBLEM] Você mudou a linha PROMPT e o prompt continua igual.
> O prompt mostra sempre a pasta e um sinal de maior que. Nenhuma linha do AUTOEXEC.BAT muda isso ([](jsc:dos_prompt)).

> [!SEE] jsc:dos_prompt, jsc:dos_shell
