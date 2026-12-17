---
section: peripherals
order: 79
icon: jsc:sun_ray
covers: [jsc:sun_ray, jsc:smart_card]
---
# O Sun Ray e o cartão inteligente

O Sun Ray 1 é uma unidade de mesa sem sistema próprio: mostra uma sessão que vive num servidor Solarix. Ligue-o à rede, e rode o Sun Ray Server Software num servidor Solarix dessa rede.

Ponha um cartão inteligente Payflex na unidade, e ela mostra a sessão desse cartão no servidor. Tire o cartão e a sessão espera lá; ponha o cartão em qualquer outra unidade da rede e a sessão aparece nela, como você a deixou. Um cartão é gravado com o seu número e o seu dono na primeira vez que entra numa unidade. Uma unidade sem nenhum servidor respondendo na sua rede diz isso.

> [!DEFINE] Sessão
> O que um cartão inteligente mostra no servidor: as suas janelas e programas, guardados no servidor qualquer que seja a unidade que os mostra.

No servidor, `utwho` lista as sessões e `utwho -c` cada unidade que falou com ele.

> [!DEFINE] Sun Ray Server Software
> O programa que um servidor Solarix roda para servir a sua área de trabalho às unidades Sun Ray da sua rede.

> [!DEFINE] Sun Ray Administration
> A janela do servidor com as suas unidades, cartões e sessões, onde você reinicia uma unidade ou encerra uma sessão.

## Se algo der errado

> [!PROBLEM] A unidade diz que nenhum servidor responde.
> Nenhum servidor Solarix da sua rede roda o Sun Ray Server Software: instale-o, ou ligue a unidade à rede desse servidor.

> [!SEE] jsc:peripherals
