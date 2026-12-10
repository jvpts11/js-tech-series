---
section: found_in_the_world
order: 47
---
# Construções abandonadas

Vinte tipos de construção estão abandonados pelo Overworld, e você encontra cada uma de uma era: a Vintage perto do spawn do mundo, a Advanced quanto mais longe você vai. Uma casa com um computador velho no sótão, um depósito de máquinas quebradas, uma loja, uma escola, uma biblioteca, um banco com um Mainframe no cofre, uma fábrica com as máquinas da cadeia, um datacenter, um centro de supercomputação.

Cerca de uma em cinco ainda funciona: as máquinas inteiras, os sistemas instalados, prontas para ligar assim que você lhes der energia. As outras são ruínas, os computadores abertos com metade das peças nos encaixes, e você encontra o saque em baús e caixas de hardware.

Toda construção guarda no baú principal um caminho para um sistema gráfico: um sistema com desktop próprio, ou, na Vintage, o UNIX System V e o CDE para ele.

> [!DEFINE] Caixa de hardware
> Uma caixa de papelão encontrada nas construções, impressa com a máquina da sua era: as peças de um computador, ou uma placa de vídeo. Abre uma vez e fica aberta.

## Qual construção fica onde

Cada construção é de uma era, escolhida pela distância dela ao spawn do mundo: a Vintage a menos de 750 blocos, depois a Legacy a partir de 750 blocos, a Transition a partir de 1500 blocos, a Standard a partir de 3000 blocos e a Advanced a partir de 5000 blocos. Metade das construções, por padrão, é de uma era anterior à que a sua distância dá, cada era anterior tão provável quanto as outras, então você encontra as peças da Vintage por mais longe do spawn que se instale; nenhuma construção é de uma era posterior à da sua distância. Uma construção toma, entre as eras que ela pode ter, a mais próxima da era sorteada. O espaçamento é a distância média entre duas construções do mesmo tipo.

Table: Os vinte tipos de construção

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

## O que há dentro

Cada baú sorteia de 4 a 8 itens da tabela da sua construção e da sua era. Todo bloco de toda construção é um que você pode recuperar ao quebrá-lo: as placas são as placas do jogo, as luzes lanternas marinhas e lanternas, os cabos os cabos de verdade do J's Computers.

A fábrica de eletrônicos guarda seis máquinas da cadeia, formadas e funcionando, ou desfeitas nos seus blocos numa ruína ([](jsc:fab_from_ore)). A fazenda de mineração de cripto guarda Computadores de Mineração, os rigs, minerando onde ela funciona. O covil de hacker fica no porão de uma casa comum, o escritório da Midsoft guarda software da Midsoft, ou já foi saqueado, e o estúdio de jogos guarda jogos e a melhor placa de vídeo da sua era.

## Configurações

Um servidor ajusta as construções em `jscomputers-server.toml`, para os mundos feitos daí em diante:

Table: As configurações das construções

| Configuração | O que faz | Padrão |
| --- | --- | --- |
| `survival.working_ruin_chance` | A parte das construções que ainda funcionam, de 0 a 1 | 0.2 |
| `survival.era_distances` | As distâncias em blocos em que começam a Legacy, a Transition, a Standard e a Advanced | 750, 1500, 3000, 5000 |
| `survival.older_era_chance` | A chance de uma construção ser de uma era anterior à que a sua distância dá; 0 mantém cada uma na era da sua distância | 0.5 |
| `structures.<building>.enabled` | Se essa construção é posta | ligada |
| `structures.<building>.spacing` | A quantos chunks uma da outra duas delas ficam, em média | a tabela acima |
| `structures.<building>.eras` | As eras que ela pode ter, entre as que possui | todas as dela |
