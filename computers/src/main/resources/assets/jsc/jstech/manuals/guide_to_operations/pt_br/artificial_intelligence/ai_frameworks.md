---
section: artificial_intelligence
order: 35
icon: jsc:ai_server
---
# Frameworks e serviços de IA

Uma máquina só faz trabalho de IA com o software para isso instalado. Um framework de IA deixa a sua máquina amostrar, treinar e gerar; até um toolkit de GPU ou um framework do Standard em diante as pôr a trabalhar, as placas de vídeo ficam de fora e os processadores fazem o trabalho. Um serviço de inferência carrega e serve modelos, como um framework faz, mas não treina nenhum. Instale-os como qualquer programa, na máquina que vai fazer o trabalho: os seus AI Servers, ou qualquer computador.

> [!DEFINE] NeuroSim
> O framework do Vintage, da Stuttgard Lab: treina redes pequenas no processador.

> [!DEFINE] Lantern
> O framework do Legacy, da Stuttgard Lab, ainda no processador.

> [!DEFINE] Theia
> O framework do Transition, da Stuttgard Lab: o processador faz o trabalho até o OpenCompute lhe dar as placas.

> [!DEFINE] OpenCompute
> O toolkit do Transition para as placas de vídeo de todos os fabricantes, do Chronos Group: com ele as placas treinam e geram ao lado de qualquer framework.

> [!DEFINE] Espresso
> O framework do Standard, da Stuttgard Lab, o primeiro que põe as placas de vídeo a trabalhar sozinho.

> [!DEFINE] TensorStream
> O framework do Standard, da Doodle, que põe as placas de vídeo a trabalhar sozinho.

> [!DEFINE] TensorServe
> O serviço de inferência do Standard, da Doodle: carrega e serve modelos ao lado do TensorStream, ou sozinho.

> [!DEFINE] PyLantern
> O framework do Advanced, da Metta, herdeiro do Lantern; precisa de hardware Advanced ou mais novo.

> [!DEFINE] vServe
> O serviço de inferência aberto do Advanced: carrega e serve modelos, como o TensorServe.

O framework mais novo de uma máquina é o que o Neural Manager nomeia. Um processador neural funciona com qualquer framework.

## Se algo der errado

> [!PROBLEM] A máquina treina no processador apesar de ter placas de vídeo.
> O framework dela é mais antigo que o do Standard. Instale o OpenCompute, ou o Espresso, o TensorStream ou o PyLantern.

> [!PROBLEM] O PyLantern recusa instalar.
> Precisa de hardware Advanced ou mais novo. Use o TensorStream numa máquina mais antiga.

> [!SEE] jsc:ai_racks
