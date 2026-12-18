---
section: the_internet
order: 130
icon: jsc:mainframe
---
# Firewalls

Cada sistema tem o seu firewall, como o original tinha na sua época, e toda conexão que entra ou sai do computador só passa se ele deixar. Um firewall tem regras, cada uma deixando uma porta entrar ou sair ou bloqueando-a, e uma política para o que nenhuma regra pega. O firewall de um sistema novo deixa tudo passar até você configurá-lo.

> [!DEFINE] Firewall
> A parte de um sistema que decide quais conexões entram e saem do computador.

Table: O firewall de cada sistema

| Sistema | Firewall | Como se configura |
| --- | --- | --- |
| Frames XP em diante | Frames Firewall with Advanced Security | a janela dele, `wf.msc`, e `netsh advfirewall` |
| Linux | nftables | `nft` |
| FreeBSD, OpenBSD, Quince OS X | pf | `/etc/pf.conf`, carregado com `pfctl -f` |
| NetBSD | IP Filter | `/etc/ipf.conf`, carregado com `ipf -f` |
| MC-DOS, Frames 95, os sistemas Quince clássicos, Solarix 2 a 9 | nenhum | os originais não tinham |

## Frames Firewall with Advanced Security

> [!DEFINE] Frames Firewall with Advanced Security
> A janela em que se definem as regras do firewall de um sistema Frames, do Frames XP em diante.

Abra-o pelo menu Iniciar ou digitando `wf.msc`. Inbound Rules e Outbound Rules listam as regras, cada uma com o nome, a porta, o perfil, a ação e se está ligada. New Rule..., no painel Actions, cria uma: o nome, a porta (ou qualquer uma), TCP ou UDP, Allow ou Block, e os perfis em que vale. Disable Rule e Delete agem na regra escolhida, e Turn Firewall Off para tudo. `netsh advfirewall firewall add rule name="Shop" dir=in action=allow protocol=TCP localport=80` faz o mesmo pelo Prompt de Comando.

## nftables, pf e IP Filter

No Linux, `nft list ruleset` mostra as regras e as políticas; `nft add rule inet filter input tcp dport 80 accept` deixa a porta 80 entrar, e `nft chain inet filter input '{ policy drop; }'` bloqueia o que nenhuma regra deixa entrar.

O pf e o IP Filter guardam as regras num arquivo. Escreva nele linhas como `pass in proto tcp to port 80` ou `block in all` e depois carregue-o: `pfctl -f /etc/pf.conf` (e `pfctl -sr` lista o que está carregado), ou `ipf -Fa -f /etc/ipf.conf` (e `ipfstat -io`). No pf, a última regra que pega uma conexão é a que decide.

## Se algo der errado

> [!PROBLEM] Um servidor parou de responder depois de uma mudança no firewall.
> Uma regra ou a política bloqueia a entrada na porta dele. Liste as regras e deixe a porta entrar.

> [!PROBLEM] Uma edição em /etc/pf.conf não faz nada.
> O pf só lê o arquivo quando ele é carregado. Rode `pfctl -f /etc/pf.conf`.
