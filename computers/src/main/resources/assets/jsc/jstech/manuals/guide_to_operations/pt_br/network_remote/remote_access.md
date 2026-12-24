---
section: network_remote
order: 109
icon: jsc:personal_computer
---
# Acesso remoto: ssh e Controle Remoto

Se dois computadores estão na mesma rede, um consegue entrar no outro. O jeito mais direto é o comando ssh (secure shell): você digita ele no terminal em que está, e o prompt do outro computador se abre ali mesmo. É assim que você configura um servidor de rack, que nem tela tem, ou dá uma olhada no Mainframe sem precisar ir até o monitor dele.

Não precisa instalar nada, porque todo sistema com prompt já vem com o comando. Os dois computadores só têm que estar ligados, com um sistema instalado, e na mesma rede ([](jsc:what_a_network_is)). Para entrar em um, você deve:

1. Digitar ssh sozinho, para ver as máquinas que dá para alcançar, com o nome, o endereço e o tipo de cada uma.
2. Digitar ssh e o nome do host da máquina, como em ssh vault.
3. Trabalhar nela. Enquanto você está lá, o prompt começa com o nome dela entre colchetes, como [vault], então dá para saber sempre em qual computador você está digitando.
4. Digitar exit para voltar. Fechar a janela também encerra a conexão.

No lugar do nome do host, você pode usar o nome completo, o endereço, o nome que o dono deu para a máquina, o ID do nó ou até o nome do sistema dela, desde que só uma máquina da rede responda por ele. Dá para entrar em todos os outros computadores da rede: o Mainframe, os que ficam nas mesas, os Computadores de Mineração, cada servidor de um rack, os nós de um supercomputador e as máquinas virtuais que rodam em um servidor. Só não dá para entrar no computador em que você já está.

E não tem senha: quem está na mesma rede entra. A {{table}} mostra o que o ssh pode responder.

Table: Mensagens do ssh

| Mensagem | O que significa |
| --- | --- |
| Conectado a <machine>. Digite exit para voltar. | A sessão está aberta no outro computador. |
| <name>: host não encontrado nesta rede | Nenhuma máquina da sua rede tem esse nome. Digite só ssh para ver os nomes. |
| <name> corresponde a <n> máquinas (<names>) - use o hostname ou o id do nó | Mais de uma máquina responde por esse nome. Use o nome do host ou o ID do nó. |
| conectar ao host <name>: a máquina está desligada | A máquina está desligada. Ligue ela. |
| connect to host <name> port 22: Conexão recusada | A máquina recusa os outros computadores: a configuração remote dela está desligada. |
| connect to host <name> port 22: Tempo de conexão esgotado | Um firewall fecha a porta 22, naquela máquina ou na sua. |
| Conexão encerrada pelo computador remoto. A linha não foi executada. | O outro computador desligou, ou passou a recusar os outros, enquanto você estava nele. Você voltou para o seu próprio prompt. |

Tudo o que você digita ali roda no outro computador, com o processador, os discos e os programas dele. Os editores de texto funcionam também, e o arquivo que você abre e salva é o de lá. Já um programa que abre uma janela, ou que desenha a própria tela, não passa pelo ssh, e a resposta é "não é possível abrir a tela". Para esses, use uma [área de trabalho remota](jsc:remote_desktop) ou o Controle Remoto.

## Fechando a porta para os outros

Se você não quer ninguém mexendo no seu computador, a configuração remote dele resolve, e vale para todas as entradas pela rede de uma vez.

Table: A configuração remote

| Comando | O que faz |
| --- | --- |
| `config remote on` | Os outros computadores podem trabalhar neste. É o padrão. |
| `config remote off` | Os outros computadores não podem trabalhar neste. |

Com ela desligada, o ssh é recusado, o [Courier](jsc:courier_and_beacon) diz que o computador está unreachable, o Controle Remoto nem mostra ele na lista, nenhuma [área de trabalho remota](jsc:remote_desktop) se abre nele, e nenhum programa de outro computador roda ali. Em uma área de trabalho, Programas remotos, na página Rede das Configurações, é a mesma chave. O único que não liga para ela é o [TeamPeeker](jsc:teampeeker): ali, quem tem o código que aparece na janela entra.

Se você prefere clicar a digitar, use o Controle Remoto, que mostra as máquinas da rede em uma lista ([](jsc:remote_control)).

> [!DEFINE] Controle Remoto
> O programa de área de trabalho que assume o controle de outra máquina da rede e mostra ela na sua tela.

## Se algo der errado

> [!PROBLEM] host não encontrado nesta rede
> Confira o nome digitando só ssh, ou na aba Dispositivos do Gerenciador de Rede. A máquina também precisa estar na mesma rede que a sua.

> [!PROBLEM] a máquina está desligada
> Vá até ela e aperte o botão de energia.

> [!PROBLEM] Conexão recusada, ou não pode executar programas
> O outro computador está com config remote off. Vá até o monitor dele e digite config remote on.

> [!PROBLEM] Tempo de conexão esgotado
> Um firewall fecha a porta 22. Libere a entrada dela no outro computador e a saída no seu ([](jsc:firewalls)).

> [!PROBLEM] não é possível abrir a tela
> O programa que você abriu desenha a própria tela, e o ssh não leva telas. Assuma o controle da máquina pelo Controle Remoto ([](jsc:remote_control)).
