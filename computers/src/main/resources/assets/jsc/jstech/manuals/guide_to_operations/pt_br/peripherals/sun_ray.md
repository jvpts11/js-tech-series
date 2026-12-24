---
section: peripherals
order: 79
icon: jsc:sun_ray
covers: [jsc:sun_ray, jsc:smart_card]
---
# O Sun Ray e o cartão inteligente

O Sun Ray 1 é uma tela de mesa que não tem sistema próprio: ela só mostra uma sessão que está rodando num servidor Solarix. A graça é que um servidor só atende a mesa de vários jogadores. Cada Sun Ray é uma tela, e cada jogador leva o trabalho dele num cartão inteligente. Ele não precisa de energia nem de monitor.

Para isso você precisa de uma rede ([](jsc:first_network)), de um computador ligado nessa rede com o Solarix 8 ou mais novo ([](jsc:solarix_editions)), e do Sun Ray Server Software instalado nesse computador, como qualquer programa ([](jsc:programs)). Com isso pronto, você deve:

1. Colocar o Sun Ray e levar um cabo de dados dessa rede até a parte de trás dele, onde fica a entrada.
2. Clicar nele com um Cartão Inteligente Payflex na mão. O cartão entra, e a luz passa de âmbar para verde.
3. Clicar de novo para sentar na sessão do cartão.
4. Agachar e clicar com a mão vazia quando quiser o cartão de volta.

Quando você tira o cartão, a sessão fica esperando no servidor. Coloque ele em qualquer outro Sun Ray da rede e a sessão aparece lá, do jeito que você deixou. Ela só acaba quando o servidor reinicia. Na primeira vez que um cartão entra num Sun Ray, ele ganha um número e o nome do dono. E um Sun Ray sem cartão pede um: "Insira o seu cartão".

> [!DEFINE] Sessão
> O que um cartão inteligente mostra: as janelas e os programas dele, que ficam no servidor, não importa em qual Sun Ray apareçam.

No servidor, o comando `utwho` lista as sessões, e `utwho -c` lista cada Sun Ray que já falou com ele, até 32. A Administração do Sun Ray mostra a mesma coisa numa janela.

> [!DEFINE] Sun Ray Server Software
> O programa que um servidor Solarix roda para mostrar a área de trabalho dele nos Sun Rays da rede.

> [!DEFINE] Administração do Sun Ray
> A janela do servidor com os Sun Rays, os cartões e as sessões, em que você reinicia um Sun Ray ou encerra uma sessão.

## Como fazer

O Sun Ray e o cartão são montados na Bancada de Eletrônica Legacy, ou na de uma era mais nova ([](jsc:electronics_workbench)).

```recipes
type: jsc:legacy_electronics
making: jsc:sun_ray
```

```recipes
type: jsc:legacy_electronics
making: jsc:smart_card
```

## Se algo der errado

> [!PROBLEM] O Sun Ray diz que nenhum servidor responde.
> Nenhum computador Solarix ligado nessa rede tem o Sun Ray Server Software. Instale o programa, ligue o computador, ou leve o cabo do Sun Ray até a rede dele.

> [!PROBLEM] O Sun Ray só diz "Insira o seu cartão".
> Ele está sem cartão inteligente. Clique nele com um na mão.

> [!SEE] jsc:peripherals, jsc:solarix_editions
