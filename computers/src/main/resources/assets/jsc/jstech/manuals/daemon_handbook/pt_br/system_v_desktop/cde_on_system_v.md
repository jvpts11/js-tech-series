---
section: system_v_desktop
order: 353
---
# O CDE no System V

O CDE, o Common Desktop Environment, é a única área de trabalho que o UNIX System V tem. Com ele você ganha janelas, ícones e um painel no lugar do prompt puro, mas o computador precisa ser Legacy ou mais novo. Num computador Vintage, o System V fica só no prompt, e quem dá menus para você ali é o [PACE](jsc:pace).

O CDE é um programa, então ele é instalado pela mídia dele, um CD, que você encontra ou compra como as outras ([](jsc:programs)). Depois de instalado, é só reiniciar, que o computador já abre nele. Esta página ensina a colocar o CDE no System V. O resto dele, o painel, os menus e as ferramentas, está em [](jsc:cde).

A {{table}} resume o CDE no System V.

```table
{"caption": "O CDE no System V em resumo", "rows": [[{"words": "Era de hardware necessária"}, {"words": "Legacy ou mais nova"}], [{"words": "Espaço no disco"}, {"amount": 32, "unit": "MB"}], [{"words": "Memória enquanto roda, num computador Legacy"}, {"amount": 8, "unit": "MB"}], [{"words": "Mídia de instalação"}, {"words": "CD, lido por uma Unidade de CD ou por uma mais nova que leia CDs"}], [{"words": "Como instalar"}, {"words": "installpkg cde"}], [{"words": "Sistemas que rodam ele"}, {"words": "UNIX System V, Solarix, PK-UX, os BSD e Linux"}]]}
```

1. Coloque o CD do CDE numa unidade ligada ao computador.
2. Digite installpkg cde e aperte [[Enter]].
3. Espere a instalação terminar. A linha dela diz o nome do programa e a mídia, que é o CD.
4. Reinicie o computador com o comando reboot. Ele abre na área de trabalho.

Deu certo quando aparece um painel em relevo no meio da parte de baixo da tela, o Front Panel. No centro dele ficam os botões de quatro espaços de trabalho, chamados Um, Dois, Três e Quatro. O CDE traz os programas dele, como o Gerenciador de Arquivos, o Editor de Texto, o Terminal, a Calculadora, o Medidor de Desempenho, o Gerenciador de Estilos e o Visualizador de Ajuda. O prompt do System V fica no Terminal, com todos os comandos de antes.

```drawing jsc:desktop 97 O CDE numa máquina Legacy com o System V.
{"system":"jsc:unix","desktop":"jsc:cde","era":"legacy"}
```

## Se algo der errado

> [!PROBLEM] A instalação diz "CDE precisa de hardware Legacy ou mais novo. Este computador é Vintage."
> Use um computador Legacy ou mais novo. Num Vintage, o System V só roda no prompt.

> [!PROBLEM] A instalação diz "CDE precisa de 32 MB livres no disco. Há <n> MB."
> Libere espaço no disco, ou instale num disco maior.

> [!PROBLEM] O installpkg diz "nenhuma mídia de pacote em uma unidade".
> Coloque o CD do CDE numa Unidade de CD ligada ao computador e tente de novo. Uma Unidade de Disquete não lê ele.

> [!PROBLEM] O CDE está instalado, mas o computador continua no prompt.
> A área de trabalho só aparece depois de reiniciar. Digite reboot.

> [!SEE] jsc:cde, jsc:desktops, jsc:installpkg
