---
section: prompt_system
order: 241
---
# A máquina: status, config, devices, reboot, date e mem

Estes comandos perguntam coisas para a própria máquina e mudam o jeito dela. O status, o config, o devices e o reboot existem em todos os sistemas, então o que você aprende aqui vale em qualquer prompt. O date e o mem são do MC-DOS e das edições do Frames.

Table: Os comandos da máquina

| Comando | O que faz |
| --- | --- |
| `status` | Mostra se o computador está rodando, quanto trabalho ele dá conta e a rede dele. |
| `config` | Mostra e muda as configurações dele. |
| `devices (dev, peripherals)` | Lista os aparelhos ligados a ele. |
| `reboot (restart)` | Reinicia ele. |
| `date (time)` | Diz o dia e a hora do mundo. |
| `mem` | Mostra a memória dele. |

## status

A primeira linha do status diz ONLINE em verde, ou OFFLINE em vermelho. Depois vêm três linhas.

> [!DEFINE] Tick
> A batida do jogo. Um segundo tem 20.

A {{table}} mostra as linhas do status.

Table: As linhas do status

| Linha | O que mostra |
| --- | --- |
| `cpu` | A velocidade do processamento, em it/t (itens por tick). |
| `ram` | O buffer de memória, em it: quantos itens ele segura no caminho. |
| `rede` | vinculado, com o id da rede entre parênteses, ou -- quando não tem rede. |

```command
id: jsc:command/mc_dos/status
```

## config

Sozinho, o config lista as configurações deste computador, cada uma com a chave e o valor. Com uma chave e um valor depois dele, ele muda uma delas e responde com a chave e "definido". Quase todas também estão na janela de Configurações de uma área de trabalho; já no MC-DOS, o config é o único lugar.

A {{table}} mostra as que você mais vai querer mudar.

Table: Configurações da máquina

| Chave | O que faz |
| --- | --- |
| `name` | O nome do computador, que o whoami mostra e a janela dele também. |
| `hostname` | O nome pelo qual a rede conhece ele. |
| `remote on ou off` | Se outros computadores podem abrir um shell aqui com ssh e rodar programas aqui. Vem ligado. |
| `netshare` | Quanto dos itens do disco do sistema a rede pode pegar, em milésimos, de 0 a 1000 ([](jsc:local_storage)). |
| `share PASTA [read ou write]` | Abre uma pasta para a rede. Uma pasta compartilhada aparece como \\\\<host>\\<nome>. |
| `unshare NOME` | Fecha uma pasta compartilhada. |
| `volume` | O volume do som do computador, de 0 a 100. |
| `theme` | Aplica numa área de trabalho um conjunto pronto de cor de destaque e papel de parede. |

Por exemplo, config netshare 500 deixa a rede pegar metade dos itens do disco, e config share C:\\WORK write abre a pasta WORK para os outros computadores gravarem nela ([](jsc:shared_folders)).

```session
{"lines": [{"prompt": "C:\\> ", "text": "config netshare 500", "typed": true}, {"text": "netshare set"}], "look": "jsc:guide/terminal/dos", "title": "MC-DOS"}
```

```command
id: jsc:command/mc_dos/config
```

## devices e reboot

> [!DEFINE] Periférico
> Um aparelho ligado a um computador, como um monitor, uma unidade ou uma impressora.

O devices lista os periféricos ligados a este computador. Só um computador com portas para eles tem esse comando, então um servidor de rack não tem.

```command
id: jsc:command/mc_dos/devices
```

O reboot reinicia o computador na hora. Já o reboot --firmware reinicia direto no Setup do firmware, sem você precisar acertar a hora de apertar uma tecla ([](jsc:setup_utility)). O prompt diz "O sistema está sendo desligado para reiniciar AGORA!" e reinicia.

> [!WARNING] O reboot começa na hora, sem perguntar nada. Salve o seu trabalho antes de digitar.

```command
id: jsc:command/mc_dos/reboot
```

## date e mem

O date mostra o dia e a hora do relógio do mundo. O primeiro dia é o dia 0. Nesse relógio, o dia começa às 06:00, quando o sol nasce.

> [!DEFINE] Relógio do mundo
> O único relógio que o mundo inteiro usa. É por ele que rodam as tarefas agendadas e que se marca a hora dos arquivos.

```command
id: jsc:command/mc_dos/date
```

O mem mostra quanta memória o computador tem, quanta está em uso agora e quanta já foi prometida para o que está rodando. Livre é o que sobra depois de tirar a prometida, e é ela que diz se ainda cabe mais um programa.

> [!DEFINE] Memória comprometida
> A memória prometida aos programas que estão rodando. Pode ser mais do que a que está em uso neste momento.

Table: As linhas do mem

| Linha | O que mostra |
| --- | --- |
| Memória total | Toda a memória do computador, em MB. |
| Em uso | A memória ocupada neste momento. |
| Comprometida | A memória prometida aos programas que estão rodando, em MB. |
| Livre | A total menos a comprometida, em MB. Nunca fica abaixo de zero. |

No Frames, um programa ainda pode abrir com 0 MB livres, usando o arquivo de paginação ([](jsc:frames_memory)).

```command
id: jsc:command/mc_dos/mem
```

## ver, systeminfo e shutdown

O ver mostra o sistema e a versão dele, no MC-DOS e em todos os Frames.

```command
id: jsc:command/mc_dos/ver
```

Do Frames XP em diante, o systeminfo mostra tudo sobre a máquina numa lista só: o nome, o sistema, há quanto tempo ela está ligada, o processador, a memória e a rede.

```command
id: jsc:command/frames/systeminfo
```

O shutdown desliga o computador com /s, e reinicia com /r. Com /t 60 ele espera um minuto antes, contando no próprio prompt, e um [[Ctrl+C]] ali cancela tudo.

```command
id: jsc:command/frames/shutdown
```

## A velocidade dele, e o que as placas de vídeo fazem

O si abre o Morton SysInfo, que mostra as peças da máquina e quantas vezes ela é um IMB PC XT. É um programa que você instala antes, no MC-DOS ou no Frames ([](jsc:benchmarks)).

```command
id: jsc:command/mc_dos/si
```

O envya-smi vem com o driver de uma placa de vídeo Envya, então ele existe no computador que tem uma. Ele mostra a temperatura de cada placa, quanto ela consome, quanto da memória dela está ocupada e o que está nela. Com envya-smi -l 1 ele mostra de novo a cada segundo, até você apertar [[Ctrl+C]].

```command
id: jsc:command/frames/envya-smi
```

## Se algo der errado

> [!PROBLEM] configuração desconhecida: NOME
> A máquina não tem uma configuração com essa chave. Digite config sozinho para ver quais existem.

> [!PROBLEM] netshare precisa de um número de 0 a 1000
> Coloque um número inteiro de 0 a 1000. O 1000 é tudo que está no disco, e o 0 é nada.

> [!PROBLEM] O config share diz que este computador já compartilha todas as pastas que pode.
> Feche uma com config unshare NOME, e aí compartilhe a nova.

> [!PROBLEM] outra pasta já está compartilhada como NOME
> Duas pastas com o mesmo nome não podem ser compartilhadas juntas. Renomeie uma, ou pare de compartilhar a antiga antes.

> [!PROBLEM] nada está compartilhado como NOME
> Confira o nome. O config unshare recebe o nome do compartilhamento, que o config mostra na linha shares.

> [!PROBLEM] O devices não aparece no help.
> Este computador não tem portas para periféricos, então não tem esse comando. Use um que tenha, ou leia [](jsc:peripheral_cables).

> [!SEE] jsc:setup_utility, jsc:shared_folders, jsc:peripheral_cables
