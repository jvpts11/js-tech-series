---
section: after_the_reboot
order: 332
---
# O root, os serviços e o Data Compressor

Depois que o sistema que você instalou à mão está de pé, estes comandos cuidam dele.

O sudo roda um comando como o administrador, root, ou como o usuário que você nomeia com -u. Enquanto a máquina não tem contas você já é root e todo comando é permitido, então o sudo está aí para que os comandos que você copia de outros lugares funcionem como foram escritos.

```command
id: jsc:command/linux/sudo
```

O systemctl gerencia os serviços que o systemd roda. systemctl list-units os lista, dizendo se cada um está carregado e rodando; systemctl status diz o mesmo de um serviço; start, stop e restart o iniciam e o param; e is-active responde active ou inactive, para um script que você escreve testar.

```command
id: jsc:command/linux/systemctl
```

O datacomp diz o que o Data Compressor está fazendo em um servidor de armazenamento. O Data Compressor é um pacote que você instala em um servidor: ele compacta os itens guardados nos discos das baias do servidor, um quinto a mais em cada disco, ao custo de dois ticks a mais em cada leitura. Digite datacomp status para ver se ele está compactando, em que discos ele age e quanto já compactou. Em um servidor sem baias de disco ele é instalado do mesmo jeito e fica parado, e instalá-lo ali avisa isso.

```command
id: jsc:command/linux/datacomp
```
