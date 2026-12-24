---
section: frd_first_parts
order: 773
---
# Uma página antes do almoço

É só isto:

```listing
@page "/"
<title>Ores and More</title>
<h1>Ores and More</h1>
<p>The network holds @Network.Stock().Count kinds of item.</p>
```

1. No Virtual Studio, abra Arquivo, Novo Projeto..., e escolha Aplicativo Web Blazar. Dê o nome de Ores.
2. Veja o que ele criou, na {{table}}.
3. Abra `Pages/Index.blz`, apague o que está lá e escreva a página do exemplo.
4. Aperte Compilar. A saída diz quantos componentes ele leu, e quanto da memória do servidor cada visita vai gastar.
5. No menu Projeto, abra Instalar como serviço... Escolha um servidor, dê ao serviço o nome ores, coloque para escutar na porta 80 e aperte Instalar.
6. Vá até outro computador, abra o navegador dele e digite o nome do servidor.

Table: O que tem na pasta

| Arquivo | O que é |
| --- | --- |
| `Pages/Index.blz` | A primeira página. As outras ficam ao lado dela. |
| `Site.sgs` | O que liga e desliga o site. Você não vai precisar mexer nele, até o dia em que alguém pedir. |

> [!DEFINE] Componente
> Um arquivo que termina em .blz: os textos e as caixas de uma página, em HTML, com Sigma# no meio.

Você acabou de colocar o estoque da sua rede em uma página. Olhe o código de novo: o `@page` diz o endereço, e o `@` antes de qualquer outra coisa quer dizer "calcule isto e escreva a resposta aqui". O Blazar é quase só isso. O resto é procurar a chave que você esqueceu de fechar.

Se a página precisa de um @ de verdade, como em um endereço, escreva normalmente, porque o Blazar reconhece um endereço quando vê um. Quando ele não reconhecer, escreva @@.

> [!PROBLEM] A compilação diz que o site não tem nenhuma página.
> Nenhum arquivo começa com uma linha `@page`. O endereço vai entre aspas e começa com uma barra.

> [!PROBLEM] A compilação diz que um bloco nunca é fechado.
> Conte as chaves. Tem uma a menos do que você acha.

> [!PROBLEM] O Instalar como serviço não lista nenhum servidor.
> Nenhum computador desta rede com Linux ou Frames está ligado. O seu também vale.

> [!SEE] jsc:blazar_sites, jsc:virtual_studio, jsc:sigma_first_program
