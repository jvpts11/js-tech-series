---
section: hal_manager_parts
order: 610
---
# O Neural Manager

O Neural Manager (neuralmgr no prompt) mostra a IA da rede, e é por ele que você dá trabalho a ela. É um programa da própria JSC Technologies, para qualquer sistema da era Vintage em diante ([](jsc:programs)).

## O seu primeiro modelo

1. Guarde uma boa pilha de um item só no armazenamento da rede. Para começar, pedra serve. A {{table}} mostra quantas gastar.
2. Na página Datasets, aperte Amostrar... e escolha o item, a quantidade, o servidor de onde ele sai e o arquivo do dataset. Atenção: esses itens somem, é o preço da mensalidade.
3. Na página Modelos, aperte Novo modelo..., dê um nome, escolha a arquitetura e o tamanho, e aperte Criar.
4. Aperte Treinar... e escolha o modelo, o dataset e a máquina. A página Treinos mostra em que pé está.
5. Carregue o modelo treinado numa máquina da rede e aperte Gerar: o item, a quantidade e o servidor que vai receber.

Os itens vão aparecendo no armazenamento desse servidor conforme ficam prontos, e é assim que você sabe que deu certo.

Table: Até onde um modelo acerta

| Amostras do item | O máximo que ele acerta |
| --- | --- |
| 64 | 50% |
| 256 | 75% |
| 1.024 | 90% |
| 4.096 | 99% |

Além disso, cada arquitetura tem o seu próprio teto, que vai de 80%, no MLP, a 99,5%, na Difusão. O que ele erra sai como AI Slop, e gasta tanta energia quanto o que ele acerta. Ele não vai avisar que errou, e vai entregar com a maior confiança do mundo.

## As páginas dele

Visão geral mostra os tokens da última hora, os modelos, os treinos e o que precisa de atenção. Modelos lista cada arquivo de modelo da rede, com o ícone e a cor dele, a arquitetura, o tamanho, quanto do que ele aprendeu foi feito por outros modelos e onde ele está carregado. Datasets lista o que o SAMPLE pegou, Treinos o que está treinando e quanto falta, e Servidores cada Servidor de IA, com as placas e a temperatura dele. Já Este PC só aparece num computador com processador neural ou com uma Tallas HX1, e mostra o que roda nele mesmo.

Um modelo novo não fica pronto na hora: primeiro os pesos dele são escritos no disco, o que demora mais quanto maior ele for, e a janela mostra o andamento. Carregar coloca um modelo na memória de uma máquina, começando pela memória de vídeo, com uma janela de contexto menor quando a inteira não cabe ([](jsc:ai_statements)).

Um treino vai gravando checkpoints no caminho. Se a máquina desligar, ele volta ao último checkpoint quando ela ligar de novo. Você também pode pausar, e parar grava um checkpoint antes.

> [!PROBLEM] Ele diz que nenhuma máquina com um framework de IA está na rede.
> Instale um framework no computador que vai fazer o trabalho, e ligue ele à rede ([](jsc:ai_frameworks)).

> [!PROBLEM] O treino do meu modelo fica esperando.
> A linha na Visão geral diz o quê. Um dataset que ele já aprendeu inteiro não ensina mais nada: amostre mais itens para o mesmo arquivo.

> [!SEE] jsc:neural_manager, jsc:hal_data_page
