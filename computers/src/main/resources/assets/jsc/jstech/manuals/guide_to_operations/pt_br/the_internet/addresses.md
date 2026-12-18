---
section: the_internet
order: 100
icon: jsc:mainframe
---
# Endereços e hostnames

Toda rede tem endereços próprios, e todo computador nela tem um. Você nunca precisa defini-los: o Mainframe os distribui, como faz o servidor de uma rede de verdade. Você os vê na aba Addressing do Network Manager ([](jsc:network_manager)) e nas ferramentas de cada computador.

## Os endereços da rede

Cada rede tem uma faixa particular de endereços IPv4 (10.x.0.0/16), com o x calculado a partir da identidade da rede. Nessa faixa o gateway fica sempre com o host número 1 e o Mainframe com o host número 2. Todo outro computador que você conecta recebe um endereço a partir do host número 10, num empréstimo que dura quatro dias do mundo e é renovado quando metade dele passou.

> [!DEFINE] Empréstimo
> Um endereço que o Mainframe dá a um computador por um tempo, e renova enquanto o computador continua na rede.

O endereço de um computador pode ser fixado, para que ele fique sempre com o mesmo. Escolha o computador na página Addresses da aba Addressing e digite o endereço, ou abra as Configurações do próprio computador, na página Address, e escolha Fixed address. Um endereço fixo é recusado quando outro computador o tem, e a página diz qual. Release, na aba Addressing, ou From the Mainframe, nas Configurações, devolve o computador a um empréstimo.

Um WAN Gateway dá à sua rede um endereço IPv4 público, aquele pelo qual as outras redes a veem. Todos os gateways de uma rede o compartilham. Cada rede também tem um prefixo IPv6 (2001:db8:...::/64), e cada computador faz dele o seu próprio endereço IPv6, sem empréstimo.

Table: Os sistemas só com IPv4

| Sistema | Por quê |
| --- | --- |
| MC-DOS, Frames 95 | Os originais não tinham pilha IPv6. |
| Os sistemas Quince clássicos | O mesmo. |
| UNIX System V, Solarix 2 | O mesmo. |

## Hostnames

Todo computador tem um hostname, o nome pelo qual a rede o conhece. Até você dar um, ele é `pc-`, `srv-` ou `mainframe-` seguido de seis caracteres da identidade do computador. Um hostname tem letras minúsculas, dígitos e hífens, no máximo 63, e nenhum hífen nas pontas.

O hostname fica com o sistema, no disco, como fica `/etc/hostname` num sistema Unix. O nome que os jogadores dão à máquina, a descrição dela, fica com a máquina. Você define o hostname com `hostname NOME` num prompt Unix, com This PC no Frames, onde Rename this PC define os dois nomes, e com About no GNOME. Os instaladores também o perguntam.

> [!DEFINE] Hostname
> O nome pelo qual um computador é conhecido na sua rede, guardado com o sistema.

Dentro de uma rede, um hostname chega ao seu computador. O nome completo de um computador acrescenta o domínio da rede: `pc-3fa2c1.ores-network.com`.

Uma máquina virtual ou uma zona do Solarix é um computador da rede enquanto roda: tem endereço e hostname próprios, o nome dela, e a aba Addressing a lista como convidada ou zona da sua máquina.

Quando uma rede tem mais de um WAN Gateway, todos compartilham o endereço público dela, como o CARP compartilha um, e a aba Addressing diz quantos são.

## Nomes que não podem se repetir

Os nomes das redes são únicos no servidor. Renomear uma rede para um nome que outra tem é recusado, e o diálogo Rename network diz quem o tem.

Dois computadores de uma rede não podem ter o mesmo hostname. Quando têm, o Map circula os dois com NAME CONFLICT, o Cluster Manager levanta um alerta, e os dois computadores mostram "A duplicate name exists on the network" com um botão Rename.... O mesmo hostname em duas redes federadas não é problema.

Uma rede cujo último Mainframe é quebrado acaba: o nome, os endereços e os domínios dela vão junto. O próximo Mainframe que você colocar cria uma rede nova.

## Se algo der errado

> [!PROBLEM] Um endereço fixo é recusado.
> Outro computador da rede tem esse endereço. Escolha outro, ou libere o outro computador antes.

> [!PROBLEM] Um computador diz que existe um nome duplicado.
> Outro computador da rede tem o mesmo hostname. Renomeie um deles.
