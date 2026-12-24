---
section: frd_answers_parts
order: 775
---
# Botões e campos

Uma página que só fala é um cartaz. Esta aqui escuta:

```listing
@page "/"
@using Ores
<h1>Ores and More</h1>
<p>Your name: <input @bind="name"></p>
<p>Bags of coal: <input @bind="bags"></p>
<button @onclick="Order">
    Order</button>
<p>@said</p>
@code {
    string name = "";
    int bags = 1;
    string said = "";
    void Order() {
        if (name == "" || bags < 1) {
            said = "A name and a number, please.";
            return;
        }
        Orders.Keep(name + ": " + bags);
        said = "Thank you, " + name + ".";
    }
}
```

É no `@code` que a página guarda as coisas dela, em Sigma#. O `@bind` amarra um campo a uma delas, então o que a visita digitou já está em `name` quando o `Order` roda. E o `@onclick` diz o que um botão faz. Depois a página se escreve de novo, com o que mudou.

Nada disso acontece no navegador. O clique manda a página de volta para o servidor, o servidor roda o seu método, e volta uma página nova. É assim desde antes de existir outro jeito, e funciona até em navegador com idade para votar.

> [!DEFINE] Sessão
> O que o servidor lembra de um navegador: os campos da sua página, preenchidos para aquela visita. Um minuto depois que ela vai embora, ele esquece.

Então `name` é o nome desta visita, e a próxima vai ter o próprio campo. É o que você quer em um formulário, e é exatamente o que você não quer na lista de pedidos.

> [!PROBLEM] O número que a visita digitou chega como 0.
> Ela digitou uma palavra. Confira antes de acreditar, como o exemplo faz.

> [!PROBLEM] O que a visita digitou sumiu.
> Ela ficou fora por mais de um minuto, e o servidor esqueceu dela. Não foi nada pessoal.

> [!SEE] jsc:blazar_sites, jsc:sigma_first_program
