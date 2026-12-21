---
section: hal_manager_parts
order: 610
---
# O Neural Manager

O Neural Manager (neuralmgr num prompt) mostra a IA da rede. Visão geral tem os tokens da última hora, os modelos, os treinos e o que precisa de atenção. Modelos lista cada arquivo de modelo da rede com o seu ícone e a sua cor, em que é construído, o tamanho, quanto do que aprendeu foi feito por modelos, e onde está carregado. Datasets lista o que o SAMPLE pegou; Treinos o que está treinando e até onde foi; Servidores cada AI Server com as placas e o calor; Este PC, num computador com processador neural ou uma Tallas HX1, o que roda nesse próprio computador.

Novo modelo cria um modelo: o nome, o ícone e a cor, em que é construído (de um MLP pequeno a um Transformer, uma mistura de especialistas ou um modelo de difusão) e o tamanho. Um modelo novo não fica pronto de uma vez: os pesos são escritos primeiro, o que demora mais quanto maior ele for, e a janela mostra até onde foi. Treinar ensina um dataset a um modelo; Amostrar pega um dataset dos itens de um servidor; Carregar põe um modelo na memória de uma máquina, primeiro na memória de vídeo.

Um treino escreve checkpoints conforme avança. Se a máquina desliga, ele volta ao último checkpoint quando ela voltar; você pode pausá-lo, e parar escreve um checkpoint antes.
