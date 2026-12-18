---
section: the_internet
order: 154
icon: jsc:cd_rom
---
# Sites prontos

Um site pronto vem em mídia de instalação, como um programa. Você acha o disco ou o pendrive dele em construções abandonadas da sua era; nenhuma receita o faz. A dica dele diz Site, e manda rodar o Setup num servidor. Cada um é um site Blazar ([](jsc:blazar_sites)) cujas páginas você pode mudar depois.

Table: Os sites prontos

| Site | O que é |
| --- | --- |
| Diário de Mineração | Um blog: posts, comentários e arquivos. |
| Fórum dos Mineradores | Um fórum: fóruns, tópicos e membros. |
| Página Pessoal do Steve | Uma página pessoal dos anos 1990: figuras animadas, um contador de visitas, um livro de visitas. |
| Página Inicial do Espelho | O que os Mirror Servers da rede servem e quão cheios estão, lido ao vivo. |
| Portal de Ores | Um portal: notícias, tempo, links e uma caixa de busca. |
| Status da Fábrica | Um painel das máquinas e Operations da rede, lido ao vivo. |
| Ores Supply | Uma loja com o estoque da rede, lido ao vivo. |
| OresWiki | Uma wiki: páginas, o histórico delas e uma página de discussão. |

> [!DEFINE] Diário de Mineração
> O blog pronto, com posts, comentários e arquivos.

> [!DEFINE] Fórum dos Mineradores
> O fórum pronto, com fóruns, tópicos e membros.

> [!DEFINE] Página Pessoal do Steve
> A página pessoal pronta, com as figuras animadas, o contador de visitas e o livro de visitas.

> [!DEFINE] Página Inicial do Espelho
> A página pronta que mostra os Mirror Servers da rede, os repositórios deles e quão cheio cada um está.

> [!DEFINE] Portal de Ores
> O portal pronto, com notícias, tempo, links e uma caixa de busca.

> [!DEFINE] Status da Fábrica
> O painel pronto das máquinas e Operations da rede.

> [!DEFINE] Ores Supply
> A loja pronta, que lista o estoque da rede.

> [!DEFINE] OresWiki
> A wiki pronta, com páginas, histórico e uma página de discussão.

## Instalando um site

O Setup põe um site num servidor Linux ou Frames, que mantêm serviços. Instale o programa do site a partir da mídia dele no servidor, como qualquer programa ([](jsc:programs)), e abra-o lá:

1. Confira o endereço. É o nome do servidor na rede, a menos que o DNS da rede dê ao site um nome próprio (Network Manager, Endereçamento, DNS).
2. Defina a porta: 80 para http.
3. Escolha a pasta em que os arquivos dele vão.
4. Deixe Rodar como serviço marcado para o site iniciar com o servidor e voltar se cair. Desmarque, e ele roda até o servidor parar.
5. Marque Colocar o conteúdo de exemplo para começar com as páginas de exemplo, ou desmarque para começar com páginas vazias para preencher. A loja e o painel leem a rede, então não têm exemplo.
6. Aperte Instalar. O Setup grava os arquivos do site, compila-os e inicia o site na hora.

A última página diz onde o site responde e o abre no navegador do servidor. Para mudar o site, edite os arquivos dele num editor de texto, ou abra a pasta dele como projeto Blazar no Virtual Studio.

## Se algo der errado

> [!PROBLEM] O Setup diz que põe um site num servidor Linux ou Frames.
> Este computador não roda nenhum dos dois. Instale o site num servidor com Linux ou Frames.

> [!PROBLEM] O Setup parou.
> A última página dele lista o que fez e o que falhou: uma pasta que não serve, um disco sem espaço, ou um site que não compilou.

> [!PROBLEM] O site para quando o servidor reinicia.
> Ele foi instalado sem Rodar como serviço. Inicie-o de novo pelos serviços do servidor, ou instale de novo com a caixa marcada.

> [!SEE] jsc:browsers, jsc:blazar_sites, jsc:services
