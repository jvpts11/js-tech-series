---
section: computers
order: 52
icon: jsc:mainframe_module_connector
shows: [jsc:mainframe_module_connector]
covers_family: jsc:mainframe_modules
---
# Módulos do Mainframe

Um Mainframe cresce para os lados. Cada lado do gabinete dele tem uma porta de módulo atrás de uma tampa, e um módulo é um gabinete à parte que se encaixa nessa porta: até quatro de cada lado, cada um encadeado no lado de fora do anterior.

> [!DEFINE] Porta de módulo
> O conector no lado do gabinete de um Mainframe onde um módulo se liga. A tampa sai quando o primeiro módulo se encaixa nesse lado.

Um módulo só se encaixa num Mainframe do mesmo estilo: um módulo Vintage num Mainframe Vintage, um módulo Starflare num Starflare. Ponha-o junto ao lado do Mainframe, virado para o mesmo lado que ele, ou junto ao último módulo desse lado. Um módulo que não se encaixa em nada, ou que está num Mainframe de outro estilo, fica com as tampas fechadas e não faz nada.

Tudo se faz no próprio módulo, no mundo. Nenhum tem janela: você põe e tira as peças com a mão, e o Mainframe usa o que os módulos guardam ({{table}}).

Table: Os oito módulos

| Módulo | O que faz |
| --- | --- |
| Módulo de E/S | Leitores ópticos, baias de troca a quente e portas USB usados como num PC, e a porta de periféricos de onde sai o cabo do console. O sistema do Mainframe lê os discos e os pen drives dele como unidades suas. |
| Módulo de Console | Uma tela e um teclado para o Mainframe. Ligue-o a um Módulo de E/S ao lado com um cabo de console curto, de porta a porta; sente nele para usar o Mainframe. |
| Módulo de Armazenamento | Seis baias de unidades: o Mainframe usa as unidades delas como suas. |
| Módulo de Expansão de Placas | Sete slots de placas atrás do switch da placa-mãe: as placas contam com as do Mainframe, através do switch. |
| Módulo de Energia | Um nobreak para o Mainframe: 2,7 MJ e 3 kW, ou 5,4 MJ e 6 kW a lítio no Advanced e no Exa. Recebe energia atrás dos blocos de trás. |
| Módulo de Biblioteca de Fitas | Dez fitas da era dele para o Serviço de Backup, uma biblioteca numerada depois das dos racks da rede. |
| Módulo de Refrigeração | O do Advanced e do Exa: uma unidade de distribuição de refrigerante. A água fria da instalação entra no teto do bloco da frente e sai quente no teto do bloco de trás, e o Mainframe dissipa esse tanto a mais de calor. |
| Módulo de Expansão de Memória | Dezesseis módulos de memória da era dele: o índice de itens do Mainframe ganha mais memória. |

> [!NOTE]
> Um módulo é construído com o Gabinete de Módulo do seu estilo e o Conector de Módulo do Mainframe.

## Se algo der errado

> [!PROBLEM] O módulo não faz nada e as tampas ficam fechadas.
> Ele não está encaixado em nada. Confira que está encostado ao lado do Mainframe, ou ao último módulo desse lado, virado para o mesmo lado, e que o Mainframe é do mesmo estilo.

> [!PROBLEM] Um lado não aceita mais módulos.
> Quatro módulos é o máximo de um lado. Use o outro lado.

> [!PROBLEM] O Módulo de Console não mostra imagem.
> Falta o cabo de console, ou o Mainframe não tem uma saída de vídeo livre para ele ([](jsc:mainframes)).

> [!SEE] jsc:mainframes, jsc:liquid_cooling
