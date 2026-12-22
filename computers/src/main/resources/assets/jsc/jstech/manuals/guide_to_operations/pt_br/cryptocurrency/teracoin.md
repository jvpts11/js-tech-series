---
section: cryptocurrency
order: 114
icon: jsc:monitor
covers: [jsc:vaultis_coldkey]
---
# Teracoin e a Carteira Cripto

Teracoin, TRC para abreviar, é a criptomoeda do mundo: uma cadeia de blocos para o servidor inteiro, de ninguém. Os mineradores acham os seus blocos e são pagos em TRC. Você guarda os seus numa carteira, envia para outros jogadores e os transforma em itens numa impressora 3D.

> [!DEFINE] Teracoin
> A criptomoeda do mundo, TRC. Um TRC se divide em oito casas decimais.

> [!DEFINE] Carteira
> Um arquivo no disco de um computador que guarda a chave de um endereço. Quem tiver o arquivo pode gastar o que o endereço tem.

> [!DEFINE] Carteira Cripto
> O programa da Blockwright que cria carteiras, mostra o saldo e o histórico delas, envia TRC e imprime com eles.

Instale a Carteira Cripto num computador da Transition ou posterior, como você instala qualquer programa ([](jsc:programs)). Ela precisa de um sistema com área de trabalho, então não roda no MC-DOS nem no MC-NET. Na primeira vez que você a abre, ela oferece criar uma carteira: dê um nome, e ela salva o arquivo da carteira na pasta Wallets dos documentos do computador. Com um pen drive no computador, marque a caixa para salvar uma cópia nele também.

A mesma carteira guarda o Ethera, a segunda cadeia ([](jsc:ethera)): os botões TRC e ETA no canto superior direito a trocam entre as duas, e a primeira troca para ETA dá à carteira o endereço de Ethera dela. As moedas vivem na cadeia, no endereço da carteira, não no arquivo dela. Copiar o arquivo copia o acesso, não as moedas: quem tiver uma cópia gasta o mesmo saldo. Perca todas as cópias e os TRC se vão para sempre, então guarde uma cópia em lugar seguro.

Table: As abas da carteira

| Aba | O que faz |
| --- | --- |
| Visão geral | O saldo, o que espera o próximo bloco e os movimentos recentes. |
| Enviar | Envia TRC para um endereço. Um envio não tem taxa: espera o próximo bloco, ou dez minutos quando nenhum bloco vem. |
| Receber | O endereço da carteira, para copiar, também desenhado como um quadrado de blocos para mostrar do outro lado de uma sala. |
| Transações | Cada movimento da carteira: recebido, enviado, pago por um pool e impresso. |
| Staking | No Ethera, os validadores da carteira e as staking pools da rede ([](jsc:staking)). |
| Imprimir | Imprime itens nas impressoras 3D ligadas ao computador ([](jsc:printers_3d)). |
| Carteiras | As carteiras deste computador, para abrir uma ou criar outra, e como a chave de cada uma está diante de um computador quântico. |

## O Vaultis Coldkey

O Vaultis Coldkey é uma carteira fria, a partir da Transition: um aparelho pequeno com uma tela e dois botões cuja chave de Teracoin nunca sai dele. Conecte-o numa porta USB do gabinete de um computador, como um pen drive; a Carteira Cripto o lista com as carteiras do computador, como cold, na USB e o número da porta, e o primeiro computador que o vê dá a ele o endereço dele. Dê outro nome a ele numa bigorna.

> [!DEFINE] Carteira fria
> Uma carteira cuja chave vive num aparelho próprio e nunca é copiada para um computador. Quem tem o aparelho gasta as moedas; uma cópia dos arquivos de um computador não.

Para enviar a partir dele, abra-o na aba Carteiras, preencha a aba Enviar e aperte Enviar. A carteira mostra o Coldkey e o que a própria tela dele diz que ele assina: o valor e o endereço. Aperte o botão direito dele para assinar, ou o esquerdo para recusar; nada sai dele até você apertar o direito. Na mão, a tela dele mostra o endereço e o saldo que ele viu por último. Ele guarda só Teracoin: com a carteira trocada para ETA, ela não o lista.

```recipes
type: jsc:transition_electronics
making: jsc:vaultis_coldkey
```

## Pagando um site

Um site que vende por TRC, como o OpenSouk ([](jsc:opensouk)), nunca vê a chave da sua carteira. Pagar lá abre a sua Carteira Cripto na janela Pagar: quem pede e o certificado que garante o nome dele, pelo quê, o valor, a carteira que paga e o saldo dela depois, para onde vão os TRC e por quanto tempo ficam retidos. Digite o PIN da carteira e aperte Pagar, ou Recusar. O primeiro pagamento da carteira pede que você escolha o PIN, de pelo menos quatro caracteres. Um Coldkey assina no botão direito em vez disso.

> [!DEFINE] PIN
> O código próprio de uma carteira, escolhido no primeiro pagamento dela a um site. O arquivo da carteira guarda um hash dele, nunca o PIN; todo pagamento depois o pede.

## Os computadores quânticos e a sua carteira

O endereço de uma carteira não mostra a chave pública dela. A primeira coisa que a carteira gasta, um envio, uma impressão ou um stake, põe essa chave na cadeia para qualquer um ler, e a partir dela um computador quântico de 2.330 qubits lógicos acha a chave que gasta ([](jsc:quizkit)). Máquinas assim chegam bem no fim da era Exa, e poucas redes têm uma. Quando alguma tem, uma carteira que já gastou não está segura.

Table: A coluna Chave da aba Carteiras

| Ela diz | O que quer dizer |
| --- | --- |
| Ainda não mostrada | A carteira nunca gastou. Ninguém tem por onde começar. |
| Exposta | Ela já gastou. Mande o que sobrou para uma carteira nova. |
| ML-DSA | Ela assina de um jeito que nenhum computador quântico falsifica, gaste o que gastar. |

> [!DEFINE] ML-DSA
> Um jeito de assinar feito para resistir aos computadores quânticos. O endereço da carteira diz que ela o tem: começa com trc1z, ou eta1z no Ethera, em vez de trc1q e eta1q.

Um computador da era Exa faz carteiras que assinam com ML-DSA: Nova carteira tem uma caixa para isso, já marcada. Os computadores mais antigos não sabem fazer uma, mas uma carteira ML-DSA feita num computador da era Exa funciona neles do mesmo jeito.

## Blocos, a dificuldade e a recompensa

Um bloco vem mais ou menos a cada dois minutos: quando há mineração bastante para manter esse ritmo, o mundo inteiro ganha uns 1.500 TRC por hora, divididos entre quem acha os blocos. A cada segundo, a chance de cada minerador achá-lo é o seu hashrate dividido pela dificuldade, que muda a cada dez blocos para manter esse ritmo. Um bloco paga 50 TRC, caindo pela metade a cada 2.100 blocos, e um bloco em vinte também traz um item raro, como um diamante, para o armazenamento da rede da máquina que o achou. As configurações do seu servidor podem dar outros números.

## As configurações do servidor

O operador do servidor ajusta a cadeia na seção [teracoin] do jscomputers-server.toml. A {{table}} mostra cada configuração e o que ela faz ao TRC que um servidor ganha por hora.

Table: As configurações do Teracoin

| Configuração | O que faz | O TRC por hora |
| --- | --- | --- |
| `target_minutes` (2) | O tempo-alvo de um bloco. | Mais curto traz mais blocos por hora, então mais TRC. |
| `reward` (50) | O que um bloco paga, em TRC, antes de qualquer halving. | Mais por bloco, mais por hora. |
| `halving` (true), `halving_blocks` (2.100) | Se a recompensa cai pela metade, e a cada quantos blocos. | Desligado, ela nunca cai. |
| `floor_days` (100) | A dificuldade nunca fica abaixo do seu início vezes mais um a cada tantos dias do mundo. | Um piso mais alto desacelera um servidor cujos mineradores pararam. |
| `adjust_difficulty` (true) | Se a dificuldade acompanha os mineradores. | Desligado, o TRC por hora cresce com cada placa minerando, sem limite. |
| `fixed_difficulty` (0) | A dificuldade mantida com o ajuste desligado; 0 mantém o início, 8.000.000. | Mais baixa enriquece, mais alta empobrece. |
| `most_adjustment` (4) | O máximo que um ajuste move a dificuldade, de 1,1 a 16. | Mais alto alcança mais rápido, e oscila mais. |
| `adjust_blocks` (10) | A cada quantos blocos a dificuldade é ajustada, de 1 a 2.016. | Menos blocos acompanham os mineradores mais cedo. |
| `rare_item_chance` (0.05) | A parte dos blocos que também traz um item raro. | Itens, não TRC. |
| `quantum_attacks` (true) | Se um computador quântico acha a chave de uma carteira que já gastou. | Nada: desligada, toda carteira está segura. |

Quando uma janela de blocos passa quatro vezes o tempo esperado sem os seus blocos, a dificuldade cai na hora pelo tempo passado, no máximo quatro vezes, para que um servidor que perdeu os grandes mineradores não espere horas pelo próximo bloco.

## Se algo der errado

> [!PROBLEM] A carteira diz para assinar no Coldkey.
> O envio sai de um Coldkey. Aperte o botão direito do Coldkey desenhado na carteira.

> [!PROBLEM] O Coldkey não aparece na lista da carteira.
> Conecte-o numa porta USB na frente do gabinete, e troque a carteira para TRC: o Coldkey guarda só Teracoin.

> [!PROBLEM] A carteira diz que o arquivo dela não guarda mais a chave.
> O arquivo sumiu ou foi mudado. Abra outra carteira na aba Carteiras, ou copie o arquivo de volta de onde você o guardou.

> [!PROBLEM] Um envio diz que isso não é um endereço Teracoin.
> Copie o endereço de novo da aba Receber da outra carteira: ele começa com trc1q, ou trc1z quando ela assina com ML-DSA.

> [!PROBLEM] TRC saíram da carteira e você não os enviou.
> Alguém tem a chave dela: uma cópia do arquivo, ou um computador quântico, se a aba Carteiras diz Exposta. Mude o que sobrou para uma carteira nova na hora.

> [!PROBLEM] Um envio espera muito tempo.
> Ele espera o próximo bloco. Quando nenhum vem por dez minutos, ele passa sozinho.

> [!PROBLEM] A Carteira Cripto não se instala.
> Ela precisa de um computador da Transition ou de uma era posterior, com um sistema que tenha área de trabalho. Instale-a no Frames, no Linux, num BSD, no UNIX ou num sistema da Quince, e não no MC-DOS nem no MC-NET.

> [!PROBLEM] A janela Pagar diz que o pagamento expirou.
> Ele esperou demais, ou o que ele pagava foi vendido nesse meio-tempo. Aperte Pagar no site de novo.

> [!SEE] jsc:mining, jsc:mining_pools, jsc:printers_3d, jsc:opensouk, jsc:quizkit
