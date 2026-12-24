---
section: network_remote
order: 111
icon: jsc:personal_computer
---
# Área de trabalho remota: usando a tela de outro computador

Com uma área de trabalho remota, a tela de outro computador aparece na sua, e tudo o que você clica e digita vai para ele. É como se sentar na frente de um computador que está longe. Dá para alcançar qualquer computador da sua rede, ou de uma rede federada com a sua, pelo nome dado, pelo hostname, pelo nome completo ou pelo endereço.

O outro computador precisa de três coisas: estar ligado, mostrar uma área de trabalho e deixar você entrar. Se o sistema dele não tem área de trabalho, como o MC-DOS e o MC-NET, o caminho é o ssh ([](jsc:remote_access)).

## Deixando os outros entrarem

Do Frames XP em diante, isso fica na aba Remoto das Propriedades do sistema, e o botão Área de Trabalho Remota..., na página Rede das Configurações, leva direto a ela. Marque Permitir conexões remotas a este computador e escolha quem pode se conectar: qualquer um da sua rede, ou só os jogadores que você listar. A caixa do VNC libera a mesma tela para quem usa um programa de VNC. Nada muda enquanto você não aperta OK. Um Computador Pessoal ou um notebook não deixa ninguém entrar até você marcar a caixa. Já um servidor, um Mainframe e os outros computadores vêm liberados.

Nos outros sistemas, as mesmas opções são linhas do arquivo `/etc/remote-desktop.conf`: `allow=yes`, `users=` com os nomes dos jogadores separados por vírgulas, e `vnc=yes`. O Frames 95 não tem a aba Remoto, então nele você usa o PC Elsewhere, explicado mais abaixo.

Para chegar a um computador de uma rede federada, você passa pelo gateway dela, e ele tem que deixar a sua rede chamar. A não ser que os dois computadores tenham endereço IPv6, o gateway também precisa encaminhar uma porta até o computador: a porta 3389 para a Área de Trabalho Remota, a 5900 para o VNC ou a 5631 para o PC Elsewhere ([](jsc:ports_and_forwarding)).

## Os programas

Cada sistema tem o seu programa para isso, já instalado. A exceção é o PC Elsewhere, da Semantic, que vem em CD: procure nas construções abandonadas da era Legacy ([](jsc:abandoned_buildings)) ou compre de um Programador ([](jsc:computer_villagers)).

Table: Os programas que alcançam outra tela

| Programa | Sistema | Como alcança |
| --- | --- | --- |
| Conexão de Área de Trabalho Remota | Frames XP em diante | RDP |
| PC Elsewhere | Frames, instalado por você | chamadas próprias, pela rede ou pelo telefone |
| Conexões | GNOME | VNC ou RDP |
| KRDC | KDE | VNC ou RDP |
| VNC Viewer | UNIX, Solarix, PK-UX | VNC |
| Compartilhamento de Tela | Quince OS X em diante | VNC, os dois ao mesmo tempo |

A diferença entre os dois jeitos está em quem vê o quê. O RDP toma o outro computador para você e trava o monitor dele: quem estiver sentado lá vê quem está conectado, de onde e desde quando, e o botão Entrar encerra a sua sessão. O VNC não trava nada: a mesma área de trabalho aparece nas duas telas, e os dois podem mexer nela.

> [!DEFINE] Conexão de Área de Trabalho Remota
> O programa do Frames que abre a área de trabalho de outro computador por RDP, pelo nome ou pelo endereço dele.

> [!DEFINE] PC Elsewhere
> O programa que chama um computador que está esperando chamadas, pela rede ou por um modem, e mostra a tela dele.

> [!DEFINE] Conexões
> O programa do GNOME que abre a tela de outro computador por VNC ou RDP.

> [!DEFINE] KRDC
> O programa do KDE que abre a tela de outro computador por VNC ou RDP.

> [!DEFINE] VNC Viewer
> O programa do UNIX que mostra a tela de outro computador por VNC, com o menu no F8.

> [!DEFINE] Compartilhamento de Tela
> O programa da Quince que mostra a tela de outro Quince, com os dois usando ela ao mesmo tempo.

## Usando a Conexão de Área de Trabalho Remota

1. Digite o nome do computador no campo Computador, ou escolha na lista embaixo dele: ali estão as suas conexões recentes, os computadores da sua rede e os das redes federadas.
2. Se quiser ajustar mais coisas, aperte Mostrar opções. Em Geral ficam o computador e o seu nome de usuário. Em Vídeo, você escolhe se a tela remota ocupa tudo ou fica em uma janela. Em Recursos locais, a área de transferência passa a valer nos dois sentidos, e o outro computador enxerga o seu disco C como "C em" mais o nome do seu. Em Experiência está a imagem que cada tipo de linha dá.
3. Aperte Conectar. Quando a área de trabalho do outro computador aparecer, você está nele.

Em tela cheia, uma barra no topo mostra o nome do computador, a linha e o atraso dela. Dá para recolher a barra, e o x dela desconecta. Em uma janela, basta fechar a janela.

A qualidade da imagem depende da pior linha no caminho entre os dois computadores:

Table: A imagem pelo caminho

| Caminho | Imagem |
| --- | --- |
| Fibra ou cabo de alto desempenho, mesma rede | imagem completa, 60 quadros por segundo |
| Ethernet, mesma rede | imagem completa, 30 quadros por segundo |
| Rede federada, pela WAN | menos cores, 15 quadros por segundo |
| Linha telefônica | imagem cinza, 2 quadros por segundo |

Uma sessão é um processo no computador alcançado, e gasta cerca de 4% de um núcleo do processador dele. Se alguém encerrar esse processo lá, a sessão acaba.

## PC Elsewhere

O PC Elsewhere só alcança um computador que está esperando chamadas, e quem espera chamadas é o computador que também tem o PC Elsewhere. Ou seja, instale nos dois. A lista mostra quem você pode chamar e por onde: LAN para a sua rede, WAN para uma federada. Escolha um e aperte Chamar, ou aperte Adicionar host... e digite um nome.

Pelo telefone, digite o número do outro modem e aperte Chamar: isso disca ([](jsc:dial_up)). Quando a ligação completar, aperte Chamar de novo para alcançar o computador do modem que atendeu, se o Servidor Dial-Up dele aceitar chamadas. Enquanto a ligação dura, os computadores daquela rede aparecem na lista como Modem e o número que você discou. Só não espere muito da imagem: por linha telefônica ela é ruim e lenta.

## Os outros

Conexões, KRDC, VNC Viewer e Compartilhamento de Tela pedem um endereço. Digite ele, como `vnc://nome` ou `rdp://nome` nos programas que aceitam os dois, e aperte Conectar. No KRDC, o botão ao lado do endereço também troca entre um e outro. No VNC Viewer, o F8 abre o menu: Tela cheia, a área de transferência em cada sentido, Enviar ctrl-alt-del, Enviar F8 e Sair do visualizador.

## Se algo der errado

> [!PROBLEM] Diz que o computador não deixa você conectar.
> O dono precisa liberar nas Propriedades do sistema, aba Remoto, ou em /etc/remote-desktop.conf. Para o VNC, a caixa do VNC também tem que estar marcada.

> [!PROBLEM] Diz que o computador não responde nada na porta.
> Os serviços remotos dele estão desligados. Digite config remote on no prompt dele ([](jsc:remote_access)).

> [!PROBLEM] Diz que o computador não mostra nenhuma área de trabalho para alcançar.
> Ele ainda não tem sistema, ou o sistema dele não tem área de trabalho. Se você acabou de instalar uma, ela só aparece quando o computador reiniciar. Até lá, use o ssh ([](jsc:remote_access)).

> [!PROBLEM] Não dá para alcançar um computador de outra rede.
> O gateway dele precisa deixar a sua rede chamar, e encaminhar até ele a porta 3389, a 5900 para o VNC ou a 5631 para o PC Elsewhere. Peça ao dono.

> [!PROBLEM] Diz que o computador está em uso remotamente.
> Alguém está conectado a ele por RDP. Espere, ou vá até o monitor dele e aperte Entrar para encerrar aquela sessão.

> [!PROBLEM] Diz que o computador está em outra dimensão.
> Uma tela não passa de uma dimensão para outra. Se o computador é da sua própria rede, o ssh ainda chega nele.

> [!PROBLEM] O PC Elsewhere diz que o host não está esperando chamadas.
> Instale o PC Elsewhere nele também.

> [!SEE] jsc:remote_access, jsc:teampeeker, jsc:ports_and_forwarding, jsc:dial_up
