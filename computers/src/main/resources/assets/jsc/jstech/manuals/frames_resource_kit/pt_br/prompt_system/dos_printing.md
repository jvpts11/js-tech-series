---
section: prompt_system
order: 243
---
# Imprimindo pelo prompt

O print coloca arquivos de texto no papel em segundo plano, então o prompt continua livre enquanto eles são impressos. Ele vem no MC-DOS e em todo Frames. Você só precisa de uma impressora ligada ao computador, com papel na bandeja ([](jsc:printers)).

1. Digite print e o nome do arquivo, como print NOTES.TXT. Dá para colocar vários, separados por espaço.
2. Na primeira vez, ele diz "Parte residente do PRINT instalada". Depois mostra a fila: o arquivo que está sendo impresso e os que estão esperando.
3. Digite print sozinho para ver a fila de novo. Quando tudo já saiu, ele diz "A fila do PRINT está vazia".
4. Pegue as folhas na impressora.

Se o computador tem mais de uma impressora, o print usa a primeira. Para escolher a impressora, as cópias ou o papel, imprima por um programa, como o Bloco de Notas ([](jsc:printers)).

```command
id: jsc:command/mc_dos/print
```

## Se algo der errado

> [!PROBLEM] O print diz "Erros no dispositivo de listagem indicam que ele pode estar desligado. Verifique-o."
> Não tem nenhuma impressora ligada ao computador. Ligue uma e imprima de novo ([](jsc:printers)).

> [!PROBLEM] A fila não anda.
> A impressora está esperando papel ou tinta. Abra a janela dela para ver o que falta ([](jsc:printers)).

> [!PROBLEM] O print diz que o arquivo não foi encontrado.
> Ele está em outra pasta. Digite o caminho completo, ou vá até a pasta dele antes ([](jsc:paths_and_drives)).

> [!SEE] jsc:printers, jsc:working_with_files
