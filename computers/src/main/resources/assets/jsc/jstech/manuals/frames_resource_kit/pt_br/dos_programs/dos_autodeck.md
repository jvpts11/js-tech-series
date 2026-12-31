---
section: dos_programs
order: 209
---
# O AutodeckCAD no MC-DOS

O AutodeckCAD é o programa de projeto da Autodeck: nele você desenha uma construção bloco por bloco, vê quanto material ela leva e manda o desenho para um Projetor de Estruturas, para construir por cima. No MC-DOS ele toma a tela inteira, como os programas de projeto da época. Tudo o que ele faz está na página dele ([](jsc:autodeckcad)), e aqui fica só o que é próprio da tela do MC-DOS.

Ele não vem com o sistema. Vem em disquete, que aparece nas construções abandonadas da era Vintage ([](jsc:abandoned_buildings)) ou se compra de um Programador ([](jsc:computer_villagers)), e se instala com `install adk`. Ele exige dois núcleos de processador, então no hardware Vintage o lugar dele é um Computador Workstation com os dois processadores colocados ([](jsc:workstation_computers)).

Para abrir, digite `adk` e o nome do desenho no prompt. Sem nome, ele abre o `drawing.adk`, que começa vazio se ainda não existir.

O desenho aparece só em linhas verdes, sem as que ficariam escondidas atrás dos blocos. No alto, a linha de estado diz em que camada você está. O menu fica na direita, e embaixo está a linha de comando, onde tudo é digitado. Um primeiro desenho fica assim:

1. Digitar `adk gatehouse.adk` e apertar [[Enter]].
2. Digitar `USE stone_bricks` para desenhar com tijolos de pedra.
3. Fazer um piso de nove blocos por sete (digite `FILL 0,0,0 8,0,6`) e uma parede de quatro blocos de altura na beirada dele (digite `WALL 0,0 8,0 4`).
4. Digitar `BOM` para ver quanto material o desenho leva e o que falta na rede. Responda `Y` para pedir o que falta.
5. Digitar `SAVE` e apertar [[Esc]] para voltar ao prompt.

As setas giram a vista, e [[Page Up]] e [[Page Down]] aproximam e afastam. Um clique num item do menu da direita faz o que a {{table}} mostra.

Table: O menu da direita

| Item | O que faz |
| --- | --- |
| BLOCOS | Troca o bloco com que você desenha pelo próximo do seu inventário. |
| BOM e PLOTAR | Mostram a lista de materiais. |
| EXIBIR | Enquadra o desenho inteiro. |
| DESENHAR | Começa um FILL, que pede os dois cantos. |
| EDITAR | Começa um SELECT, que pede dois cantos. Com blocos já selecionados, começa um MOVE. |
| CONSULTA | Diz quantos blocos o desenho tem, e o tamanho dele. |
| CAMADA... | Passa para a camada de cima. Depois da última, volta para a primeira. |
| PROJETAR | Manda o desenho para o primeiro Projetor de Estruturas do cabo. |
| AJUSTES | Mostra como fantasmas as camadas abaixo da sua. |
| UCS: | Devolve a vista ao jeito em que ela abriu. |
| UTILIDADES | Lista os comandos. |
| SALVAR: | Salva o desenho. |

```command
id: jsc:command/mc_dos/adk
```

## Se algo der errado

> [!PROBLEM] O Esc não sai, e a tela diz "O desenho tem alterações: salve com SAVE, ou aperte Esc de novo para sair".
> Digite SAVE, ou aperte Esc de novo para sair sem salvar.

> [!PROBLEM] O prompt responde "Comando ou nome de arquivo inválido" ao adk.
> O AutodeckCAD não está instalado neste computador. Instale primeiro ([](jsc:programs)).

> [!PROBLEM] Um comando que move, copia ou gira blocos responde "Nenhum bloco selecionado: use SELECT, ou clique neles com Shift".
> Esses comandos mexem nos blocos selecionados. Digite `SELECT 0,0,0 8,3,6` para selecionar os blocos entre dois cantos, `SELECT ALL` para o desenho inteiro, ou `SELECT NONE` para soltar todos. Depois é só repetir o comando.

> [!SEE] jsc:autodeckcad
