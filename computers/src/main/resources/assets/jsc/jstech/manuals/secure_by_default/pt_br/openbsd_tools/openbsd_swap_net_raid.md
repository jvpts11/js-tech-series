---
section: openbsd_tools
order: 415
---
# swapctl, sysctl, netstat, bioctl e o Data Compressor

O swapctl lista os dispositivos de swap e quanto de cada um está em uso: swapctl -l os lista, swapctl -s os soma, e -k dá os tamanhos em kilobytes, como você os leria em qualquer máquina OpenBSD.

```command
id: jsc:command/openbsd/swapctl
```

O sysctl lê os números do kernel pelo nome, escritos nome=valor: sysctl hw.physmem é a memória que a máquina tem, em bytes, e sysctl vm.swap_total o espaço que o seu swap tem.

```command
id: jsc:command/openbsd/sysctl
```

O netstat lista as conexões de rede da máquina: cada linha tem o seu protocolo, as suas filas, o endereço local e o remoto e o seu estado. Uma sessão ssh em que você está aparece como ESTABLISHED, e netstat -a também lista o sshd esperando conexões, como LISTEN.

```command
id: jsc:command/openbsd/netstat
```

O bioctl diz como está um volume softraid: bioctl softraid0 lista os seus volumes com o estado, o tamanho e o dispositivo. Em uma máquina sem volume softraid ele avisa que não consegue encontrar um.

```command
id: jsc:command/openbsd/bioctl
```

O datacomp diz o que o Data Compressor está fazendo em um servidor de armazenamento. O Data Compressor é um pacote que você instala em um servidor: ele compacta os itens guardados nos discos das baias do servidor, um quinto a mais em cada disco, ao custo de dois ticks a mais em cada leitura. Digite datacomp status para ver se ele está compactando, em que discos ele age e quanto já compactou. Em um servidor sem baias de disco ele é instalado do mesmo jeito e fica parado, e instalá-lo ali avisa isso.

```command
id: jsc:command/openbsd/datacomp
```

> [!SEE] jsc:openbsd_disks, jsc:openbsd_wifi
