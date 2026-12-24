---
section: credits_and_costs
order: 481
---
# Quanto custa cada chamada

É por meio de chamadas que um programa chega no computador, na rede e nos outros computadores. Cada chamada custa a instrução dela mais um preço, e tudo sai dos créditos do computador ([](jsc:credits_per_tick)). O preço depende do trabalho que ela dá, então ler um arquivo inteiro custa mais do que ler um nome.

Você não precisa decorar nada disso. O Virtual Studio mostra o preço de cada chamada nas sugestões enquanto você escreve ([](jsc:sigma_editors)), e esta página tem todos eles. O preço só começa a importar quando o programa faz algo a cada tick: 200 instruções uma vez não são nada, mas 200 instruções por tick podem ser tudo o que um computador antigo tem.

O preço tem três partes. A fixa é sempre cobrada. A segunda é por linha: uma linha é um item da list que a chamada devolve, como um nome de arquivo. E a terceira é por bloco: um bloco são 4.096 bytes, ou 4 quilobytes (KB), que a chamada lê ou grava, e um pedaço de bloco conta como um inteiro.

Uma chamada que só mexe no próprio programa é grátis, ou seja, só paga a instrução dela. Escrever no console e ler o que foi digitado é grátis, e consultar o nome e os argumentos do próprio programa também. Só que percorrer um texto ou uma list grande tem preço: a chamada custa uma instrução a mais para cada 64 letras ou posições por onde ela passa.

## Os níveis de preço

Toda chamada tem o preço de um destes níveis, que são os mesmos em qualquer computador.

A {{table}} mostra os níveis de preço.

Table: Os níveis de preço

| Nível | Preço em instruções | Para que serve |
| --- | --- | --- |
| Consultar | 5 | olhar algo que o computador já sabe sobre ele mesmo |
| Consultar a rede | 10 | olhar algo que a rede já sabe |
| Juntar | 30 | juntar o que o computador tem: os discos, os programas e o que está rodando |
| Ler | 50 | ler de um disco ou da rede |
| Ler, por 4 KB | 1 | somado à leitura para cada bloco lido |
| Gravar | 100 | gravar, que é algo que não dá para desfazer |
| Gravar, por 4 KB | 2 | somado à gravação para cada bloco gravado |
| Desenhar | 50 | mudar o que uma janela mostra, porque o computador precisa desenhar ela de novo |
| Desenhar, por KB | 10 | somado para cada quilobyte de um valor dado a um componente de janela, contado em blocos inteiros de 4 KB |
| Pedir | 200 | pedir para a rede fazer um trabalho |
| Iniciar uma thread | 49 | iniciar uma thread, além da própria chamada |
| Chamada por um Gateway | 100 | chamar um computador de outro mod por meio de um Gateway |
| Cada argumento por um Gateway | 5 | para cada valor passado por um Gateway |
| Mensagem por um Gateway | 20 | dizer algo a um computador por um Gateway, ou ligar e desligar ele |

Uma exceção também tem preço: um throw custa 50 instruções, e mais 5 instruções para cada chamada que ele deixa para trás ([](jsc:sigma_exceptions)).

## Programas e processos

Table: Chamadas de programas e processos

| Chamada | Preço em instruções |
| --- | --- |
| `Program.SetName(name)` | grátis |
| `Program.Name, Program.Args, Program.Current, Program.LastError(), Program.DroppedEvents` | grátis |
| `Program.Exit(code)` | grátis |
| `Program.OnMessage(handler)` | grátis |
| `Program.Start(path)` | 200, e as formas mais longas, com argumentos e prioridade, custam o mesmo. |
| `Program.Shell(line)` | 200, mais 1 por linha |
| `Process.Id, Process.Name, Process.Host` | grátis |
| `Process.Running` | 5 |
| `Process.ExitCode` | 5 |
| `Process.Wait()` | grátis, e a forma com ticks também. |
| `Process.Kill()` | 10 |
| `Process.Output()` | 50, mais 1 por linha |
| `Process.Send(number, text)` | 10 |
| `Thread.Start(action)` | 49 |
| `Thread.Sleep, Thread.Yield, Thread.Join, Thread.Stop` | grátis |
| `Thread.Id, Thread.Running, Thread.Current` | grátis |

## Arquivos e pastas

Um arquivo aberto com File.Open é lido para a memória do próprio programa. Por isso, ler e escrever nele é grátis até o Close, que manda tudo para o disco.

Table: Chamadas de arquivos e pastas

| Chamada | Preço em instruções |
| --- | --- |
| `File.Exists, Directory.Exists` | 10 |
| `File.Size, File.Changed` | 5 |
| `File.Read, File.TryRead, File.Open` | 50, mais 1 por bloco |
| `File.Write, File.Append, FILE.Close()` | 100, mais 2 por bloco |
| `File.Delete, File.Move, File.MkDir, Directory.Make, Directory.Delete` | 100 |
| `File.List, Directory.Files, Directory.Folders` | 50, mais 1 por linha |
| `File.Watch(path, handler)` | grátis |
| `FILE.ReadLine, FILE.Read, FILE.Scan, FILE.Write, FILE.Seek` | grátis |
| `Path.Combine, Path.FileName, Path.Extension, Path.Folder` | grátis |
| `Settings.Get, Settings.Names` | 50 |
| `Settings.Set, Settings.Remove` | 100 |
| `Settings.Path` | 5 |

## O computador e a rede

Table: Chamadas do computador, da rede e de outros computadores

| Chamada | Preço em instruções |
| --- | --- |
| `Computer.Name, Cpu, Os, RamMb, FreeRamMb, Online` | 5 |
| `Computer.Disks, Programs, Processes` | 30 |
| `Network.Online, Network.Current, Network.Computer(name)` | 10 |
| `Network.Capacity, Network.Used, Network.Total(name)` | 50 |
| `Network.Computers, Network.Find(name), Network.Servers, Network.Stock, Network.Types` | 50, mais 1 por linha |
| `Network.Watch, WatchBelow, WatchAbove, OnEvent` | grátis |
| `Network.SendTo, Network.SendAllTo` | 200 |
| `Mainframe.Online, Mainframe.PeakToday` | 10 |
| `Mainframe.Stats(type)` | 50 |
| `Mainframe.Work()` | 50, mais 1 por linha |
| `RemoteComputer.Start(path)` | 200 |
| `RemoteComputer.Shell(line)` | 200 |
| `RemoteComputer.Send(number, text)` | 10 |
| `RemoteComputer.Processes()` | 50, mais 1 por linha |
| `Supercomputers.WeatherToday()` | 10 |
| `Supercomputers.Top500()` | 50, mais 1 por linha |
| `Gateway.Online, Current, Names, Select` | 5 |
| `Gateway.Computers, Gateway.Peripherals` | 30, mais 1 por linha |
| `Gateway.Call(peripheral, method)` | 100, mais 5 para cada valor passado |
| `Gateway.Send(number, text)` | 20 |
| `Gateway.TurnOn, Shutdown, Reboot` | 20 |
| `Gateway.OnMessage(handler)` | grátis |

As Operações da rede, a linguagem de consulta dela e as mensagens são o que vai mais longe, por isso custam mais:

Table: Operações, IQL e mensagens

| Chamada | Preço em instruções |
| --- | --- |
| `Operations.Pull, Push, Craft, Update, Send, Receive` | 200 |
| `Operations.Cancel, Reprioritise, Pause, Resume, Retry, Lock, Unlock, Compose` | 200 |
| `Operations.Sample, Train, Infer, Load, Unload` | 200 |
| `Operations.Get(id)` | 50 |
| `Operations.List()` | 50, mais 1 por linha |
| `Operations.OnSettled(handler)` | grátis |
| `Iql.Run, Query, Exec, RunFile, e as mesmas em uma IqlConnection` | 100, mais 1 por linha |
| `Iql.Connect(name)` | 10 |
| `EventLog.Write(level, text)` | 100 |
| `Channel.Send(name, value)` | 200 |
| `Channel.Listen, Channel.Close` | grátis |
| `Port.Connect, Port.SendTo, Connection.Send, Connection.Close` | 200 |
| `Port.Listen, Port.Bind, Port.Close` | grátis |
| `Http.Get, Post, Put, Patch, Delete, Head, Options, Send` | 200 |
| `Http.Serve, Http.ServeSecure, e o que um servidor escuta` | grátis |
| `HttpRequest.Respond(status, text)` | 200 |

## O que o computador mede e comanda

Table: Leituras, som e dispositivos

| Chamada | Preço em instruções |
| --- | --- |
| `Power, Thermal, Wireless e Navigation, cada valor lido` | 5 |
| `DiskHealth.Of(drive), Sensors.Read(name), Signals.Radio(name), Signals.Send(name, value)` | 5 |
| `DiskHealth.All(), Sensors.Names(), Signals.Heard()` | 30 |
| `Calendar.Hour e os outros valores dele` | 5 |
| `Time.Tick, Time.DayTime, Time.Day, Stopwatch` | grátis |
| `Navigation.GoTo, HoldAltitude, FollowRoute, Dock, Release` | 100 |
| `Redstone.Named, In, Out, Level` | 5 |
| `Bus.Named e cada configuração de um Bus` | 10 |
| `CraftInterface.Named, CraftRouter.Named e cada configuração deles` | 10 |
| `Sound.Beep, Sound.Tones, Sound.Stop, Speaker.Named` | 5 |
| `Sound.Play(file), Speaker.Play(file)` | 50 |
| `Rotation, Scanner e Train, cada chamada e valor` | 5 |
| `Uplink.Named, Uplink.Keep, Uplink.Stock` | 5 |
| `Uplink.Order(item, amount)` | 100 |
| `MeNetwork e RsNetwork: Nearest, Count, Items, Energy, CraftingCpus` | 10 |
| `MeNetwork e RsNetwork: Craft, Insert, Extract` | 100 |
| `Done, Brought e Failure de um craft pedido a eles` | 5 |
| `Miner.Status e os outros valores dele` | 5 |
| `Miner.Start, Stop, SetAddress, UsePool, MineAlone` | 100 |
| `Wallet.Balance, Chain.Height, Chain.Difficulty, Chain.Reward, Pool.Of` | 10 |
| `Wallet.Address(path)` | 50 |
| `Pool.Names()` | 30 |
| `Wallet.Send(path, to, amount, label)` | 200 |

## Janelas

Criar um widget e ler o que ele guarda é grátis. O que custa é mudar ele, porque o computador precisa desenhar tudo de novo para quem está olhando a janela.

Table: Chamadas de janelas

| Chamada | Preço em instruções |
| --- | --- |
| `new Button(text), e qualquer outro widget` | grátis |
| `Ler um valor, como box.Text` | grátis |
| `Escrever um valor, como label.Text = "ready"` | 50 |
| `Add e Clear de qualquer widget, cada traço em um Canvas, OperationView.Show` | 50 |
| `Window.Show(), MessageBox.Show(title, text), e o Show de um diálogo de arquivo` | 100 |
| `Window.Close()` | 50 |
| `GenericComponent.Data, ao escrever` | 50, mais 40 por bloco |

As chamadas de Math, Convert, Random, Console, List, Map, Queue, Stack, Set, StringBuilder, Json, Csv, Hash e Base64 são trabalho do próprio programa, então são grátis, tirando o texto e as posições que elas percorrem. O Regex custa 1 instrução para cada 4 KB de texto. Já o preço das chamadas de um app de celular, ou de um sistema seu, o Virtual Studio mostra do mesmo jeito que o das outras.

## Se algo der errado

> [!PROBLEM] O programa fica lento quando lê uma list grande.
> Uma chamada que devolve uma list custa mais conforme a list cresce, linha por linha. Peça menos coisa, ou faça a chamada uma vez só e guarde a resposta.

> [!PROBLEM] Uma chamada que lê um arquivo grande custa mais do que você esperava.
> Ler um arquivo custa 50 instruções, mais 1 para cada bloco de 4 KB. Um arquivo de 40 KB são dez blocos, então ler ele com File.Read custa 60 instruções.

> [!PROBLEM] Um script que olha a rede a cada tick deixa o computador inteiro lento.
> Pergunte menos vezes: conte os ticks no OnTick e olhe uma vez por segundo, a cada 20 ticks. Melhor ainda, deixe a rede avisar você: esperar com o Network.Watch não custa nada ([](jsc:network_watches)).

> [!SEE] jsc:credits_per_tick, jsc:what_operations_are
