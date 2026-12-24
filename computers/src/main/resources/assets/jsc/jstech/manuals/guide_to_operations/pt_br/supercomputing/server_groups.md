---
section: supercomputing
order: 80
icon: jsc:cluster_management_computer
---
# Grupos de servidores

O Gerenciador de Cluster não cuida só de clusters: ele cuida de qualquer servidor que a rede alcance ([](jsc:cluster_manager)). Junte em um grupo os servidores que fazem o mesmo trabalho, como os dos seus sites ou os do armazenamento, e você acompanha, recebe os alertas e instala em todos de uma vez. Quando um servidor entra em um grupo, ele passa a ser gerenciado.

> [!DEFINE] Senha de administrador
> A senha que se define com passwd --admin no prompt de um servidor, e que o Gerenciador de Cluster precisa dar para incluir ele em um grupo. Sem senha, qualquer um pode gerenciar o servidor.

> [!DEFINE] Servidores avulsos
> O grupo dos servidores que você incluiu à mão sem dizer o nome de um grupo.

## Criando um grupo

1. Na aba Inventário, aperte Novo grupo... e dê um nome.
2. Em "Adicionar um servidor", digite o nome ou o endereço do servidor, a senha de administrador, se ele tiver uma, e o grupo.
3. Aperte Adicionar. O servidor entra no grupo e passa a ser gerenciado. Para tirar ele de lá, use Retirar.

Cada servidor fica em um grupo só. Um servidor de uma rede federada também pode entrar, desde que a rede dele dê à sua o direito "call" no BorderLink.

Se você divide a rede com outros jogadores, coloque senha nos seus servidores, senão qualquer um deles pode mexer nos seus. No prompt do servidor, digite passwd --admin e a senha. Sem nada depois, passwd --admin tira a senha. Esse comando existe no Linux, nos BSDs e nos UNIX. O Frames não tem.

## As outras abas

Table: As outras abas

| Aba | O que faz |
| --- | --- |
| Trabalhos | A fila do Slurry nos supercomputadores da rede ([](jsc:slurry)). |
| Imagens | Os sistemas e programas que os Mirrors guardam, os da sua rede e os das federadas. "Instalar em um grupo..." coloca um deles em todas as máquinas de um grupo ou de um cluster, algumas por vez, conforme as faixas da placa: um sistema vai por boot pela rede, na velocidade do cabo, e um programa vai pelo gerenciador de pacotes de cada máquina. "Atualizar" grava a versão do Mirror nas máquinas que já têm aquilo, e "Remover" tira um programa. |
| Monitoramento | Um cartão para cada máquina gerenciada, com o uso do processador, da memória, da memória de vídeo e do disco, o calor e o consumo. Fica vermelho quando a máquina está sendo limitada pelo calor. |
| Alertas | O que precisa da sua atenção, com o mais novo em cima: calor, discos, conexões recusadas, instalações, trabalhos que terminaram, chamadas. "Resolver" marca um como visto, e "Me avisar de..." escolhe o que vira alerta. |
| Pesquisa | Só com o J's Industrial: os grupos de pesquisa que têm as experiências simuladas por um supercomputador, e qual deles faz isso. |

Os grupos, o Monitoramento, os Alertas e os Trabalhos funcionam em um Computador de Gerenciamento de Cluster mesmo sem placa. Já instalar pela aba Imagens pede uma Placa de Interface de Cluster, que define quantas máquinas são gravadas por vez ([](jsc:cluster_installs)), e um Mirror Server na rede ([](jsc:mirror_servers)). Uma máquina que não pode receber a instalação é pulada, e o log da rede diz por quê.

## Se algo der errado

> [!PROBLEM] "Não adicionado: esse servidor não existe, ou a senha de administrador dele não é essa".
> Confira o nome ou o endereço, e a senha definida com passwd --admin naquele servidor.

> [!PROBLEM] A aba Imagens diz "Nenhum Mirror Server na rede".
> Ela só mostra o que um Mirror guarda. Coloque um para funcionar e encha ele ([](jsc:mirror)), ou instale por disco ([](jsc:cluster_installs)).

> [!PROBLEM] O Monitoramento diz que ainda não há nenhuma máquina gerenciada.
> Ele só mostra os servidores dos seus grupos. Inclua alguns no Inventário.

> [!SEE] jsc:cluster_manager, jsc:slurry, jsc:mirror_servers
