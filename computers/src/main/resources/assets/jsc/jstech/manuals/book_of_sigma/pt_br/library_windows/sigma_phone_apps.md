---
section: library_windows
order: 475
---
# Apps de telefone

Um app para um portátil é um programa em Sigma# que usa a biblioteca de telefone: basta escrever using Phone.\*; no topo do arquivo. Você escreve páginas, e cada página diz o que a tela dela mostra. Quem desenha é o portátil, com a cara do sistema dele. O app é escrito e testado em um computador, no Virtual Studio, e o caminho inteiro, do projeto novo até a loja, está em [](jsc:phone_apps_made). Esta página é sobre o código. Os apps de telefone existem desde o Sigma# 3.

> [!DEFINE] Página
> Uma tela de um app: uma classe que herda de `Page`. O app abre na página chamada `MainPage`.

```sgs MainPage.sgs
using System.Collections.*;
using Phone.*;

namespace OreFinder;

public class MainPage : Page {
    List<Vein> found = new List<Vein>();

    public override void Build(Screen s) {
        s.Title("Ore Finder");
        s.Button("Look around", Look);
        foreach (Vein vein in found) s.Row(vein.Ore, vein.Distance + " m " + vein.Direction);
    }

    void Look() {
        found = Veins.Around(Location.Ask(), 48);
        Rebuild();
    }
}
```

## As páginas

O Build diz o que a página mostra, parte por parte, de cima para baixo. A {{table}} mostra o que uma página tem:

Table: O que uma página tem

| Membro | O que faz |
| --- | --- |
| `Build(Screen s)` | Este é você quem escreve: ele diz o que a página mostra. |
| `OnOpen()`, `OnClose()`, `OnTick()` | Escreva só se precisar: rodam uma vez quando a página abre, uma vez quando ela fecha, e a cada tick enquanto é ela que está na tela. |
| `Rebuild()` | Roda o Build de novo, para quando o que a página mostra mudou. |
| `Open(page)` | Põe outra página por cima desta. Open(new Details()) abre uma página sua chamada Details. |
| `Back()` | Tira esta página, como faz o Voltar do próprio portátil. Na última página, ele fecha o app. |

## As partes de uma tela

A {{table}} mostra as partes que uma Screen aceita. Quando uma parte recebe um método seu, como pressed ou changed, ele roda quando o jogador toca nela. O método de changed recebe o valor novo.

Table: As partes de uma Screen

| Chamada | O que mostra |
| --- | --- |
| `Title(text)` | O nome da página, em cima dela. |
| `Text(text)` | Um parágrafo. |
| `Section(heading)` | O que vier depois fica embaixo deste título. |
| `Row(name)`, `Row(name, value)`, `Row(name, tapped)`, `Row(name, value, tapped)` | Uma linha de uma lista. Várias seguidas formam uma lista só. |
| `Button(label, pressed)` | Um botão. |
| `Field(label, value, changed)` | Uma linha para digitar. |
| `Toggle(label, on, changed)`, `Slider(label, least, most, value, changed)`, `Choice(options, picked, changed)` | Uma chave de ligar e desligar, um controle deslizante, e uma escolha entre várias, contada a partir de 0. |
| `Meter(value, most)`, `Chart(points)` | Uma barra que enche, e um gráfico de linha. |
| `Image(file)`, `Photo(photo)`, `Item(id, amount)` | Uma imagem do projeto, que é um arquivo .pix, pelo nome; uma foto da câmera; e um item. |
| `Canvas(width, height)`, `Canvas(width, height, touched)` | Uma área para desenhar à vontade, como em um jogo. Devolve um Canvas, sempre o mesmo cada vez que a página é montada. |

Um Canvas desenha com estas chamadas, nas mesmas 16 cores de qualquer Canvas ([](jsc:widgets_pictures_and_data)). O método de touched recebe um Touch, em que X e Y dizem onde foi o toque.

Table: As chamadas de um Canvas

| Chamada | O que desenha |
| --- | --- |
| `Clear(colour)` | O Canvas inteiro, de uma cor só. |
| `Rect(x, y, width, height, colour)`, `Line(x, y, toX, toY, colour)` | Um retângulo cheio, e uma linha. |
| `Text(text, x, y, colour)`, `Dot(x, y, colour)` | Um texto, e um pixel. |

## O que o portátil oferece

A {{table}} mostra o que o portátil oferece para um app.

Table: O que o portátil oferece

| Chamada | O que devolve |
| --- | --- |
| `Location.Ask()` | Um Place, com X, Y, Z, Dimension, Biome e DistanceTo(place), que diz onde o portátil está. É null quando ele não pode dizer. |
| `Veins.Around(place, range)` | Os veios até essa distância em blocos, no máximo 64, do mais perto para o mais longe. Cada um é um Vein, com o minério em Ore, a distância em blocos em Distance, a direção em Direction, como NE, e a força em Strength, de 1 a 5. |
| `Camera.Take()` | Abre a câmera e espera uma foto, que vem como um Photo, com Number, Width e Height. É null se ninguém tirou nenhuma. |
| `Notifications.Send(title, text)` | Manda um alerta, que aparece junto com os do próprio portátil. |
| `Storage.Get(key, otherwise)`, `Storage.Set(key, value)` | Um texto que o app guarda pelo nome até ser desinstalado. GetInt e SetInt fazem o mesmo com um número inteiro, Remove apaga um, e Keys lista os nomes. |
| `Device.Model()`, `Device.System()`, `Device.Owner()`, `Device.Battery()`, `Device.Width()`, `Device.Height()`, `Device.Dark()`, `Device.Online()` | O portátil em que o app está: o modelo, o sistema, o dono, a bateria, de 0 a 100, o tamanho da tela, e se ele está no modo escuro e em uma rede. |
| `App.Every(ticks, what)`, `App.InBackground(what)` | O primeiro repete alguma coisa enquanto o app está aberto, a cada tantos ticks. O segundo faz alguma coisa de vez em quando, com ele fechado. |

A câmera, a localização e as notificações pedem a permissão do jogador na primeira vez, com o motivo que está no seu `app.manifest`, e a chamada espera a resposta. Depois disso o portátil lembra dela, até o jogador mudar nos ajustes.

Um app guarda no máximo 256 textos, com 65.536 caracteres somados. A memória dele é um oitavo da do portátil, de 4 a 32 megabytes (MB). Em segundo plano, ele roda um instante a cada dez segundos, por até 20 minutos depois da última vez que esteve na tela.

## Se algo der errado

> [!PROBLEM] Você aperta um botão e a página não muda.
> Chame `Rebuild()` depois de mudar o que ela mostra.

> [!PROBLEM] `Location.Ask()` devolve null.
> O jogador disse não, ou a localização do portátil está desligada. Avise isso na página, em vez de seguir em frente.

> [!PROBLEM] A compilação não acha o app.
> Nenhuma classe herda de `Page`. Escreva uma, com o nome `MainPage` se o projeto tiver várias.

> [!PROBLEM] `Camera.Take()` sempre devolve null.
> O portátil não tem câmera, o jogador disse não, ou fechou a câmera sem tirar foto.

> [!SEE] jsc:sigma_handset, jsc:phone_apps_made, jsc:sigma_reference_phone
