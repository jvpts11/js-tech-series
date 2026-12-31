---
section: artificial_intelligence
order: 80
icon: jsc:tallas_hx1
---
# A Tallas HX1

A Tallas HX1 é uma placa PCI Express da era Exa com um modelo gravado no próprio silício, de até nove bilhões de parâmetros. Ela roda esse modelo, e só ele, muito rápido e gastando pouca energia, em Computadores Workstation e em computadores fortes. Ela nunca treina e nunca muda, e para qualquer outro modelo é como se ela não estivesse ali. Então use ela para um modelo que já está pronto de vez, porque ele não vai aprender mais nada.

> [!DEFINE] Parâmetros
> Os números em que um modelo guarda o que aprendeu. Quanto maior o modelo, mais parâmetros: 9 B são nove bilhões.

## Fundindo um modelo

Fundir um modelo na placa é trabalho da litografia, o programa que grava as máscaras com que os chips são feitos ([](jsc:mask_writing)). Você precisa de um modelo treinado, de uma Estação de Litografia Exa ligada ao computador, e de uma Máscara Virgem dentro dela. A aba Modelos do programa de litografia lista os arquivos de modelo da rede e diz se cada um serve para um die Tallas (cabe, grande demais, com mais de 9 B, ou sem treino) e de que tamanho seriam o die e o conjunto de máscaras. Aí Gravar conjunto de máscaras grava os pesos do modelo treinado na Máscara Virgem, como as máscaras do die. A máscara carrega o modelo, e o die feito com ela e a placa em que esse die vai também carregam. Quem monta a placa com esse die é a bancada Exa ([](jsc:electronics_workbench)). Encaixe a placa num slot PCI Express, e a página Este PC do Neural Manager mostra ela com o modelo. O computador também precisa de um serviço de inferência, como o vServe, ou de um framework de IA instalado, porque é ele que serve o modelo da placa para a rede ([](jsc:ai_frameworks)).

## Um modelo achado no mundo

De vez em quando aparece um pen drive com um modelo já treinado, num laboratório de universidade ou num datacenter da era Standard em diante, e a dica do item diz que modelo é. Copie o arquivo para a sua rede, e pronto, já dá para carregar.

## Se algo der errado

> [!PROBLEM] A aba Modelos diz que um modelo é grande demais.
> Num die Tallas cabem no máximo nove bilhões de parâmetros. Crie um modelo menor no Neural Manager e treine ele.

> [!PROBLEM] A aba Modelos diz que um modelo está sem treino.
> Treine ele antes: só um modelo treinado pode ser fundido ([](jsc:neural_manager)).

> [!PROBLEM] O INFER diz que o computador não tem nada para servir o modelo da placa.
> Instale nele um serviço de inferência ou um framework de IA. O INFER continua sozinho.

> [!SEE] jsc:neural_manager, jsc:mask_writing
