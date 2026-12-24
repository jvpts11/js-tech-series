---
section: network_operation
order: 107
icon: jsc:mainframe
---
# Serviços no Mainframe

O Mainframe roda dois tipos de software para a rede dele: o motor, que planeja o trabalho da rede, e o Motor de Automação, que roda as tarefas salvas. Todo Mainframe novo já vem com o Midsoft IQL Server instalado e funcionando, na versão da era dele, então para a primeira rede você não precisa instalar mais nada.

Um serviço está ligado ou desligado, e só funciona com o Mainframe ligado. Se você formatar o disco do Mainframe, todos os serviços vão embora junto.

## Os motores

A {{table}} mostra os motores que existem.

Table: Os motores do Mainframe

| Motor | O que faz |
| --- | --- |
| Midsoft IQL Server | Planeja o trabalho da rede e responde em IQL. O estúdio dele é o ISMS. ([](jsc:engines)) |
| NextgreIQL | Mostra como planejou o trabalho e deixa você dar palpite no planejamento. |
| Prophet YourIQL | O motor popular e leve: IQL simples, rápido e com pouco uso de memória. |
| Prophet Database | Você diz em que estado a rede deve ficar, e ele descobre como chegar lá e manter assim. |

O NextgreIQL e o Prophet YourIQL precisam de um Mainframe da Legacy em diante. Se quiser saber quando vale a pena usar cada um, veja o livro Aprendendo IQL ([](jsc:iql_engines_overview)).

Só um motor planeja por vez. O primeiro que você instala em uma rede sem motor já fica ativo. Se houver mais de um, é o que você ativar que passa a planejar. O trabalho que o anterior já tinha planejado continua normalmente, porque uma Operação é da rede desde o momento em que é criada.

Trocar de motor leva de 2 segundos a 2 minutos, e demora mais quanto mais tipos de item a rede guarda. Durante a troca, a rede fica sem motor. A janela da troca mostra o que a rede está fazendo, nesta ordem:

1. Para de aceitar planos novos.
2. Mantém as Operações em andamento nos planos delas.
3. Para o motor antigo.
4. Inicia o motor novo.
5. Descobre o armazenamento e as máquinas.
6. Constrói os índices.
7. Publica as capacidades.
8. Pronto: daqui em diante, quem planeja é o motor novo.

## O Motor de Automação

É ele que guarda as tarefas da rede e roda cada uma na hora certa. Quem escreve e acompanha essas tarefas é você, no Gerenciador de Automação ([](jsc:automation_engine)).

## Instalando e usando

Tirando o primeiro motor, você mesmo instala os serviços no Mainframe. Tanto um motor quanto o Motor de Automação se instalam como qualquer programa, pela mídia deles em uma unidade ligada ao Mainframe ([](jsc:programs)). Os discos aparecem em construções abandonadas, e o Programador também vende ([](jsc:computer_villagers)).

Os motores você controla pela aba Serviços do Gerenciador de Rede ([](jsc:network_manager)). O cartão no alto diz qual motor está ativo e se ele está Rodando, Parado ou Trocando, com os botões Configurar..., Parar, Iniciar... e Trocar... embaixo. Iniciar... e Trocar... abrem a lista dos motores instalados: escolha um e confirme em Iniciar ou Trocar. Cada botão está explicado em detalhes na página dele ([](jsc:engine_services)).

Mais embaixo, a aba lista os Subframes da rede e diz quem assume se este Mainframe cair ([](jsc:subframes)). Em OUTROS SERVIÇOS ficam o Motor de Automação e o Mirror Server da rede, que pode estar em qualquer computador dela ([](jsc:mirror)), cada um rodando ou não instalado.

Um Mainframe sem área de trabalho, como um que roda o MC-NET, não tem o Gerenciador de Rede. Nele, você controla o Midsoft IQL Server no prompt, com o comando iqlengine: iqlengine status, iqlengine stop e iqlengine start.

## Se algo der errado

> [!PROBLEM] A aba Serviços diz Nenhum motor da rede rodando.
> Instale um motor, ou inicie o que já está instalado. Até lá, o armazenamento funciona, mas crafts e consultas são recusados.

> [!PROBLEM] A troca de motor não começa.
> Já existe outra troca em andamento, o motor não está instalado, o Mainframe está desligado, ou esse motor já é o ativo.

> [!PROBLEM] A aba Serviços diz que não há nenhum motor instalado neste Mainframe.
> Coloque a mídia de instalação do motor em uma unidade ligada ao Mainframe e instale ele ali ([](jsc:engine_services)). Isso acontece depois de formatar o disco, que leva todos os serviços embora.

> [!SEE] jsc:network_manager, jsc:engines, jsc:automation_engine
