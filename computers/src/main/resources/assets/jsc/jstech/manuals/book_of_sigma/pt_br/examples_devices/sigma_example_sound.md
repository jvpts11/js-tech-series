---
section: examples_devices
order: 507
---
# Som

O Sound faz a máquina apitar, tocar uma melodia ou tocar uma música dos discos dela. Este exemplo usa as quatro chamadas de som, e mais um alto-falante, que ele procura pelo nome. Com som, um programa consegue avisar que um craft terminou, ou que a energia acabou, mesmo com você olhando para outro lado.

O bipe sai pelo alto-falante do gabinete, e um bipe novo corta o anterior. A melodia sai pela placa de som, que toca todas as notas de um acorde. Já uma música do disco sai pelo monitor e pelos alto-falantes ligados ao computador.

## O programa

```sgs Sound.sgs
using System.*;
using System.IO.*;
using System.Sound.*;
namespace Corpus;
class SoundCorpus {
    static void Main() {
        Sound.Beep(880, 200);
        bool tune = Sound.Tones("C4:250 E4 G4 C4+E4+G4:500");
        Sound.Stop();
        bool song = Sound.Play("Users/Public/Music/intro.ogg");
        Speaker desk = Speaker.Named("Desk left");
        if (desk != null) {
            bool alone = desk.Play("Users/Public/Music/alarm.wav");
            Console.PrintLine(desk.Name + alone);
        }
        Console.PrintLine("" + tune + song);
    }
}
```

Para o bipe e a melodia, basta o computador. Para as músicas, ele precisa de um monitor ligado, dos dois arquivos no disco e, se for um Legacy, também de uma placa de som ([](jsc:sound_cards)). Troque os dois caminhos por músicas que você tenha, como as que o Soundfoundry baixou ([](jsc:soundfoundry)). E, para a última parte, ligue um alto-falante e dê a ele o nome Desk left na janela dele ([](jsc:speakers)).

Quando você roda, ouve um bipe, depois a melodia, com a música junto. A última linha que aparece é truetrue, se as duas tocaram.

## O que cada linha faz

Table: As linhas do programa

| Linha | O que faz |
| --- | --- |
| `Sound.Beep(880, 200)` | Apita em 880 hertz por 200 milissegundos. |
| `Sound.Tones(...)` | Toca uma melodia: C4 por 250 milissegundos, depois E4 e G4, e então o acorde C4, E4 e G4 por 500 milissegundos. Responde true se a melodia tocou. |
| `Sound.Stop()` | Para as músicas que os programas da máquina estão tocando, para a próxima começar no silêncio. |
| `Sound.Play(...)` | Toca uma música dos discos da máquina. Responde false se não der para tocar. |
| `Speaker.Named("Desk left")` | Procura um alto-falante ligado à máquina pelo nome exato. Se nenhum tem esse nome, devolve null. |
| `desk.Play(...)` | Toca uma música só por esse alto-falante, e responde true se tocou. |
| `desk.Name` | O nome do alto-falante. |

Nenhuma dessas chamadas espera o som acabar. O programa continua na mesma hora, então ele pode terminar com a música ainda tocando.

> [!DEFINE] Bipe
> Um som simples, em um tom só, por um tempo definido.

> [!DEFINE] Tom
> O quanto um som é agudo ou grave, medido em hertz. O tom de 440 hertz é a nota A4, um lá.

> [!DEFINE] Nota
> Um tom com nome, como C4, que uma melodia pode tocar.

> [!DEFINE] Acorde
> Várias notas tocadas juntas, escritas com sinais de mais, como C4+E4+G4.

> [!DEFINE] Alto-falante
> Um bloco que faz som para a máquina.

> [!DEFINE] Gravação
> Um arquivo de música no disco da máquina, como um .ogg ou um .wav.

## Se algo der errado

> [!PROBLEM] O Tones responde false, e nenhuma melodia toca.
> Confira se o som da máquina está ligado, e se o volume está acima de 0.

> [!PROBLEM] A melodia tem uma palavra que não é uma nota, e o programa para com uma mensagem que termina em "não é uma nota".
> Escreva notas como C4, um tom em hertz, ou R para uma pausa.

> [!PROBLEM] No alto-falante do gabinete, um acorde toca só a primeira nota.
> O computador está sem placa de som. Coloque uma, e a melodia passa a sair por ela, com o acorde inteiro.

> [!PROBLEM] O Speaker.Named devolve null, porque nenhum alto-falante tem esse nome.
> Teste se o valor não é null antes de usar, e confira o nome, com as maiúsculas também.

> [!PROBLEM] O Play responde false para um arquivo que não existe ou que não dá para tocar.
> Confira o caminho, o tipo do arquivo, e se tem um monitor ligado ao computador.

> [!PROBLEM] Um bipe pede um tom abaixo de 20 ou acima de 20.000 hertz.
> O bipe fica no limite mais próximo, então use um tom de 20 a 20.000 hertz.

> [!SEE] jsc:soundfoundry, jsc:sigma_library
