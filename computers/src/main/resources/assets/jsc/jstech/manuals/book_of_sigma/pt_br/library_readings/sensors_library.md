---
section: library_readings
order: 460
---
# Sensors: o que os sensores em volta leem

Um sensor é um bloco que mede alguma coisa do mundo, como a fumaça ou o calor de um incêndio. Com o Sensors, o seu programa lê os sensores em volta da máquina em que ele roda. O Sensors já vem na biblioteca, em System.Machine, então escreva using System.Machine.\*; no topo do arquivo. Ele existe desde o Sigma# 3 ([](jsc:sigma_version_three)).

Quem liga o sensor à máquina é uma Interface de Redstone, aquele bloquinho que os programas encontram pelo nome ([](jsc:redstone_interfaces)). Para preparar uma, você deve:

1. Colocar a Interface de Redstone com a lente virada para o sensor.
2. Ligar a interface ao computador com um cabo periférico.
3. Dar um nome à interface na janela dela, como Boiler. É esse nome que você passa para o Sensors.Read.

E o que pode ficar na frente da lente? O Detector de Fumaça e o Detector de Calor do J's Core ([](jscore:fire_detectors)), as máquinas da série, que informam os números delas, e qualquer sensor que outro mod faça em cima do J's Core.

A {{table}} mostra os membros do Sensors:

Table: Membros do Sensors

| Membro | O que devolve |
| --- | --- |
| `Sensors.Read(name)` | O que o sensor na frente da interface com esse nome está lendo, como uma List de records SensorReading. A lista vem vazia quando não tem nada para ler ali, e vem null quando nenhuma interface tem esse nome. |
| `Sensors.Names()` | Uma List com os nomes das interfaces que têm um sensor na frente. |

Cada leitura vem neste record:

Table: Records do Sensors

| Record | Campos | O que cada campo guarda |
| --- | --- | --- |
| `SensorReading` | `SensorReading.Name, SensorReading.Value, SensorReading.Least, SensorReading.Most, SensorReading.Unit` | Name: o que está sendo medido. Value: a leitura de agora. Least e Most: o menor e o maior valor da escala. Unit: a unidade do valor, ou um texto vazio quando não tem uma. |

Um mesmo sensor pode medir mais de uma coisa, e cada uma é uma leitura separada. O Detector de Calor, por exemplo, dá Alarm, que vale 1 enquanto ele apita, e Temperature, em kelvin. O sinal de redstone de um sensor só consegue dizer uma dessas leituras, como uma força de 0 a 15, já um programa lê todas, em números de verdade.

Estas linhas escrevem tudo o que o sensor na frente da interface Boiler lê:

```sgs Boiler.sgs
List<SensorReading> readings = Sensors.Read("Boiler");
if (readings != null) {
    foreach (SensorReading reading in readings) {
        Console.PrintLine(reading.Name + ": " + reading.Value + " " + reading.Unit);
    }
}
```

> [!DEFINE] Sensor
> Um bloco que mede alguma coisa do mundo e informa o resultado como um sinal.

## Se algo der errado

> [!PROBLEM] Sensors.Read devolve null.
> Nenhuma Interface de Redstone ligada a esta máquina tem esse nome. Confira o nome na janela dela, e o cabo também.

> [!PROBLEM] Sensors.Read devolve uma lista vazia.
> A lente da interface não está virada para um sensor. Quebre a interface e coloque de novo, olhando para o sensor.

> [!SEE] jsc:redstone_interfaces, jsc:redstone_library
