---
section: social_and_media
order: 90
icon: jsc:cd_rom
---
# Soundfoundry

O Soundfoundry, da Voidsoft, é o tocador de músicas do computador, com arquivos dele mesmo ou com músicas da rede. O Reprodutor de Mídia, que já vem com a área de trabalho, só toca o que está no computador ([](jsc:media_player)). O Soundfoundry também encontra músicas novas, guarda playlists, compartilha com a rede e grava vinil.

Ele instala em qualquer área de trabalho, menos na do UNIX System V, em um computador Legacy ou mais novo, e ocupa só 4 megabytes (MB) de disco. O CD dele é da era Legacy: procure nas construções abandonadas dessa era ([](jsc:abandoned_buildings)), compre de um Programador ([](jsc:computer_villagers)), ou instale `soundfoundry` se o Mirror da sua rede já tem ele ([](jsc:programs)).

Em um computador Legacy ele precisa de uma placa de som. Sem ela, a linha da música mostra NENHUMA PLACA DE SOM INSTALADA, e os botões de volume, balanço e playlist ficam cinza. Da era Transition em diante, a placa-mãe já tem som ([](jsc:sound_cards)). Você também vai precisar de um monitor ou de alto-falantes, que é por onde o som sai ([](jsc:speakers)).

## A sua primeira música

O mod não vem com nenhuma música. Elas chegam por você, pelo servidor em que você joga, ou por discos de música.

1. Abra o Soundfoundry e ache Importar do Seu Computador... No tocador pequeno está no menu, e na janela larga está na página Sua Biblioteca.
2. Escolha uma música do computador de verdade em que você joga Minecraft. Ele aceita arquivos Ogg Vorbis (.ogg) e Wave (.wav).
3. A música é copiada para a pasta de música do computador. Escolha ela e aperte o play.

No disco, a música ocupa o tamanho dela mesma. Quem cuida do servidor decide o tamanho máximo de uma música, que é de 32 MB se ninguém mudou nada.

> [!DEFINE] Playlist
> A lista de músicas que vão tocar, na ordem.

## As duas caras dele

A janela depende da área de trabalho. No Frames 10 em diante, e no KDE Plasma, no GNOME e no Cinnamon da era Standard em diante, ela é larga, com uma barra do lado, feita para transmitir músicas. Em todas as outras é um tocador pequeno, com cara de chapa de metal.

O tocador pequeno tem os botões SHUFFLE e REPEAT, e o botão PL, que mostra a playlist, onde você usa ADIC, REM e SEL. O botão NET abre a janela de compartilhamento da rede. O volume e o balanço são controles deslizantes, e a linha da música mostra se ela é MONO ou STEREO, a taxa de bits e a taxa de amostragem. Um dos botões diz por onde o som sai:

Table: O botão de saída

| Botão | Por onde o som sai |
| --- | --- |
| `SAÍDA -` | Por lugar nenhum. |
| `SAÍDA MON` | Pelo monitor. |
| `SAÍDA ALT` | Pelos alto-falantes. |
| `SAÍDA MON+ALT` | Pelo monitor e pelos alto-falantes. |

No menu dele estão os jeitos de encher a playlist: abrir um arquivo ou uma pasta, adicionar à playlist, remover ou manter só as músicas selecionadas, ordenar a lista, e salvar ou abrir uma playlist. Uma playlist comporta no máximo 500 músicas, e o nome dela pode ter até 32 caracteres.

Já a janela larga tem as páginas na barra do lado:

Table: As páginas da janela larga

| Página | O que tem nela |
| --- | --- |
| Início | Os álbuns do catálogo, e o que a rede tem. |
| Buscar | Músicas por qualquer palavra do nome, do artista ou do álbum. |
| Sua Biblioteca | As músicas da pasta de música deste computador, com os botões de importar uma e de enviar uma para a rede. |
| Vinil | A Unidade de Vinil RW que está no cabo do computador. |
| Playlists | As Músicas Curtidas e as playlists que você cria. |

No pé da barra você escolhe de qual Soundfoundry Server ela transmite. Se a rede não tem nenhum, essa janela só toca os arquivos do próprio computador.

## Músicas da rede

No tocador pequeno, o botão NET abre a janela de compartilhamento, com as abas BUSCAR, DOWNLOADS e COMPARTILHADAS. Ela procura em dois lugares: na Voidsoft Music, que é o catálogo de álbuns oferecido por quem cuida do servidor, e na pasta Shared da pasta de música de cada computador da rede que tem o Soundfoundry. Coloque uma música na sua pasta Shared, e os outros acham ela.

A busca encontra todas as palavras que você digitar no título, no artista, no álbum ou no nome do arquivo, em qualquer ordem, com maiúsculas ou não, e cabem até 64 caracteres nela. As músicas da rede chegam na velocidade do cabo mais lento do caminho, e vários downloads ao mesmo tempo dividem essa velocidade.

Uma música pode tocar de três lugares: de um arquivo no disco deste computador, de uma música da biblioteca que este computador já tem no disco, ou de uma transmissão do Soundfoundry Server que ele escolheu. Tudo o que você baixa ou importa fica na pasta de música do computador.

> [!DEFINE] Transmissão
> Uma música que chega enquanto toca, em vez de ser guardada antes no computador.

> [!DEFINE] Compartilhamento
> Uma música enviada para a biblioteca do servidor, para os outros da rede poderem tocar.

## Soundfoundry Server

O Soundfoundry Server roda em um servidor de rack e transmite o catálogo de músicas para todos os Soundfoundry da rede ([](jsc:server_racks)). A biblioteca dele são as músicas da própria pasta de música, e as que cada computador compartilha ficam em uma pasta com o nome desse computador. Para mandar uma, use o botão Enviar para a rede, em Sua Biblioteca.

Ele vem em um pen drive da era Standard, que você acha ou compra como o tocador, e em um Mirror o nome dele é `sfserver`. Ocupa 32 MB de disco.

> [!DEFINE] Soundfoundry Server
> O serviço de um servidor de rack que transmite a música da rede para todos os Soundfoundry dela.

Cada computador que ouve ocupa 4 MB da memória do servidor, e ele só transmite enquanto tiver memória para isso. É por isso que o computador pede para ouvir antes de tocar, e pede de novo de tempos em tempos.

## No celular

O Soundfoundry é o app de música do próprio Droidix, e está nas lojas do qOS e do Frames Pocket ([](jsc:portable_apps)). Ele toca o Soundfoundry Server da rede em qualquer lugar onde um access point alcance o celular, e também guarda músicas no aparelho, para tocar sem rede. A música continua com a tela apagada, e a tela de bloqueio mostra os controles.

## Vinil

Com uma Unidade de Vinil RW no cabo do computador ([](jsc:vinyl_rw_drives)), o Soundfoundry grava os discos de música que uma jukebox toca, e corta eles em vinil. No tocador pequeno, o botão VNL abre o painel da unidade, com gravar, parar, cortar e ejetar, e a lista de gravações. Na janela larga, quem faz isso é a página Vinil. As gravações ficam em Music/Vinyl.

## Se algo der errado

> [!PROBLEM] A linha da música mostra NENHUMA PLACA DE SOM INSTALADA.
> Coloque uma placa de som no computador.

> [!PROBLEM] A música está tocando, mas você não ouve nada.
> Olhe o botão de saída: o som pode estar indo para alto-falantes que não existem. Depois confira o volume, e se você está perto de um monitor ou de um alto-falante deste computador.

> [!PROBLEM] O catálogo está vazio.
> Ninguém ofereceu um álbum ainda. Quem cuida do servidor coloca os álbuns na pasta config/jstech/soundfoundry/catalog dele.

> [!PROBLEM] Uma música da rede não toca.
> A rede não tem um Soundfoundry Server, ou o servidor está sem memória para mais uma transmissão. Instale um Soundfoundry Server em um servidor de um rack da rede, ou coloque mais memória nesse servidor.

> [!PROBLEM] Ele não aceita a música que você quer importar.
> Aqui só arquivos .ogg e .wav são música. Converta o MP3 para .ogg antes, e veja se o disco tem espaço para ele.

> [!SEE] jsc:sound_cards, jsc:speakers
