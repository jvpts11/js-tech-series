---
section: library_readings
order: 460
---
# Sensors: what the sensors around the machine read

A sensor is a block that reads something of the world, such as the smoke or the heat of a fire. A program reads the sensors around its machine through Sensors, a built-in type of System.Machine: write using System.Machine.\*; at the top of the file. Sensors came with Sigma# 3 ([](jsc:sigma_version_three)).

A sensor joins the machine through a Redstone Interface, the small block that a computer's programs reach by its name ([](jsc:redstone_interfaces)). To set one up:

1. Place the Redstone Interface with its lens toward the sensor.
2. Link the interface to the computer with a peripheral cable.
3. Name the interface in its window, such as Boiler. That is the name you give to Sensors.Read.

What can stand in front of the lens? J's Core's Smoke Detector and Heat Detector ([](jscore:fire_detectors)), the machines of the series, which say their own numbers, and any sensor another mod builds on J's Core.

{{table}} shows the members of Sensors:

Table: Sensors members

| Member | What it gives |
| --- | --- |
| `Sensors.Read(name)` | What the sensor in front of the interface with that name reads, as a List of SensorReading records. The list is empty when nothing there reads anything, and the call gives null when no interface has that name. |
| `Sensors.Names()` | A List with the names of the interfaces that have a sensor in front of them. |

Each reading comes in this record:

Table: Records of Sensors

| Record | Fields | What each field holds |
| --- | --- | --- |
| `SensorReading` | `SensorReading.Name, SensorReading.Value, SensorReading.Least, SensorReading.Most, SensorReading.Unit` | Name: what it reads. Value: the reading now. Least and Most: the span the reading runs over. Unit: the unit of the value, or empty text when it has none. |

A sensor can read several things at once, and each is a reading of its own: a Heat Detector gives Alarm, which is 1 while it calls, and Temperature, in kelvin. The redstone a sensor gives says one of them as a strength from 0 to 15; a program reads them all, as numbers.

These lines print everything the sensor in front of the interface Boiler reads:

```sgs Boiler.sgs
List<SensorReading> readings = Sensors.Read("Boiler");
if (readings != null) {
    foreach (SensorReading reading in readings) {
        Console.PrintLine(reading.Name + ": " + reading.Value + " " + reading.Unit);
    }
}
```

> [!DEFINE] Sensor
> A block that reads something of the world and gives it as a signal.

## If something goes wrong

> [!PROBLEM] Sensors.Read gives null.
> No Redstone Interface linked to this machine has that name. Check the name in its window, and its cable.

> [!PROBLEM] Sensors.Read gives an empty list.
> The interface's lens does not face a sensor. Break the interface and place it again, looking at the sensor.

> [!SEE] jsc:redstone_interfaces, jsc:redstone_library
