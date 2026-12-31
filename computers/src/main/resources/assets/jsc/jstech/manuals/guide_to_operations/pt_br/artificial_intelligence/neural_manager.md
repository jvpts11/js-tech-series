---
section: artificial_intelligence
order: 30
icon: jsc:ai_rack
---
# O Neural Manager

É no Neural Manager que você cria modelos, treina eles e coloca para trabalhar: é a IA da rede inteira numa janela, em qualquer área de trabalho, ou no comando neuralmgr, num prompt. Um modelo é um arquivo que aprendeu um item a partir de amostras dele, e que depois faz esse item gastando energia.

Ele é um programa da JSC Technologies, para todos os sistemas, da era Vintage em diante, e você consegue ele como qualquer programa: num disco das construções abandonadas da era Vintage, com um Programador, ou num Mirror ([](jsc:programs)). Só que ele apenas dá as ordens. Quem faz o trabalho é uma máquina da rede com um framework de IA instalado, que pode ser o mesmo computador ([](jsc:ai_frameworks)).

## O seu primeiro modelo

1. Instale um framework de IA no computador que vai trabalhar, e coloque ele na sua rede.
2. Guarde uma boa quantidade de um item no armazenamento da rede. Pedra já serve, porque qualquer era consegue fazer.
3. Na página Datasets, aperte Amostrar... e escolha o item, quantos, o servidor de onde eles saem e o arquivo do dataset. Esses itens são gastos.
4. Na página Modelos, aperte Novo modelo..., dê um nome, escolha a arquitetura e o tamanho, e aperte Criar.
5. Aperte Treinar... e escolha o modelo, o dataset e a máquina. A página Treinos mostra quanto falta.
6. Carregue o modelo treinado numa máquina, aperte Gerar e diga o item, quantos, e qual servidor recebe.

Deu certo quando os itens começam a aparecer no armazenamento desse servidor. Quantos saem certos depende de quantas amostras você gastou e da arquitetura: um MLP, por exemplo, nunca passa de 80%. Cada item que sai errado vira um AI Slop ([](jsc:ai_datasets)).

Table: O quanto um modelo acerta

| Amostras do item | O máximo que ele acerta |
| --- | --- |
| 64 | 50% |
| 256 | 75% |
| 1.024 | 90% |
| 4.096 | 99% |

A {{table}} mostra as arquiteturas e até onde cada uma chega, com as configurações que o servidor tem no começo. A lista do que pode ser feito fica na seção [ai] do arquivo jscomputers-server.toml, com o custo de cada item em tokens.

Table: O que cada arquitetura faz

| Era | Arquitetura | O que ela consegue fazer, além do que as eras anteriores fazem |
| --- | --- | --- |
| Vintage | MLP, CNN | Pedra, pedregulho, terra, areia e troncos |
| Transition | DBN | Ferro, cobre, carvão e redstone |
| Standard | VAE, GAN | Ouro, lápis-lazúli e quartzo |
| Advanced | Transformer, MoE, SSM, Diffusion | Diamantes e esmeraldas; o Transformer e o Diffusion também fazem netherita, detritos ancestrais e cascos de shulker |

Já a RNN e a LSTM, as duas da era Vintage, não fazem itens: elas preveem o estoque de um item ([](jsc:ai_forecasts)).

## As páginas dele

A janela tem uma página para cada parte do trabalho: Visão geral (os tokens da última hora, os modelos, os treinos e o que precisa de atenção), Modelos, Datasets, Treinos, Servidores e, num computador que roda modelos ele mesmo, Este PC.

Novo modelo... cria um modelo: um nome, um ícone, que pode ser um item ou um símbolo, sobre uma cor, a arquitetura e o tamanho. Primeiro os pesos dele são escritos no disco, o que demora para um modelo grande, e a janela mostra o andamento. Um modelo já treinado pode ser ajustado com mais treino, ou dar origem a uma nova geração, com o nome terminando em -v2, -v3, e assim por diante. Um modelo novo nunca apaga um arquivo que já existe: escolha outro nome, como a janela sugere. E um arquivo de modelo que você mesmo copiou para um disco aparece na lista quando você abre a janela.

Treinar e Amostrar abrem cada um a sua janelinha. Carregar mostra todas as máquinas que aceitariam o modelo: a memória de cada uma como uma barra, se ele cabe nela, e a que velocidade responderia ([](jsc:models_on_the_cards)). Se o modelo, com a janela de contexto inteira, for grande demais para a máquina, ele é carregado com uma menor, e a nota no final avisa ([](jsc:ai_statements)). O cartão de um modelo mostra o que ele aprendeu, quanto disso foi feito por outros modelos, e onde ele está carregado. Quando uma máquina desliga, ela solta os modelos que estavam nela. E um modelo que você treinou mais continua trabalhando do jeito que foi carregado até você carregar ele de novo. A Visão geral avisa quando isso acontece.

Um treino vai gravando checkpoints pelo caminho, a cada dez minutos, se você não escolher outro intervalo. Se a máquina ficar sem energia, o treino volta para o último checkpoint quando ela ligar de novo. Você também pode pausar, e Parar grava um checkpoint antes.

Servidores lista as suas máquinas, rack por rack. Cada Rack de IA tem uma faixa em cima das máquinas dele, com a água que o CDU leva embora, as unidades da prateleira de energia e quantas placas o GPU Interconnect Switch junta numa só. Embaixo dela, cada máquina mostra a temperatura, o clock e as placas, cada uma pintada com a cor do modelo que está na memória dela. Aperte uma máquina para ver as placas dela por cima, enchendo e trabalhando. Este PC mostra o mesmo do computador em que você está sentado ([](jsc:models_on_the_cards)).

No console de um Mainframe, e em qualquer sistema sem área de trabalho, digite `neuralmgr`: ele ocupa a tela inteira, com os seus modelos numa caixa em cima, e os treinos, as máquinas e o registro embaixo. [[F4]], [[F5]] e [[F6]] começam uma linha de TRAIN, SAMPLE ou INFER, e [[F10]] devolve o terminal.

```command
id: jsc:command/mc_net/neuralmgr
```

## Se algo der errado

> [!PROBLEM] Ele diz que nenhuma máquina com um framework de IA ou um serviço de inferência está na rede.
> Instale um framework no computador que vai trabalhar, ligue ele, e coloque ele na rede ([](jsc:ai_frameworks)).

> [!PROBLEM] Ele diz que um modelo já aprendeu todo o dataset.
> Um modelo aprende cada amostra uma vez só. Coloque mais amostras no mesmo arquivo e treine de novo.

> [!PROBLEM] Ele diz que um item não está na lista da IA.
> Esse servidor não deixa os modelos fazerem esse item. A Estrela do Nether, os élitros e o coração do mar não estão na lista no começo: quem faz esses é uma impressora 3D ([](jsc:printers_3d)).

> [!PROBLEM] Ele diz que o armazenamento está cheio e que a geração está esperando.
> Abra espaço no armazenamento da rede. A geração continua sozinha.

> [!SEE] jsc:ai_racks, jsc:ai_frameworks, jsc:ai_datasets, jsc:ai_statements
