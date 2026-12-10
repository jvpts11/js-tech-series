---
section: quince_desktop_section
order: 359
---
# Quando um sistema da Quince entra em pane

Um sistema da Quince que entra em pane para na sua tela e fica nela até você reiniciar o computador. Aperte Reiniciar na bomba, ou qualquer tecla; o computador então recomeça pelo autoteste. O que estava rodando se perde.

Os sistemas clássicos mostram a bomba: uma caixa com uma bomba e as palavras "Sorry, a system error occurred.", com o número do erro embaixo. O Quince OS 9 também diz o nome do programa que estava rodando. Os sistemas mais novos mostram uma página cinza que pede para reiniciar, em inglês, francês, alemão e espanhol.

> [!DEFINE] Bomba
> A caixa em que os sistemas clássicos entram em pane, com o número do erro.

```drawing jsc:crash 97 A bomba do Quince OS 9, depois que um programa ficou sem memória.
{"system":"jsc:quince_os_9","cause":"memory"}
```

Table: Os números da bomba

| Número | O que deu errado |
| --- | --- |
| `25` | A memória acabou. |
| `02` | Uma peça foi tirada de baixo de um programa rodando. |
| `01` | Qualquer outra coisa. |

```drawing jsc:crash 97 A página do Quince OS X que pede para reiniciar, em quatro línguas.
{"system":"jsc:quince_os_x","cause":"memory"}
```

> [!SEE] jsc:quince_memory
