---
section: found_in_the_world
order: 47
---
# Construções abandonadas

Na sobrevivência, o jeito mais rápido de entrar no mundo dos computadores é achar alguns. Pelo Overworld ficaram construções abandonadas da época deles, com peças e discos nos baús e, de vez em quando, uma máquina que ainda funciona. São vinte e um tipos, cada construção de uma era só, e qualquer era pode aparecer em qualquer lugar: uma escola da Vintage do lado do spawn, e um datacenter da Advanced do lado dela. Tem casa com computador velho no sótão, depósito de máquinas quebradas, loja, escola, biblioteca, banco com um Mainframe no cofre, fábrica com as máquinas da cadeia de produção, datacenter, centro de supercomputação, e a maior de todas, o campus de um datacenter de hiperescala.

Mais ou menos uma em cada cinco ainda funciona: as máquinas estão inteiras, com os sistemas instalados, e ligam assim que você der energia para elas. O resto são ruínas, com os computadores abertos e metade das peças nos encaixes, e lá o que interessa está nos baús e nas caixas de hardware.

E uma coisa é garantida: no baú principal de toda construção tem um sistema com janelas. É um sistema que já vem com área de trabalho, ou, na Vintage, o UNIX System V junto com o CDE, que é a área de trabalho dele.

> [!DEFINE] Caixa de hardware
> Uma caixa de papelão achada nas construções, com o desenho da máquina da era dela: dentro vêm as peças de um computador, ou uma placa de vídeo. Ela abre uma vez, e fica aberta.

## O que fazer quando achar uma

1. Abra primeiro o baú principal. É nele que está o disco do sistema com janelas, e é disso que você mais vai sentir falta ([](jsc:installing)).
2. Abra os outros baús e as caixas de hardware, e leve as peças e os discos.
3. Clique em cada computador para abrir a tela de montagem dele. Numa ruína, as peças que sobraram nos encaixes são suas ([](jsc:assembly_screen)).
4. Se a construção ainda funciona, encoste nas máquinas um cabo que traga energia e ligue uma pelo botão dela ([](jsc:power_supplies)). O sistema dela inicia, com tudo o que estava instalado.
5. Quebre o que quiser guardar e leve para casa. Os monitores, os racks e os cabos também vão com você.

Se os cheats estiverem ligados, o próprio jogo acha uma para você: digite /locate structure jsc:abandoned/bank, por exemplo.

## Onde fica cada uma

Quando o mundo cria uma construção, ele sorteia a era dela entre as que aquele tipo pode ter, todas com a mesma chance. A distância até o spawn não conta nada. Então, onde quer que você more, as peças da Vintage, que são o começo de tudo na sobrevivência, estão tão perto quanto as da Advanced. O espaçamento da tabela é a distância média entre duas construções do mesmo tipo.

Table: Os vinte e um tipos de construção

| Construção | Eras que ela pode ter | Espaçamento |
| --- | --- | --- |
| Casa abandonada | Vintage, Legacy | 32 chunks |
| Depósito de lixo eletrônico | todas as cinco eras | 32 chunks |
| Van de entregas tombada | todas as cinco eras | 32 chunks |
| Loja de computadores | todas as cinco eras | 48 chunks |
| LAN house | Legacy, Transition | 48 chunks |
| Sala de computadores de uma escola | Vintage, Legacy, Transition | 48 chunks |
| Biblioteca pública | todas as cinco eras | 48 chunks |
| Emissora de rádio e TV | Vintage, Legacy | 48 chunks |
| Central telefônica | todas as cinco eras | 48 chunks |
| Laboratório de universidade | todas as cinco eras | 72 chunks |
| Banco | todas as cinco eras | 72 chunks |
| Escritório da Midsoft | todas as cinco eras | 72 chunks |
| Escritório de uma software house | todas as cinco eras | 72 chunks |
| Prédio de uma startup | Transition, Standard, Advanced | 72 chunks |
| Estúdio de jogos | da Legacy à Advanced | 72 chunks |
| Covil de hacker | da Legacy à Advanced | 72 chunks |
| Fábrica de eletrônicos | todas as cinco eras | 72 chunks |
| Fazenda de mineração de cripto | Standard, Advanced | 72 chunks |
| Datacenter | da Legacy à Advanced | 112 chunks |
| Centro de supercomputação | Standard, Advanced | 160 chunks |
| Datacenter de hiperescala | Standard, Advanced, Exa | 224 chunks |

## Como é cada uma

Aqui está cada construção do jeito que o jogo coloca no mundo, em uma das eras dela, como uma que ainda funciona. Arraste para girar, e esconda as camadas de cima para ver por dentro.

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

## O que tem dentro

Cada baú sorteia de 4 a 8 itens da lista da construção e da era dele: peças, cabos, mídias em branco e programas daquela era, na caixa. Os manuais do J's Computers aparecem nas bibliotecas, nos laboratórios de universidade, nos escritórios de software house e nos da Midsoft. Já os sistemas sem janelas, como o MC-DOS e o MC-NET, não estão nos baús: quem vende é o Programador ([](jsc:computer_villagers)). E todos os blocos de todas as construções podem ser quebrados e levados: as placas são as do jogo, as luzes são lanternas marinhas e lampiões, e os cabos são os de verdade do J's Computers.

A fábrica de eletrônicos tem seis máquinas da cadeia de produção, montadas e funcionando, ou, numa ruína, desfeitas em blocos ([](jsc:fab_from_ore)). A fazenda de mineração de cripto tem Computadores de Mineração, os famosos rigs, e se ela ainda funciona eles estão minerando. O covil de hacker fica no porão de uma casa comum. O escritório da Midsoft tem os programas da Midsoft, isso se ninguém passou lá antes. E o estúdio de jogos tem jogos e a melhor placa de vídeo da era dele. Do Standard em diante, os laboratórios de universidade, os datacenters, as startups e os covis de hacker às vezes guardam um pen drive com um modelo de IA já treinado, e a dica do item diz qual é ([](jsc:tallas_hx1)).

Também do Standard em diante, um datacenter tem duas fileiras de Racks de IA da era dele. Nos baús de um datacenter pode haver a cópia de um mirror em uma fita de backup da era, que uma Biblioteca de Fitas restaura em um servidor ([](jsc:rack_equipment)), e um pen drive com uma licença comercial do TeamPeeker, que um escritório também pode ter. E os sites prontos para publicar ficam em software houses, startups, estúdios de jogos, bibliotecas e covis de hacker ([](jsc:websites)).

## O datacenter de hiperescala

Este é um campus inteiro, com 96 blocos de comprimento por 64 de largura, atrás de uma cerca e de um estacionamento. Ele é de uma das empresas que alugam computadores aos milhares: Doodle, Amazone, Midsoft ou Metta, e na Exa, às vezes, a ClosedAI. O nome dela está na fachada, em letras de concreto, e na placa do saguão.

Lá dentro há uns duzentos racks em dois salões, cada salão em uma seção de um Roteador de Servidores. Na Standard, são Racks de Servidores e servidores de armazenamento. Na Advanced e na Exa, são Racks de IA refrigerados a água gelada, e a Exa ainda tem os tanques de imersão. Uma fileira de Bibliotecas de Fitas cuida do backup, e algumas ainda têm uma fita esquecida dentro. Atrás dos salões ficam a central que refrigera tudo, o salão das baterias, um centro de operações com uma parede de 42 telas e a sala do Mainframe.

No canto gradeado dessa sala está o cofre. No baú dele há um ou dois dos maiores modelos de IA da era, em um disco que entra no slot de mídia de um Servidor de IA, junto com aceleradores, fitas e licenças. Nenhuma outra construção tem modelos desse tamanho.

## Configurações

Um servidor ajusta as construções em `jscomputers-server.toml`, e o ajuste vale para os mundos criados dali em diante:

Table: As configurações das construções

| Configuração | O que faz | Padrão |
| --- | --- | --- |
| `survival.working_ruin_chance` | A parte das construções que ainda funciona, de 0 a 1 | 0.2 |
| `structures.<building>.enabled` | Se essa construção aparece no mundo | ligada |
| `structures.<building>.spacing` | A distância média entre duas delas, em chunks | a da tabela acima |
| `structures.<building>.eras` | As eras que ela pode ter, entre as que são dela | todas as dela |

## Se algo der errado

> [!PROBLEM] Nenhuma máquina da construção liga.
> Ou é uma ruína, e falta metade das peças nos computadores, ou as máquinas estão sem energia. Abra a tela de montagem de um computador para saber qual dos dois é ([](jsc:assembly_screen)).

> [!PROBLEM] Não acho construção nenhuma.
> Elas só aparecem em terreno que ainda não existia quando o mod foi colocado, então vá para uma parte do mundo que ninguém visitou. Num servidor, as configurações acima podem ter desligado elas.

> [!SEE] jsc:computer_villagers, jsc:first_computer, jsc:installing
