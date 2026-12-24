---
section: quince_desktop_section
order: 359
---
# Quando um sistema da Quince dá pane

Quando um sistema da Quince dá pane, ele para na tela dele e fica ali até você reiniciar. Aperte Reiniciar na bomba, ou qualquer tecla, e o computador recomeça pelo autoteste. O que estava rodando se perde.

Os sistemas clássicos mostram a bomba: uma caixa com o desenho de uma bomba, a frase "Desculpe, ocorreu um erro de sistema." e o número do erro embaixo. O Quince OS 9 também diz qual programa estava rodando. Os sistemas mais novos mostram uma tela cinza que pede para você reiniciar, em inglês, francês, alemão e espanhol.

> [!DEFINE] Bomba
> A caixa que aparece quando um sistema clássico dá pane, com o número do erro.

```drawing jsc:crash 97 A bomba do Quince OS 9, depois que um programa ficou sem memória.
{"system":"jsc:quince_os_9","cause":"memory"}
```

Table: Os números da bomba

| Número | O que deu errado |
| --- | --- |
| `25` | A memória acabou. |
| `02` | Uma peça foi retirada com um programa usando ela. |
| `01` | Qualquer outra coisa. |

```drawing jsc:crash 97 A tela do Quince OS X pedindo para reiniciar, em quatro idiomas.
{"system":"jsc:quince_os_x","cause":"memory"}
```

Para não acontecer de novo, olhe o número. Se for 25, feche um programa antes de abrir outro, ou coloque mais memória ([](jsc:quince_memory)). Se for 02, devolva a peça, e desligue o computador antes de tirar uma.

> [!SEE] jsc:quince_memory
