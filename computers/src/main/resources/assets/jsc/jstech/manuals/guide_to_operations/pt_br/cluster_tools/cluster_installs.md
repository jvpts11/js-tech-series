---
section: cluster_tools
order: 157
icon: jsc:cluster_management_computer
---
# Instalando em muitas máquinas

Instalar um sistema em vinte servidores, um por um, ninguém merece. Com uma instalação em massa, o mesmo sistema ou programa vai para todos os nós de um cluster de uma vez, ou só para os que você escolher. Você começa pelo Gerenciador de Cluster ([](jsc:cluster_manager)) ou pelo comando cluster ([](jsc:cluster_command)).

O disco é o de instalação comum daquele sistema ou programa, e um só serve para todos os nós. Ele fica em uma unidade ligada ao Computador de Gerenciamento de Cluster: passe um Cabo Periférico entre os dois ([](jsc:peripheral_cables)) e coloque o disco nela ([](jsc:drives)). Se a sua rede tem um Mirror, nem de disco você precisa, porque a aba Imagens instala direto dele ([](jsc:server_groups)).

1. Coloque uma Placa de Interface de Cluster no Computador de Gerenciamento de Cluster.
2. Ligue uma unidade ao computador e coloque o disco nela.
3. Ligue os nós com LIGAR TUDO, porque um nó desligado é pulado.
4. Abra o Gerenciador de Cluster, escolha o cluster e aperte SISTEMA EM TODOS ou PROGRAMA EM TODOS. No prompt, digite cluster install, o nome do cluster e system ou program.
5. Acompanhe pela janela, ou digite cluster status. Deu certo quando a última linha começa com concluído e não fala em nós ignorados.

## As placas e o que elas alcançam

Quem decide quais máquinas dá para alcançar, e quantos nós são gravados ao mesmo tempo, é a placa ({{table}}).

Table: Placas de Interface de Cluster

| Placa | Era | Alcança | Nós ao mesmo tempo |
| --- | --- | --- | --- |
| Placa de Console Serial | Vintage | Só os servidores dos datacenters | 1 |
| Placa de Gerenciamento | Legacy | Datacenters e supercomputadores | 2 |
| Adaptador de Malha | Standard | Datacenters, supercomputadores e clusters de IA | 4 |
| Fabric DPU | Advanced | Datacenters, supercomputadores e clusters de IA | 8 |

A era Exa não tem uma placa própria: o computador dela também usa a Fabric DPU.

> [!DEFINE] Faixa
> Um nó sendo gravado durante uma instalação em massa. A placa define quantas faixas andam ao mesmo tempo.

Cada nó que está sendo gravado ocupa uma faixa. Se a placa estiver em um slot mais antigo do que ela, ela roda menos faixas, porque aquele slot leva os dados mais devagar.

Gravar um nó leva 14 segundos em uma máquina com o clock de 2.000 megahertz (MHz). Quanto mais rápida a máquina, menos tempo leva, até o mínimo de 3 segundos. Quanto mais lenta, mais tempo, até 60 segundos.

## Quando a instalação nem começa

Table: Mensagens ao começar

| Mensagem | O que fazer |
| --- | --- |
| sem placa de interface de cluster | Coloque uma Placa de Interface de Cluster no computador. |
| um job já está em execução | Espere ele terminar, ou cancele com CANCELAR JOB ou cluster cancel. |
| essa placa não alcança esse cluster | Use uma placa que alcance, conforme a tabela acima. |
| nenhum disco de sistema em um leitor conectado | Coloque um disco de sistema em uma unidade ligada ao computador. |
| nenhum disco de programa em um leitor conectado | Coloque um disco de programa em uma unidade ligada ao computador. |
| esse sistema se instala manualmente a partir do próprio shell | É um sistema como o Arch Linux ou o Gentoo, que a instalação em massa não consegue gravar. Instale à mão em cada nó. |
| esse disco não carrega nada para instalar | Use um disco que tenha um programa. |
| nenhum nó nesse cluster | Coloque máquinas nos racks do cluster primeiro. |

## Quando um nó é pulado

Se um nó não pode receber a instalação, ele é pulado, e o trabalho segue nos outros. O motivo aparece entre parênteses, depois do nome dele.

Table: Por que um nó foi pulado

| Motivo | O que significa e o que fazer |
| --- | --- |
| baia desligada | O nó está desligado. Ligue ele com LIGAR. |
| já instalado | O nó já roda esse sistema, ou já tem esse programa. |
| o sistema é feito para outro processador | O processador do nó não roda esse sistema. Use um disco feito para o processador dele. |
| programa desconhecido | A instalação não conhece o programa que está no disco. |
| sem sistema | O nó não tem sistema, ou não tem console para o programa. Instale um sistema antes, com SISTEMA. |
| não atende aos requisitos do programa | Falta ao nó o clock, a memória de vídeo ou o espaço no disco de sistema que o programa pede. |
| antigo demais para o programa | O nó é de uma era mais antiga do que o programa aceita. |
| rack ausente | O nó não está mais no rack. Comece a instalação de novo. |
| alterado durante a gravação | O nó mudou enquanto estava sendo gravado. |

## Como termina

Quando o que está sendo gravado é um sistema, o nó reinicia já nele. Quando é um programa, ele fica instalado no nó. No fim do trabalho aparece uma linha com o resumo.

A {{table}} mostra os resumos.

Table: As linhas de resumo

| Linha | Quando aparece |
| --- | --- |
| `concluído: <o quê> em <nós>` | A instalação terminou. |
| `cancelado: <o quê> em <nós>` | Você cancelou o trabalho. |
| `, <n> ignorados` | No fim da linha de cima, quando algum nó foi pulado. |

Cancelar para o trabalho depois dos nós que já estão sendo gravados, e os que estavam na fila ficam como eram. Os botões LIGAR TUDO e DESLIGAR TUDO, e o power do comando, só mexem na energia, e nunca começam uma instalação.

## Se algo der errado

> [!PROBLEM] A instalação não começa e diz "um job já está em execução".
> Espere o outro trabalho terminar, ou cancele com CANCELAR JOB.

> [!PROBLEM] Todos os nós são pulados.
> Leia o motivo entre parênteses depois de cada nó e resolva. A {{table:-2}} explica cada um.

> [!PROBLEM] A instalação sumiu depois que você abriu o mundo de novo.
> Um trabalho não sobrevive a fechar o mundo. Comece de novo.

> [!PROBLEM] A instalação parou no meio sozinha.
> O Computador de Gerenciamento de Cluster desligou ou ficou sem a placa, e o trabalho acabou junto. Ligue ele de novo e recomece: os nós que já foram gravados são pulados.

> [!SEE] jsc:cluster_manager, jsc:cluster_command, jsc:cluster_management_computers, jsc:server_racks
