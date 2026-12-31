---
section: the_internet
order: 156
icon: minecraft:writable_book
---
# O que uma página do Blazar pode fazer

Cada parte daqui acrescenta uma coisa ao site, com uma página pequena que mostra aquilo funcionando. Para testar uma, crie um arquivo na pasta Pages do projeto com Adicionar Novo Item, digite a página, compile e abra o endereço dela. Se você ainda não tem um site, comece por [](jsc:blazar_sites).

## Escrever um valor

O `@` escreve o valor do que vem depois dele. Coloque entre parênteses quando for uma conta, ou quando vierem letras logo em seguida:

```listing
@page "/values"
<p>Items: @Network.Used</p>
<p>Room left:
@(Network.Capacity
  - Network.Used)</p>
<p>Write to steve@@mine</p>
```

`@@` escreve um `@` comum.

## Passar por uma lista

```listing
@page "/machines"
<ul>
@foreach (RemoteComputer pc
  in Network.Computers()) {
<li>@pc.Name, @pc.Os</li>
}
</ul>
```

A primeira palavra dentro dos parênteses é o tipo de coisa que tem na lista. Escreva ela por extenso, como aqui. O `var` também funciona, mas aí um botão dentro da lista não tem como saber em que linha está.

## Mostrar algo só às vezes

```listing
@page "/coal"
@if (Coal() < 64) {
<p>We need coal!</p>
} else {
<p>Coal: @Coal()</p>
}
@code {
  long Coal() {
    return Network
      .Total("coal");
  }
}
```

O `@code` guarda o Sigma# da própria página: os valores dela e o que ela sabe fazer. Ele não escreve nada na página sozinho, e pode ficar em qualquer lugar do arquivo.

## Um botão

```listing
@page "/count"
<p>Pressed @times times.</p>
<button @onclick="Press">
Press me</button>
@code {
  int times = 0;
  void Press() {
    times++;
  }
}
```

O `@onclick` diz o que roda quando o botão é apertado. O clique vai para o servidor, o servidor roda o `Press`, e a página volta com o número novo. Nada roda no navegador, e por isso funciona até no mais antigo deles.

Para dizer ao método em que linha o botão está, escreva a chamada inteira: `@onclick="() => Take(row.Item)"`.

## Um campo para digitar

```listing
@page "/hello"
<p>Your name:
<input @bind="name"></p>
<button @onclick="Greet">
Say hello</button>
<p>@said</p>
@code {
  string name = "";
  string said = "";
  void Greet() {
    said = "Hello, "
      + name + "!";
  }
}
```

O `@bind` amarra o campo ao `name`. Quando o método do botão roda, o que foi digitado já está lá. Se você amarrar a um `int`, chega um número, ou 0 quando o que digitaram não é número.

## Mais páginas, e links

Cada arquivo com uma linha `@page` é uma página com aquele endereço, e um link comum leva o visitante até ela: `<a href="/coal">Coal</a>`.

Uma página só pode atender muitos endereços. O que vem depois do `?` é lido com `Param`:

```listing
@page "/item"
<h1>@Param("name")</h1>
<p>We hold
@Network.Total(
  Param("name"))</p>
```

Abra `/item?name=Diamond` e ela fala de diamantes. O `Param` devolve um texto vazio quando o endereço não diz nada.

## Um pedaço usado em várias páginas

Um menu ou um cartão que você quer em todas as páginas fica em um arquivo sem `@page`, como o `Pages/Menu.blz`:

```listing
<div class="bar">
<a href="/">Home</a>
<b>@Here</b>
</div>
@code {
  public string Here = "";
}
```

Qualquer página coloca ele pelo nome do arquivo, e preenche os valores `public` dele: `<Menu Here="Coal" />`. Um valor calculado vai com `@`: `<Menu Here="@Title()" />`.

> [!DEFINE] Componente
> Um arquivo .blz, seja uma página inteira ou um pedaço que outras páginas usam.

## Algo para fazer antes de a página aparecer

O `OnInitialized` roda uma vez para cada visitante, antes de a página ser desenhada pela primeira vez. É o lugar de ler uma lista ou contar uma visita:

```listing
@page "/hits"
<p>You are visitor
number @mine.</p>
@code {
  static int all = 0;
  int mine = 0;
  public override void
    OnInitialized() {
    all++;
    mine = all;
  }
}
```

## Quem lembra de quê

Table: Quanto tempo um valor dura

| Escrito | De quem é | Até |
| --- | --- | --- |
| `int mine` | De um visitante, naquela página | Um minuto depois de ele sair |
| `static int all` | De todos os visitantes, o mesmo | O site parar |
| Um arquivo, com `File.Write` | De quem ler | Você apagar |

Então um nome que está sendo digitado é um valor comum, as visitas de hoje são `static`, e um livro de visitas vai em um arquivo ([](jsc:blazar_examples)).

> [!DEFINE] Sessão
> O que o servidor lembra de um navegador: os valores das páginas que ele abriu. Ela é liberada um minuto depois do último pedido dele.

Em um site você nunca precisa devolver memória, como faz com dispose nos outros programas em Sigma# ([](jsc:sigma_dispose)): o Blazar libera o que a página criou assim que ela é enviada.

## Sigma# em um arquivo separado

Quando o `@code` crescer, leve ele para um arquivo Sigma# do projeto, como `Shop.sgs`. Todas as páginas usam as classes dele com uma linha no topo: `@using OurStock`, que é o nome do projeto ([](jsc:sigma_first_program)).

## Se algo der errado

> [!PROBLEM] A compilação diz que um clique dentro de um @foreach não consegue guardar a linha.
> O laço usa `var`. Escreva o tipo da coisa, como em `StockInfo row`.

> [!PROBLEM] A compilação diz que o @bind precisa do nome de um campo.
> O `@bind` só aceita um nome declarado no `@code`, sem parênteses, sem ponto e sem conta.

> [!PROBLEM] A compilação diz que outro componente tem esse nome.
> O nome do componente é o do arquivo, e dois arquivos têm o mesmo, talvez em pastas diferentes. Mude o nome de um.

> [!PROBLEM] O que o visitante digitou sumiu.
> Ele ficou fora por mais de um minuto, e a sessão dele foi liberada. Guarde o que importa em um valor `static` ou em um arquivo.

> [!PROBLEM] O navegador diz 500 Internal Server Error.
> A página parou no meio, por falta de um item em uma lista ou de um arquivo, por exemplo. A saída do site diz em que linha ([](jsc:blazar_server)).

> [!SEE] jsc:blazar_sites, jsc:blazar_examples, jsc:sigma_first_program, jsc:styling_a_site
