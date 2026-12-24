---
section: library_systems
order: 478
---
# IDesktop e Desktop: um desktop só seu

Um desktop só seu é uma classe que implementa IDesktop, do namespace System.OS. Nela você diz como ele é, e ele traz os próprios programas, escritos em Sigma#. Mover as janelas e cuidar do foco é trabalho do mod, então ele fica tão fluido quanto os desktops que já vêm no mod. Ele roda em um sistema que você escreveu, e também nos sistemas do mod que instalam pacotes de desktop, como o Linux.

A {{table}} mostra o que um desktop declara. Tudo é texto, escrito com => como nas propriedades de um sistema ([](jsc:system_os_library)), e nada pode faltar.

Table: O que um desktop declara

| Propriedade | O que diz |
| --- | --- |
| `Name, Version, Author` | O nome do pacote do desktop, a versão e quem escreveu. |
| `Menu, PanelAt` | A palavra no painel que abre o menu, e onde o painel fica: top, em cima, ou bottom, embaixo. |
| `Frames` | O estilo da moldura das janelas: flat, bevel, luna, aero, metro, kde2, gnome1, oxygen, clearlooks, motif ou platinum. |
| `DesktopColour, PanelColour, TextColour, AccentColour, WindowColour, TitleColour` | As cores dele, cada uma escrita como #RRGGBB. |
| `Icons, Wallpaper` | A pasta com as imagens dos programas, e o papel de parede. No Linux, em um BSD ou no Solarix, ele também abre com essa imagem no fundo, mostrando a imagem do menu, o nome, a versão e você como autor. |
| `Programs` | Os programas dele, em um texto só, separados por vírgulas, ou um texto vazio se não tiver nenhum. |

```sgs LanternDesktop.sgs
using System.OS.*;
namespace Lantern;

class LanternDesktop : IDesktop {
    public string Name => "lantern-desktop";
    public string Version => "1.2";
    public string Author => "Alex";
    public string Menu => "Lantern";
    public string PanelAt => "top";
    public string Frames => "flat";
    public string DesktopColour => "#241733";
    public string PanelColour => "#2E1F44";
    public string TextColour => "#F4E9D8";
    public string AccentColour => "#FFD27A";
    public string WindowColour => "#F6EEE3";
    public string TitleColour => "#FFD27A";
    public string Icons => "lantern";
    public string Wallpaper => "lantern/sky.pix";
    public string Programs => "notes";
}
```

## Compilando

1. Coloque o código do desktop em uma pasta só dele, ou na pasta do sistema, ao lado do código do sistema.
2. Compile para essa mesma pasta cada programa que o desktop lista: para notes, precisa existir ali um notes.asm ([](jsc:sigma_compile)).
3. Desenhe as imagens em arquivos .pix, que é o formato que o Paint salva: o papel de parede, uma para cada programa com o nome dele, como notes.pix, e menu.pix para o menu. O papel de parede é obrigatório. Já um programa sem imagem aparece com uma marca simples.
4. Vá para a pasta em que está a pasta do desktop e digite sigma build --desktop com o nome dele, como em sigma build --desktop lantern-desktop. Os caminhos de Icons e Wallpaper são lidos a partir da pasta em que você está.

A compilação diz quantos programas entraram, e guarda o desktop como um pacote. Um sistema que abre esse desktop já traz ele junto. Para instalar nos sistemas do mod, coloque ele no Mirror com sgpack --publish e a pasta do desktop, e depois instale pelo nome no gerenciador de pacotes do sistema ([](jsc:mirror)).

## Abrindo

Estes são os membros que abrem, fecham e consultam um desktop. Quem chama eles é a classe do próprio sistema:

Table: Membros do Desktop

| Membro | O que faz |
| --- | --- |
| `Desktop.Start(package)` | Abre um desktop, seja um dos que vêm no mod ou um que um jogador fez. Se você chamar enquanto o sistema ainda está iniciando, ele abre assim que o sistema disser que está no ar. |
| `Desktop.Stop()` | Volta para a tela de texto ou para o prompt do sistema. |
| `Desktop.Current` | O nome do pacote do desktop que está aberto, ou um texto vazio quando não tem nenhum. |

## Se algo der errado

> [!PROBLEM] Desktop.Start para o sistema e diz que não existe um desktop com esse nome.
> Compile o desktop com sigma build --desktop, e abra ele pelo nome do pacote.

> [!PROBLEM] Desktop.Start diz que o sistema não controla nenhuma tela gráfica.
> Acrescente graphics aos drivers do kernel.

> [!PROBLEM] A compilação diz que um programa não está compilado, ou que o papel de parede não está lá.
> Compile o programa para a pasta do desktop antes, e rode a compilação na pasta a partir da qual você escreveu o caminho do Wallpaper.

> [!PROBLEM] A compilação diz que o nome é de um desktop que os sistemas já instalam, ou do desktop de outro jogador.
> Escolha outro nome para o seu, no Name.

> [!SEE] jsc:system_os_library
