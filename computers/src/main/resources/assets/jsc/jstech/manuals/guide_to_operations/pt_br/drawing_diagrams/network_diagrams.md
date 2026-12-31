---
section: drawing_diagrams
order: 703
---
# Diagramas de rede

O Visual Paradox ([](jsc:visual_paradox)) desenha a sua rede como ela está, com as máquinas, os racks e os cabos. Aí você pode perguntar o que aconteceria se um cabo quebrasse, e desenhar o que quer construir depois.

> [!DEFINE] E se
> Uma pergunta feita só no desenho. Nada muda no mundo.

```drawing jsc:desktop 97 Com o cabo do rack cortado, três servidores caem. A linha verde é o cabo que os manteria na rede.
{"system":"jsc:frames_11","windows":[{"program":"jsc:visual_paradox","x":4,"y":3,"w":504,"h":311,"example":"network,cut"}]}
```

## Ler a sua rede

1. Na primeira página, aperte Rede.
2. Aperte Ler rede. O computador precisa estar nela.
3. Arraste as caixas para onde preferir.

As máquinas do mesmo rack ficam numa caixa só. As outras se juntam pelo que fazem: crafting, mesas, as que estão no ar e as que levam para fora. Cada linha diz qual é o cabo e quanto dele está em uso. Aperte Ler rede de novo quando quiser: o que mudou entra, e a sua arrumação fica.

## E se um cabo quebrar

1. Aperte E se. Um cabo é cortado, o que faria mais falta.
2. Leia o painel: quem cai da rede, que serviços param, quantos itens ficam fora de alcance.
3. Leia O que ajudaria: o cabo mais curto que manteria todos na rede.
4. Aperte Adicionar para desenhar esse cabo, ou Tentar outro para o próximo. Você também pode clicar numa linha para cortá-la.

Um segundo caminho custa alguns blocos de cabo, e a rede continua de pé quando um deles quebra. [](jsc:data_cables) explica os tipos de cabo e até onde cada um chega.

## Desenhar o que não existe

Computador, Rack e Cabo desenham coisas novas, em verde até serem construídas. Para um cabo, escolha o tipo e depois clique nas duas máquinas. Sem nada escolhido, o painel lista o que tudo isso pede, e Construir manda a rede fazer o craft.

## A sala de servidores

Para desenhar os racks vistos de frente, aperte O que já existe na primeira página, depois A sala de servidores. Cada rack mostra as suas linhas e, embaixo, o calor que faz contra o calor que tira.

```drawing jsc:desktop 97 Dois racks de pé e um só desenhado, que ficaria quente demais.
{"system":"jsc:frames_11","windows":[{"program":"jsc:visual_paradox","x":4,"y":3,"w":504,"h":311,"example":"hall"}]}
```

1. Aperte Rack para desenhar um novo.
2. Com ele escolhido, aperte Computador e escolha o que vai dentro, ou Montar alguma coisa para qualquer outra peça.
3. Leia o que está embaixo dele. Um rack que faz mais calor do que tira roda mais devagar, e o número diz quanto.
4. Aperte Adicionar uma Unidade de Refrigeração até ficar verde ([](jsc:rack_cooling_and_heat)).
5. Aperte Construir para fazer o craft das peças, ou Para o projetor para salvar onde os racks vão.

Na sala de servidores, o E se para tudo o que resfria, e você vê quais racks não aguentariam uma Unidade de Refrigeração quebrada.

O que um servidor consome depende das peças dele. Para um que está só desenhado, o programa se guia pelos servidores do mesmo tipo que você tem, ou por um palpite. Escolha a linha dele para digitar o número você mesmo.

## Se algo der errado

> [!PROBLEM] Não há cabo para cortar.
> O desenho não tem Mainframe, ou não tem nenhuma máquina ligada a ele. Leia a rede antes.

> [!PROBLEM] Ele diz que ninguém sabe onde estas máquinas estão.
> Elas foram desenhadas, ou estão desligadas em algum lugar longe. Vá até lá e leia a rede de novo.

> [!PROBLEM] A rede não tem racks.
> A sala é desenhada com os racks da rede do próprio computador. Os seus estão em outra, ou não têm nenhum servidor montado ([](jsc:server_racks)).

> [!SEE] jsc:visual_paradox, jsc:data_cables, jsc:server_racks, jsc:rack_cooling_and_heat
