---
section: openbsd_tools
order: 415
---
# swapctl, sysctl, netstat, bioctl e o Compressor de Dados

O swapctl mostra os dispositivos de swap e quanto de cada um está em uso: swapctl -l lista, swapctl -s soma tudo, e -k dá os tamanhos em kilobytes, como em qualquer máquina OpenBSD.

```command
id: jsc:command/openbsd/swapctl
```

O sysctl lê os números do kernel pelo nome, e responde no formato nome=valor. Por exemplo, sysctl hw.physmem é a memória da máquina, em bytes, e sysctl vm.swap_total é o tamanho do swap.

```command
id: jsc:command/openbsd/sysctl
```

O netstat lista as conexões de rede da máquina, uma por linha, com o protocolo, as filas, o endereço local, o remoto e o estado. Se você estiver numa sessão ssh, ela aparece como ESTABLISHED, e netstat -a mostra também o sshd esperando conexões, como LISTEN.

```command
id: jsc:command/openbsd/netstat
```

O bioctl diz como está um volume softraid: bioctl softraid0 lista os volumes, com o estado, o tamanho e o dispositivo de cada um. Se a máquina não tem nenhum, ele avisa que não achou.

```command
id: jsc:command/openbsd/bioctl
```

O datacomp diz o que o Compressor de Dados está fazendo num servidor de armazenamento. Esse compressor é um pacote que você instala no servidor: ele aperta os itens guardados nos discos das baias, e cabe um quinto a mais em cada disco, ao custo de dois ticks a mais em cada leitura. Digite datacomp status para ver se ele está trabalhando, em quais discos e quanto já compactou. Num servidor sem baias de disco, ele até se instala, mas fica parado, e a própria instalação avisa.

```command
id: jsc:command/openbsd/datacomp
```

> [!SEE] jsc:openbsd_disks, jsc:openbsd_wifi
