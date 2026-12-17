---
section: clusters
order: 68
icon: jsc:server_rack
---
# Contêineres e Helmsman

## Os contêineres do Harborer

O Harborer roda programas a partir de imagens em contêineres no Linux, a partir da era Transition. Um contêiner partilha o próprio sistema da máquina, por isso você não paga um segundo sistema. Instale o programa Harborer e, no prompt:

- `harborer run -d -m 1g -p 8080:80 --name shop webshop:2.1` baixa a imagem do registro da rede e inicia um contêiner dela, limitado a 1 GB e publicando a sua porta 80 na porta 8080 da máquina.
- `harborer ps -a` lista os contêineres, `harborer stats --no-stream` os seus processadores, memória e rede, `harborer images` as imagens baixadas, `harborer logs shop` o log de um contêiner.
- `harborer stop`, `start` e `rm` mudam um contêiner.

Um contêiner em execução ocupa o que o seu programa ocupa, até o seu limite. Um programa que pede mais do que o seu limite para de imediato, com o código 137. Dois contêineres em execução não podem publicar a mesma porta. Os contêineres param quando a máquina inicia de novo.

> [!DEFINE] Harborer
> O motor que roda programas em contêineres no Linux, e o seu comando.

> [!DEFINE] Harborer Desktop
> O Harborer numa janela: os contêineres com o seu uso, as imagens baixadas, e um novo contêiner de qualquer imagem do registro.

> [!DEFINE] Imagem
> Um programa pronto para rodar num contêiner, baixado do registro da rede pelo seu nome e versão.

## Os clusters do Helmsman

O Helmsman mantém deployments rodando sobre um cluster das máquinas da rede. Instale-o em cada máquina; numa delas, `helmsman init` faz dela o plano de controle, e `helmsman join <máquina>` põe cada outra máquina no cluster como um nó.

`helmsman create deployment shop --image=webshop:2.1 --replicas=3` pede três cópias; o Helmsman espalha os seus pods pelos nós, um de cada vez. `helmsman get nodes`, `get pods -o wide` e `top nodes` mostram o cluster, `scale deployment shop --replicas=5` muda as cópias, `delete deployment shop` o encerra.

Um nó está pronto enquanto a sua máquina responde. Quando um para, os seus pods passam para o próximo nó que responde, e voltam para casa quando ele está pronto de novo.

> [!DEFINE] Helmsman Dashboard
> A janela do Helmsman: os deployments, os nós com a sua carga, e os eventos como aconteceram.

## Se algo der errado

> [!PROBLEM] Um contêiner para de imediato com o código 137.
> O seu programa pede mais memória do que o seu limite: rode-o de novo com um `-m` maior.

> [!PROBLEM] O helmsman diz que a conexão foi recusada.
> Esta máquina ainda não é um plano de controle: rode `helmsman init` nela primeiro.

> [!SEE] jsc:virtual_machines, jsc:courier_and_beacon
