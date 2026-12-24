---
section: after_the_reboot
order: 332
---
# O root, os serviços e o Data Compressor

Com o sistema que você instalou à mão já rodando, estes são os comandos que cuidam dele.

O sudo roda um comando como o administrador, que é o root, ou como o usuário que você disser com -u. Enquanto a máquina não tem contas, você já é o root e pode tudo, então nunca precisa dele. Ele existe para que os comandos que você copia de outros lugares funcionem do jeito que estão escritos.

```command
id: jsc:command/linux/sudo
```

Um serviço é um programa que o sistema roda por trás do prompt. Dois já vêm com o sistema: o cronie, que roda as suas linhas agendadas, e o sshd, que deixa outros computadores entrarem por ssh. Só que cada sistema tem o seu comando para cuidar deles.

No Arch Linux é o systemctl. O systemctl list-units lista todos, dizendo se cada um está carregado e rodando, e o systemctl status diz o mesmo de um só. Com start, stop e restart você inicia, para e reinicia um serviço. Já o is-active responde active ou inactive, o que é útil para um script testar.

```command
id: jsc:command/linux/systemctl
```

O Gentoo inicia os serviços com o OpenRC, e não tem systemctl. Nele, o rc-service mexe em um serviço agora: rc-service sshd stop para ele, e também dá para usar start, restart e status. O rc-service -l lista os nomes. O rc-update add coloca um serviço no runlevel default, que é o grupo que inicia junto com o sistema, e o rc-update del tira. Para ver como todos estão, use o rc-status.

```command
id: jsc:command/linux/rc-service
```

```command
id: jsc:command/linux/rc-update
```

O datacomp mostra o que o Data Compressor está fazendo em um servidor de armazenamento. O Data Compressor é um pacote que você instala em um servidor. Ele compacta os itens guardados nos discos das baias, e cada disco passa a guardar um quinto a mais, só que cada leitura demora dois ticks a mais. Instale ele de um Mirror, com pacman -S datacomp no Arch Linux ou emerge datacomp no Gentoo, ou pela mídia dele ([](jsc:programs)). Depois, digite datacomp status para ver se ele está compactando, em quais discos, e quanto já compactou. Em um servidor sem baias de disco ele também instala, mas fica parado, e avisa isso na hora.

```command
id: jsc:command/linux/datacomp
```
