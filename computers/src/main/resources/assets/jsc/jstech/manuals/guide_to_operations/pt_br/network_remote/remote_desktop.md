---
section: network_remote
order: 111
icon: jsc:personal_computer
---
# Área de trabalho remota: usando a tela de outro computador

Uma área de trabalho remota mostra a área de trabalho de outro computador na sua tela, e o que você clica e digita vai para ele. Você alcança um computador da sua rede, ou de uma rede federada com a sua, pelo nome dado, pelo hostname, pelo nome completo ou pelo endereço. O outro computador precisa estar rodando, mostrar uma área de trabalho e deixar você entrar.

## Deixando os outros entrarem

No Frames, as Propriedades do Sistema têm uma aba Remoto; do Frames XP em diante, o botão Área de Trabalho Remota... das configurações de rede também a abre. Marque Permitir conexões remotas, e escolha quem pode conectar: qualquer um da sua rede, ou só os jogadores que você listar. A caixa VNC deixa os visualizadores VNC compartilharem a tela também. Nada muda até você apertar OK. Um servidor deixa os outros entrarem desde o início; um desktop ou um notebook não.

Nos outros sistemas as mesmas configurações são linhas de `/etc/remote-desktop.conf`: `allow=yes`, `users=` e os nomes dos jogadores com vírgulas entre eles, e `vnc=yes`.

Um computador de uma rede federada é alcançado pelo gateway dela: o gateway precisa encaminhar a porta 3389 para a Área de Trabalho Remota, ou a 5900 para o VNC, até ele ([](jsc:ports_and_forwarding)).

## Os visualizadores

Table: Os programas que alcançam outra tela

| Programa | Sistema | Como alcança |
| --- | --- | --- |
| Conexão de Área de Trabalho Remota | Frames, da era Legacy | RDP |
| PC Elsewhere | Frames, instalado | chamadas próprias, pela rede ou pelo telefone |
| Conexões | GNOME | VNC ou RDP |
| KRDC | KDE | VNC ou RDP, cada um na sua guia |
| VNC Viewer | UNIX, Solarix, PK-UX | VNC |
| Compartilhamento de Tela | Quince OS X e mais novos | VNC, os dois ao mesmo tempo |

> [!DEFINE] Conexão de Área de Trabalho Remota
> O programa do Frames que abre a área de trabalho de outro computador por RDP, pelo nome ou endereço dele.

> [!DEFINE] PC Elsewhere
> O programa que chama um host que espera chamadas, pela rede ou por um modem, e mostra a tela dele.

> [!DEFINE] Conexões
> O programa do GNOME que abre a tela de outro computador por VNC ou RDP.

> [!DEFINE] KRDC
> O cliente de área de trabalho remota do KDE, uma guia para cada computador que ele alcança por VNC ou RDP.

> [!DEFINE] VNC Viewer
> O visualizador UNIX da tela de outro computador por VNC, com o menu no F8.

> [!DEFINE] Compartilhamento de Tela
> O programa da Quince que mostra a tela de outro Quince, usada pelos dois ao mesmo tempo.

## Conectando com a Conexão de Área de Trabalho Remota

1. Digite o nome do computador no campo Computador, ou escolha-o na lista embaixo: as suas conexões recentes, os computadores da sua rede e os das redes federadas.
2. Aperte Mostrar opções para definir mais. Geral guarda o computador e o seu nome de usuário. Vídeo escolhe se a área de trabalho remota enche a tela ou aparece numa janela. Recursos locais compartilha a área de transferência nos dois sentidos e o seu disco C, que o outro computador vê como C no seu computador. Experiência diz quão boa vai ser a imagem.
3. Aperte Conectar.

Em tela cheia, uma barra no topo diz o computador, a linha e o atraso dela; recolha-a numa aba, ou aperte o x dela para desconectar. Numa janela, fechar a janela desconecta. O RDP bloqueia o monitor do próprio outro computador enquanto você o usa: quem está sentado lá vê quem está conectado, de onde e desde quando, e Entrar lá encerra a sua sessão. O VNC não bloqueia nada: as duas telas mostram a mesma área de trabalho.

A imagem depende do caminho entre os dois computadores:

Table: A imagem pelo caminho

| Caminho | Imagem |
| --- | --- |
| Fibra ou cabo de alta largura de banda, mesma rede | imagem completa, 60 quadros por segundo |
| Ethernet, mesma rede | imagem completa, 30 quadros por segundo |
| Federado, pela WAN | menos cores, 15 quadros por segundo |
| Uma linha telefônica, ou muitas redes de distância | imagem cinza, 2 quadros por segundo |

Uma sessão usa cerca de 4% de um núcleo do processador do computador que ela alcança.

## PC Elsewhere

O PC Elsewhere só alcança um host que espera chamadas: o programa precisa estar instalado nele. Adicione o host com Adicionar host..., pelo nome dele na rede, pelo endereço pela WAN, ou pelo número de telefone para um modem, e aperte Chamar. Pelo telefone a imagem é cinza e lenta.

## Os outros

Conexões, KRDC, VNC Viewer e Compartilhamento de Tela recebem um endereço: digite-o, como `vnc://nome` ou `rdp://nome` onde os dois são oferecidos, e aperte Conectar. No VNC Viewer, o F8 abre o menu: Tela cheia, a área de transferência em cada sentido, Enviar ctrl-alt-del, Enviar F8 e Sair do visualizador.

## Se algo der errado

> [!PROBLEM] Diz que o computador não deixa você conectar.
> O dono permite em Propriedades do Sistema, Remoto, ou em /etc/remote-desktop.conf.

> [!PROBLEM] Diz que o computador não responde nada na porta.
> Os serviços remotos dele estão desligados. Ligue-os nos serviços dele.

> [!PROBLEM] Um computador de outra rede não pode ser alcançado.
> O gateway dele precisa encaminhar a porta 3389, ou a 5900 para o VNC, até ele. Peça ao dono.

> [!PROBLEM] Diz que o computador está em uso remotamente.
> Alguém está conectado a ele por RDP. Espere, ou entre no monitor dele para encerrar aquela sessão.

> [!PROBLEM] O PC Elsewhere diz que o host não está esperando chamadas.
> Instale o PC Elsewhere no host antes.

> [!SEE] jsc:remote_access, jsc:teampeeker, jsc:ports_and_forwarding, jsc:dial_up
