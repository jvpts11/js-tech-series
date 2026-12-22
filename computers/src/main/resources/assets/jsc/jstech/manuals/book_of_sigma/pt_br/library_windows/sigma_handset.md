---
section: library_windows
order: 476
---
# Por baixo de um app de telefone: Handset

A biblioteca de telefone ([](jsc:sigma_phone_apps)) é escrita no próprio Sigma#. O que ela não consegue fazer em Sigma#, ela pede ao portátil, e `Handset` é onde ela pede. Você só precisa dele para escrever páginas e telas suas no lugar das da biblioteca.

> [!DEFINE] Handset
> O portátil em que um app roda, como um programa o alcança: o lugar dele, a câmera, os alertas e o que ele guarda para o app.

A {{table}} mostra o que você lê do portátil.

Table: O que Handset diz

| Membro | O que ele diz |
| --- | --- |
| `Handset.X`, `Handset.Y`, `Handset.Z` | O bloco em que o portátil está, ou 0 enquanto o jogador o guarda para si. |
| `Handset.Dimension`, `Handset.Biome` | A dimensão e o bioma em que ele está. |
| `Handset.Model`, `Handset.System`, `Handset.Owner` | O modelo, o sistema e de quem ele é. |
| `Handset.Battery` | Quanto de bateria ele tem, em centésimos. |
| `Handset.Width`, `Handset.Height` | O tamanho da tela dele, nos pixels que uma janela conta. |
| `Handset.Dark`, `Handset.Online` | Se ele está no modo escuro, e se está numa rede. |
| `Handset.Shown`, `Handset.CameraOpen` | Se o seu app está na tela, e se a câmera que ele abriu ainda está. |

A {{table}} mostra o que você pede que ele faça.

Table: O que Handset faz

| Chamada | O que ela faz |
| --- | --- |
| `Handset.Screen(window)` | Faz de uma janela de System.UI a tela do app. |
| `Handset.Close()` | Fecha o app. |
| `Handset.Ask(what)` | Pede ao jogador a localização, a câmera ou as notificações. Devolve 0 enquanto ninguém respondeu, 1 para sim e 2 para não, então chame de novo até não ser 0. |
| `Handset.Veins(range)` | Os veios até essa distância, em blocos. Cada um é um VeinInfo: `VeinInfo.Ore`, `VeinInfo.Distance`, `VeinInfo.Direction` e `VeinInfo.Strength`. |
| `Handset.OpenCamera()`, `Handset.Photo()` | Abre a câmera, e devolve a foto tirada com ela. É um PhotoInfo: `PhotoInfo.Number`, `PhotoInfo.Width` e `PhotoInfo.Height`, ou null quando nenhuma foi tirada. |
| `Handset.Notify(title, text)` | Põe um alerta entre os do próprio portátil. |
| `Handset.Keep(key, value)`, `Handset.Kept(key)` | Guarda um texto por nome, e o devolve, ou null. |
| `Handset.KeptKeys()`, `Handset.Forget(key)` | Os nomes do que está guardado, e esquece um. |
| `Handset.Background(on)` | Se o app tem algo a fazer enquanto está fechado. |

Um app pequeno, sem a biblioteca de páginas, fica assim.

```sgs Bare.sgs
using System.*;
using System.UI.*;
using Phone.*;

namespace Bare;

class Bare : IScript {
    Label said = new Label("");

    public void OnInit() {
        Window window = new Window("Bare", 240, 360);
        window.Content = said;
        Handset.Screen(window);
        window.Show();
    }

    public void OnTick() { said.Text = "Battery " + Handset.Battery + "%"; }

    public void OnDestroy() { }
}
```

## Se algo der errado

> [!PROBLEM] Todos os números do lugar são 0.
> O jogador não disse sim. Chame `Handset.Ask("location")` até ela devolver um sim.

> [!SEE] jsc:sigma_phone_apps, jsc:sigma_reference_phone
