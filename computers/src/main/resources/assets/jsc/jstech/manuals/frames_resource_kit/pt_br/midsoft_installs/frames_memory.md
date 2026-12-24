---
section: midsoft_installs
order: 202
icon: jsc:monitor
---
# Memória e as edições do Frames

A memória, ou RAM, é onde o computador segura o sistema e os programas que estão abertos. Quando ela acaba, o Frames não recusa o programa que pediu mais: ele trava. Esta página explica o que gasta a memória, o aviso que vem antes do travamento e o que fazer nos dois casos.

O Setup não recusa uma máquina por ter pouca memória. A página de verificação dele só mostra quanto ela tem. Uma máquina assim roda apertada e demora para iniciar, como a seção sobre RAM apertada explica mais abaixo.

## O que gasta a memória

O sistema pega a RAM dele primeiro: 32 MB no Frames 95, 128 MB no XP, 1 GB no 7, 3 GB no 10, 8 GB no 11 e 16 GB no 12 ([](jsc:frames_which_machine)). Depois, cada janela que você abre pega o que o programa dela ocupa, e o mesmo vale para cada serviço e cada programa iniciado pelo prompt.

Um programa ocupa mais numa máquina mais nova, porque o software cresceu junto com as máquinas para as quais foi escrito. A {{table}} compara cada era com uma máquina Legacy, onde a maioria dos programas que vêm com o sistema ocupa 16 MB.

Table: Quanto um programa ocupa em cada era

| Era da máquina | Comparado com uma Legacy | Um programa de 16 MB lá ocupa |
| --- | --- | --- |
| Vintage | um dezesseis avos | 1 MB |
| Legacy | o mesmo | 16 MB |
| Transition | 2 vezes mais | 32 MB |
| Standard | 4 vezes mais | 64 MB |
| Advanced | 8 vezes mais | 128 MB |
| Exa | 16 vezes mais | 256 MB |

Só que o Frames não vive apenas da memória. Ele mantém no disco um arquivo de paginação, e empresta esse espaço para os programas quando a memória enche: uma vez e meia a memória no Frames 95 e no XP, e o mesmo tanto da memória do Frames 7 em diante. O que está nesse arquivo roda mais devagar ([](jsc:swap)). Então o limite de verdade é a memória somada com o arquivo de paginação.

O Gerenciador de Tarefas mostra quem está ocupando o quê ([](jsc:task_manager)).

## O aviso e o travamento

Quando um programa precisa de mais do que sobrou dos dois juntos, o Frames trava. Isso vale para uma janela, para um programa iniciado no prompt e para um serviço. As edições mais novas avisam antes.

Table: O que acontece conforme a memória enche

| Edição | Kernel | O que acontece |
| --- | --- | --- |
| Frames 95 | Cooperativo | O sistema trava, sem aviso nenhum. |
| Frames XP e mais novos | Preemptivo | Um balão avisa uma vez, ao passar de nove décimos da memória e do arquivo de paginação. Depois disso, o sistema trava no programa que não couber. |

O balão diz "Pouca memória". Ele pede para você fechar alguns programas antes de abrir outros, e mostra os três que mais ocupam, com o tamanho de cada um.

Cada edição cai na sua própria página. O Frames 95 diz que ocorreu uma exceção fatal. O XP e o 7 mostram um erro de parada chamado MEMORY_MANAGEMENT. O Frames 10, o 11 e o 12 mostram uma carinha triste, um código para escanear e o código de parada MEMORY_MANAGEMENT.

A página toma todos os monitores que mostram o computador, e enquanto ela está lá as teclas e os cliques não fazem nada. Ela fica 4,2 segundos no Frames 95, 6 segundos no XP, 8 segundos no 7 e 10 segundos nos mais novos. Depois o computador começa de novo pelo autoteste, com todos os programas fechados, e o que você não tinha salvo se perde.

```drawing jsc:crash 97 O erro de parada do Frames XP, MEMORY_MANAGEMENT.
{"system":"jsc:frames_xp","cause":"memory"}
```

## A página vermelha

A mesma página em vermelho quer dizer que o problema foi no hardware, e não na memória. A {{table}} mostra o que faz ela aparecer.

Table: O que a página vermelha quer dizer

| O que aconteceu | E depois |
| --- | --- |
| Você tirou um módulo de memória, uma placa de expansão ou o disco do sistema com o computador ligado. | Ele começa de novo, se ainda tem o que precisa. Se não tem, o monitor apaga. |
| O processador passou da temperatura segura ([](jsc:cooling)). | O computador desliga. |
| A fonte falhou ([](jsc:power_supplies)). | O computador desliga. |
| A energia que chega ao computador caiu e subiu ([](jsc:upses)). | O computador desliga. |

Do Frames 10 em diante, a página diz qual peça falhou. Já tirar o processador, a placa-mãe ou a fonte desliga o computador na hora, sem página nenhuma.

## Memória de vídeo

Os programas gráficos também precisam de memória de vídeo, que é a da placa de vídeo ([](jsc:graphics_cards)). Quando uma janela pede mais do que tem livre, ela não abre, e nada trava: um balão diz "Memória de vídeo insuficiente" e pede para você desligar um monitor ou fechar um programa gráfico.

## RAM apertada e o tempo para iniciar

Uma máquina está apertada para um sistema quando tem menos do que o dobro da RAM que ele usa para si. Nesse caso, ele leva uma vez e meia o tempo normal para iniciar. A {{table}} mostra a partir de quanto cada edição deixa de ficar apertada.

```table
{"caption": "Memória abaixo da qual cada edição fica apertada", "heads": ["Edição", "Apertada abaixo de"], "rows": [[{"words": "Frames 95"}, {"amount": 64, "unit": "MB"}], [{"words": "Frames XP"}, {"amount": 256, "unit": "MB"}], [{"words": "Frames 7"}, {"amount": 2048, "unit": "MB"}], [{"words": "Frames 10"}, {"amount": 6144, "unit": "MB"}], [{"words": "Frames 11"}, {"amount": 16384, "unit": "MB"}], [{"words": "Frames 12"}, {"amount": 32768, "unit": "MB"}]]}
```

O resto da espera depende de três coisas: do tamanho do sistema, da velocidade do disco e de quão nova é a máquina. Com RAM suficiente e um disco rígido, o Frames XP numa máquina Legacy inicia em uns 6 segundos, o Frames 12 numa Exa em uns 14 e o Frames 11 numa Advanced em uns 17. O Frames 7 numa Transition e o Frames 10 numa Standard levam o máximo que existe, 20 segundos. Um SSD lê quatro vezes mais rápido que um disco rígido, e um NVMe dezesseis vezes, então colocar o sistema num desses é o que mais encurta a espera ([](jsc:disks)).

> [!DEFINE] Kernel
> A parte do sistema que roda os programas e troca de um para o outro.

> [!DEFINE] Kernel cooperativo
> Um kernel em que cada programa devolve o processador por conta própria, porque nada obriga ele a isso.

> [!DEFINE] Kernel preemptivo
> Um kernel que troca os programas à força, para que nenhum fique segurando o processador.

> [!DEFINE] Balão
> O pequeno aviso que aparece na área de notificação da área de trabalho.

> [!DEFINE] RAM apertada
> A situação de uma máquina que tem menos do que o dobro da RAM que o sistema usa para si.

## Se algo der errado

> [!PROBLEM] O computador reinicia depois de uma página azul.
> Um programa precisou de mais memória do que sobrava. Feche um programa antes de abrir outro, ou coloque mais RAM ([](jsc:memory)).

> [!PROBLEM] Um balão diz "Pouca memória".
> A memória passou de nove décimos. Feche um programa, ou coloque mais RAM no computador ([](jsc:memory)).

> [!PROBLEM] A página de erro é vermelha.
> Foi o hardware. Se você tirou uma peça, coloque ela de volta. Se não, olhe a refrigeração, a fonte e a energia (a {{table:-2}}). Depois ligue o computador de novo, se o monitor apagou.

> [!PROBLEM] Um balão diz "Memória de vídeo insuficiente".
> Desligue um monitor, ou feche um programa gráfico.

> [!PROBLEM] O computador demora muito para iniciar.
> Coloque mais RAM até chegar no dobro do que o sistema usa, como mostra a {{table:-1}}, ou coloque o sistema num SSD ou num NVMe.

> [!SEE] jsc:memory, jsc:swap, jsc:task_manager, jsc:frames_which_machine
