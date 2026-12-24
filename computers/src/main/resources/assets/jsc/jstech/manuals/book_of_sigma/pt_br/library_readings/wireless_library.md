---
section: library_readings
order: 457
---
# Wireless: o Wi-Fi da máquina

Um computador com uma placa Wi-Fi entra na rede por um access point ([](jsc:wireless)). Com o Wireless, o seu programa fica sabendo como está essa conexão: se ela existe, por qual access point, em qual padrão e com que velocidade. O Wireless já vem na biblioteca, em System.Machine: escreva using System.Machine.\*; no topo do arquivo. Ele existe desde o Sigma# 3 ([](jsc:sigma_version_three)).

A {{table}} mostra os membros do Wireless.

Table: Membros do Wireless

| Membro | O que devolve |
| --- | --- |
| `Wireless.Joined` | True quando a máquina está na rede por um access point. |
| `Wireless.AccessPoint` | O nome do access point, como aparece na lista da rede, ou um texto vazio quando a máquina não entrou em nenhum. |
| `Wireless.Standard` | O padrão da placa Wi-Fi da máquina, como 802.11n, ou um texto vazio quando ela não tem placa. |
| `Wireless.Speed` | Quantos itens por tick a conexão leva. Vale a velocidade do mais antigo, seja a placa ou o access point. Dá 0 quando a máquina não está conectada. |
| `Wireless.Signal` | A força do sinal onde a máquina está, de 100, encostada no access point, a 0, no limite do alcance. Dá 0 quando a máquina não está conectada. |

O sinal só serve para saber se o access point está longe, porque a velocidade é a mesma em qualquer lugar dentro do alcance dele.

Uma máquina ligada por um cabo de dados não está no Wi-Fi, mesmo que tenha uma placa: quem leva a rede até ela é o cabo. Se você só quer saber se a máquina está em uma rede, por cabo ou por Wi-Fi, leia o Computer.Online.

Estas linhas, dentro de um método do programa, mostram a conexão:

```sgs Wifi.sgs
if (Wireless.Joined) {
    Console.PrintLine(Wireless.AccessPoint + ", signal " + Wireless.Signal + "%");
    Console.PrintLine("" + Wireless.Speed + " items a tick");
}
```

> [!DEFINE] Access point
> O aparelho que distribui a rede por Wi-Fi para os computadores e os portáteis em volta dele.

## Se algo der errado

> [!PROBLEM] Wireless.Joined devolve false, mas a máquina tem uma placa.
> Nenhum access point alcança ela, o sistema dela ainda não entrou no Wi-Fi da rede, ou é um cabo de dados que está levando a rede ([](jsc:wireless)).

> [!PROBLEM] Wireless.Standard devolve um texto vazio.
> A máquina não tem uma placa Wi-Fi.

> [!SEE] jsc:wireless, jsc:computer_info
