---
section: midsoft_installs
order: 201
icon: jsc:cd_rom
---
# O Midsoft Boot Manager

O Midsoft Boot Manager é a lista que uma máquina com Frames mostra quando está ligando, para você escolher qual Frames vai rodar. Toda edição do Frames traz ele. Só que ele aparece apenas quando existe escolha, ou seja, quando há dois ou mais Frames nos discos do computador. Com um só, a máquina inicia direto.

Cada linha traz o nome da edição e, entre parênteses, o disco e a partição dela, como em "Frames XP (Disco 1, partição 1)". A contagem dos discos começa em 0. O asterisco marca o padrão, que é o sistema que inicia se você não fizer nada: o último que você instalou, até você colocar outro disco em primeiro lugar na ordem de inicialização ([](jsc:firmware)). O que você escolhe aqui vale só para esta vez.

```drawing jsc:boot_loader 97 O Midsoft Boot Manager de uma máquina com o Frames 7 e o Frames XP, cada um no seu disco.
{"system":"jsc:frames_7","beside":["jsc:frames_xp"]}
```

Table: As teclas da lista

| Tecla | O que faz |
| --- | --- |
| `Cima` | Sobe na lista. |
| `Baixo` | Desce na lista. |
| `Enter` | Inicia o sistema que está marcado. |
| `Esc` | Fecha o monitor. O computador continua contando e inicia o padrão sozinho. |

A contagem dura 5 segundos, ou 100 ticks ([](jsc:units_and_ticks)). A primeira tecla que você apertar, qualquer uma, para a contagem, e aí a lista espera por você.

> [!DEFINE] Tick
> Uma batida do jogo: 20 ticks dão um segundo.

Num computador da era Standard em diante, que tem a UEFI, a lista termina com "Alterar configurações de firmware", que abre o Setup do firmware ([](jsc:firmware)). Num computador mais antigo, você entra no Setup com [[DEL]] durante o autoteste.

A lista só conhece Frames. Um Linux, um BSD ou outro sistema que esteja ao lado dele nunca aparece aqui, nem estando no mesmo disco. Para iniciar um desses, aperte [[F12]] durante o autoteste e escolha no Menu de Inicialização, que mostra todos os sistemas de todas as partições ([](jsc:boot_menu)). Já o GRUB, o gerenciador do Linux, mostra os Frames também, então num computador com os dois é ele que pode fazer a escolha ([](jsc:two_systems)).

## Se algo der errado

> [!PROBLEM] A tela diz "kickmgr está ausente", e o computador não inicia esse sistema.
> O arquivo do gerenciador, Frames/kickmgr.sys, sumiu do disco do sistema. Abra o instalador dessa mesma edição e instale de novo na mesma partição, sem formatar ela: assim o arquivo volta e os seus ficam como estão. O Rescue Stick também resolve ([](jsc:rescue_stick)).

> [!PROBLEM] A contagem inicia o sistema que você não queria.
> Aperte qualquer tecla enquanto ele conta, e depois escolha com as setas e o Enter.

> [!PROBLEM] A lista não aparece, mesmo com dois sistemas instalados.
> Um deles não é Frames, então use o Menu de Inicialização, com [[F12]]. Se os dois são, o servidor desligou os gerenciadores, com a opção boot.show_boot_menu no arquivo jscomputers-server.toml.

> [!SEE] jsc:two_systems, jsc:boot_menu, jsc:firmware
