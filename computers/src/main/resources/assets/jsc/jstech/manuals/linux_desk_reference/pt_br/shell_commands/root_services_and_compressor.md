---
section: shell_commands
order: 260
---
# sudo, systemctl e o Compressor de Dados

Estes três são para quem cuida de um computador Linux: o sudo roda um comando como administrador, o systemctl toma conta dos serviços que ficam por trás do prompt, e o datacomp diz o que o Compressor de Dados de um servidor de armazenamento está fazendo.

## sudo

O sudo roda um comando como o administrador, o root, ou como o usuário que você disser com -u. Aqui você pode rodar qualquer comando com ou sem ele, então nunca vai precisar. Ele existe para os comandos que você copia de outros lugares, que costumam começar com ele, funcionarem como estão escritos: sudo apt install vim faz o mesmo que apt install vim.

```command
id: jsc:command/linux/sudo
```

## systemctl

Um serviço é um programa que o sistema deixa rodando por trás do prompt, como o que atende o ssh ou o que roda as suas linhas agendadas. No Linux, quem toma conta deles é o systemctl, menos no Gentoo. Lá são o rc-service e o rc-update ([](jsc:root_and_services)), e o rc-status lista todos ([](jsc:process_tools)). Nos BSDs quem faz isso é o service ou o rcctl.

A {{table}} mostra o que digitar.

Table: O que o systemctl faz

| Digite | O que faz |
| --- | --- |
| `systemctl` | Lista os serviços, dizendo se cada um está carregado e rodando. |
| `systemctl status cron` | Diz o mesmo de um serviço só. Se o serviço é seu, mostra também a memória e as últimas linhas do log dele. |
| `systemctl start cron` | Inicia um serviço agora. stop para ele, e restart para e inicia de novo. |
| `systemctl enable --now shop` | Faz um serviço seu iniciar com o sistema, e já inicia ele. disable desfaz isso. |
| `systemctl daemon-reload` | Lê os arquivos de unidade de novo, depois que você mudou um. |
| `systemctl is-active cron` | Responde active ou inactive, para um script seu testar. |

O serviço que roda as suas linhas agendadas se chama cron no Ubuntu, no Debian e no NixOS, crond no Fedora e cronie no Arch Linux e no CachyOS; se você parar ele, nenhuma linha agendada roda. O que deixa os outros computadores entrarem é o ssh no Ubuntu e no Debian, e o sshd nos outros.

Dá para transformar um programa seu em serviço também: escreva um arquivo de unidade para ele em /etc/systemd/system ([](jsc:services)).

```command
id: jsc:command/linux/systemctl
```

## datacomp

O Compressor de Dados é um pacote que você instala num servidor. Ele comprime os itens guardados nos discos das baias desse servidor, e aí cabe um quinto a mais em cada disco, ao custo de dois ticks a mais em cada leitura. O nome do pacote também é datacomp ([](jsc:software_commands)). Digite datacomp status para ver se ele está comprimindo, em quais discos, e quanto já comprimiu. Num servidor sem baias ele instala do mesmo jeito e fica parado, e a própria instalação avisa.

```command
id: jsc:command/linux/datacomp
```

## Se algo der errado

> [!PROBLEM] O systemctl diz que não encontrou uma unidade, com "could not be found".
> Digite systemctl sozinho e copie o nome da primeira coluna. Um arquivo de unidade que você acabou de escrever pede antes um systemctl daemon-reload.

> [!PROBLEM] O systemctl diz que um job falhou, com "exited with error code".
> O programa não quis iniciar. Digite systemctl status e o serviço, e leia as últimas linhas do log dele.

> [!PROBLEM] O shell não encontra o datacomp.
> O Compressor de Dados não está instalado neste servidor. Instale ele e digite o comando de novo.

> [!SEE] jsc:services, jsc:processes_and_jobs
