---
section: bus_settings
order: 127
---
# Manter, máximo, prioridade e modo

Cinco ajustes decidem quanto o seu barramento leva e quando ele trabalha. MANTER e MÁX cuidam das quantidades. PRIORIDADE diz quem vai primeiro quando dois barramentos disputam a mesma coisa. E MODO e ENERGIA dizem se ele trabalha ou fica parado. Todos ficam na aba CONFIGURAR da janela do barramento ([](jsc:bus_window)), e você muda cada um com os botões - e + ou clicando na opção que quer.

Table: Os ajustes de um barramento

| Ajuste | O que faz |
| --- | --- |
| MANTER | Quantos itens ficam no baú num Barramento de Importação, ou até quantos o baú é cheio num Barramento de Exportação, de 0 a 1.000.000. |
| MÁX | O máximo que vai de cada vez. Zero quer dizer o quanto a velocidade dele permitir em um segundo. |
| PRIORIDADE | Quem vai primeiro quando dois barramentos querem a mesma coisa, de -99 a 99 na janela. Só existe do Standard em diante. |
| MODO | Em CONTÍNUO ele trabalha o tempo todo, e em SOB DEMANDA só enquanto o bloco do cabo recebe um sinal de redstone. |
| ENERGIA | Em LIGADO ele trabalha, e em DESLIGADO ele para. |

## MANTER e MÁX

O MANTER funciona ao contrário nos dois barramentos. O de Importação deixa essa quantidade no baú e só leva o que passar dela. Já o de Exportação enche o baú até chegar nessa quantidade, e então para.

A conta é feita para cada tipo de item, separado dos outros: um Barramento de Importação com MANTER em 16 deixa 16 de cada tipo que ele leva.

Com MANTER em zero, não há limite nenhum. O Barramento de Importação esvazia o baú, e o de Exportação envia tudo o que o filtro deixar passar, enquanto a rede tiver o item e o baú tiver espaço. Então, se você quer que o de Exportação pare em um certo ponto, é no MANTER que você diz qual.

O MÁX é o máximo que vai de uma vez, e não um total. Em zero, o barramento leva de cada vez o quanto a velocidade dele permite em um segundo, que são 20 ticks, e a janela mostra isso como "qualquer", com a nota "de cada vez".

## Prioridade

Enquanto um barramento quer alguma coisa, ele avisa a rede disso a cada tick, junto com a sua prioridade. Se outro de prioridade maior, na mesma rede, quis a mesma coisa nos últimos 2 ticks, ele espera. Com prioridades iguais, os dois vão. Aumentar a prioridade não deixa ninguém mais rápido, só decide quem passa na frente ([](jsc:priorities)).

O que um Barramento de Exportação disputa é o item que ele envia. Já o de Importação disputa espaço na rede, e só quando falta: ele conta como querendo espaço se, nos últimos 40 ticks, a rede não teve lugar para o que ele trouxe.

## Modo e energia

Em SOB DEMANDA, o barramento confere se o bloco do cabo dele está recebendo um sinal de redstone, de uma alavanca ao lado do cabo, por exemplo. Em CONTÍNUO, ele nem olha. E em DESLIGADO ele não trabalha, seja qual for o modo. Apesar do nome, ENERGIA é só um interruptor: nenhum barramento gasta energia. Todo Barramento de Importação e de Exportação tem esses dois ajustes, e o de Armazenamento Externo não tem nenhum deles ([](jsc:external_storage_bus)).

## Manter e máximo de cada item

No barramento Transition, não existe um MANTER nem um MÁX para o barramento inteiro. Em vez disso, cada item do filtro tem os seus, em uma linha própria da janela. Ali o zero quer dizer a mesma coisa que nos outros: não manter nada, e sem máximo.

## Se algo der errado

> [!PROBLEM] O barramento não faz nada.
> Veja se ENERGIA não está em DESLIGADO. Depois veja o MODO: em SOB DEMANDA, o bloco do cabo precisa receber um sinal de redstone.

> [!PROBLEM] Um barramento de prioridade menor fica esperando.
> Outro de prioridade maior, na mesma rede, quis a mesma coisa há pouco. Aumente a prioridade deste, ou diminua a do outro.

> [!PROBLEM] Um Barramento de Exportação enviou tudo o que a rede tinha de um item.
> O MANTER dele está em zero, e aí ele não para. Coloque ali quantos itens o baú deve ter, e ele para nesse número.

> [!PROBLEM] A janela não tem a linha PRIORIDADE.
> Só os barramentos do Standard em diante têm prioridade. Os Vintage, Legacy e Transition não têm.

> [!PROBLEM] A janela não tem as linhas MANTER e MÁX.
> O barramento é Vintage, que não tem nenhum dos dois, ou é Transition, que tem os dois na linha de cada item listado.

> [!PROBLEM] Um número não sobe ou não desce mais.
> Ele chegou no limite. MANTER e MÁX vão de 0 a 1.000.000, e PRIORIDADE vai de -99 a 99.

> [!SEE] jsc:bus_conditions, jsc:bus_filters_and_tags
