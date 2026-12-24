---
section: examples_network
order: 503
---
# Barramentos

Um barramento é uma peça fina na face de um cabo de dados, que leva itens entre a rede e o baú ou a máquina em que encosta ([](jsc:buses)). Cada um pode ter um nome, que você dá na janela dele. Este exemplo procura quatro barramentos pelo nome e ajusta eles, como você faria à mão nas janelas.

Cada ajuste devolve o próprio barramento, então dá para emendar um no outro na mesma linha. E o barramento guarda o que foi ajustado, por isso um programa assim roda uma vez só, e não a cada tick.

## O programa

```sgs Buses.sgs
using System.*;
using System.IO.*;
using System.Network.*;
namespace Corpus;
class BusCorpus {
    static void Main() {
        Bus ore = bus("Ore in");
        if (ore != null) {
            ore.On().Continuous().Only("iron_ore, coal").Keep(16).Max(64).Priority(5);
            ore.WhenStock("iron_ore", 512).Between(18, 6);
            Console.PrintLine(ore.Name + " is set");
        }
        Bus spare = bus("Spare in");
        if (spare != null) {
            spare.AllBut("dirt").Tag("c:ores").Fuzzy(true).WhenStockTag("c:ores", 4096);
            if (ore != null) {
                spare.After(ore);
            }
            spare.OnDemand().Off();
            Console.PrintLine(spare.Name + " is set");
        }
        Bus coal = Bus.Named("Coal in");
        if (coal != null) {
            BusItem lump = coal.Only("coal, charcoal").Item("coal").Keep(16).Max(64);
            Console.PrintLine(lump.Bus + " keeps " + lump.Item);
        }
        Bus wall = Bus.Named("Chest wall");
        if (wall != null) {
            wall.ReadOnly();
            Console.PrintLine(wall.Name + " is read only");
        }
    }
}
```

Ele pula os barramentos que não acha, então basta um para ver ele funcionando: dê o nome Ore in a um Barramento de Importação, rode o programa e abra a janela do barramento. Os ajustes vão estar lá, marcados com o nome do programa.

O que dá para ajustar depende da era do barramento, e um ajuste que ele não tem para o programa ([](jsc:buses_by_era)). A {{table}} diz para qual barramento cada parte foi escrita.

Table: Os barramentos do exemplo

| Nome | O que ele precisa ser |
| --- | --- |
| `Ore in` | Um Barramento de Importação ou de Exportação Standard, ou mais novo: os mais antigos não têm horário nem condição de estoque. |
| `Spare in` | Um Advanced ou um Exa: só eles têm tags e a busca aproximada. |
| `Coal in` | Um Transition: só ele define quanto manter e quanto mover para cada item. |
| `Chest wall` | Um Barramento de Armazenamento Externo da era Legacy em diante. |

## O que cada linha faz

Table: As linhas do programa

| Linha | O que faz |
| --- | --- |
| `bus("Ore in")` | Procura o barramento chamado Ore in, ou devolve null se nenhum desta rede tem esse nome. |
| `if (ore != null)` | Confere se o barramento foi achado, antes de usar qualquer ajuste. |
| `On(), Continuous(), Only(...)` | Liga o barramento, deixa ele trabalhando o tempo todo, e só deixa passar os itens da lista. |
| `Keep(16), Max(64), Priority(5)` | Define quantos de um item ficam no baú em que o barramento encosta, quantos ele move por vez, e qual barramento vai primeiro: o número maior passa na frente. |
| `WhenStock("iron_ore", 512)` | O barramento só trabalha enquanto a rede tem menos de 512 desse item. |
| `Between(18, 6)` | Ele só trabalha entre essas duas horas do dia, aqui das seis da tarde às seis da manhã. |
| `AllBut(...), Tag(...), Fuzzy(true)` | Deixa passar tudo menos os itens da lista, coloca uma tag de itens no filtro, e aceita o item com qualquer dano. |
| `WhenStockTag("c:ores", 4096)` | O mesmo que o WhenStock, somando todos os itens da tag. |
| `After(ore)` | Este barramento espera até o outro ficar um tempo sem fazer nada. |
| `OnDemand(), Off()` | O barramento só trabalha enquanto o cabo dele recebe um sinal de redstone, e depois é desligado. O On liga de novo. |
| `coal.Only(...).Item("coal")` | Coloca dois itens no filtro e pega um deles, para o Keep e o Max valerem só para esse. |
| `lump.Bus, lump.Item` | O nome do barramento e o do item desses ajustes. |
| `wall.ReadOnly()` | A rede só pode tirar itens daquele inventário. Com o WriteOnly ela só pode colocar, e com o ReadWrite, os dois. |

## Se algo der errado

> [!PROBLEM] O programa não mostra nada.
> Nenhum barramento desta rede tem um desses nomes, então todos os valores vêm null. Dê o nome a um barramento na janela dele, escrito do mesmo jeito.

> [!PROBLEM] O Between recebe uma hora fora de 0 a 23, e o programa para com uma mensagem como "25 não é uma hora do dia".
> Use só horas de 0 a 23.

> [!PROBLEM] Um barramento não aceita um ajuste, e o programa para nessa linha com a mensagem dele.
> Ele é de uma era que não tem esse ajuste. Tire a linha, ou use um barramento que tenha.

> [!SEE] jsc:buses, jsc:sigma_library
