---
section: computers
order: 52
icon: jsc:mainframe_module_connector
shows: [jsc:mainframe_module_connector]
covers_family: jsc:mainframe_modules
---
# Módulos do Mainframe

O Mainframe cresce para os lados. Quando não cabe mais disco, placa ou memória no gabinete, você encaixa um módulo do lado: um gabinete à parte, e tudo o que ele guarda passa a contar para o Mainframe ([](jsc:mainframes)). Cada lado do Mainframe tem uma porta de módulo atrás de uma tampa e aceita até quatro módulos, um encaixado no outro. Os Subframes e os WAN Gateway Computers aceitam módulos do mesmo jeito ([](jsc:subframes), [](jsc:wan_gateways)), e tudo o que esta página diz do Mainframe vale para eles.

É por dois desses módulos que você vê a máquina: um Módulo de E/S com um Módulo de Console do lado. Um gabinete que aceita módulos não tem lugar para um monitor novo. O que já estava ligado nele num mundo mais antigo continua funcionando até você tirar.

> [!DEFINE] Porta de módulo
> O conector na lateral do gabinete de um Mainframe, onde o módulo se encaixa. A tampa dela sai quando o primeiro módulo entra naquele lado. Sem nada encostado, um clique na tampa com a mão vazia tira ela, e outro coloca de volta.

A {{table}} mostra para que serve cada módulo.

Table: Os oito módulos

| Módulo | O que ele faz |
| --- | --- |
| Módulo de E/S | Leitores ópticos, baias hot-swap e portas USB, usados como num PC, mais a porta de periféricos de onde sai o cabo do console. O sistema do Mainframe lê os discos e os pen drives dele como se fossem seus. |
| Módulo de Console | Uma tela e um teclado para o Mainframe: sente na frente dele para usar o Mainframe. Precisa de um cabo de console até um Módulo de E/S do lado, e de uma saída de vídeo livre no Mainframe. |
| Módulo de Armazenamento | Seis baias de disco: o Mainframe usa esses discos como se fossem dele. |
| Módulo de Expansão de Placas | Sete slots de placa atrás do switch da placa-mãe: as placas contam junto com as do Mainframe, passando pelo switch. |
| Módulo de Energia | Um nobreak para o Mainframe: 2,7 MJ e 3 kW, ou 5,4 MJ e 6 kW com lítio na Advanced e na Exa. A energia entra pela traseira dos blocos de trás. |
| Módulo de Biblioteca de Fitas | Dez fitas da era dele para o Backup Service, como mais uma biblioteca, numerada depois das que ficam nos racks da rede. |
| Módulo de Refrigeração | Só existe na Advanced e na Exa, e é uma unidade de distribuição de líquido. A água fria entra pelo teto do bloco da frente e sai quente pelo teto do bloco de trás, e com isso o Mainframe dissipa muito mais calor. Um balde de água enche ele. |
| Módulo de Expansão de Memória | Dezesseis módulos de memória da era dele: sobra mais memória para o índice de itens do Mainframe. |

## Como encaixar um

Um módulo só encaixa num Mainframe do mesmo estilo: módulo Vintage em Mainframe Vintage, módulo Starflare em Starflare. Não existe módulo no estilo do Quince Mainframe, então esse não aceita nenhum. O módulo ocupa um bloco de largura, dois de altura e dois de profundidade.

1. Fique de frente para o Mainframe e coloque o módulo encostado na lateral dele, virado para o mesmo lado. Se já houver módulos naquele lado, coloque encostado no último.
2. Olhe as tampas: se elas saíram, o módulo encaixou, e o Mainframe já usa o que você colocar nele.
3. Coloque as peças com a mão ({{table}}), ou pela janela do módulo.

Um módulo que não encaixou em nada, ou que está num Mainframe de outro estilo, fica com as tampas fechadas e não faz nada.

Pela frente do módulo você já vê como ele está. A luz verde fica acesa enquanto o Mainframe está ligado. O Módulo de Energia mostra de onde vem a energia, quanto o Mainframe está puxando do que ele aguenta e quanto tem na bateria: na Vintage são dois ponteiros, na Legacy são fileiras de luzes, e depois disso é um visor. O Módulo de Refrigeração mostra quanto calor está levando embora, e a luz âmbar acende quando ele está parado com o Mainframe ligado. O Módulo de Biblioteca de Fitas mostra quantas fitas estão dentro e se o leitor está ocupado. Já a tela do Módulo de Console fica apagada enquanto o Mainframe estiver desligado, ou enquanto não houver um cabo de console ligando os dois.

Três módulos se abrem pela frente, uma baia de cada vez: os discos do Módulo de Armazenamento saem em gavetinhas, a memória do Módulo de Expansão de Memória fica em quatro gavetas, e a tampa do Módulo de Expansão de Placas gira e mostra sete lugares numerados. Um contorno mostra em qual baia você vai mexer.

Table: Como mexer nas peças de um módulo

| Para | Faça isto |
| --- | --- |
| Abrir uma baia ou a tampa | Clique nela com a mão vazia. Para fechar, clique de novo. |
| Colocar uma peça naquela baia | Com a baia aberta, clique nela com a peça na mão. Uma gaveta de memória leva quatro módulos, uma gavetinha de disco leva um, e um lugar de placa também. |
| Tirar uma peça daquela baia | Com a baia aberta, agache e clique nela com a mão vazia. |
| Colocar uma peça ou uma fita no primeiro lugar livre, seja qual for | Use o módulo com ela na mão, em qualquer lugar que não seja uma baia. As placas só entram com a tampa aberta. |
| Tirar a última peça ou fita | Agache e use o módulo com a mão vazia, em qualquer lugar que não seja uma baia. No Módulo de Expansão de Placas, isso abre e fecha a tampa. |
| Ligar um Módulo de Console ao Módulo de E/S do lado | Use um cabo periférico nele. O cabo é gasto e vira o cabo curto do console. |

> [!PROBLEM] A gavetinha do disco não sai e a luz dela pisca.
> O Mainframe está rodando a partir daquele disco. Desligue ele primeiro. Os outros discos saem com ele ligado mesmo.

> [!NOTE] Quando você quebra um módulo, ele volta como item, e as peças que estavam nele caem do lado.

## A janela do módulo

Clique num módulo com a mão vazia e a janela dele abre. Só o Módulo de Console não tem uma: nele, a mão vazia faz você sentar na frente da tela. Se a frente do módulo tiver baias, clique embaixo delas ou na lateral, porque as baias e os botões já respondem à mão.

A janela mostra o módulo por dentro, com cada peça no lugar dela. Clique numa peça para tirar, e coloque outra do mesmo jeito que num computador. Do lado da figura ficam os dados do módulo, e embaixo ele avisa o que precisa da sua atenção.

No meio fica **a fila**: o Mainframe no centro e os módulos de cada lado, na ordem em que estão. Clique num deles e a janela dele abre, ou clique no M para abrir o Mainframe, sem precisar andar de um para o outro.

Table: Para que serve cada janela

| Módulo | O que a janela mostra |
| --- | --- |
| Armazenamento | Quanto cada disco está cheio, e de qual arranjo os discos fazem parte. |
| Expansão de Placas | As placas, as filas que elas somam e quanto consomem. Um botão abre e fecha a tampa. |
| Expansão de Memória | Quanta memória ele soma, e quanto do índice da rede cabe na memória. |
| Energia | De onde vem a energia, quanto tem nas baterias e quanto tempo elas duram. |
| Biblioteca de Fitas | O que tem em cada fita e quanto ela está cheia, e o que o leitor está fazendo agora. A fita que está no leitor só sai quando o trabalho acaba. |
| Refrigeração | O calor que ele leva embora e as duas águas. Um botão abre o interruptor, o redstone, o fusível e a bateria dele. |
| E/S | O disco na bandeja, os pen drives nas portas, um botão para a bandeja e o **Iniciar por ele**, que reinicia o Mainframe direto no instalador do sistema daquele disco ou pen drive. |

Um módulo que não encaixou em nada também tem janela. Ela diz SOLTO, explica por que ele não encaixou e devolve as peças que estão nele.

## Como resfriar um Mainframe com água

O Módulo de Refrigeração passa o calor do Mainframe para a água: até 16 kW, com um milibalde por segundo para cada quilowatt que o Mainframe consome. O líquido é **água** comum, e quem coloca ela lá é um **balde**. As ligações ficam no teto e na traseira ({{table}}).

Table: As ligações do Módulo de Refrigeração

| Ligação | Onde fica |
| --- | --- |
| COLD: por onde entra a Água Fria, ou água comum | O teto do bloco da frente |
| HOT: por onde sai a Água Quente | O teto do bloco de trás |
| Energia, baixa tensão, até 500 W | A traseira do bloco de baixo, atrás |

1. Encaixe o Módulo de Refrigeração num Mainframe Advanced ou Exa, e leve energia até a traseira dele.
2. Monte um Dry Cooler por perto. Não precisa de CDU, porque o módulo já é uma.
3. Passe um cano da porta HOT do módulo até a Entrada de Líquido do Dry Cooler, e outro da Saída de Líquido do Dry Cooler de volta até a porta COLD do módulo. As duas portas ficam lado a lado, então pinte os canos de cores diferentes onde eles se encostam.
4. Use um balde de água em qualquer bloco do módulo. A linha que aparece em cima da hotbar diz quanto ele tem: no máximo 2.000 mB, que são dois baldes.

A janela dele diz quanto tem de cada água, e o que está faltando quando ele fica parado. Ele trabalha enquanto o Mainframe roda, e fica parado quando ele está desligado. As portas, os canos e o Dry Cooler são iguais aos de um rack, e [](jsc:liquid_cooling) explica tudo isso com calma.

## Como fazer

Cada módulo é feito na bancada da era do Mainframe dele ([](jsc:electronics_workbench)), em volta do Gabinete de Módulo do estilo dele, e todo Gabinete de Módulo leva um Conector de Módulo do Mainframe. Aqui estão o conector, o gabinete da Standard e um módulo feito com ele.

```recipes
type: jsc:vintage_electronics
making: jsc:mainframe_module_connector
```

```recipes
type: jsc:standard_electronics
making: jsc:standard_module_cabinet
```

```recipes
type: jsc:standard_electronics
making: jsc:standard_storage_module
```

## Se algo der errado

> [!PROBLEM] O módulo não faz nada, e as tampas continuam fechadas.
> Ele não encaixou em nada. Veja se ele está encostado na lateral do Mainframe, ou no último módulo daquele lado, virado para o mesmo lado, e se o Mainframe é do mesmo estilo.

> [!PROBLEM] Um lado não aceita mais módulos.
> O máximo são quatro módulos de cada lado. Use o outro lado.

> [!PROBLEM] Aparece "Essa peça não serve neste Mainframe."
> O módulo aceita o que o Mainframe dele aceita: a memória que serve na placa-mãe, e discos e placas da era dele ou de uma mais antiga.

> [!PROBLEM] O Módulo de Console não mostra imagem.
> Ou falta o cabo do console, ou o Mainframe não tem uma saída de vídeo livre para ele. Use um cabo periférico no módulo e coloque uma placa de vídeo no Mainframe ([](jsc:mainframes)).

> [!PROBLEM] O Módulo de Refrigeração não faz nada.
> Ele fica parado enquanto o Mainframe está desligado. Se o Mainframe está ligado, ou falta água, ou a Água Quente não tem para onde ir: use um balde de água nele e confira o cano da porta HOT até o Dry Cooler.

> [!SEE] jsc:mainframes, jsc:liquid_cooling
