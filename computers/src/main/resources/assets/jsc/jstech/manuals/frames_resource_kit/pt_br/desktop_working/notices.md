---
section: desktop_working
order: 212
icon: jsc:monitor
---
# Avisos e a Central de Ações

Um aviso é um recado que a área de trabalho ou um programa manda para você. Existem dois tipos. A caixa de diálogo espera você responder: é um erro, uma pergunta ou a escolha de com qual programa abrir, e fica no meio da tela, em cima de tudo. O outro tipo diz uma coisa só e some sozinho depois de 9 segundos, e cada edição mostra do seu jeito.

A {{table}} mostra como cada edição avisa.

Table: Os avisos de cada edição

| Edição | O que aparece | Onde |
| --- | --- | --- |
| Frames 95 | Uma janelinha com "OK". Esta não some sozinha: ela espera você. | No meio da tela. |
| Frames XP | Um balão amarelo-claro, com um bico. | Em cima da área de status da barra de tarefas. |
| Frames 7 | Um balão branco, com a figura do programa. | Em cima da área de status da barra de tarefas. |
| Frames 10 | Um toast: um cartão escuro com os botões "Abrir" e "Dispensar". | Na borda direita, em cima da barra. |
| Frames 11 | Um cartão com o nome do programa no alto, escuro quando o modo escuro está ligado. | Na direita, solto do canto. |
| Frames 12 | Um painel nas cores do Autopilot. | Na direita, em cima da barra. |

O Frames Server 2003 usa o balão do Frames XP, e o Server 2008, o do Frames 7.

## Caixas de diálogo

Uma caixa de erro tem o título "Erro". Uma pergunta tem os botões "Sim" e "Não", e um recado simples tem só "OK". Se você clicar fora da caixa, o computador apita e ela continua lá. O [[Esc]] fecha a caixa sem dizer sim, e o [[Enter]] confirma.

## O que um aviso diz

O aviso toca um som quando aparece, a não ser que as Horas de silêncio estejam ligadas. Alguns oferecem alguma coisa: clique num desses, ou no "Abrir" dele, e o programa de que ele fala abre. A {{table}} mostra alguns que você pode ver.

Table: Alguns avisos

| Título | O que ele diz |
| --- | --- |
| Pouca memória | O uso da memória passou de nove décimos. Ele mostra os três programas que mais ocupam, e quanto cada um ocupa. Se depois disso você abrir um programa que não cabe, o sistema cai ([](jsc:frames_memory)). O Frames 95 não dá esse aviso. |
| Memória de vídeo insuficiente | O programa precisa de mais memória de vídeo do que a placa tem livre. |
| Não é possível abrir | Nenhum programa deste computador abre o que você escolheu. |

## O histórico de avisos

Todo aviso vai para uma lista, com o mais novo em cima. No Frames 10 você lê essa lista na Central de Ações. Nela cabem até 12 avisos, e ela só dura enquanto a área de trabalho está aberta: quando fecha, a lista se apaga.

## A Central de Ações, no Frames 10

A Central de Ações é um painel escuro que desce pela direita da tela. Ela abre e fecha no botão da ponta direita da barra de tarefas, e abrir já marca os avisos como lidos.

A lista tem o título "Notificações", com "Limpar tudo" do lado, e um clique num aviso abre o programa dele. Sem avisos, o painel diz "Nenhuma notificação nova". No pé ficam quatro ações rápidas.

A {{table}} mostra o que cada uma faz.

Table: As ações rápidas

| Ação | O que faz |
| --- | --- |
| Todas as configurações | Fecha o painel e abre as Configurações na primeira página, Personalizar. |
| Rede | Abre o Gerenciador de Rede. Se ele não puder abrir, abre as Configurações. |
| Horas de silêncio | Liga e desliga as Horas de silêncio. O botão fica aceso enquanto elas estão ligadas. |
| Som | Abre as Configurações na página Som. |

## Horas de silêncio

Com as Horas de silêncio ligadas, os avisos param de pular na tela: eles vão direto para a lista, sem balão e sem som. Isso não cala as caixas de diálogo, então um erro ou uma pergunta aparece do mesmo jeito.

## Se algo der errado

> [!PROBLEM] Nenhum aviso aparece na tela.
> No Frames 10, as Horas de silêncio podem estar ligadas. Abra a Central de Ações: se o botão delas estiver aceso, clique nele para desligar.

> [!PROBLEM] A lista de avisos está vazia depois de abrir a área de trabalho de novo.
> Isso é normal, porque a lista se apaga quando a área de trabalho fecha.

> [!DEFINE] caixa de diálogo
> Uma caixa no meio da tela que espera você responder.

> [!DEFINE] balão
> Uma caixinha em cima da área de status da barra de tarefas do Frames XP e do Frames 7, que some sozinha depois de 9 segundos.

> [!DEFINE] toast
> O aviso do Frames 10: um cartão escuro na borda direita da tela.

> [!DEFINE] Horas de silêncio
> A opção que impede os avisos de pular na tela. Eles continuam indo para a lista.

> [!SEE] jsc:taskbar, jsc:system_sounds, jsc:frames_settings
