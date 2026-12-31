---
section: drawing_diagrams
order: 702
---
# Diagramas de automação

Um diagrama de automação diz quando a rede deve fazer alguma coisa, e o quê. Você desenha caixas ligadas por setas, e o Visual Paradox ([](jsc:visual_paradox)) escreve os jobs em IQL para você.

> [!DEFINE] Job
> Um comando que a rede roda sozinha, quando uma coisa acontece ou de tempos em tempos ([](jsc:iql_jobs)).

```drawing jsc:desktop 97 Cinco jobs num desenho só. O caminho verde é o que rodaria agora.
{"system":"jsc:frames_11","windows":[{"program":"jsc:visual_paradox","x":4,"y":3,"w":504,"h":311,"example":"night,try"}]}
```

## Do que ele precisa

Os jobs rodam numa rede cujo Mainframe tem um motor de IQL e o Motor de Automação ([](jsc:automation_engine)). Para desenhar, você não precisa de nenhum dos dois.

## Desenhar um job

1. Na primeira página, apertar Automação.
2. Apertar Quando e escolher no painel o que dá a partida.
3. Com essa caixa escolhida, apertar Se para fazer uma pergunta, ou Fazer para dizer o que é feito. A caixa nova já vem ligada à escolhida.
4. Escolher a caixa e preencher o painel.
5. Apertar Testar. O que rodaria agora, com o que a sua rede tem, acende em verde.
6. Apertar Enviar. Cada caixa no fim de um caminho vira um job.

A {{table}} mostra as caixas.

Table: As caixas de um diagrama de automação

| Caixa | O que ela pode dizer |
| --- | --- |
| Quando | O estoque de uma coisa cai abaixo de um número ou chega nele, é certa hora ou certo dia, algo acontece no mundo, ou de tempos em tempos. |
| Se | Há aquela quantidade de uma coisa ou mais, há menos, ou é certo dia. O sim sai pela direita e o não sai por baixo. |
| Fazer | Craftar, trazer de outra rede, ligar ou desligar um barramento ou uma linha de redstone, fazer backup, ou qualquer comando de IQL. |
| Avisar | Palavras que a rede diz no Messenger dela ([](jsc:messenger)). |

O painel mostra todos os jobs em que o desenho dá, se cada um rodaria agora, e o IQL dele. Salvar como IQL guarda tudo num arquivo, para rodar depois ou em outra rede.

O que acontece no mundo e o de tempos em tempos não podem esperar por uma pergunta, porque a rede não pergunta nada entre eles e o job. Ponha a pergunta em outro caminho.

## Se algo der errado

> [!PROBLEM] O pé da janela diz que falta algo numa forma.
> A caixa com a marca laranja tem um campo vazio. Escolha e preencha.

> [!PROBLEM] O pé da janela diz que nada leva até uma forma.
> Aperte Ligar, depois a caixa que vem antes, depois a própria caixa.

> [!PROBLEM] Ele diz que os jobs precisam do Motor de Automação.
> Instale o Motor de Automação no Mainframe ([](jsc:automation_engine)).

> [!SEE] jsc:visual_paradox, jsc:iql_jobs, jsc:automation_engine
