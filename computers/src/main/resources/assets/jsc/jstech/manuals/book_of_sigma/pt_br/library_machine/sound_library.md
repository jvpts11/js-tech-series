---
section: library_machine
order: 453
---
# Sound: bipes, melodias, músicas e alto-falantes

Uma máquina faz som pelo alto-falante do gabinete, e pela placa de som dela ou pelo som da placa-mãe. O Sound cuida da máquina inteira: com ele, um programa apita quando algo dá errado, toca uma melodia própria, ou toca uma música do disco. Já o Speaker é um alto-falante só, que você acha pelo nome. As peças estão explicadas em [](jsc:sound_cards) e [](jsc:speakers).

O Sound e o Speaker chegaram na versão 2, e existem tanto no Sigma quanto no Sigma#. No Sigma#, eles ficam em System.Sound. Para um bipe, basta o computador. Já uma música precisa de um monitor ligado, que é por onde ela sai, e, em uma máquina Legacy, também de uma placa de som. Um servidor em um rack não faz som.

```sgs Alarm.sgs
using System.IO.*;
using System.Sound.*;

namespace Garage;

class Alarm
{
    static void Main()
    {
        Sound.Beep(880, 200);
        if (!Sound.Tones("C4:250 E4 G4 C4+E4+G4:500"))
        {
            Console.PrintLine("The sound of this machine is off");
        }
        Speaker desk = Speaker.Named("Desk left");
        if (desk != null)
        {
            desk.Play("C:/Users/Public/Music/alarm.wav");
        }
    }
}
```

> [!DEFINE] Hertz
> Quantas vezes por segundo uma onda de som se repete. Quanto maior o número, mais agudo o som.

> [!DEFINE] Voz
> Um som que a placa de som consegue tocar ao mesmo tempo que os outros.

> [!DEFINE] Gravação
> Um arquivo de música no disco da máquina.

> [!DEFINE] Nota
> Um som com nome: uma letra de A a G, um sustenido ou bemol se houver, e uma oitava de 0 a 8. O C é o dó, o D é o ré, e assim por diante.

A {{table}} mostra os membros do Sound:

Table: Os membros do Sound

| Membro | O que faz |
| --- | --- |
| `Sound.Beep(hertz, millis)` | Apita nesse tom, por essa quantidade de milissegundos (ms). |
| `Sound.Tones(tune)` | Toca uma melodia, escrita em notas. Devolve verdadeiro se tocou. |
| `Sound.Play(path)` | Toca uma música do disco da máquina. Devolve verdadeiro se tocou. |
| `Sound.Stop()` | Para as músicas que os programas estão tocando. |

Já um alto-falante ligado à máquina toca sozinho com estes membros:

Table: Os membros do Speaker

| Membro | O que faz |
| --- | --- |
| `Speaker.Named(name)` | O alto-falante com esse nome, ligado a esta máquina, ou null se não há nenhum. |
| `Speaker.Name` | O nome do alto-falante. |
| `Speaker.Play(path)` | Toca uma música só por esse alto-falante. Devolve verdadeiro se tocou. |

Nenhum deles espera o som acabar: o programa continua na mesma hora. Tocar uma música custa 50 instruções, e o resto custa 5.

O Beep sai pelo alto-falante do gabinete. Um bipe novo corta o anterior, e, de vários no mesmo tick, só o primeiro é ouvido. O tom fica entre 20 e 20.000 hertz (Hz), e a duração, entre 1 e 60.000 milissegundos (ms).

## Melodias

Uma melodia é uma fila de itens, separados por espaços ou vírgulas. Por exemplo, C4:250 E4 G4 C4+E4+G4:500 toca três notas e depois um acorde.

A {{table}} mostra os itens de uma melodia.

Table: Os itens de uma melodia

| Item | O que significa |
| --- | --- |
| `C4` | Uma nota: uma letra de A a G, e depois a oitava, de 0 a 8. |
| `F#3, Bb5` | Um sustenido, com #, ou um bemol, com b. |
| `440` | Um tom em hertz, acima de 0 e até 20000. |
| `R` | Uma pausa: silêncio pelo tempo do item. |
| `C4+E4+G4` | Notas tocadas juntas, em um acorde de até 16 notas. |
| `:250` | A duração em milissegundos, de 1 a 60.000, depois do item. |

Um item sem duração dura o mesmo que o anterior, e o primeiro dura 250 milissegundos. Uma melodia tem no máximo 1.024 itens.

Cada nota de um acorde usa uma voz da placa de som. Uma máquina sem placa de som toca só a primeira nota de cada acorde, pelo alto-falante do gabinete. E uma melodia nova entra no lugar da que os seus programas estavam tocando.

## Músicas

O Play lê uma música dos discos da máquina, com os mesmos caminhos que o File usa ([](jsc:files_and_file_handles)). Ele devolve falso quando o arquivo não é uma música, quando a máquina não toca músicas, quando o volume é 0, ou quando o servidor não guarda mais aquela gravação. Um Play novo troca a música que os programas estavam tocando.

Todo som sai no volume da máquina, e todos param quando ela desliga. Um som que não acha nenhuma voz livre pega a voz do som mais antigo.

Um alto-falante é achado pelo nome exato, com maiúsculas e tudo. Então dê um nome a ele antes, na janela dele ([](jsc:speakers)).

## Se algo der errado

> [!PROBLEM] O programa para e diz que o item não é uma nota.
> Escreva cada item como uma nota, um tom em hertz, ou R para uma pausa. Uma nota precisa da oitava, então escreva C4, e não C.

> [!PROBLEM] O Sound.Tones devolve falso.
> O som da máquina está desligado, ou ela não faz som. Confira se o som está ligado. Um programa que começa muitas melodias no mesmo segundo também recebe um não.

> [!PROBLEM] O Sound.Play devolve falso.
> Confira se o arquivo é uma música, se o volume está acima de 0, se há um monitor ligado ao computador, e se o servidor ainda guarda a gravação.

> [!PROBLEM] O Speaker.Named devolve null.
> Nenhum alto-falante ligado a esta máquina tem exatamente esse nome. Confira letra por letra.

> [!PROBLEM] O programa para e diz que esta máquina não consegue alcançar Sound.
> O programa está rodando em um servidor de rack. Rode ele em um computador.

> [!SEE] jsc:sound_cards, jsc:speakers
