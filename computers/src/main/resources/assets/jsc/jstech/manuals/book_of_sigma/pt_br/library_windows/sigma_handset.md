---
section: library_windows
order: 476
---
# Por baixo de um app de telefone: Handset

A biblioteca de telefone ([](jsc:sigma_phone_apps)) também é escrita em Sigma#. O que ela não consegue fazer sozinha, ela pede ao portátil, e é no `Handset` que ela pede. Você só precisa dele para fazer páginas e telas do seu próprio jeito, sem as da biblioteca. Em qualquer outro app, use a biblioteca, que faz estas chamadas por você. O Handset vem com using Phone.\*;, desde o Sigma# 3.

> [!DEFINE] Handset
> O portátil em que um app roda, do jeito que um programa enxerga ele: o lugar, a câmera, os alertas e o que ele guarda para o app.

A {{table}} mostra o que você lê do portátil.

Table: O que o Handset diz

| Membro | O que diz |
| --- | --- |
| `Handset.X`, `Handset.Y`, `Handset.Z` | O bloco em que o portátil está, ou 0 se o jogador não deixou o app saber. |
| `Handset.Dimension`, `Handset.Biome` | Os ids da dimensão e do bioma em que ele está, como minecraft:overworld, ou um texto vazio se o jogador não deixou o app saber. |
| `Handset.Model`, `Handset.System`, `Handset.Owner` | O modelo, o sistema e o dono dele. |
| `Handset.Battery` | A bateria, de 0 a 100. |
| `Handset.Width`, `Handset.Height` | O tamanho da tela, nos mesmos pixels de uma janela. |
| `Handset.Dark`, `Handset.Online` | Se ele está no modo escuro, e se está em uma rede. |
| `Handset.Shown`, `Handset.CameraOpen` | Se o seu app está na tela, e se a câmera que ele abriu continua aberta. |

A {{table}} mostra o que você pede para ele fazer.

Table: O que o Handset faz

| Chamada | O que faz |
| --- | --- |
| `Handset.Screen(window)` | Transforma uma janela de System.UI na tela do app. |
| `Handset.Close()` | Fecha o app. |
| `Handset.Ask(what)` | Pede permissão ao jogador para "location" (localização), "camera" (câmera) ou "notifications" (notificações). Devolve 0 enquanto ninguém respondeu, 1 para sim e 2 para não. Por isso, chame de novo até não ser mais 0. |
| `Handset.Veins(range)` | Os veios até essa distância em blocos. Cada um é um VeinInfo: `VeinInfo.Ore`, `VeinInfo.Distance`, `VeinInfo.Direction` e `VeinInfo.Strength`. |
| `Handset.OpenCamera()`, `Handset.Photo()` | O primeiro abre a câmera, e o segundo devolve a foto, quando Handset.CameraOpen já é false. Ela é um PhotoInfo: `PhotoInfo.Number`, `PhotoInfo.Width` e `PhotoInfo.Height`, ou null se ninguém tirou nenhuma. |
| `Handset.Notify(title, text)` | Manda um alerta, junto com os do próprio portátil. Devolve false se o jogador não deixou. |
| `Handset.Keep(key, value)`, `Handset.Kept(key)` | Guarda um texto por nome, e devolve ele depois, ou null. O Keep devolve false quando não cabe mais nada. |
| `Handset.KeptKeys()`, `Handset.Forget(key)` | Os nomes do que está guardado, e apaga um deles. |
| `Handset.Background(on)` | Diz se o app tem alguma coisa para fazer enquanto está fechado. |

Um app pequeno, sem a biblioteca de páginas, fica assim. Como ele não tem uma `Page`, precisa de um script próprio para começar, e entrega a janela dele ao portátil com Handset.Screen antes de mostrar.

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

Para testar, é igual a qualquer outro app: no emulador do Virtual Studio ou no seu próprio portátil ([](jsc:phone_apps_made)).

## Se algo der errado

> [!PROBLEM] Todos os números do lugar são 0.
> O jogador ainda não disse sim. Chame `Handset.Ask("location")` até ele devolver um sim.

> [!PROBLEM] `Handset.Ask` devolve 2, e ninguém perguntou nada ao jogador.
> Ele já tinha dito não, ou o portátil não consegue: não tem câmera, ou a localização está desligada nos ajustes dele.

> [!SEE] jsc:sigma_phone_apps, jsc:sigma_reference_phone
