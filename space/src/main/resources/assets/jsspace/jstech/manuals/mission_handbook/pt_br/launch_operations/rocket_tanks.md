---
section: launch_operations
order: 2
icon: jsspace:tank_wall
covers: [jsspace:propellant_tank, jsspace:tank_dome, jsspace:tank_skirt, jsspace:tank_wall, jsspace:fill_port, jsspace:vent_valve, jsspace:umbilical_plate, jsspace:separation_wall, jsspace:cable_raceway, jsspace:access_door]
---
# Tanques do Foguete

## O que é

São os blocos do Tanque, que guarda o que um estágio queima, e também os dos anéis que separam os estágios e conversam com a torre. O Tanque tem três ou cinco blocos de largura, e você escolhe quantas camadas de altura ele vai ter.

Cada camada é um anel de Paredes do Tanque. A Calha de Cabos sobe pelo lado, a Porta de Abastecimento fica embaixo, a Válvula de Alívio fica em cima, e os Domos do Tanque fecham a primeira e a última camada. Se o tanque tem duas camadas ou mais e fica em cima de um motor, a de baixo é de Saia do Tanque. Já as Paredes de Separação formam o Anel de Separação, a Porta de Acesso e a Placa Umbilical são painéis do Anel de Instrumentos, e o Tanque de Propelente é do estágio de subida do módulo lunar.

Você não precisa decorar nada disso: o holograma do [hangar](jsspace:hangar) mostra o lugar de cada bloco, e a ponte rolante coloca todos.

## Para que serve

Para guardar o oxigênio líquido e o metano líquido que o motor queima, já na proporção certa. Quando um estágio acaba, ele se solta junto com o Anel de Separação, e os retrofoguetes do anel empurram ele para longe. A [plataforma móvel](jsspace:launcher) também estica um braço giratório até cada tanque e cada Placa Umbilical.

Table: Quanto pesa uma camada de tanque, em kg

| Tanque | Vazia | Propelente |
| --- | --- | --- |
| Três blocos de largura | 300 | 5.800 |
| Cinco blocos de largura | 800 | 16.300 |

## Como conseguir

No menu criativo, aba J's Space.

## Como usar

1. Na tela do Projeto de Foguete, arraste um Tanque até um nó e use Esticar para deixar ele mais alto.
2. Ponha os tanques de cada estágio em cima do motor dele, e feche cada estágio com um Anel de Separação, menos o último.
3. Encha os tanques na [base](jsspace:launch_pad), não no hangar. O computador de voo guarda o que tem neles até o foguete partir.

## O que pode dar errado

> [!PROBLEM] A tela diz que um estágio não tem motor.
> Ele tem propelente, mas nada para queimar esse propelente. Ponha um motor embaixo dos tanques.

> [!PROBLEM] Um tanque perde propelente no voo.
> O que tem dentro evapora com o tempo, o oxigênio mais rápido que o metano, sempre que o lugar é mais quente que o líquido. No chão de um mundo isso pesa mais do que no espaço, então leve um pouco de delta-v de sobra e não demore. Agora, se o tanque perdeu blocos, ele está furado, e vaza mais rápido quanto mais furos tiver.

> [!CAUTION]
> Quando um bloco de uma peça pronta quebra, a peça não se desmancha, mas fica com um furo ali. Para consertar, ponha o bloco certo de volta no lugar.
