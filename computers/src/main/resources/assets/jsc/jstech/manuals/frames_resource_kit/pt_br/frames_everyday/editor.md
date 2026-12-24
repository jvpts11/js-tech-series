---
section: frames_everyday
order: 221
---
# O Editor

O Editor serve para escrever e mudar arquivos de texto. Ele vem em todo Frames, e um arquivo terminado em .txt já abre nele com dois cliques. Cada arquivo fica numa aba, e dá para ter até 8 abertos de uma vez. As linhas são numeradas, para você não se perder, e a barra de baixo diz em que linha e coluna o cursor está.

Ele é para texto, e não para programar: não tem cores para código nem compila nada. Para escrever em Sigma, use um editor feito para isso ([](jsc:sigma_editors)).

No alto ficam os botões Abrir, Salvar, Salvar Como, Imprimir, Localizar e Ir para, e cada um também tem a sua tecla.

## Teclas

Table: As teclas do Editor

| Tecla | O que faz |
| --- | --- |
| `Ctrl+S` | Salva o arquivo. Se ele ainda não tem nome, pergunta onde salvar e com que nome. |
| `Ctrl+O` | Abre um arquivo, pela janela de arquivos do sistema. |
| `Ctrl+P` | Imprime o arquivo numa impressora ligada ao computador. |
| `Ctrl+F` | Abre a barra de busca. |
| `Ctrl+G` | Abre a barra de busca para ir até uma linha. |
| `Ctrl+N` | Abre uma aba com um arquivo novo. |
| `Ctrl+W` | Fecha a aba atual. |
| `Ctrl+Tab` | Vai para a próxima aba. |
| `Ctrl+Z, Ctrl+Y` | Desfazem a última mudança, e refazem. |
| `Ctrl+X, Ctrl+C, Ctrl+V` | Recortam, copiam e colam. |
| `Ctrl+A` | Seleciona o texto inteiro. |
| `Ctrl e a roda do mouse` | Aumentam e diminuem as letras. |
| `Shift e a roda do mouse` | Deslizam o texto para os lados, para ler uma linha maior que a janela. |
| `Enter` | Com o cursor na barra de busca, faz o que ela oferece. |
| `Esc` | Com a barra de busca aberta, fecha ela e volta para o texto. |

## A barra de busca

O [[Ctrl]]+[[F]] abre a barra de busca, que tem Substituir, Próximo e Substituir tudo, e diz quantas vezes o texto aparece no arquivo. O [[Ctrl]]+[[G]] usa a mesma barra para ir até uma linha: aí ela mostra Ir para e Ir.

## Salvando e fechando

1. Apertar [[Ctrl]]+[[S]] para salvar com o nome que o arquivo já tem.
2. Se ele ainda não tem nome, uma janela de arquivos abre: escolha a pasta, digite o nome e salve ali. O Salvar Como abre a mesma janela para um arquivo que já tem nome, para guardar uma cópia com outro.
3. Olhar o título da janela: um asterisco antes do nome quer dizer que há mudanças que você não salvou.
4. Apertar [[Ctrl]]+[[W]] para fechar a aba. Se houver mudanças por salvar, a barra de baixo avisa: aperte [[Ctrl]]+[[W]] de novo para jogar elas fora.

> [!DEFINE] Aba
> Um arquivo aberto no Editor. Cabem até 8 abas de uma vez.

> [!DEFINE] Barra de busca
> A faixa em que você digita o que quer achar. É por ela também que você vai até uma linha.

## Se algo der errado

> [!PROBLEM] O Editor diz "Não é possível salvar um arquivo .dat".
> Um arquivo .dat é só para ler: dá para abrir, mas o Editor não consegue salvar ele ([](jsc:file_explorer)).

> [!PROBLEM] O Editor diz "Muito longo para salvar", com o tamanho e o limite em caracteres.
> Corte o texto, ou divida em dois arquivos. Num arquivo cabem até 32.767 caracteres.

> [!PROBLEM] O Editor diz "Caminho longo demais para salvar", com o tamanho e o limite em caracteres.
> Use um nome mais curto, ou menos pastas. Um caminho vai até 160 caracteres.

> [!PROBLEM] O Editor diz "Somente 8 arquivos por vez".
> Feche uma aba antes, com [[Ctrl]]+[[W]].

> [!PROBLEM] O Editor avisa que há alterações não salvas quando você fecha uma aba, e pede para fechar de novo.
> Salve com [[Ctrl]]+[[S]], ou feche a aba de novo para jogar as mudanças fora.

> [!PROBLEM] O Editor diz que um arquivo "é muito grande para abrir aqui".
> Ele não mexe no arquivo, então nada se perde.

> [!SEE] jsc:file_explorer, jsc:printers
