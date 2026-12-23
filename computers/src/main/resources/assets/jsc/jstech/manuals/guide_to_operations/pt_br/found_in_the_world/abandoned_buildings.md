---
section: found_in_the_world
order: 47
---
# Construções abandonadas

Vinte e um tipos de construção estão abandonados pelo Overworld, cada uma de uma era, e qualquer era pode aparecer em qualquer lugar: uma escola da Vintage ao lado do spawn, um datacenter da Advanced ao lado dela também. Uma casa com um computador velho no sótão, um depósito de máquinas quebradas, uma loja, uma escola, uma biblioteca, um banco com um Mainframe no cofre, uma fábrica com as máquinas da cadeia, um datacenter, um centro de supercomputação e a maior de todas, o campus de um datacenter de hiperescala.

Cerca de uma em cinco ainda funciona: as máquinas inteiras, os sistemas instalados, prontas para ligar assim que você lhes der energia. As outras são ruínas, os computadores abertos com metade das peças nos encaixes, e você encontra o saque em baús e caixas de hardware.

Toda construção guarda no baú principal um caminho para um sistema gráfico: um sistema com desktop próprio, ou, na Vintage, o UNIX System V e o CDE para ele.

> [!DEFINE] Caixa de hardware
> Uma caixa de papelão encontrada nas construções, impressa com a máquina da sua era: as peças de um computador, ou uma placa de vídeo. Abre uma vez e fica aberta.

## Qual construção fica onde

Cada construção é de uma das eras que pode ter, sorteada quando é posta, cada uma tão provável quanto as outras; a distância ao spawn do mundo não conta. Onde quer que você se instale, as peças da Vintage com que um jogo de sobrevivência começa estão tão perto quanto as da Advanced. O espaçamento é a distância média entre duas construções do mesmo tipo.

Table: Os vinte e um tipos de construção

| Construção | Eras que ela pode ter | Espaçamento |
| --- | --- | --- |
| Casa abandonada | Vintage, Legacy | 32 chunks |
| Depósito de lixo eletrônico | as cinco eras | 32 chunks |
| Van de entregas tombada | as cinco eras | 32 chunks |
| Loja de computadores | as cinco eras | 48 chunks |
| LAN house | Legacy, Transition | 48 chunks |
| Sala de computadores de escola | Vintage, Legacy, Transition | 48 chunks |
| Biblioteca pública | as cinco eras | 48 chunks |
| Emissora de rádio e TV | Vintage, Legacy | 48 chunks |
| Central telefônica | as cinco eras | 48 chunks |
| Laboratório de universidade | as cinco eras | 72 chunks |
| Banco | as cinco eras | 72 chunks |
| Escritório da Midsoft | as cinco eras | 72 chunks |
| Escritório de software house | as cinco eras | 72 chunks |
| Prédio de startup | Transition, Standard, Advanced | 72 chunks |
| Estúdio de jogos | Legacy a Advanced | 72 chunks |
| Covil de hacker | Legacy a Advanced | 72 chunks |
| Fábrica de eletrônicos | as cinco eras | 72 chunks |
| Fazenda de mineração de cripto | Standard, Advanced | 72 chunks |
| Datacenter | Legacy a Advanced | 112 chunks |
| Centro de supercomputação | Standard, Advanced | 160 chunks |
| Datacenter de hiperescala | Standard, Advanced, Exa | 224 chunks |

## Como é cada construção

Cada construção aparece aqui como o jogo a põe, numa das suas eras, como uma que ainda funciona. Arraste-a para girá-la e esconda as camadas de cima para ver por dentro.

```structure
id: jsc:abandoned/abandoned_house/vintage_working
caption: Uma casa abandonada da era Vintage.
height: 150
```

```structure
id: jsc:abandoned/ewaste_dump/legacy_working
caption: Um depósito de lixo eletrônico da era Legacy.
height: 150
```

```structure
id: jsc:abandoned/delivery_van/transition_working
caption: Uma van de entregas tombada da era Transition.
height: 150
```

```structure
id: jsc:abandoned/computer_shop/standard_working
caption: Uma loja de computadores da era Standard.
height: 150
```

```structure
id: jsc:abandoned/lan_house/legacy_working
caption: Uma LAN house da era Legacy.
height: 150
```

```structure
id: jsc:abandoned/school/vintage_working
caption: Uma sala de computadores de escola da era Vintage.
height: 150
```

```structure
id: jsc:abandoned/library/transition_working
caption: Uma biblioteca pública da era Transition.
height: 150
```

```structure
id: jsc:abandoned/radio_tv/vintage_working
caption: Uma emissora de rádio e TV da era Vintage.
height: 150
```

```structure
id: jsc:abandoned/telephone_exchange/legacy_working
caption: Uma central telefônica da era Legacy.
height: 150
```

```structure
id: jsc:abandoned/university_lab/standard_working
caption: Um laboratório de universidade da era Standard.
height: 150
```

```structure
id: jsc:abandoned/bank/vintage_working
caption: Um banco da era Vintage.
height: 150
```

```structure
id: jsc:abandoned/midsoft_office/transition_working
caption: Um escritório da Midsoft da era Transition.
height: 150
```

```structure
id: jsc:abandoned/software_house/standard_working
caption: Um escritório de software house da era Standard.
height: 150
```

```structure
id: jsc:abandoned/startup/transition_working
caption: Um prédio de startup da era Transition.
height: 150
```

```structure
id: jsc:abandoned/game_studio/legacy_working
caption: Um estúdio de jogos da era Legacy.
height: 150
```

```structure
id: jsc:abandoned/hacker_den/standard_working
caption: Um covil de hacker da era Standard.
height: 150
```

```structure
id: jsc:abandoned/electronics_factory/advanced_working
caption: Uma fábrica de eletrônicos da era Advanced.
height: 150
```

```structure
id: jsc:abandoned/mining_farm/standard_working
caption: Uma fazenda de mineração de cripto da era Standard.
height: 150
```

```structure
id: jsc:abandoned/datacenter/advanced_working
caption: Um datacenter da era Advanced.
height: 150
```

```structure
id: jsc:abandoned/supercomputing_centre/advanced_working
caption: Um centro de supercomputação da era Advanced.
height: 150
```

```structure
id: jsc:abandoned/hyperscale_datacenter/exa_working
caption: Um datacenter de hiperescala da era Exa.
height: 180
```

## O que há dentro

Cada baú sorteia de 4 a 8 itens da tabela da sua construção e da sua era. Todo bloco de toda construção é um que você pode recuperar ao quebrá-lo: as placas são as placas do jogo, as luzes lanternas marinhas e lanternas, os cabos os cabos de verdade do J's Computers.

A fábrica de eletrônicos guarda seis máquinas da cadeia, formadas e funcionando, ou desfeitas nos seus blocos numa ruína ([](jsc:fab_from_ore)). A fazenda de mineração de cripto guarda Computadores de Mineração, os rigs, minerando onde ela funciona. O covil de hacker fica no porão de uma casa comum, o escritório da Midsoft guarda software da Midsoft, ou já foi saqueado, e o estúdio de jogos guarda jogos e a melhor placa de vídeo da sua era. Um laboratório de universidade, um datacenter, uma startup ou um covil de hacker do Standard em diante às vezes guarda um pen drive USB com um modelo pré-treinado, cuja dica diz qual ([](jsc:tallas_hx1)).

Do Standard em diante, um datacenter tem um par de fileiras de Racks de IA da sua era. Os baús de um datacenter também podem guardar a cópia de um espelho numa fita de backup da sua era, que uma Biblioteca de Fitas restaura num servidor ([](jsc:rack_equipment)), e um pen drive USB com uma licença comercial do TeamPeeker; um escritório também pode guardar uma dessas licenças. Os sites prontos para publicar aparecem em software houses, startups, estúdios de jogos, bibliotecas e covis de hacker ([](jsc:websites)).

## O datacenter de hiperescala

Um datacenter de hiperescala é um campus inteiro, de 96 blocos de comprimento por 64 blocos de largura, atrás da sua cerca e do seu estacionamento. Ele pertence a uma das casas que alugam computadores aos milhares, Doodle, Amazone, Midsoft ou Metta, e na Exa às vezes a ClosedAI: o nome dela atravessa a fachada em letras de concreto e está na placa do saguão.

Dentro há uns duzentos racks em dois salões, cada um numa seção de um Roteador de Servidores: os Racks de Servidores e os servidores de armazenamento do Standard, os Racks de IA do Advanced e da Exa em água gelada, os tanques de imersão da Exa e uma fileira de backup de Bibliotecas de Fitas, algumas com uma fita esquecida dentro. Atrás deles ficam a central que os refrigera, o salão das baterias, um centro de operações com uma parede de 42 telas e a sala do Mainframe.

No canto gradeado dessa sala fica o cofre. O baú dele guarda um ou dois dos maiores modelos da sua era, num disco que a entrada de mídia de um Servidor de IA aceita, com aceleradores, fitas e licenças ao lado. Nenhuma outra construção guarda modelos tão grandes.

## Configurações

Um servidor ajusta as construções em `jscomputers-server.toml`, para os mundos feitos daí em diante:

Table: As configurações das construções

| Configuração | O que faz | Padrão |
| --- | --- | --- |
| `survival.working_ruin_chance` | A parte das construções que ainda funcionam, de 0 a 1 | 0.2 |
| `structures.<building>.enabled` | Se essa construção é posta | ligada |
| `structures.<building>.spacing` | A quantos chunks uma da outra duas delas ficam, em média | a tabela acima |
| `structures.<building>.eras` | As eras que ela pode ter, entre as que possui | todas as dela |
