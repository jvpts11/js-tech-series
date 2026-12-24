---
section: iql_settings
order: 377
---
# SET REDSTONE

A [Interface de Redstone](jsc:redstone_interfaces) liga um computador aos sinais de redstone do mundo. O SET REDSTONE diz se ela deve ler um sinal ou emitir um, e com que força. Assim, uma linha no prompt abre uma porta ou liga uma máquina ([](jsc:recipe_redstone_door)).

Você precisa de uma Interface de Redstone ligada ao computador por um cabo periférico, e esse computador tem que estar em uma rede com um motor rodando, porque é o motor que lê o IQL. A interface é do computador, e não da rede: só o computador em que ela está ligada consegue mudar ela.

1. Dê um nome à interface na janela dela. Sem nome, ela atende por "Redstone Interface", em inglês mesmo.
2. No prompt desse computador, digite iql SET REDSTONE, o nome, e então IN, ou OUT e uma força. Se o nome tiver espaços, coloque entre aspas.
3. Leia a resposta e olhe a janela da interface: ela mostra o modo, a força e quem mudou.

A {{table}} mostra as duas formas do SET REDSTONE.

Table: As duas formas do SET REDSTONE

| Instrução | O que faz |
| --- | --- |
| `SET REDSTONE 'x' IN` | A interface lê um sinal. |
| `SET REDSTONE 'x' OUT 15` | A interface emite um sinal com a força que você digitar, de 0 a 15. |

A força é um número inteiro de 0 a 15, e 0 quer dizer sem sinal. O IQL coloca a interface para ler, só que não faz nada com o que ela leu. Para isso, use um programa em Sigma ([](jsc:redstone_programs)).

Um job também pode usar o SET REDSTONE. Como ele roda no Mainframe, a interface precisa estar ligada no próprio Mainframe ([](jsc:iql_jobs)).

A {{table}} mostra as respostas.

Table: As respostas do SET REDSTONE

| Resposta | O que significa |
| --- | --- |
| `Interface de Redstone <nome> lê` | A interface agora lê um sinal. |
| `Interface de Redstone <nome> emite <força>` | A interface agora emite essa força. |
| `nenhuma Interface de Redstone chamada <nome> está ligada a esta máquina` | Este computador não tem uma interface com esse nome. |

## Se algo der errado

> [!PROBLEM] SET REDSTONE precisa do nome da interface, entre aspas quando tem espaços
> Escreva o nome da interface depois de REDSTONE.

> [!PROBLEM] SET REDSTONE precisa de IN, ou de OUT e uma força de 0 a 15
> Coloque IN, ou OUT e um número. Isso também aparece quando o nome tem espaços e está sem aspas.

> [!PROBLEM] não é uma força de redstone, que vai de 0 a 15: <texto>
> Use um número inteiro de 0 a 15.

> [!PROBLEM] nenhuma Interface de Redstone chamada <nome> está ligada a esta máquina
> Confira o nome na janela da interface, e se o cabo periférico dela chega no computador em que você está digitando.

> [!SEE] jsc:redstone_interfaces, jsc:set_bus
