---
section: frames_machine_tools
order: 225
---
# O Visualizador de Eventos

O computador anota o que acontece com ele: quando ligou, como desligou, o que você instalou e quem entrou pela rede. O Visualizador de Eventos deixa você ler essas anotações. Abra ele quando encontrar apagado um computador que você tinha deixado ligado, porque é ele que diz por que a máquina parou.

Ele vem em todo Frames, do Frames XP em diante. Fica nas Ferramentas Administrativas do menu Iniciar, e o nome eventvwr abre ele pelo prompt ou pela caixa Executar.

> [!DEFINE] Visualizador de Eventos
> O programa do Frames que mostra o que o computador anotou sobre si mesmo, uma linha para cada coisa que aconteceu.

## Descobrindo por que o computador parou

1. Ligue o computador de novo e abra o Visualizador de Eventos.
2. Clique em "Sistema", na esquerda. O evento mais novo fica em cima.
3. Clique em "Mostrar só os erros", na direita, para sobrar só o que deu errado.
4. Clique na primeira linha. O evento inteiro aparece embaixo da lista.

A {{table}} mostra o que querem dizer as linhas de um computador que parou sozinho.

Table: Por que um computador apaga

| O evento diz | O que fazer |
| --- | --- |
| A energia caiu | Não chegou mais nada ao computador. Veja o cabo dele e o que alimenta esse cabo ([](jsc:turning_on)), ou dê uma bateria a ele ([](jsc:upses)). |
| A rede elétrica entregou menos do que a máquina consome | Leve uma linha mais forte até ele, ou tire máquinas da que ele usa. |
| A fonte queimou | Coloque outra no gabinete ([](jsc:power_supplies)). |
| O processador passou da temperatura segura | Ele precisa de um cooler melhor ([](jsc:cooling)). |
| Acabou a memória | Abra menos programas, ou coloque mais memória ([](jsc:memory)). |
| Uma peça foi tirada com ele rodando | Desligue o computador antes de abrir o gabinete. |

Depois de qualquer uma delas, o próximo início anota mais uma linha: "A vez anterior terminou sem ninguém desligar o sistema."

## Os três logs

Table: O que cada log guarda

| Log | O que tem nele |
| --- | --- |
| Aplicativo | Os programas que você instalou e os que removeu. |
| Segurança | Quem entrou, vindo de outro computador. |
| Sistema | Cada vez que ele ligou e desligou, os serviços, e por que ele parou. |

Cada linha tem o nível, que é Informações, Aviso ou Erro, o dia e a hora do mundo, quem anotou, e um número. "Atualizar" lê os logs de novo, e "Mostrar todos os eventos" traz de volta o que os erros esconderam.

Os logs ficam no disco do sistema quando o computador desliga. Eles guardam as linhas mais novas, e as mais antigas dão lugar a elas. Um sistema instalado do zero começa com os logs vazios.

Num Linux, quem lê as mesmas coisas pelo prompt é o journalctl ([](jsc:system_log)). Nos sistemas da Quince, o programa se chama Console.

## Se algo der errado

> [!PROBLEM] O Visualizador de Eventos diz "Não há eventos neste log."
> Ainda não aconteceu nada desse tipo, ou só os erros estão aparecendo. Clique em "Mostrar todos os eventos".

> [!PROBLEM] O computador parou, e o log Sistema não fala disso.
> O sistema ainda não estava de pé: um computador que para no firmware não tem sistema para anotar nada. Veja o que o firmware mostra ([](jsc:firmware)).

> [!SEE] jsc:task_manager, jsc:system_log, jsc:services
