---
section: gateway
order: 163
icon: jsc:network_gateway
covers_family: jsc:network_gateway
---
# O Gateway de Rede

Você também joga com o ComputerCraft? O Gateway de Rede faz a ponte entre os computadores dele e os seus. Com ele no lugar, um programa do ComputerCraft consegue ver o que a sua rede guarda, tirar itens dela, guardar outros e pedir crafts. É um bloco com dois lados: na frente fica a rede cabeada do ComputerCraft, e atrás fica um computador seu.

Para ele servir de alguma coisa, você precisa do mod CC: Tweaked, que é o ComputerCraft de hoje, e de um computador na sua rede para ligar atrás dele. A rede também precisa de um Mainframe ligado, senão nada se move e nada é craftado ([](jsc:first_network)).

Quando você coloca o Gateway, ele fica de frente para você. A frente é o lado do ComputerCraft, e atrás está o soquete do [Cabo Periférico](jsc:peripheral_cables), que todo computador aceita. O soquete do Gateway recebe o Cabo Periférico de qualquer era. Já na outra ponta, o seu computador só recebe o cabo da era dele ou de uma mais antiga.

```scene
{"balloons": [{"detail": "A frente dele é do ComputerCraft, e atrás entra o cabo do seu computador.", "number": 1, "part": {"x": 15, "y": 0, "z": 15}, "text": "O Gateway de Rede"}, {"number": 2, "part": {"x": 15, "y": 0, "z": 16}, "text": "Um computador do ComputerCraft"}, {"number": 3, "part": {"x": 15, "y": 0, "z": 14}, "text": "O Cabo Periférico"}, {"number": 4, "part": {"x": 13, "y": 0, "z": 13}, "text": "O host"}], "blocks": [{"state": "jsc:personal_computer[facing=south]", "x": 13, "y": 0, "z": 13}, {"data": "{Wires:[{cable:\"jsc:vintage_peripheral_cable\"}],Links:[I;0,0,0,4144,0,0,0,0,0]}", "state": "jscore:cable", "x": 14, "y": 0, "z": 13}, {"data": "{Wires:[{cable:\"jsc:vintage_peripheral_cable\"}],Links:[I;0,0,0,24,0,0,0,0,0]}", "state": "jscore:cable", "x": 15, "y": 0, "z": 13}, {"data": "{Wires:[{cable:\"jsc:vintage_peripheral_cable\"}],Links:[I;0,0,0,2060,0,0,0,0,0]}", "state": "jscore:cable", "x": 15, "y": 0, "z": 14}, {"data": "{LinkedOwner:3573412843520L,LinkLength:3}", "state": "jsc:network_gateway[facing=south,lit=true]", "x": 15, "y": 0, "z": 15}, {"state": "computercraft:computer_normal[facing=north]", "x": 15, "y": 0, "z": 16}], "caption": "Um Gateway de Rede ligado por cabo a um Computador Pessoal, com um computador do ComputerCraft encostado na frente. O computador do ComputerCraft só aparece se o mod estiver instalado. Arraste para ver por trás.", "height": 120, "view": {"yaw": -75.0, "zoom": 1.3}}
```

> [!DEFINE] Rede cabeada
> Os cabos e os modems com fio que ligam os computadores do ComputerCraft uns aos outros e aos dispositivos em volta.

## Instalando

1. Coloque o Gateway com o seu computador atrás dele. Ele vira a frente para você.
2. Passe um Cabo Periférico da traseira dele até o seu computador, ou deixe os dois encostados.
3. Na frente, encoste um computador do ComputerCraft, um modem com fio ou um cabo de rede do ComputerCraft ([](jsc:computercraft_side)).
4. No seu computador, abra o Gerenciador de Gateway e escolha o que o ComputerCraft pode fazer ([](jsc:gateway_manager)).

Deu certo quando a luz do bloco acende e a tela dele mostra o nome do seu computador. Só preste atenção em uma coisa: um Gateway novo já vem deixando o ComputerCraft ver a rede e mexer nos itens, então, se você joga com mais gente, ajuste as permissões logo ([](jsc:gateway_permissions)).

## Ligando a um host

O computador em que o Gateway está ligado é o host dele. Existem dois jeitos de ligar, e a tela do Gateway diz qual está valendo.

Table: Como o Gateway se liga ao host

| Ligação | O que significa |
| --- | --- |
| Cabo Periférico | Um cabo vai da traseira do Gateway até o host, com no máximo 16 blocos. |
| adjacente | O Gateway está encostado no host, sem cabo. |

Com tudo ligado, a tela mostra o nome do Gateway, o host e a ligação, como "cabo, 5 blocos" ou "adjacente". Sem host, ela diz que ele não está conectado e pede para conectar o cabo na parte de trás. Embaixo fica o nome que o ComputerCraft usa para achar ele, depois de "Visto do CC como", e um lembrete de que ele é "Gerenciado no Gerenciador de Gateway".

> [!DEFINE] Host
> O computador em que um Gateway de Rede está ligado pela parte de trás.

## O buffer

Clique com o botão direito no Gateway para abrir o buffer dele: nove slots de item, com o título "BUFFER DE ITENS" e a dica "pull chega aqui, push sai".

É isso mesmo. Os itens que um programa do ComputerCraft puxa da rede (pull) caem no buffer, e os que ele manda para a rede (push) saem dali. Um pull só traz o que cabe no buffer, e o resto fica na rede. E se você quebrar o bloco, os itens do buffer caem no chão, então esvazie antes.

Os lados, o topo e a base também dão acesso ao buffer, então um funil ou uma tartaruga do ComputerCraft pode encher ou esvaziar ele por ali. A frente e a traseira são só para os cabos.

Todo o resto, como as permissões, se ajusta no computador host.

## O nome e a luz

Na primeira vez que é ligado, o Gateway ganha o nome gateway-1, o próximo ganha gateway-2, e assim por diante. Para trocar, use o Gerenciador de Gateway ou o comando gateway ([](jsc:gateway_manager)).

O nome que você digita é arrumado na hora: tudo vira minúscula, ficam só letras, números, sublinhados e hifens, e o que for diferente disso vira um hífen. Cabem no máximo 24 caracteres, e um nome vazio volta para o padrão.

A luz do bloco fica acesa enquanto ele está ligado a um host. Se você tem vários e não sabe qual é qual, o botão Identificar faz a luz piscar por 3 segundos.

## Como fazer

A receita é da Bancada de Eletrônica Vintage, e a de qualquer era mais nova também faz ([](jsc:electronics_workbench)). Só existe um Gateway de Rede, o mesmo bloco para todas as eras.

```recipes
type: jsc:vintage_electronics
making: jsc:network_gateway
```

## Se algo der errado

> [!PROBLEM] O Gateway não faz nada.
> Ou ele não está ligado a um host, ou o chunk do host não está carregado, ou o host desativou ele. Confira a ligação, mantenha o chunk do host carregado e ative o Gateway no host ([](jsc:disable_device)).

> [!PROBLEM] O lado do ComputerCraft não faz nada.
> O CC: Tweaked não está instalado. Sem ele, o bloco até se liga ao host e guarda itens, mas o outro lado nunca funciona.

> [!PROBLEM] A tela diz que ele não está conectado e pede para conectar o cabo na parte de trás.
> Ligue um Cabo Periférico na traseira dele e leve até o host, ou encoste o Gateway direto no host.

> [!PROBLEM] Um pull trouxe menos itens do que o programa pediu.
> A rede tinha menos, ou o buffer ficou sem espaço. Um funil embaixo do Gateway mantém o buffer vazio.

> [!PROBLEM] O nome novo é recusado com "outro gateway na mesma rede já se chama <nome>".
> Escolha outro. Dois Gateways na mesma rede do ComputerCraft não podem ter o mesmo nome.

> [!SEE] jsc:peripheral_cables, jsc:mainframes
