---
section: network_basics
order: 95
icon: jsc:server_rack
---
# Membros, e como a rede os vê

Encostar em um cabo não faz de um bloco um membro da rede. Para cada bloco que ela enxerga, a rede dá uma de três categorias, conforme o que ela pode fazer com ele.

Os da Categoria A só carregam a rede, como um cabo faz, e não são membros. Os da Categoria B a rede consegue consultar, para saber como estão, mas nunca manda trabalho para eles. Já os da Categoria C são os que põem a mão na massa: só eles recebem trabalho do Mainframe.

A {{table}} mostra as três categorias.

Table: As três categorias

| Categoria | Tem identidade | Recebe Operações | Exemplos |
| --- | --- | --- | --- |
| A | Não | Não | Cabos, roteadores, repetidores, o Rack de Servidores |
| B | Sim | Não | Os mineradores da Blockwright, a Estação de Levantamento Sísmico |
| C | Sim | Sim | Mainframe, Servidor, Subframe, Computador Pessoal, Computador de Crafting, Computador Quântico |

O Rack de Servidores costuma confundir, então vale explicar: ele é só um armário. Quem é membro da rede são os servidores dentro dele, cada um com a sua identidade e recebendo o seu trabalho ([](jsc:server_racks)).

Ou seja, membro é todo bloco que tem identidade de rede, da Categoria B ou da C. A rede consegue dar nome a ele, consultar o estado dele e, se for da C, mandar trabalho. Você não precisa decorar nada disso para montar uma rede, a tabela está aí para quando bater a dúvida. Todo computador que é membro, e toda máquina virtual que roda em um deles, também ganha um endereço e um hostname na rede ([](jsc:addresses)).

## Vendo quem está na rede

No Mainframe, a aba Dispositivos do Gerenciador de Rede lista os computadores da rede, com o tipo, a ligação e se cada um está online ([](jsc:network_manager)). E no prompt de qualquer computador, o comando net diz se a rede tem o Mainframe dela e quantos servidores, computadores e Subframes ela conta.

> [!DEFINE] Categoria de rede
> O que a rede pode fazer com um bloco: a Categoria A carrega a rede, a B só é consultada por ela, e a C executa as Operações dela.

> [!DEFINE] Identidade de rede
> O que diferencia uma rede de todas as outras. Um Mainframe ligado a cabos que já são de uma rede passa a fazer parte dela.

## Se algo der errado

> [!PROBLEM] Um computador não está na rede.
> O comando net diz "não está em uma rede". O cabo dele não chega até o Mainframe. Siga os cabos de um até o outro e confira se nenhum trecho é mais longo que o alcance ([](jsc:data_cables)).

> [!PROBLEM] O comando net diz que o mainframe está FALTANDO.
> O computador está nos cabos da rede, só que o Mainframe dela está desligado ou não existe mais. Ligue ele ([](jsc:mainframes)).
