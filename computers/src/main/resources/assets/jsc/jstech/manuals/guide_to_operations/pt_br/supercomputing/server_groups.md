---
section: supercomputing
order: 80
icon: jsc:cluster_management_computer
---
# Grupos de servidores

O Gerenciador de Cluster administra qualquer servidor que a rede alcance, não só os de um cluster: os que você junta a um grupo passam a ser geridos ([](jsc:cluster_manager)).

> [!DEFINE] Senha de administrador
> O que o administrador de um servidor define com passwd --admin no seu prompt; um Gerenciador de Cluster tem de dá-la para adicionar o servidor. Um servidor sem ela aceita ser gerido por qualquer um.

> [!DEFINE] Servidores avulsos
> O grupo de servidores adicionados à mão sem nome de grupo.

Na aba Inventário, "Novo grupo..." faz um grupo; "Adicionar um servidor" leva um servidor, pelo seu nome ou endereço e a sua senha de administrador, para o grupo indicado. Um servidor está num grupo de cada vez. Numa rede federada, a rede do servidor tem de permitir o direito "call" do BorderLink.

Table: As outras abas

| Aba | O que faz |
| --- | --- |
| Trabalhos | A fila do Slurry nos supercomputadores da rede ([](jsc:slurry)). |
| Imagens | Os sistemas e programas que os Mirrors da rede guardam, os seus e os federados. "Instalar num grupo..." põe um em todas as máquinas de um grupo ou de um cluster, algumas de cada vez pelas vias da placa: um sistema por arranque pela rede, do Mirror à velocidade do cabo, um programa pelo seu gerenciador de pacotes. "Atualizar" escreve a versão do Mirror sobre as máquinas que o têm; "Remover" tira um programa. |
| Monitoramento | Um cartão por máquina gerida: processador, memória, memória de vídeo e disco em uso, o seu calor e consumo, em vermelho quando limita. |
| Alertas | O que precisa de atenção, o mais novo primeiro: calor, discos, ligações recusadas, instalações, trabalhos terminados, chamadas. "Resolver" marca um como visto; "Alertar-me de..." escolhe o que alerta. |
| Pesquisa | Só com o J's Industrial: os seus grupos de pesquisa e o supercomputador que simula as suas experiências. |

> [!PROBLEM] "Não adicionado: não existe esse servidor, ou a sua senha de administrador não é essa".
> Confira o nome ou o endereço, e a senha definida com passwd --admin nesse servidor.

> [!SEE] jsc:cluster_manager, jsc:slurry, jsc:mirror_servers
