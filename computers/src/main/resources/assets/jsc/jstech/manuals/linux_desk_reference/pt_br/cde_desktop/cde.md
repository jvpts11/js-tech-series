---
section: cde_desktop
order: 268
icon: jsc:monitor
---
# CDE

O CDE, ou Common Desktop Environment, é a área de trabalho das estações Unix, e a única que o UNIX System V tem. O Solarix 8, o Solarix 9 e o PK-UX já vêm com ele, e no Linux e nos BSDs você pode colocar ([](jsc:install_a_desktop)). É a mais leve de todas: pede hardware Legacy ou mais novo, 32 MB de disco e 8 MB de memória num computador Legacy.

O CDE não tem como fazer logout, e se ele for a única área de trabalho do computador você nem vê tela de login. Ele abre direto, com "Iniciando a área de trabalho..." na tela de abertura.

No lugar do menu iniciar, da barra de tarefas e da Central de Ações das outras, o CDE tem uma faixa só: o Front Panel, no meio da parte de baixo da tela. E ele não lista as janelas abertas, porque nunca listou: a janela que você minimiza vira um ícone no espaço de trabalho dela.

> [!DEFINE] Front Panel
> A faixa de controles embaixo da tela do CDE, com os espaços de trabalho no meio.

Da esquerda para a direita, o Front Panel tem: Relógio, Calendário, Gerenciador de Arquivos, Editor de Texto, Gerenciador de Estilos, Aplicativos, Lata de Lixo e Visualizador de Ajuda. Quase todos abrem alguma coisa, e a lista está em [](jsc:cde_front_panel).

O controle que tem uma setinha em cima levanta um subpainel, uma bandeja que sobe do Front Panel. Ela fica aberta até você clicar na setinha de novo, e só uma sobe por vez.

> [!DEFINE] Subpainel
> A bandeja que sobe de um controle do Front Panel, e fica aberta até você clicar na setinha de novo.

```drawing jsc:desktop 97 O CDE num computador Legacy com Debian.
{"system":"jsc:debian","desktop":"jsc:cde","era":"legacy"}
```

## Espaços de trabalho

O CDE tem quatro espaços de trabalho: Um, Dois, Três e Quatro. É como ter quatro telas na mesma área de trabalho, e cada uma pode ter o próprio fundo ([](jsc:cde_style_manager)).

> [!DEFINE] Espaço de trabalho
> Uma das quatro telas separadas da mesma área de trabalho. Uma janela fica em um deles, ou em todos.

## Janelas

As janelas têm uma barra de título no estilo Motif. O botão na esquerda dela abre o menu da janela: Restaurar, Minimizar, Maximizar, Enviar para trás, Ocupar espaço de trabalho..., Ocupar todos os espaços de trabalho e Fechar. Um duplo clique nesse botão fecha a janela direto.

> [!DEFINE] Motif
> O estilo de janela do CDE, com a barra de título e um botão de menu na esquerda dela.

Para instalar, use o comando do seu sistema, em [](jsc:install_a_desktop). No Debian e no Ubuntu é apt install cde, e no UNIX System V ele vem de um disco próprio ([](jsc:cde_on_system_v)).

## O Gerenciador de Arquivos

O Gerenciador de Arquivos do CDE tem uma barra de menus, com Arquivo, Selecionado, Exibir e Ajuda, e nenhuma barra de botões. No lugar dela, um caminho de ícones mostra as pastas desde a raiz até onde você está, e cada uma é um botão. Logo abaixo, Pasta atual: mostra o caminho escrito, e você pode digitar outro por cima.

O menu Arquivo cria pastas e arquivos novos, vai para a pasta pessoal, sobe uma pasta ou vai para um caminho, abre o terminal, e tem Abrir disquete e Abrir CD-ROM, que ficam apagados se o computador não tem essa unidade. O menu Selecionado abre, renomeia, copia, recorta e cola o que você marcou, e Mover para a lixeira tira ele dali. No Exibir, Mostrar objetos ocultos faz aparecer os arquivos que começam com ponto.

Ele abre mostrando ícones. A linha de mensagem diz quantos itens a pasta tem, quantos estão ocultos e quanto do disco está livre. Na raiz, cada disco aparece como uma pasta com o nome dele, como cdrom ou floppy, porque é assim que o CDE monta as unidades.


## Se algo der errado

> [!PROBLEM] Você procura um menu iniciar, e não tem.
> O CDE não tem um. Abra Aplicativos no Front Panel para achar os programas ([](jsc:cde_application_manager)).

> [!PROBLEM] Você minimizou uma janela, e ela não está em barra nenhuma.
> O CDE não tem barra de tarefas. A janela virou um ícone no espaço de trabalho dela: dê um duplo clique nele. Se não estiver à vista, olhe nos outros três.

> [!PROBLEM] O gerenciador de pacotes diz "cde precisa de hardware Legacy ou posterior".
> O computador é Vintage. Use um Legacy ou mais novo.

> [!SEE] jsc:cde_front_panel, jsc:cde_style_manager, jsc:cde_application_manager, jsc:cde_workstation_info, jsc:cde_trash_can, jsc:install_a_desktop
