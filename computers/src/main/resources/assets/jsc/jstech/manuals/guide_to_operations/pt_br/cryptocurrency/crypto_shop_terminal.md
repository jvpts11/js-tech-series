---
section: cryptocurrency
order: 122
icon: jsc:crypto_shop_terminal
covers: [jsc:crypto_shop_terminal, jsc:payment_terminal]
---
# O Terminal de Loja Cripto e o Gerenciador de Loja

O Terminal de Loja Cripto é o quiosque de uma loja, e existe da era Standard em diante. Ele vende por TRC o que a sua rede tem guardado, compra itens dos jogadores, se você quiser, e entrega o que foi comprado no OpenSouk ([](jsc:opensouk)). O estoque dele é o próprio armazenamento da rede em que ele está.

```scene
{"blocks": [{"state": "jsc:crypto_shop_terminal[facing=south,half=lower]", "x": 0, "y": 0, "z": 0}, {"state": "jsc:crypto_shop_terminal[facing=south,half=upper]", "x": 0, "y": 1, "z": 0}], "caption": "O Terminal de Loja Cripto. Arraste para girar.", "height": 130, "view": {"pitch": 15.0, "yaw": -30.0, "zoom": 1.1}}
```

Ele tem dois blocos de altura e, quando você coloca, a tela fica virada para você. Leve um cabo de dados da sua rede até as costas do bloco de baixo, e pronto: o terminal é dessa rede. Coloque quantos quiser. Cada um tem um nome, que começa como `terminal`, depois `terminal 2`, e por aí vai, e aparece na telinha do topo.

## Comprando no terminal

1. Clique no terminal. A aba COMPRAR mostra o que a loja vende, o preço em TRC e quantos ainda tem no armazenamento da rede.
2. Clique num item para colocar um na cesta. Clique de novo para colocar mais.
3. Escolha a carteira que vai pagar: um pen drive com um arquivo de carteira na entrada de pen drive, um Vaultis Coldkey nessa mesma entrada ou, com ela vazia, um celular com a Carteira Cripto na sua mão ([](jsc:portables)).
4. Aperte PAGAR. Os itens saem do armazenamento da rede e caem na bandeja, e é só pegar. Se for com um Coldkey, aperte o botão direito dele para assinar.

Os TRC vão na hora para a carteira em que a loja recebe. A aba VENDER faz o caminho contrário: coloque na bandeja o que você quer vender, e a loja paga na carteira do pen drive, com a carteira de compras dela, enquanto os itens vão para o armazenamento da rede. Já a aba RETIRAR mostra os pedidos do OpenSouk que estão esperando nesse terminal pela carteira do pen drive. Aperte um deles para retirar.

## Cuidando da loja

O Gerenciador de Loja, da Blockwright, cuida da loja de qualquer computador da rede que seja da era Standard em diante e tenha área de trabalho. Instale ele como qualquer outro programa ([](jsc:programs)), no computador que guarda as suas carteiras ([](jsc:teracoin)). Para abrir a sua loja:

1. Coloque um terminal e leve o cabo de dados até ele.
2. No Gerenciador de Loja, abra Configurações, dê um nome à loja e escolha a carteira em que ela recebe as vendas. A carteira com que ela compra você só precisa escolher se quiser comprar dos jogadores.
3. Em Anúncios, aperte Adicionar anúncio, escolha um item do armazenamento da rede e dê o preço dele em TRC. Ele vai para todos os terminais, ou só para os que você disser.
4. Olhe no terminal: o item já está na aba COMPRAR, com o preço e quantos restam.

Table: As abas do Gerenciador de Loja

| Aba | O que faz |
| --- | --- |
| Anúncios | O que os terminais vendem: cada item, o preço, quantos tem no armazenamento, quantos já foram vendidos e em quais terminais. Fica em âmbar quando restam menos de 16. |
| Compramos | O que os terminais compram, e por quanto. |
| Vendas | Tudo o que os terminais venderam e compraram, do mais novo para o mais antigo, com os totais de hoje. |
| Terminais | Cada terminal, onde ele fica, o que ele vende, quantos TRC ele fez hoje e se está sem estoque. É aqui que você muda o nome deles. |
| Configurações | O nome da loja, a carteira em que as vendas são pagas e a carteira com que ela compra. |

As duas carteiras são deste computador. Da primeira a loja guarda só o endereço. Da segunda ela guarda a chave, para os terminais conseguirem pagar os vendedores sozinhos. O nome de um terminal não se repete na mesma rede, porque é por ele que quem compra no OpenSouk escolhe onde retirar.

## Como fazer

A bancada Standard monta o Terminal de Pagamento, que é o leitor de cartões, e depois o próprio terminal ([](jsc:electronics_workbench)).

```recipes
type: jsc:standard_electronics
making: jsc:payment_terminal
```

```recipes
type: jsc:standard_electronics
making: jsc:crypto_shop_terminal
```

## Se algo der errado

> [!PROBLEM] O terminal diz que não está em nenhuma rede.
> Leve um cabo de dados da sua rede até as costas do bloco de baixo.

> [!PROBLEM] O terminal diz que a loja não está configurada.
> Abra as Configurações do Gerenciador de Loja e escolha a carteira em que a loja recebe.

> [!PROBLEM] O terminal diz que não tem carteira.
> Coloque na entrada de pen drive um pen drive com um arquivo de carteira, ou um Coldkey, ou então segure um celular com a Carteira Cripto.

> [!PROBLEM] Um item aparece como ESGOTADO.
> Acabou no armazenamento da rede. Coloque mais, ou tire o anúncio no Gerenciador de Loja.

> [!PROBLEM] O terminal diz que a carteira da loja não tem o bastante.
> Faltam TRC na carteira com que a loja compra. Mande mais para ela.

> [!SEE] jsc:opensouk, jsc:teracoin
