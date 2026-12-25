---
section: artificial_intelligence
order: 35
icon: jsc:ai_server
---
# Frameworks e serviços de IA

Uma máquina só trabalha com IA se tiver o programa certo instalado: um framework de IA ou um serviço de inferência. É a primeira coisa a instalar antes de criar um modelo ([](jsc:neural_manager)). Com um framework, a sua máquina consegue tirar amostras, treinar e gerar. Só que as placas de vídeo ficam paradas, com o processador fazendo tudo, até você instalar um toolkit de GPU ou um framework da era Standard em diante. Já um serviço de inferência carrega e serve modelos, como um framework, mas não treina nenhum.

Instale como qualquer programa ([](jsc:programs)), na máquina que vai fazer o trabalho: os seus Servidores de IA, ou qualquer computador. Cada um vem na mídia da sua era, que você acha nas construções abandonadas dessa era, compra de um Programador, ou instala pelo nome, de um Mirror. Escolha o mais novo que a era da sua máquina aceitar.

> [!DEFINE] NeuroSim
> O framework da era Vintage, da Stuttgard Lab: treina redes pequenas no processador.

> [!DEFINE] Lantern
> O framework da era Legacy, também da Stuttgard Lab, e ainda no processador.

> [!DEFINE] Theia
> O framework da era Transition, da Stuttgard Lab: quem trabalha é o processador, até o OpenCompute liberar as placas.

> [!DEFINE] OpenCompute
> O toolkit da era Transition para placas de vídeo de qualquer fabricante, do Chronos Group. Com ele, as placas treinam e geram junto com qualquer framework.

> [!DEFINE] Espresso
> Um framework da era Standard, da Stuttgard Lab, o primeiro que usa as placas de vídeo sem precisar de mais nada.

> [!DEFINE] TensorStream
> O outro framework da era Standard, da Doodle, que também usa as placas de vídeo sozinho.

> [!DEFINE] TensorServe
> O serviço de inferência da era Standard, da Doodle: carrega e serve modelos, junto com o TensorStream ou sozinho.

> [!DEFINE] PyLantern
> O framework da era Advanced, da Metta, herdeiro do Lantern. Precisa de hardware da era Advanced ou mais novo.

> [!DEFINE] vServe
> O serviço de inferência aberto da era Advanced: carrega e serve modelos, como o TensorServe.

Se a máquina tiver mais de um framework, o Neural Manager mostra o mais novo. Um processador neural funciona com qualquer um deles.

## Se algo der errado

> [!PROBLEM] A máquina treina no processador, mesmo tendo placas de vídeo.
> O framework dela é de antes da era Standard. Instale o OpenCompute, ou então o Espresso, o TensorStream ou o PyLantern.

> [!PROBLEM] O PyLantern não instala.
> Ele precisa de hardware da era Advanced ou mais novo. Numa máquina mais antiga, use o TensorStream.

> [!PROBLEM] A máquina não aparece no Neural Manager.
> Ela está desligada, não está em nenhuma rede, ou não tem nem um framework nem um serviço de inferência instalado.

> [!SEE] jsc:ai_racks, jsc:neural_manager
