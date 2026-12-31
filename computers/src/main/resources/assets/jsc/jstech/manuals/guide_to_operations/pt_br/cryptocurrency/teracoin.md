---
section: cryptocurrency
order: 114
icon: jsc:monitor
covers: [jsc:vaultis_coldkey]
---
# Teracoin e a Carteira Cripto

O Teracoin, ou TRC, é a criptomoeda do mundo: uma única cadeia de blocos para o servidor inteiro, e que não pertence a ninguém. Quem minera acha os blocos dela e recebe em TRC. Você guarda os seus TRC numa carteira, manda para outros jogadores e troca eles por itens numa impressora 3D.

> [!DEFINE] Teracoin
> A criptomoeda do mundo, o TRC. Um TRC pode ser dividido em até oito casas decimais.

> [!DEFINE] Carteira
> Um arquivo no disco de um computador que guarda a chave de um endereço. Quem tiver o arquivo pode gastar o que está nesse endereço.

> [!DEFINE] Carteira Cripto
> O programa da Blockwright que cria carteiras, mostra o saldo e o histórico delas, envia TRC e paga as impressões.

## A sua primeira carteira

A Carteira Cripto é um programa da era Transition, da Blockwright. O DVD dela aparece nos baús das construções abandonadas dessa era ([](jsc:abandoned_buildings)), um Programador também vende ([](jsc:computer_villagers)), e um Mirror que tenha o programa instala ele pelo nome ([](jsc:mirror)). Instale num computador da era Transition ou mais novo, como qualquer outro programa ([](jsc:programs)). Ela precisa de um sistema com área de trabalho, então não roda no MC-DOS nem no MC-NET.

Na primeira vez que você abre o programa, ele já oferece criar uma carteira: dê um nome a ela, e o arquivo vai para a pasta Wallets, dentro dos documentos do computador. Se tiver um pen drive no computador, marque a caixa para salvar uma cópia nele também. A carteira começa vazia. Os TRC chegam quando você minera ([](jsc:mining)), quando vende alguma coisa ([](jsc:opensouk)) ou quando outro jogador manda para você: basta passar para ele o endereço que está na aba Receber.

A mesma carteira também guarda Ethera, a segunda cadeia do mundo ([](jsc:ethera)): os botões TRC e ETA, no canto superior direito, trocam de uma para a outra, e na primeira vez que você vai para ETA a carteira ganha o endereço de Ethera dela. As moedas ficam na cadeia, no endereço da carteira, e não dentro do arquivo. Por isso, copiar o arquivo copia o acesso, e não as moedas: quem tiver uma cópia gasta do mesmo saldo. E se você perder todas as cópias, os TRC se perdem para sempre, então guarde uma cópia num lugar seguro.

Table: As abas da carteira

| Aba | O que faz |
| --- | --- |
| Visão geral | O saldo, o que está esperando o próximo bloco e os últimos movimentos. |
| Enviar | Envia TRC para um endereço. O envio não tem taxa: ele espera o próximo bloco, ou dez minutos se nenhum bloco vier. |
| Receber | O endereço da carteira, para copiar, e também desenhado como um quadrado de blocos, para mostrar do outro lado de uma sala. |
| Transações | Todos os movimentos da carteira: o que ela recebeu, enviou, ganhou de um pool e imprimiu. |
| Staking | No Ethera, os validadores da carteira e os pools de staking da rede ([](jsc:staking)). |
| Imprimir | Imprime itens nas impressoras 3D ligadas ao computador ([](jsc:printers_3d)). |
| Carteiras | As carteiras deste computador, para abrir uma delas ou criar outra, e se a chave de cada uma aguenta um computador quântico. |

## O Vaultis Coldkey

O Vaultis Coldkey é uma carteira fria, e existe a partir da era Transition: um aparelho pequeno, com uma tela e dois botões, e a chave de Teracoin dele nunca sai de dentro dele. Conecte o Coldkey numa porta USB do gabinete de um computador, ou do Módulo de E/S de um Mainframe, como se fosse um pen drive. A Carteira Cripto mostra ele junto com as carteiras do computador, com o nome cold e o número da porta USB em que está. O primeiro computador que enxerga o Coldkey é que dá o endereço a ele. Para mudar o nome, use uma bigorna.

> [!DEFINE] Carteira fria
> Uma carteira que tem a chave num aparelho próprio, nunca copiada para um computador. Quem está com o aparelho gasta as moedas; quem só copiou os arquivos do computador, não.

Para enviar TRC com ele, abra o Coldkey na aba Carteiras, preencha a aba Enviar e aperte Enviar. A carteira mostra o aparelho e o que a tela dele diz que vai ser assinado: o valor e o endereço. Aperte o botão direito dele para assinar, ou o esquerdo para recusar. Enquanto você não apertar o direito, nada sai. Na sua mão, a tela dele mostra o endereço e o último saldo que ele viu. Ele só guarda Teracoin, então, com a carteira em ETA, ele some da lista. Ele também não paga impressão: as impressoras 3D só aceitam TRC do arquivo de uma carteira.

```recipes
type: jsc:transition_electronics
making: jsc:vaultis_coldkey
```

## Pagando num site

Um site que vende por TRC, como o OpenSouk ([](jsc:opensouk)), nunca vê a chave da sua carteira. Quando você paga nele, é a sua Carteira Cripto que abre, na janela Pagar. Ela mostra quem está cobrando e o certificado que garante o nome dele, o que você está pagando, o valor, a carteira que paga e quanto sobra nela, para onde vão os TRC e por quanto tempo eles ficam retidos. Digite o PIN da carteira e aperte Pagar, ou aperte Recusar. No primeiro pagamento, a carteira pede que você escolha esse PIN, com pelo menos quatro letras ou números. Já o Coldkey não usa PIN: ele assina no botão direito.

> [!DEFINE] PIN
> O código de uma carteira, que você escolhe no primeiro pagamento dela a um site. O arquivo da carteira guarda só um hash dele, nunca o PIN em si, e todo pagamento seguinte pede esse código.

## Computadores quânticos e a sua carteira

O endereço de uma carteira não mostra a chave pública dela. Só que o primeiro gasto da carteira, seja um envio, uma impressão ou um stake, coloca essa chave na cadeia, para qualquer um ler. E a partir dela um computador quântico de 2.330 qubits lógicos consegue achar a chave que gasta as moedas ([](jsc:quizkit)). Máquinas assim só aparecem bem no fim da era Exa, e poucas redes têm uma. Mas, quando alguma tem, uma carteira que já gastou deixa de ser segura.

Table: A coluna Chave da aba Carteiras

| O que ela diz | O que isso quer dizer |
| --- | --- |
| Ainda não mostrada | A carteira nunca gastou nada, então ninguém tem por onde começar. |
| Exposta | Ela já gastou. Mande o que sobrou para uma carteira nova. |
| ML-DSA | Ela assina de um jeito que nenhum computador quântico falsifica, não importa quanto ela gaste. |

> [!DEFINE] ML-DSA
> Um jeito de assinar feito para resistir a computadores quânticos. Dá para saber pelo endereço da carteira: ele começa com trc1z, ou eta1z no Ethera, em vez de trc1q e eta1q.

Um computador da era Exa cria carteiras que assinam com ML-DSA: Nova carteira tem uma caixa para isso, que já vem marcada. Os computadores mais antigos não sabem criar uma dessas, mas uma carteira ML-DSA criada na era Exa funciona neles normalmente.

## Os blocos, a dificuldade e a recompensa

Um bloco sai mais ou menos a cada dois minutos. Quando tem gente minerando o suficiente para manter esse ritmo, o mundo inteiro ganha uns 1.500 TRC por hora, divididos entre quem acha os blocos. A cada segundo, a chance de um minerador achar o bloco é o hashrate dele dividido pela dificuldade, e a dificuldade muda a cada dez blocos para manter o ritmo. Um bloco paga 50 TRC, e esse valor cai pela metade a cada 2.100 blocos. Além disso, um bloco em cada vinte traz também um item raro, como um diamante, que vai para o armazenamento da rede da máquina que achou o bloco. Se ela não estiver numa rede, ou se não tiver espaço no armazenamento, o item cai junto da máquina. O seu servidor pode ter configurado outros números.

## As configurações do servidor

O operador do servidor configura a cadeia na seção [teracoin] do arquivo jscomputers-server.toml. A {{table}} mostra cada configuração e o que ela muda no TRC que o servidor ganha por hora.

Table: As configurações do Teracoin

| Configuração | O que faz | O TRC por hora |
| --- | --- | --- |
| `target_minutes` (2) | O tempo que um bloco deve levar para sair. | Menos tempo dá mais blocos por hora, então mais TRC. |
| `reward` (50) | Quanto um bloco paga, em TRC, antes de cair pela metade. | Quanto mais por bloco, mais por hora. |
| `halving` (true), `halving_blocks` (2.100) | Se a recompensa cai pela metade, e a cada quantos blocos. | Desligado, ela nunca cai. |
| `floor_days` (100) | A dificuldade nunca fica abaixo de um piso: o valor inicial, somado de novo a cada tantos dias do mundo. | Um piso mais alto deixa mais lento um servidor em que os mineradores pararam. |
| `adjust_difficulty` (true) | Se a dificuldade acompanha os mineradores. | Desligado, o TRC por hora cresce com cada placa que minera, sem limite. |
| `fixed_difficulty` (0) | A dificuldade usada quando o ajuste está desligado; 0 mantém a inicial, 8.000.000. | Mais baixa dá mais TRC, mais alta dá menos. |
| `most_adjustment` (4) | O máximo que a dificuldade muda num ajuste só, de 1,1 a 16. | Um valor alto acompanha mais rápido, mas oscila mais. |
| `adjust_blocks` (10) | A cada quantos blocos a dificuldade é ajustada, de 1 a 2.016. | Com menos blocos, ela acompanha os mineradores mais cedo. |
| `rare_item_chance` (0.05) | A parte dos blocos que também traz um item raro. | São itens, não TRC. |
| `rare_items` | Os itens raros que um bloco pode trazer: no começo, diamante, esmeralda, fragmentos de netherita, detritos ancestrais ou maçã dourada encantada. | São itens, não TRC. |
| `quantum_attacks` (true) | Se um computador quântico consegue achar a chave de uma carteira que já gastou. | Nada muda: desligado, toda carteira fica segura. |

Quando passa quatro vezes o tempo esperado e os blocos de um ajuste ainda não saíram, a dificuldade cai na hora, de acordo com o tempo que passou, no máximo quatro vezes. Assim, um servidor que perdeu os maiores mineradores não fica horas esperando o próximo bloco.

Um operador devolve a recompensa ao valor inicial com o comando /jstech crypto halving reset, e a contagem para ela cair pela metade recomeça dali. Já os preços das impressoras 3D têm uma seção própria ([](jsc:printers_3d)).

## Se algo der errado

> [!PROBLEM] A carteira diz para assinar no Coldkey.
> O envio está saindo de um Coldkey. Aperte o botão direito do Coldkey desenhado na carteira.

> [!PROBLEM] O Coldkey não aparece na lista da carteira.
> Conecte ele numa porta USB na frente do gabinete, e deixe a carteira em TRC, porque o Coldkey só guarda Teracoin.

> [!PROBLEM] A carteira diz que o arquivo dela não guarda mais a chave.
> O arquivo sumiu ou foi mudado. Abra outra carteira na aba Carteiras, ou traga o arquivo de volta da cópia que você guardou.

> [!PROBLEM] O envio diz que isso não é um endereço Teracoin.
> Copie de novo o endereço na aba Receber da outra carteira: ele começa com trc1q, ou com trc1z quando ela assina com ML-DSA.

> [!PROBLEM] Saíram TRC da carteira e não foi você que enviou.
> Alguém tem a chave dela: uma cópia do arquivo ou, se a aba Carteiras diz Exposta, um computador quântico. Mande o que sobrou para uma carteira nova na mesma hora.

> [!PROBLEM] Um envio está demorando muito.
> Ele espera o próximo bloco. Se nenhum bloco sair em dez minutos, ele passa sozinho.

> [!PROBLEM] A Carteira Cripto não instala.
> Ela precisa de um computador da era Transition ou mais novo, com um sistema que tenha área de trabalho. Pode ser o Frames, o Linux, um BSD, o UNIX ou um sistema da Quince, mas não o MC-DOS nem o MC-NET.

> [!PROBLEM] A janela Pagar diz que o pagamento expirou.
> Ele ficou esperando tempo demais, ou o que você ia comprar foi vendido nesse meio-tempo. Aperte Pagar no site de novo.

> [!SEE] jsc:mining, jsc:mining_pools, jsc:printers_3d, jsc:opensouk, jsc:quizkit
