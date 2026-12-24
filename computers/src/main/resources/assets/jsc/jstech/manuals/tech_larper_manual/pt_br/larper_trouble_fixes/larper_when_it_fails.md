---
section: larper_trouble_fixes
order: 1
icon: jsc:asic_forge_a2
---
# Problemas e soluções

Cada problema abaixo é o que um minerador, um rig, um ASIC ou um pool diz quando não consegue minerar, ou o que você vê na sua frente.

## O minerador

> [!PROBLEM] O minerador diz que não tem endereço de pagamento.
> Dê um a ele: digite miner --address e o endereço da sua carteira, copiado da aba Receber. Daí em diante ele guarda.

> [!PROBLEM] O minerador diz que isso não é um endereço Teracoin.
> Faltou uma letra, ou tem uma errada. Copie de novo na aba Receber da carteira: é trc1q ou trc1z, e mais 30 letras.

> [!PROBLEM] O minerador diz que nada na máquina faz hashes.
> Coloque um processador, ou encaixe placas de vídeo nos risers do rig.

> [!PROBLEM] O minerador diz que não há pool com esse nome na rede.
> O pool sumiu ou mudou de nome. Confira o nome no Painel de Mineração e use miner --pool de novo, ou digite miner --pool sem nome nenhum para ficar com o primeiro pool da rede.

> [!PROBLEM] O minerador diz que pediu para entrar e está esperando.
> Esse pool só aceita quem o dono aprovar. O dono aprova na aba Configurações do Painel de Mineração, no servidor do próprio pool. Se o dono for seu amigo, chame ele no chat.

> [!PROBLEM] O minerador diz que está fora de qualquer rede, minerando sozinho.
> O computador dele não está numa rede, então não tem como alcançar um pool. Leve até ele o cabo de acesso da era dele, e confira se o cabo não ficou comprido demais ([](jsc:data_cables)).

> [!PROBLEM] O minerador parou enquanto eu não estava olhando.
> Digitado sozinho, o miner só minera enquanto você olha para ele. Use miner start, ou ligue MINERAR AO LIGAR num rig, para ele continuar.

> [!PROBLEM] Ele minera, minera, e não cai TRC nenhum.
> Sozinha, uma máquina pequena pode esperar dias por um bloco: o miner status diz mais ou menos quanto. Entre num pool, ou encaixe mais placas.

## O rig

> [!PROBLEM] Uma placa não encaixa no riser.
> Desligue o rig, mire num riser livre e confira se a placa é da era do riser ou mais antiga.

> [!PROBLEM] Aparece "Desligue o rig primeiro" em cima da hotbar.
> As placas só entram e saem com o rig desligado.

> [!PROBLEM] Aparece "Ponha um riser aqui primeiro, na tela do rig" em cima da hotbar.
> Esse lugar ainda não tem riser. Abra a tela do rig e coloque um ali.

> [!PROBLEM] Um rig da era Standard em diante não é colocado.
> Ele tem dois blocos de largura, e o bloco à esquerda, olhando para a frente dele, está ocupado. Libere o espaço e tente de novo.

> [!PROBLEM] O rig não liga mais depois que as placas entraram.
> As placas pedem mais do que a fonte dele dá, ou mais do que o cabo traz. Coloque uma fonte maior, ou leve mais energia ([](jsc:power_supplies)).

## O ASIC

> [!PROBLEM] A janela do ASIC diz SEM ENERGIA.
> A energia não chega nele, ou chegam menos do que os 1.400 W ou 3.200 W que ele pede. Leve a qualquer face dele um cabo que traga energia suficiente.

> [!PROBLEM] A janela do ASIC diz SEM POOL.
> O pool que você escolheu não está na rede dele. Aperte o botão abaixo de POOL para usar outro pool da rede, ou Sozinho para minerar por conta própria.

## O pool

> [!PROBLEM] O Painel de Mineração diz "Nenhum Pool de Mineração nesta rede".
> Nenhum servidor da rede está rodando o pool. Instale o Pool de Mineração num servidor de um dos racks, e confira se esse rack está na mesma rede que os mineradores.

> [!PROBLEM] A instalação diz que o Pool de Mineração só instala em um servidor em um rack.
> Você está tentando instalar em outro tipo de computador. Instale no próprio servidor, pelo monitor do rack ([](jsc:network_services)).

> [!PROBLEM] O pool não está cobrando taxa.
> Ele ainda não tem o endereço do dono. Coloque um na aba Configurações do Painel de Mineração, no servidor do pool.

> [!SEE] jsc:larper_miner_prompt, jsc:larper_mining_computer, jsc:larper_mining_pool
