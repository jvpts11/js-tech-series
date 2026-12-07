---
section: larper_trouble_fixes
order: 1
icon: jsc:asic_forge_a2
---
# Problemas e o que fazer

Cada problema abaixo é o que um minerador, um rig, um ASIC ou um pool diz quando não consegue minerar, ou o que você vê.

## O minerador

> [!PROBLEM] O minerador diz que não tem endereço para pagar.
> Dê um a ele: miner --address e o endereço da sua carteira, copiado da aba Receive da carteira. Ele o guarda daí em diante.

> [!PROBLEM] O minerador diz que nada na máquina faz hash.
> Ponha um processador, ou encaixe placas de vídeo nos risers de um rig.

> [!PROBLEM] O minerador diz que o pool dele não está na rede.
> O pool que ele nomeia sumiu ou tem outro nome. Confira o nome no Painel de Mineração e dê de novo com miner --pool, ou rode miner --pool sem nome para o primeiro pool da rede.

> [!PROBLEM] O minerador diz que espera o dono.
> O pool só aceita os mineradores que o dono aceita. O dono o aceita na aba Settings do Painel de Mineração, no próprio servidor do pool.

> [!PROBLEM] O minerador diz que minera sozinho, em rede nenhuma.
> O computador dele não está numa rede, então não alcança um pool. Leve até ele o cabo de acesso da era dele, e confira o comprimento do cabo.

> [!PROBLEM] O minerador parou enquanto eu estava longe.
> Digitado sozinho, miner só minera enquanto você o olha. Use miner start, ou ligue Mine at start num rig, para mantê-lo minerando.

## O rig

> [!PROBLEM] Uma placa não encaixa num riser.
> Desligue o rig, mire num riser livre e confira se a placa é da era do riser ou mais antiga.

> [!PROBLEM] A barra de ação diz "Switch the rig off first".
> As placas entram e saem só com o rig desligado.

> [!PROBLEM] A barra de ação diz "Put a riser here first, at the rig's screen".
> Esse lugar não tem riser. Abra a tela do rig e ponha um riser nesse lugar.

> [!PROBLEM] Um rig da Standard ou da Advanced não é colocado.
> Ele tem dois blocos de largura, e o bloco à esquerda dele, olhando a frente, não está livre. Libere-o e coloque o rig de novo.

## O ASIC

> [!PROBLEM] A janela do ASIC diz NO POWER.
> Não chega energia nele. Leve um cabo que carregue energia a qualquer face dele.

> [!PROBLEM] A janela do ASIC diz NO POOL.
> O pool que ele escolheu não está na rede dele. Aperte o botão sob POOL para outro pool da rede, ou Solo para minerar sozinho.

## O pool

> [!PROBLEM] O Painel de Mineração diz "No Mining Pool on this network".
> Nenhum servidor da rede roda o pool. Instale o Pool de Mineração num servidor de um dos racks da rede, e confira se o rack está na mesma rede que os mineradores.

> [!PROBLEM] O pool não cobra taxa.
> Ele ainda não tem endereço do dono. Defina um na aba Settings do Painel de Mineração, no próprio servidor do pool.

> [!SEE] jsc:larper_miner_prompt, jsc:larper_mining_computer, jsc:larper_mining_pool
