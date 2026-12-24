---
section: sharing_knot
order: 500
---
# KnotHub

O KnotHub é o serviço que guarda tudo o que você salva com o Knot: cada arquivo de cada repositório, com todas as revisões ([](jsc:knot)). Basta um para a rede inteira. Ele não tem janela: você instala uma vez, e o Knot faz o resto.

Ele é instalado em um servidor, que é um dos computadores de um Rack de Servidores ([](jsc:server_racks)). Não roda no Mainframe nem em um computador de mesa. Para colocar um no ar, você deve:

1. Colocar um servidor em um rack que esteja na rede, instalar um sistema nele ([](jsc:installing)) e ligar.
2. Instalar o KnotHub nele. Ele vem em um pendrive da era Standard, ou de um Mirror que tenha ele, com o nome knothub ([](jsc:knot_and_knothub)). Ocupa 64 megabytes (MB) de disco.
3. Deixar o servidor ligado. Abra o Knot em qualquer computador da rede: a linha de status mostra "KnotHub em" e o nome do servidor.

Cada servidor tem os próprios repositórios, e o código fica salvo no item daquele servidor. Se você tirar ele do rack, o histórico vai junto. O Knot usa o primeiro KnotHub que encontrar rodando na rede, na ordem em que ela lista os servidores. Por isso, tenha um só: com dois, o segundo nunca é consultado.

Uma rede sem KnotHub usa o de uma rede federada com ela. Quem decide o que você pode fazer lá é a porta da rede do KnotHub: se ela deixa a sua ver, você lê e faz Pull, e se deixa enviar, você faz commits ([](jsc:fed_rights_table)).

Um KnotHub em um servidor desligado não responde. Nesse caso, a janela não mostra nenhum commit, e a linha de status diz "Nenhum KnotHub alcança esta rede".

> [!WARNING] Desinstalar o KnotHub apaga todo o código que está nele: todos os arquivos e todas as revisões. A numeração volta para a revisão 1.

## Se algo der errado

> [!PROBLEM] A janela diz "Nenhum KnotHub alcança esta rede", e não mostra nenhum commit.
> Coloque um servidor com o KnotHub instalado em um Rack de Servidores, e ligue ele ([](jsc:server_racks)).

> [!PROBLEM] Os repositórios sumiram, mas o KnotHub responde.
> O Knot achou outro KnotHub primeiro, ou este foi desinstalado e começou do zero. A linha de status diz em qual servidor ele está. Desligue o KnotHub que você não quer.

> [!PROBLEM] O commit ou o Pull diz "Nenhum disco de sistema".
> Coloque um disco com sistema no computador em que você está ([](jsc:knot)).

> [!PROBLEM] O knot pull diz que um arquivo não tem a revisão com esse número.
> Ela foi jogada fora, porque um arquivo só guarda as últimas 64 revisões, ou o KnotHub começou do zero. Escolha outra na lista do knot log.

> [!SEE] jsc:knot, jsc:server_racks
