---
section: the_internet
order: 130
icon: jsc:mainframe
---
# Firewalls

O firewall decide quem pode conversar com um computador. Cada sistema tem o seu, como o original tinha na época dele, e toda conexão que entra ou sai só passa se ele deixar. Ele funciona com regras, que liberam ou bloqueiam uma porta, na entrada ou na saída, e com uma política, que vale para tudo o que não está em nenhuma regra.

Para começar você não precisa mexer em nada: em um sistema novo, o firewall deixa tudo passar. Ele serve para quando você quer fechar um servidor e deixar abertas só as portas que ele usa, principalmente se outras redes alcançam a sua ([](jsc:ports_and_forwarding)).

> [!DEFINE] Firewall
> A parte de um sistema que decide quais conexões entram e saem do computador.

Table: O firewall de cada sistema

| Sistema | Firewall | Como configurar |
| --- | --- | --- |
| Frames 7 em diante | Frames Firewall com Segurança Avançada | a janela dele, `wf.msc`, e `netsh advfirewall` |
| Frames XP | Frames Firewall | `netsh advfirewall` |
| Linux | nftables | `nft` |
| FreeBSD, OpenBSD | pf | `/etc/pf.conf`, carregado com `pfctl -f` |
| NetBSD | IP Filter | `/etc/ipf.conf`, carregado com `ipf -f` |
| Quince OS X em diante, Solarix 10 em diante, PK-UX | sempre aberto | nada para configurar: tudo passa |
| MC-DOS, MC-NET, Frames 95, Quince System, Quince OS 9, UNIX System V, Solarix 2 a 9 | nenhum | os originais não tinham |

## Frames Firewall com Segurança Avançada

> [!DEFINE] Frames Firewall com Segurança Avançada
> A janela em que você cria as regras do firewall do Frames, do Frames 7 em diante.

Abra pelo Menu Iniciar, ou digitando `wf.msc`. Regras de entrada e Regras de saída listam as regras, cada uma com o nome, a porta, o perfil, a ação e se está ativa. Para liberar uma porta:

1. Escolha Regras de entrada, e aperte Nova regra... no painel Ações.
2. Digite um nome, a porta (ou qualquer uma), e se é TCP ou UDP.
3. Escolha Permitir ou Bloquear, e em quais perfis a regra vale.
4. Aperte OK. A regra aparece na lista e já está valendo.

Desabilitar regra e Excluir agem na regra que estiver selecionada, e Desativar o firewall desliga tudo. No Prompt de Comando, `netsh advfirewall firewall add rule name="Shop" dir=in action=allow protocol=TCP localport=80` faz a mesma coisa.

## nftables, pf e IP Filter

No Linux, `nft list ruleset` mostra as regras e as políticas. `nft add rule inet filter input tcp dport 80 accept` libera a entrada na porta 80, e `nft chain inet filter input '{ policy drop; }'` bloqueia tudo o que nenhuma regra libera. Libere a porta 22 antes de bloquear o resto, senão você fica sem ssh.

Já o pf e o IP Filter guardam as regras em um arquivo. Escreva nele linhas como `pass in proto tcp to port 80` ou `block in all`, e depois carregue: `pfctl -f /etc/pf.conf` (e `pfctl -sr` mostra o que está carregado), ou `ipf -Fa -f /etc/ipf.conf` (e `ipfstat -io`). No pf, quem decide é a última regra que combina com a conexão.

## As portas por onde os outros computadores entram

Duas coisas que um computador oferece para a rede entram por portas próprias, e o firewall dele pode fechar essas portas. A {{table}} mostra quais são.

Table: O que para quando você fecha uma porta

| Porta | O que entra por ela | Com ela fechada |
| --- | --- | --- |
| 22 | O shell seguro (ssh) e os playbooks do Courier | O ssh responde "Tempo de conexão esgotado", e o Courier diz que o computador está unreachable. |
| 445 | As pastas que um computador com Frames compartilha | Ninguém vê nem abre as pastas. |
| 2049 | As pastas que um computador com Linux, BSD ou outro UNIX compartilha | Ninguém vê nem abre as pastas. |

A porta precisa estar aberta nos dois lados: na entrada do computador que é acessado, e na saída do que acessa. Para recusar todo mundo de uma vez, seja qual for a porta, use `config remote off` ([](jsc:remote_access)).

## Se algo der errado

> [!PROBLEM] Um servidor parou de responder depois que você mexeu no firewall.
> Uma regra, ou a política, está bloqueando a porta dele. Liste as regras e libere a porta.

> [!PROBLEM] Você fechou a porta 22 e não alcança mais o servidor por ssh.
> Use o monitor do próprio servidor, ou a controladora de acesso remoto dele ([](jsc:server_controller)), e libere a porta de novo.

> [!PROBLEM] Você editou o /etc/pf.conf e nada mudou.
> O pf só lê o arquivo quando você carrega. Rode `pfctl -f /etc/pf.conf`.

> [!SEE] jsc:ports_and_forwarding, jsc:remote_access, jsc:services
