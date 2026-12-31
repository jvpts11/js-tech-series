---
section: the_internet
order: 158
icon: jsc:advanced_touch_monitor
---
# A aparência de um site

Uma página sem estilo aparece do jeito que o navegador mostra qualquer uma: textos, links azuis e caixas de borda fina. Com um estilo, é o seu site que escolhe as cores, os espaços, as colunas e as imagens. Aqui você aprende a escrever um para um site Blazar ([](jsc:blazar_sites)). Os sites prontos já vêm com o deles, e dá para abrir e mudar ([](jsc:websites)).

> [!DEFINE] Folha de estilo
> Um arquivo que termina em .css e diz como ficam as partes de uma página, uma regra depois da outra.

## A primeira folha de estilo

Todo Aplicativo Web Blazar novo já vem com uma, a Site.css. A página pede por ela com uma linha própria, perto do começo:

```listing
<link rel="stylesheet" href="/Site.css">
<div class="card">
<h1>Our stock</h1>
<p>Straight from the mine.</p>
</div>
```

E esta é uma folha para ela. Cada regra diz a quem serve e, entre as chaves, como a coisa fica:

```listing
body {
    margin: 0;
    background: #f5f5f7;
}
.card {
    background: white;
    border: 1px solid #e2e2e7;
    padding: 14px;
    width: 240px;
}
.card h1 {
    font-size: 20px;
    color: #0071e3;
}
```

As regras também podem ficar na própria página, entre `<style>` e `</style>`. E, para mudar uma coisa só, escreva nela mesma: `style="color: red"`.

No Virtual Studio, abra a Site.css pelo Gerenciador de Soluções. Cada linha que dá uma cor mostra uma amostra dela, e ao lado do código fica a prévia de uma das suas páginas, que muda enquanto você digita ([](jsc:virtual_studio)).

## A quem serve uma regra

Table: Com quem a regra fala

| Escrito assim | Quer dizer |
| --- | --- |
| `p` | Todos os parágrafos. Serve o nome de qualquer etiqueta: `h1`, `td`, `button`. |
| `.card` | Tudo o que tem `class="card"`. |
| `#top` | A coisa que tem `id="top"`. |
| `.card h1` | Um título em qualquer lugar dentro de um cartão. |
| `ul > li` | Um item que está direto dentro da lista. |
| `h1, h2` | Os dois. |
| `tr:nth-child(even)` | Uma linha sim, outra não, de uma tabela. Também existem `odd` e `first-child`. |

Se duas regras dizem coisas diferentes da mesma parte, vale a mais específica: um id ganha de uma class, e uma class ganha de uma etiqueta. Entre iguais, vale a que vem depois.

## O que uma regra pode dizer

Table: Cores, textos e caixas

| Linha | O que faz |
| --- | --- |
| `color: #0071e3` | A cor do texto. Pode ser um nome em inglês, como `orange`, ou `rgb(0, 113, 227)`. |
| `background: #ffffff` | A cor de fundo. |
| `background: linear-gradient(#5a7a3a, #3a5a22)` | Um degradê, de cima para baixo. Com `to right,` no começo, ele vai da esquerda para a direita. |
| `background: url(/stars.pix)` | Uma imagem de fundo, repetida. Com `background-size: cover`, uma só cobre a caixa inteira. |
| `border: 1px solid #cccccc` | Uma linha em volta. `border-top` e as outras desenham um lado só. |
| `padding: 8px 14px` | O espaço de dentro, em volta do conteúdo. |
| `margin: 0 auto` | O espaço de fora. Com `auto` dos dois lados, a caixa fica no meio. |
| `width: 50%`, `max-width: 900px` | A largura, já contando a borda e o espaço de dentro. |
| `height: 40px`, `min-height: 40px` | A altura. |
| `font-size: 14px`, `font-weight: bold` | O tamanho e o peso da letra. O tamanho normal é `16px`. |
| `text-align: center` | Onde o texto fica na linha. |
| `text-decoration: none` | Tira o risco de baixo de um link. |
| `text-shadow: 1px 1px #333333` | Uma sombra embaixo das letras. |
| `display: none` | Esconde. |

As caixas ficam uma embaixo da outra. Estas linhas põem uma ao lado da outra:

Table: Coisas lado a lado

| Linha | O que faz |
| --- | --- |
| `display: flex` | Coloca em fila o que está dentro. |
| `flex: 1` | Em uma coisa da fila: ela pega uma parte do espaço que sobra. |
| `gap: 10px` | O espaço entre elas. |
| `flex-wrap: wrap` | Continua em outra fila, embaixo, quando o espaço acaba. |
| `justify-content: space-between` | Onde elas ficam ao longo da fila. Também existem `center` e `flex-end`. |
| `align-items: center` | Onde elas ficam na altura da fila. |
| `display: grid` e `grid-template-columns: repeat(3, 1fr)` | Três colunas da mesma largura. |
| `display: inline-block` | Uma caixinha que fica no meio de uma linha de texto. |

Em uma janela da largura da área de trabalho cabem uns mil desses pixels. Em um celular, uns trezentos. Por isso, prefira filas que continuam embaixo a larguras fixas.

## Imagens

O endereço de uma imagem diz de onde ela vem:

Table: De onde vem uma imagem

| Endereço | A imagem |
| --- | --- |
| `item:minecraft:diamond` | Um item, como aparece no inventário. |
| `block:minecraft:bricks` | A face de um bloco. |
| `/logo.pix` | Um arquivo de imagem do seu site. |

Desenhe um arquivo .pix no Paint e salve na pasta do projeto. No Virtual Studio, coloque ele no projeto com Adicionar item existente. O site entrega as folhas de estilo e as imagens só pelo nome, então dois arquivos do mesmo site não podem ter nomes iguais.

## O que cada navegador conhece

Os navegadores foram aprendendo aos poucos, e cada um mostra o que se sabia na época dele. A sua página continua legível em todos.

Table: Navegadores e estilo

| Navegador | O que ele mostra |
| --- | --- |
| Mosaik | Textos, imagens, tamanhos e o lugar das coisas. Nenhuma cor, e nenhuma folha de estilo. |
| Netscope Navigator, Internet Expedition | Também as cores das etiquetas antigas, tabelas coloridas e uma imagem repetida no fundo da página. Nenhuma folha de estilo. |
| Fireferret, Chromo, Safaro, Ledge e os celulares | Tudo o que está nesta página. |

Para dar cor a uma página nos dois mais antigos, escreva nas próprias etiquetas, como se fazia. A Página Pessoal do Steve, o Portal do Overworld e o Fórum dos Mineradores são feitos assim:

Table: Cor nas etiquetas

| Escrito assim | O que faz |
| --- | --- |
| `<body bgcolor="#000018" background="stars.pix" text="#ffffff" link="#50c0ff">` | A cor da página, a imagem de fundo, o texto e os links. |
| `<font color="#ff5050" size="5">` | A cor e o tamanho do texto de dentro, até o `</font>`. Os tamanhos vão de 1 a 7, e o normal é 3. |
| `<center>` | Coloca no meio o que está dentro, até o `</center>`. |
| `<table width="100%" border="1" cellpadding="4">` | A largura da tabela, as linhas e o espaço dentro das células. |
| `<td bgcolor="#eef2fa" width="120" align="right">` | A cor de uma célula, a largura e o lugar do texto. |
| `<hr src="rainbow.pix">`, `<ul src="item:minecraft:redstone">` | Uma linha desenhada com uma imagem, e uma lista em que a marca é uma imagem. |

## Se algo der errado

> [!PROBLEM] A página aparece sem estilo nenhum.
> Confira a linha do `<link>` e se a Site.css está no projeto, e compile o site de novo. No Mosaik, no Netscope e no Internet Expedition é assim mesmo: eles não leem folha de estilo.

> [!PROBLEM] Uma das regras não faz nada.
> Procure um `;` faltando na linha de cima, ou uma chave que nunca fecha. O navegador pula a linha que não conhece e lê o resto.

> [!PROBLEM] No lugar da imagem aparece uma caixa vazia com um texto.
> O endereço está errado, ou o arquivo não está no projeto. O texto é o que você escreveu no `alt`.

> [!PROBLEM] A compilação diz que outro arquivo do site já tem aquele nome.
> O site entrega os arquivos só pelo nome. Mude o nome de um dos dois.

> [!PROBLEM] Coloquei um site pronto no ar faz tempo, e ele continua sem graça.
> Rode o Setup dele de novo na mesma pasta. Ele grava o site outra vez, já com o visual, e guarda o que os visitantes escreveram.

> [!SEE] jsc:blazar_sites, jsc:websites, jsc:browsers, jsc:virtual_studio
