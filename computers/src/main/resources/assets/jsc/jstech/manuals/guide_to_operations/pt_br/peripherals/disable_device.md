---
section: peripherals
order: 78
---
# Desativando um dispositivo

Desativar um dispositivo faz o computador parar de usar ele, sem você precisar tirar o cabo. Serve, por exemplo, para calar um alto-falante, apagar um monitor ou deixar uma Interface de Redstone parada. Ele continua ocupando a porta dele, e volta a funcionar quando você ativar de novo. Se você desativar um hub, tudo o que está ligado nele é desativado junto.

> [!DEFINE] Desativar
> Fazer um computador parar de usar um dispositivo. A porta continua sendo dele até você ativar de novo.

## No Gerenciador de Dispositivos

No Frames, o Gerenciador de Dispositivos ([](jsc:device_manager)) lista os dispositivos por tipo, por conexão ou por porta.

1. Abra o Gerenciador de Dispositivos.
2. Selecione o dispositivo.
3. Aperte Desativar, ou Ativar se ele já estiver desativado.

A linha de status confirma: ela diz que o dispositivo está desativado, e que o computador para de ler e de escrever nele. Se algum dispositivo não aparecer na lista, procure em outra visão, porque a opção Mostrar dispositivos ocultos fica apagada e não faz nada.

## No MC-DOS e no MC-NET

O MC-DOS e o MC-NET não têm Gerenciador de Dispositivos. Quem faz esse papel é o MSD, o programa de diagnóstico da Midsoft ([](jsc:dos_msd)), que ocupa o terminal inteiro. Aperte L para ver as portas LPT, ou C para as portas COM. LPT e COM são os nomes antigos das portas paralela e serial.

Table: A lista de Portas LPT e COM

| Coluna | O que mostra |
| --- | --- |
| Porta | O nome da porta. |
| Conectado | O que está ligado nela. |
| Estado | Ligado, ou Desligado (desativado). |

Na lista, aperte E para ativar o dispositivo da porta que você escolheu, ou D para desativar. Enter fecha a lista, e F3 sai do MSD.

## No Common Desktop Environment (CDE) e no KDE

No CDE, a janela Informações da Estação de Trabalho tem um botão Dispositivos... ([](jsc:cde_workstation_info)). Na janela que abre, selecione um dispositivo e aperte Desativar ou Ativar.

No KDE, a página Dispositivos por porta do Centro de Informações tem um botão que desativa ou ativa o dispositivo escolhido ([](jsc:kde_plasma)).

## O que acontece com um dispositivo desativado

Ele simplesmente para. Um monitor apaga e diz "Sem sinal - o computador desativou este monitor", um alto-falante não toca nada, um scanner diz DESATIVADO, e uma Interface de Redstone não lê nem emite. O computador também deixa de ler uma unidade, ou os discos da Dock Station, e uma impressora some da lista de impressoras.

Quando um dispositivo é ligado de novo ao computador, ele volta ativado. Por isso, se você não consegue mais chegar nele pela tela, por exemplo, porque era o único monitor, basta cortar o cabo dele e colocar outra vez.

## Se algo der errado

> [!PROBLEM] Um dispositivo ficou apagado, ou sumiu, depois que você desativou ele.
> Ative de novo: com Ativar, no Gerenciador de Dispositivos ou nas Informações da Estação de Trabalho, ou com E, na lista do MSD.

> [!PROBLEM] Você desativou o único monitor do computador.
> Corte o cabo periférico dele e coloque de novo, ou afaste o monitor do computador e encoste outra vez. Ele volta ativado.

> [!PROBLEM] O Gerenciador de Dispositivos não mostra um dispositivo.
> Procure em outra visão da lista, porque a opção Mostrar dispositivos ocultos não faz nada.

> [!SEE] jsc:device_manager, jsc:dos_msd, jsc:cde_workstation_info, jsc:kde_plasma
