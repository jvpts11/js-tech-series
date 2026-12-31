---
section: the_internet
order: 154
icon: jsc:cd_rom
---
# Sites prontos

Um site pronto é um site inteiro em um disco: você roda a instalação dele em um servidor, e em um minuto os navegadores da rede já abrem. É o jeito mais rápido de ter alguma coisa para navegar ([](jsc:browsers)). Todos são sites Blazar, e você pode mudar as páginas deles depois ([](jsc:blazar_sites)).

Os discos e pen drives estão nas construções abandonadas da era de cada um: escritórios de software, startups, estúdios de jogos, bibliotecas e esconderijos de hacker ([](jsc:abandoned_buildings)). Às vezes um Programador também vende um ([](jsc:computer_villagers)), mas não existe receita para eles. A dica do item mostra Site, e manda rodar o Setup em um servidor.

Table: Os sites prontos

| Site | Era | O que é |
| --- | --- | --- |
| Página Pessoal do Steve | Vintage | Uma página pessoal dos anos 1990: céu estrelado no fundo, contador de visitas e livro de visitas. |
| Portal do Overworld | Legacy | Um portal: notícias, o tempo, o estoque da rede, uma enquete e uma caixa de busca. |
| Fórum dos Mineradores | Legacy | Um fórum, com tópicos e membros. |
| Diário de Mineração | Transition | Um blog: posts, comentários e arquivos por mês. |
| BlockWiki | Transition | Uma wiki: páginas, o histórico delas e uma página de discussão. |
| Overworld Supply | Standard | Uma loja com o estoque da rede, lido ao vivo. Cada pedido é uma Operação que traz os itens para o computador do próprio site. |
| Status da Fábrica | Standard | Um painel das máquinas e das Operações da rede, lido ao vivo. |
| Página Inicial do Mirror | Standard | O que o Mirror Server do mesmo computador serve, lido ao vivo ([](jsc:mirror_servers)). |
| TOP500 | Standard | Os supercomputadores do servidor de Minecraft, na ordem do LINPACK, lidos ao vivo ([](jsc:top500)). |

Cada um tem a cara dos sites da época dele, e fica melhor nos navegadores daquela época em diante. Os três primeiros não precisam de folha de estilo, então o Netscope e o Internet Expedition mostram tudo. Os outros ficam completos do Fireferret em diante, e um navegador mais velho mostra os textos, as imagens e os links ([](jsc:styling_a_site)).

> [!DEFINE] Diário de Mineração
> O blog pronto, com posts, comentários e arquivos.

> [!DEFINE] Fórum dos Mineradores
> O fórum pronto, com tópicos e membros.

> [!DEFINE] Página Pessoal do Steve
> A página pessoal pronta, com o céu estrelado, o contador e o livro de visitas.

> [!DEFINE] Página Inicial do Mirror
> A página pronta que mostra o que o Mirror Server do mesmo computador tem.

> [!DEFINE] Portal do Overworld
> O portal pronto, com notícias, o tempo, links e uma caixa de busca.

> [!DEFINE] Status da Fábrica
> O painel pronto das máquinas e das Operações da rede.

> [!DEFINE] Overworld Supply
> A loja pronta, que mostra o estoque da rede.

> [!DEFINE] BlockWiki
> A wiki pronta, com páginas, histórico e uma página de discussão.

## Como colocar um site no ar

O Setup coloca o site em um computador com Linux ou Frames, que são os que têm serviços. Um servidor de rack é o melhor, porque fica sempre ligado, mas qualquer um serve, e ele não precisa ser da mesma era do site. Instale o programa do site nesse computador pela mídia, como qualquer outro ([](jsc:programs)), e abra ele ali mesmo:

1. Confira o endereço. É o nome do servidor na rede, a não ser que o DNS da rede dê ao site um nome só dele ([](jsc:names_and_domains)).
2. Defina a porta: 80 para http.
3. Escolha a pasta em que os arquivos vão ficar.
4. Deixe marcado Rodar como serviço, para o site iniciar junto com o servidor e voltar sozinho se cair. Se você desmarcar, ele só roda até o servidor desligar.
5. Marque Colocar o conteúdo de exemplo para começar com as páginas de amostra, ou desmarque para começar com páginas vazias. Os quatro sites que leem as páginas ao vivo não têm amostra.
6. Aperte Instalar. O Setup grava os arquivos, compila e já liga o site.

A última página diz em que endereço o site responde, e abre ele no navegador do servidor. Qualquer outro computador da rede abre pelo mesmo endereço. Para mudar o site, edite os arquivos em um editor de texto, ou abra a pasta no Virtual Studio como um projeto Blazar.

O que os visitantes escrevem na Página Pessoal do Steve, no Fórum dos Mineradores, no Diário de Mineração e na BlockWiki, e os votos na enquete do Portal do Overworld, ficam na pasta kept, junto dos arquivos do site. Nada disso se perde quando o site ou o servidor reinicia, nem quando você roda o Setup outra vez. É assim que um site antigo ganha o visual novo: rode o Setup dele de novo na mesma pasta. As páginas que você mudou são gravadas por cima, então faça uma cópia antes. Se quiser recomeçar com o conteúdo de exemplo, pare o site e apague essa pasta.

Para os jogadores de outra rede verem o site, a rede deles precisa estar federada com a sua, e o seu gateway precisa encaminhar a porta para o servidor ([](jsc:ports_and_forwarding)).

## Se algo der errado

> [!PROBLEM] O Setup diz que só põe um site em um servidor Linux ou Frames.
> Este computador não roda nenhum dos dois. Instale o site em um que rode.

> [!PROBLEM] O Setup parou.
> A última página lista o que ele fez e o que deu errado: uma pasta que não serve, um disco sem espaço, ou um site que não compilou.

> [!PROBLEM] O site para quando o servidor reinicia.
> Ele foi instalado sem Rodar como serviço. Ligue ele de novo nos serviços do servidor, ou instale outra vez com a opção marcada.

> [!PROBLEM] A Página Inicial do Mirror diz que ainda não tem nada.
> Ela lê o Mirror Server do próprio computador. Instale a página no computador que roda o seu Mirror Server.

> [!SEE] jsc:browsers, jsc:blazar_sites, jsc:styling_a_site, jsc:services
