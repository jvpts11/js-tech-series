---
section: library_windows
order: 475
---
# Apps de telefone

Um app para um portátil é um programa em Sigma# que traz a biblioteca de telefone. Você escreve páginas, e cada página diz o que a tela dela mostra. O portátil a desenha no visual do seu próprio sistema.

> [!DEFINE] Página
> Uma tela de um app: uma classe que se apoia em `Page`. O app abre na página chamada `MainPage`.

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

`Build` roda de novo cada vez que você chama `Rebuild()`. `Open(página)` põe outra página sobre esta e `Back()` a tira; o Voltar do próprio portátil faz o mesmo.

A {{table}} mostra as partes que uma Screen recebe.

Table: As partes de uma Screen

| Chamada | O que mostra |
| --- | --- |
| `Title(text)` | O nome da página, em cima dela. |
| `Text(text)` | Um parágrafo. |
| `Section(heading)` | O que vem depois fica sob este título. |
| `Row(name)`, `Row(name, value)`, `Row(name, value, tapped)` | Uma linha de uma lista. Linhas uma depois da outra fazem uma lista só. |
| `Button(label, pressed)` | Um botão. |
| `Field(label, value, changed)` | Uma linha para digitar. |
| `Toggle(label, on, changed)`, `Slider(label, least, most, value, changed)`, `Choice(options, picked, changed)` | Uma chave, um controle deslizante, e uma entre várias opções. |
| `Meter(value, most)`, `Chart(points)` | Uma barra que enche, e uma linha de valores. |
| `Image(file)`, `Photo(photo)`, `Item(id, amount)` | Uma imagem do projeto, uma foto da câmera, e um item. |
| `Canvas(width, height, touched)` | Um lugar para desenhar à vontade, para um jogo, nas dezesseis cores de qualquer tela de desenho. |

A {{table}} mostra o que o portátil dá a um app.

Table: O que o portátil dá

| Chamada | O que dá |
| --- | --- |
| `Location.Ask()` | Onde o portátil está, ou null quando ele não pode dizer. |
| `Veins.Around(place, range)` | Os veios perto dele: qual minério, a que distância, para que lado e com que força. |
| `Camera.Take()` | Abre a câmera e espera uma foto. |
| `Notifications.Send(title, text)` | Um alerta entre os do próprio portátil. |
| `Storage.Get(key, otherwise)`, `Storage.Set(key, value)` | O que o app guarda pelo nome até ser desinstalado. |
| `Device.Model()`, `Device.Battery()`, `Device.Dark()`, `Device.Online()` | O portátil em que ele está. |
| `App.Every(ticks, what)`, `App.InBackground(what)` | Algo feito de novo e de novo enquanto ele está aberto, e de vez em quando enquanto está fechado. |

A câmera, a localização e as notificações perguntam ao jogador na primeira vez, com o motivo que o seu `app.manifest` dá.

## Se algo der errado

> [!PROBLEM] A página não muda depois de um botão ser apertado.
> Chame `Rebuild()` quando o que ela mostra tiver mudado.

> [!PROBLEM] `Location.Ask()` dá null.
> O jogador disse não, ou a localização do portátil está desligada. Diga isso na página em vez de seguir em frente.

> [!PROBLEM] O app não é encontrado ao compilar.
> Nenhuma classe se apoia em `Page`. Escreva uma, chamada `MainPage` se o projeto tiver várias.

> [!SEE] jsc:sigma_handset, jsc:phone_apps_made, jsc:sigma_reference_phone
