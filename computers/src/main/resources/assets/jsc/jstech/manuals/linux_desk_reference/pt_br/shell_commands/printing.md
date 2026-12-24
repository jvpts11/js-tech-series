---
section: shell_commands
order: 257
---
# Imprimindo pelo terminal

Pelo terminal, o lp imprime um arquivo, e o lpstat mostra o que está esperando nas impressoras. Todo sistema Unix já vem com os dois. Você precisa de uma impressora ligada ao computador, com papel na bandeja ([](jsc:printers)).

1. Digite lpstat -p para ver as impressoras e o nome de cada uma.
2. Digite lp e o arquivo, como lp notes.txt. A resposta dá um número para o seu pedido: o id da requisição é laserjot-1 (1 arquivo).
3. Pegue a folha na impressora. Enquanto ela não sai, o lpstat mostra o pedido.

> [!DEFINE] Destino
> A impressora para onde vai um trabalho de impressão.

> [!DEFINE] Cópias
> Quantas vezes um trabalho imprime cada arquivo.

Se há mais de uma impressora, diga o destino com -d, como em lp -d deskjot notes.txt; sem ele, quem imprime é a impressora padrão do computador. O número de cópias vem com -n, de 1 a 99. O nome de uma impressora é o do modelo dela: epsilon, deskjot, fotosmart, laserjot ou ecotonk.

```command
id: jsc:command/linux/lp
```

```command
id: jsc:command/linux/lpstat
```

## Se algo der errado

> [!PROBLEM] O lp diz "nenhum destino padrão".
> Não há impressora ligada a este computador. Ligue uma com um Cabo Periférico, ou encoste ela no computador ([](jsc:printers)).

> [!PROBLEM] O lp diz que o destino não existe.
> Escreva o nome exatamente como o lpstat -p mostra.

> [!PROBLEM] O lp diz "nenhum arquivo para imprimir".
> Dê pelo menos um nome de arquivo depois do comando.

> [!PROBLEM] O pedido foi aceito, e não sai nada.
> A bandeja está vazia, ou as folhas prontas encheram a impressora. Clique nela com o botão direito com papel na mão, e tire as folhas pela janela dela.

> [!SEE] jsc:printers, jsc:file_commands
