---
section: mod_integrations
order: 162
covers_family: jsc:create
---
# Create

O Create é um mod de máquinas que giram, e de contraptions: blocos que um rolamento, um pistão, uma polia ou um trem leva embora e assenta de novo. O Create é opcional.

## Computadores em contraptions

Uma contraption carrega um computador funcionando, como se ele não estivesse sendo carregado. O sistema dele continua, com os programas e as janelas abertas, e você o usa a bordo como no chão. Uma rede inteira a bordo funciona enquanto a contraption se move, e o Wi-Fi dela alcança a partir de onde a contraption está agora ([](jsc:wireless)). Onde a contraption o assenta, o computador desce ainda funcionando.

Um computador que copia arquivos ou instala um sistema não é carregado até terminar. Se a contraption parte dele, ou se move para dentro dele, o Create diz que o bloco não pode ser movido e a contraption não se monta. Se ele só está colado ao lado, fica onde está.

As máquinas grandes andam inteiras: o Mainframe, o Server Rack, o Mining Computer e o WAN Gateway. Uma contraption que leva um dos blocos delas leva todos, e elas descem funcionando.

Os blocos do J's Core, do J's Industrial e do J's Space viajam em contraptions também: uma máquina continua o seu trabalho, e uma rede a bordo funciona pelos seus próprios cabos e pela sua energia. A página sobre Create e Sable dá as versões com que isso funciona ([](jscore:create_and_sable)).

## Computadores em naves

O Create Aeronautics constrói naves que voam com os seus blocos. Um computador a bordo continua funcionando em voo. Uma nave fala com o chão por Wi-Fi: um computador a bordo com uma placa Wi-Fi entra num ponto de acesso no chão dentro do alcance dele, e um ponto de acesso a bordo alcança computadores no chão. Um cabo de dados nunca passa entre eles.

## Os blocos para o Create

Com o Create instalado, cinco blocos entram na aba criativa, da era Vintage em diante. Cada um é um aparelho que um programa encontra pelo nome que você digita na tela dele. Você faz cada um na Electronics Workbench Vintage ([](jsc:electronics_workbench)), com a peça do Create com que ele trabalha, uma placa gravada e um chip controlador; o visualizador de receitas mostra o que cada um leva.

A {{table}} mostra os blocos para o Create.

Table: Os blocos para o Create

| Bloco | O que faz |
| --- | --- |
| Interface Rotacional | No Cabo Periférico de um computador, com um eixo saindo da face. Aciona a sua rede cinética a uma velocidade de -256 a 256 RPM e com a capacidade que você definir, ou a lê. |
| Scanner Rotacional | Em linha numa rede cinética pelo seu eixo, lê cada bloco dessa rede e a desenha na sua tela de radar. |
| Monitor de Estação | Encostado numa Train Station, com a lente virada para ela. Mostra os próximos trens e o horário do que está na plataforma, e o retém ou o manda seguir. |
| Interface Computacional Portátil | Duas delas frente a frente em contraptions, a até dois blocos de distância, acoplam e unem os cabos das suas costas. |
| Uplink Logístico | Com um Packager do Create e um Stock Link encostados na face de itens, o armazenamento da rede vira estoque da rede logística do Create. |

A tela da Interface Rotacional é um painel de aço. A chave basculante escolhe ACIONA ou LÊ. Um clique no botão giratório muda a velocidade um entalhe de 8 RPM, e o Shift ou a roda do mouse a muda um único RPM. Um clique na metade de cima de um tambor o gira para cima, na de baixo para baixo.

A alavanca RETER do Monitor de Estação retém o trem na plataforma, e ENVIAR o manda seguir. Editar abre o horário do trem no editor do Create; a sua mão precisa estar vazia.

Duas Interfaces Computacionais Portáteis acopladas unem dois cabos de dados numa federação, ou deixam um Cabo Periférico alcançar o outro lado. Um conector só encontra um conector que leva o mesmo tipo de cabo.

Cabos de longa distância que saem das portas de dois WAN Gateway Computers, um na traseira de cada interface, viram uma só linha enquanto as duas ficam acopladas. Os gateways se ligam como fariam por um único cabo, e as configurações do BorderLink de cada porta decidem o que a outra rede pode fazer. Um trem que leva um gateway federa assim a sua rede com a da estação enquanto está parado na plataforma, e as duas se separam quando ele parte.

A janela do Uplink Logístico tem quatro abas. CONFIGURAR define o que o Create vê da rede, quantos de cada item ele guarda e nunca envia, se aceita os pedidos do Create, e se um craft da rede pede ao Create o que lhe falta. ESTOQUE CREATE mostra o que o Create tem e faz pedidos. ATIVIDADE lista cada pacote como uma Operation.

O Create também vê o que as redes federadas com a sua deixam a sua rede ver, e um pacote tira delas o que deixam a sua rede tirar, pela linha, na hora. Você define as duas coisas na porta do BorderLink da rede onde os itens estão, como para qualquer Operation federada.

## O Create na rede

A rede lista o que os blocos do Create lhe dizem em tabelas do IQL ([](jsc:the_network)).

A {{table}} mostra as tabelas do Create:

Table: As tabelas do Create

| Tabela | O que contém |
| --- | --- |
| `create_kinetics` | Cada bloco que gira que um Scanner Rotacional lê, ou o cabo de controle industrial do J's Industrial: a velocidade, a tensão na rede dele, a capacidade dessa rede, se ela está sobrecarregada, e o que ele pede da rede. |
| `create_machines` | Cada máquina de uma rede lida que trabalha em algo: se está funcionando, quanto já avançou, e o que contém. |
| `create_trains` | Cada trem que um Monitor de Estação observa: para onde vai, quando chega, a carga e se está retido. |
| `create_schedule` | Os horários desses trens, um cartão por linha. |
| `create_stock` | O que a rede logística do Create tem, por um Uplink Logístico. |

Estas instruções leem e comandam as máquinas do Create pelo IQL:

Table: O Create em IQL

| Instrução | O que faz |
| --- | --- |
| `SET ROTATION 'North lift' DRIVE 64 2048` | Aciona a Interface Rotacional chamada North lift a 64 RPM, dando 2048 su. |
| `UPDATE create_trains SET held = yes WHERE train = 'Ore Express'` | Retém esse trem na plataforma. |
| `UPDATE create_schedule SET what = 'Smeltery' WHERE train = 'Ore Express' AND entry = 2` | Aponta a viagem da segunda entrada desse trem para a Smeltery. |
| `ORDER 64 'Copper Ingot' FROM CREATE` | Pede 64 lingotes de cobre à rede logística do Create. |
| `UPDATE create_kinetics SET target_speed = 64` | Aponta cada Rotation Speed Controller que ele mantém para 64 RPM. |

Embreagens e câmbios são acionados por redstone. Use uma Redstone Interface para eles ([](jsc:redstone_interfaces)).

> [!DEFINE] Contraption
> Um grupo de blocos que o Create move junto e depois assenta de novo.

> [!DEFINE] RPM
> Voltas por minuto: a rapidez com que um bloco do Create gira.

> [!DEFINE] Unidade de tensão (su)
> A medida do Create de quanto uma rede cinética carrega e de quanto ela aguenta carregar.

## Se algo der errado

> [!PROBLEM] Um rolamento não se monta, e o Create diz que um computador não pode ser movido.
> O computador está copiando arquivos ou instalando um sistema. Espere até ele terminar e então ponha o rolamento para girar de novo.

> [!PROBLEM] A Interface Rotacional não gira o seu eixo.
> Ela só gira com o computador dela ligado e unido a ela pelo Cabo Periférico, e com ela em ACIONA.

> [!PROBLEM] A lâmpada do Uplink Logístico está vermelha.
> Nenhum Packager do Create com um Stock Link está encostado na face de itens dele. Ponha um ali, como num baú.

> [!PROBLEM] A rede diz "isso só existe com o Create".
> O Create não está instalado, ou a versão dele não é uma com que o J's Computers trabalha. O log diz qual.

> [!SEE] jsc:wireless, jsc:redstone_interfaces, jsc:peripheral_cables, jsc:ae2_and_refined_storage
