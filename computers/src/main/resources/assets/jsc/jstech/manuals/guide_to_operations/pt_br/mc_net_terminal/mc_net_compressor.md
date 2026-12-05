---
section: mc_net_terminal
order: 114
---
# O Data Compressor no terminal MC-NET

O Data Compressor funciona em uma máquina MC-NET como em qualquer outra, e você pergunta como ele está pelo terminal.

O datacomp diz o que o Data Compressor está fazendo em um servidor de armazenamento. O Data Compressor é um pacote que você instala em um servidor: ele compacta os itens guardados nos discos das baias do servidor, um quinto a mais em cada disco, ao custo de dois ticks a mais em cada leitura. Digite datacomp status para ver se ele está compactando, em que discos ele age e quanto já compactou. Em um servidor sem baias de disco ele é instalado do mesmo jeito e fica parado, e instalá-lo ali avisa isso.

```command
id: jsc:command/mc_net/datacomp
```
