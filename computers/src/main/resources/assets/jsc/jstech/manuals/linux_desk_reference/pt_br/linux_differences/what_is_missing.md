---
section: linux_differences
order: 294
---
# O que falta no Linux daqui, e por quê

Se você já usa Linux, vai sentir falta de alguns comandos no shell daqui. A maioria não teria o que fazer: ainda não existem contas de usuário, e os arquivos não têm permissões. A tabela mostra os mais comuns, e o que usar no lugar.

Nada neste mundo pede senha para entrar ainda, então definir uma não serviria para nada. Todo comando roda como o usuário player, e não tem outro para trocar.

A {{table}} mostra os comandos que você talvez procure.

Table: Comandos que você talvez procure

| Comando | O que fazer aqui |
| --- | --- |
| `su, useradd, usermod, adduser` | Não existem outros usuários. Todo comando roda como player. |
| `chmod, chown` | Os arquivos não têm permissões para mudar. |
| `journalctl`, no Gentoo | Digite last para ver quando o computador esteve ligado e como desligou ([](jsc:system_log)). |
| `systemctl`, no Gentoo | Os serviços do Gentoo são do OpenRC: use rc-service, rc-update e rc-status ([](jsc:root_and_services)). |
| `ifconfig` | Digite ip ([](jsc:internet_commands)). |
| `shutdown, poweroff` | Use o botão de energia do computador. Para reiniciar, digite reboot. |
| `nano` | Instale o vim ou o emacs, ou use o editor da área de trabalho ([](jsc:editors_overview)). |
| `git` | Quem faz esse trabalho aqui é o Knot ([](jsc:knot_and_knothub)). |
| `docker, kubectl` | harborer e helmsman ([](jsc:containers_and_helmsman)). |

Outros comandos existem, só que fazem menos do que você espera:

- O sudo roda o comando que vem depois dele e não muda mais nada, porque o player já pode tudo. Então uma linha copiada de outro lugar, com sudo na frente, funciona do jeito que está ([](jsc:root_services_and_compressor)).
- O passwd não define senha de usuário. Ele define a senha de administrador que um servidor pede ao Gerenciador de Cluster, e só funciona num servidor ([](jsc:ai_and_supercomputers_at_the_prompt)).
- O systemctl lista, inicia e para os serviços do sistema ([](jsc:root_services_and_compressor)). Como um serviço já começa sozinho quando você instala, quase nunca você vai precisar dele.

Quando um comando não existe, o shell diz "comando não encontrado" com a palavra que você digitou, e embaixo, mais apagado: "digite 'help' para listar os comandos".

## Se algo der errado

> [!PROBLEM] bash: chmod: comando não encontrado
> Neste mundo os arquivos não têm permissões para mudar.

> [!PROBLEM] bash: vim: comando não encontrado
> Esse comando é de um programa que não está instalado. Instale com o seu gerenciador de pacotes ([](jsc:apt), [](jsc:dnf)).

> [!PROBLEM] comando não encontrado, para um comando que outra página mostra.
> Ele é de outro sistema: cada família tem as palavras dela. Digite help, ou apropos e uma palavra sobre o que você quer fazer ([](jsc:whatis_and_apropos)).

> [!SEE] jsc:apt, jsc:dnf
