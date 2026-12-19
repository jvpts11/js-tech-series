---
section: dos_programs
order: 209
---
# O AutodeckCAD no MC-DOS

No MC-DOS, o AutodeckCAD toma a tela inteira, como os programas de desenho técnico da época ([](jsc:autodeckcad)). Digite `adk` e o nome do desenho no prompt; sem nome, ele abre `drawing.adk`, um desenho novo quando ainda não existe.

O desenho aparece em wireframe verde, com as linhas escondidas removidas. A linha de estado no topo diz em que camada você trabalha. O menu de tela desce pela direita, e a linha de comando fica embaixo, onde você digita tudo.

1. Digite `adk gatehouse.adk` e aperte [[Enter]].
2. Digite `USE stone_bricks` para desenhar com tijolos de pedra.
3. Faça um piso de nove blocos por sete (digite `FILL 0,0,0 8,0,6`), depois uma parede de quatro blocos de altura ao longo da borda (digite `WALL 0,0 8,0 4`).
4. Digite `BOM` para ver o que o desenho leva e o que falta na rede; responda `Y` para pedir o que falta.
5. Digite `SAVE` e aperte [[Esc]] para devolver o terminal.

As setas giram a vista, e [[Page Up]] e [[Page Down]] a aproximam. Um clique no menu de tela executa o item: BLOCKS troca o bloco com que você desenha, BOM mostra a lista de materiais, DISPLAY enquadra o desenho inteiro, DRAW começa um Fill, EDIT um Move, INQUIRY diz o tamanho do desenho, LAYER... passa à camada seguinte, PROJECT envia o desenho ao primeiro projetor do cabo, SETTINGS mostra as camadas de baixo como fantasmas, UCS: devolve a vista ao início, UTILITY lista os comandos e SAVE: grava.

```command
id: jsc:command/mc_dos/adk
```

## Se algo der errado

> [!PROBLEM] Esc não sai.
> O desenho tem alterações. Digite SAVE, ou aperte Esc de novo para sair sem gravar.

> [!PROBLEM] adk é um comando desconhecido.
> Instale o AutodeckCAD neste computador primeiro.

> [!SEE] jsc:autodeckcad
