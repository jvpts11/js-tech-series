---
section: world
order: 12
icon: jscore:space_persistor
covers: [jscore:space_persistor]
---
# Persistor Espacial

## O que é

É um carregador de chunks: ele mantém uma área em volta dele carregada e funcionando mesmo sem ninguém por perto. Assim aquela mina distante, a estação ou a nave que você deixou em órbita continua trabalhando.

![Persistor Espacial](item:jscore:space_persistor)

## Para que serve

Para manter as máquinas ligadas longe de você, esteja você do outro lado do mundo, em outra dimensão ou nem jogando, desde que o servidor esteja no ar.

> [!DEFINE] Chunk
> Uma coluna do mundo com 16 blocos de largura. O jogo carrega os chunks perto dos jogadores e descarrega o resto, e uma máquina num chunk descarregado para.

## Como conseguir

Ele não tem receita. Pegue na aba criativa J's Tech.

## Como usar

1. Coloque o Persistor perto das máquinas que devem continuar trabalhando. Ele é seu, e já começa com um quadrado de três por três chunks em volta dele.
2. Leve energia até ele com um Cabo de Cobre Isolado ([](jscore:insulated_copper_cable)). Cada chunk custa 200 W, ou 10 FE por tick, então os nove do começo custam 1,8 kW. O servidor pode mudar esse valor, ou não cobrar nada.
3. Use o Persistor para abrir a tela, e veja se a lâmpada MANTENDO está acesa. O mapa mostra a região, com os chunks dele contornados e os de outros donos riscados. O botão de menos mostra mais longe.
4. Escolha a forma da área nas teclas (quadrado, círculo, linha ou só o que você clicar) e gire os tambores do raio para ir mais longe.
5. Clique num chunk do mapa para colocar ou tirar ele da área. Clique na plaquinha para dar um nome ao Persistor.
6. A aba Proteção leva um fusível e uma bateria, como em toda máquina. A bateria segura as pontas quando a linha cai.

> [!CAUTION]
> O gerador que alimenta o Persistor precisa estar num chunk mantido por ele. Se o chunk do gerador descarregar, a energia acaba, e o Persistor solta tudo.

Não existe limite de chunks, a não ser que o servidor tenha definido um número para cada dono e um total para todos. Na tela, SEUS e TOTAL mostram os dois.

## O que pode dar errado

> [!PROBLEM] A lâmpada MANTENDO está apagada.
> Ele está desligado, sem energia ou sem nada para manter. Leve energia, ligue ou confira a área dele. Uma área maior gasta mais, e a linha pode não aguentar.

> [!PROBLEM] A lâmpada CHEIO está acesa.
> O servidor tem limite de chunks, e você chegou no seu, ou todo mundo junto chegou no total. Tire chunks daqui ou de outro lugar.

> [!PROBLEM] As máquinas param quando você sai do servidor.
> O servidor pode soltar os chunks de quem está fora. Fale com o operador.
