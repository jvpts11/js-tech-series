---
section: prompt_system
order: 244
---
# hostname e o Data Compressor

O hostname mostra o nome do computador em que você está: o nome que ele recebeu quando o seu sistema foi instalado, que é o nome do próprio PC. As outras máquinas da rede o conhecem por esse nome.

```command
id: jsc:command/frames/hostname
```

O datacomp diz o que o Data Compressor está fazendo em um servidor de armazenamento. O Data Compressor é um pacote que você instala em um servidor: ele compacta os itens guardados nos discos das baias do servidor, um quinto a mais em cada disco, ao custo de dois ticks a mais em cada leitura. Digite datacomp status para ver se ele está compactando, em que discos ele age e quanto já compactou. Em um servidor sem baias de disco ele é instalado do mesmo jeito e fica parado, e instalá-lo ali avisa isso.

```command
id: jsc:command/frames/datacomp
```
