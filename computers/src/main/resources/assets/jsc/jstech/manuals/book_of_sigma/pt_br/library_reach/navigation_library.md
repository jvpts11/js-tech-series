---
section: library_reach
order: 468
---
# Navigation: pilotar a estrutura em que o seu computador está

Uma estrutura móvel é um grupo de blocos que se move inteiro, com você e os seus computadores a bordo: uma nave do J's Space, por exemplo. Um computador construído em uma consegue pilotar ela. O seu programa diz ao piloto automático para onde ir, e lê o que um sensor de voo leria no lugar em que o computador está. Quem faz isso é o Navigation, que fica em System.Navigation e chegou com a versão 3 do Sigma#.

Essas estruturas são do J's Core, e quem constrói elas são os outros mods da série. Uma contraption do Create e uma nave do Create Aeronautics são outra coisa: um computador a bordo delas lê onde está, mas não consegue pilotar ([](jscore:create_and_sable)).

```sgs Patrol.sgs
if (Navigation.Aboard && !Navigation.Piloted) {
    Navigation.HoldAltitude(120, 4);
}
```

Estas linhas mantêm a estrutura a 120 metros de altura, indo para lá a no máximo 4 metros por segundo, a não ser que algo já esteja pilotando ela. Elas funcionam em qualquer programa, porque o piloto automático continua mesmo depois que um programa de console acaba. Já um programa que precisa decidir no caminho, como pousar quando o combustível está no fim, tem que ficar no ar ([](jsc:sigma_entry_points)).

A {{table}} mostra as leituras do Navigation:

Table: As leituras do Navigation

| Membro | O que devolve |
| --- | --- |
| `Navigation.Aboard` | Diz se o computador está em uma estrutura móvel. |
| `Navigation.Piloted` | Diz se há um piloto automático pilotando ela. |
| `Navigation.X, Navigation.Z` | Onde o computador está no mundo, para leste e para sul, em metros. |
| `Navigation.Altitude` | A altura em que ele está, em metros. |
| `Navigation.Pressure` | A pressão do ar ali, em quilopascais. |
| `Navigation.Speed` | A velocidade, em metros por segundo. |
| `Navigation.Climb` | A velocidade de subida, em metros por segundo. Fica abaixo de zero quando ela desce. |
| `Navigation.Pitch, Navigation.Roll` | Quanto o nariz está para cima, e quanto ela está inclinada para o lado, em graus. |
| `Navigation.Heading` | Para onde ela aponta, em graus, contando do norte e girando pelo leste. |
| `Navigation.AboveGround, Navigation.ClearAhead` | A que distância está o chão, para baixo, e a que distância está o primeiro bloco sólido, para a frente, em metros, até 64. |

Um metro é um bloco. Todas as leituras são double, menos Aboard e Piloted. E, para pilotar, o seu programa dá estes comandos:

Table: Os comandos do Navigation

| Membro | O que faz |
| --- | --- |
| `Navigation.GoTo(x, y, z, speed)` | Voa até esse lugar do mundo, e fica parada lá. |
| `Navigation.HoldAltitude(y, speed)` | Mantém essa altura, e deixa os outros controles com quem está no leme. |
| `Navigation.FollowRoute(points, speed, loop)` | Voa até cada ponto, um depois do outro. Com loop verdadeiro, ela recomeça; se não, fica parada no último. |
| `Navigation.Dock(x, y, z, speed)` | Atraca na garra de outra estrutura, nesse lugar do mundo. |
| `Navigation.Release()` | Desliga o piloto automático. |

Cada comando devolve verdadeiro se o computador está em uma estrutura para pilotar, e falso se está no chão. No chão, as leituras são as do lugar em que o computador está, parado. Um comando novo entra no lugar do anterior. A velocidade é a máxima a que o piloto automático vai, de 0.01 a 100000 metros por segundo, e qualquer outra para o programa. Cada leitura custa 5 instruções e cada comando custa 100, então dê o comando uma vez só, e não a cada tick.

O piloto automático vai em linha reta até o lugar que você disse, e não procura um jeito de desviar do que estiver no meio. Então vá lendo o ClearAhead e o AboveGround no caminho, ou mande ela subir primeiro e atravessar depois, com o FollowRoute.

Uma rota é uma List<double> de pontos, cada um escrito como x, y e z, com até 256 pontos. O Dock devolve falso quando nenhuma outra estrutura tem uma garra naquele lugar. Quando tem, o piloto automático chega devagar, de frente para a garra, e solta os controles quando as duas se prendem. E quem está no leme continua no comando, não importa o que o piloto automático esteja fazendo.

> [!DEFINE] Piloto automático
> A parte de uma estrutura móvel que usa os motores dela para ir até um lugar, uma altura ou uma garra, para você não precisar segurar o leme.

## Se algo der errado

> [!PROBLEM] Todos os comandos devolvem falso.
> O computador não está em uma estrutura móvel. Construa ele em uma, e confira o Navigation.Aboard.

> [!PROBLEM] A estrutura não se mexe.
> Ela precisa de motores que empurrem para o lado em que você mandou ela ir.

> [!PROBLEM] O programa para e diz que o número não é uma velocidade que um piloto automático aceita.
> Passe uma velocidade de 0.01 a 100000. Para deixar a estrutura parada onde está, use o GoTo com o lugar em que ela já está.

> [!PROBLEM] O programa para e diz que uma rota tem de 1 a 256 pontos, cada um escrito como o seu x, y e z.
> A lista está vazia, ou os números dela não vêm de três em três. Coloque x, y e z para cada ponto, nessa ordem.

> [!SEE] jscore:create_and_sable, jsc:sensors_library, jsc:signals_library
