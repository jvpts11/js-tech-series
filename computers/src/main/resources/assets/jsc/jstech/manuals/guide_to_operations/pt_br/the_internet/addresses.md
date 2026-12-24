---
section: the_internet
order: 100
icon: jsc:mainframe
---
# Endereços e hostnames

Toda rede tem os seus próprios endereços, e todo computador dela tem um. É pelo endereço que os computadores se acham, e o hostname é o nome que você usa no lugar dele, já que nome é mais fácil de lembrar do que número. Você não precisa configurar nenhum dos dois: quem distribui os endereços é o Mainframe, como o servidor de uma rede de verdade, e cada computador já vem com um nome. Você vê tudo isso na aba Endereçamento do Gerenciador de Rede ([](jsc:network_manager)), e nas ferramentas de cada computador ([](jsc:internet_tools)).

## Os endereços da rede

Cada rede tem uma faixa particular de endereços IPv4 (10.x.0.0/16), e o x sai da identidade da rede. Nessa faixa, o número 1 é sempre do gateway, e o 2, do Mainframe. Os outros computadores recebem um endereço do número 10 em diante, emprestado por quatro dias do mundo, e o empréstimo é renovado quando passa da metade.

> [!DEFINE] Empréstimo
> Um endereço que o Mainframe dá a um computador por um tempo, e que ele renova enquanto o computador continuar na rede.

Dá para fixar o endereço de um computador, para ele ficar sempre com o mesmo. Isso ajuda em um servidor que os outros acham pelo número. Escolha o computador na página Endereços da aba Endereçamento, digite o endereço e aperte Fixar endereço. Ou então abra as Configurações do próprio computador, na página Endereço, e escolha Endereço fixo. O Frames não tem essa página, então nele você fixa pelo Gerenciador de Rede.

Se outro computador já tem aquele endereço, ele é recusado, e a página diz de quem é. Para voltar ao empréstimo, use Liberar, na aba Endereçamento, ou Do Mainframe, nas Configurações.

Um Gateway WAN dá à rede um endereço IPv4 público, que é o que as outras redes enxergam. Se a rede tem mais de um gateway, todos usam o mesmo. Cada rede também tem um prefixo IPv6 (2001:db8:...::/64), e cada computador faz o seu endereço IPv6 a partir dele, sem empréstimo nenhum.

Table: Os sistemas que só têm IPv4

| Sistema | Por quê |
| --- | --- |
| MC-DOS, MC-NET, Frames 95 | Os originais não tinham IPv6. |
| Quince System, Quince OS 9 | O mesmo. |
| UNIX System V, Solarix 2 | O mesmo. |

## Hostnames

Todo computador tem um hostname, o nome pelo qual a rede conhece ele. Enquanto você não escolhe um, é `pc-`, `srv-` ou `mainframe-` e mais seis caracteres da identidade do computador. Um hostname só leva letras minúsculas, números e hífens, no máximo 63, e não pode começar nem terminar com hífen.

O hostname fica guardado com o sistema, no disco, como o `/etc/hostname` de um Unix. Já o nome que os jogadores dão para a máquina, a descrição dela, fica com a máquina. Os instaladores também perguntam o hostname. Para mudar depois:

Table: Como mudar o hostname

| Onde | Como |
| --- | --- |
| Em um prompt Unix | `hostname NOME` |
| No Frames | Configurações, Sistema, Renomear este PC, que muda os dois nomes |
| No GNOME | Sobre, na linha Hostname |

> [!DEFINE] Hostname
> O nome de um computador na rede dele, guardado com o sistema.

Dentro da rede, basta o hostname para chegar no computador. O nome completo leva também o domínio da rede: `pc-3fa2c1.ores-network.com` ([](jsc:names_and_domains)).

Uma máquina virtual ou uma zona do Solarix também é um computador da rede enquanto está rodando: ela tem o próprio endereço, usa o próprio nome como hostname, e aparece na aba Endereçamento como convidada ou zona da máquina dela.

Se a rede tem mais de um Gateway WAN, todos dividem o endereço público dela, como o CARP faz, e a aba Endereçamento diz quantos são.

## Nomes que não podem se repetir

O nome de uma rede é único no servidor. Se você tentar dar à sua um nome que já é de outra, a mudança é recusada, e a janela Renomear rede diz de quem ele é.

Dois computadores da mesma rede também não podem ter o mesmo hostname. Quando isso acontece, o Mapa marca os dois com CONFLITO DE NOME, o Gerenciador de Cluster dá um alerta, e os dois computadores mostram "Há um nome duplicado na rede", com um botão Renomear... Já em duas redes federadas, o mesmo hostname não é problema.

Quando o último Mainframe de uma rede é quebrado, a rede acaba, e o nome, os endereços e os domínios vão junto. O próximo Mainframe que você colocar começa uma rede nova.

## Se algo der errado

> [!PROBLEM] Um computador não tem endereço.
> Ele não está em nenhuma rede. Ligue o cabo dele a um roteador, e veja se o Mainframe da rede está ligado ([](jsc:first_network)).

> [!PROBLEM] Um endereço fixo é recusado.
> Outro computador da rede já tem esse endereço. Escolha outro, ou libere antes o do outro computador.

> [!PROBLEM] Um computador diz que há um nome duplicado.
> Outro computador da rede tem o mesmo hostname. Renomeie um dos dois.

> [!SEE] jsc:names_and_domains, jsc:internet_tools
