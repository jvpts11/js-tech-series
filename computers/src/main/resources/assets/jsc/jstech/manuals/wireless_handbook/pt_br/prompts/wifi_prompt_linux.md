---
section: wifi_prompt_tools
order: 519
---
# Linux: nmcli, e as ferramentas sem fio

Da Transition em diante, o Linux tem o NetworkManager, e você lista e conecta as Wi-Fi com o seu nmcli. Dê a senha uma vez, depois da palavra password; uma Wi-Fi conectada antes só precisa do nome.

A {{table}} mostra o que o nmcli faz.

Table: O que o nmcli faz

| Digitado | O que faz |
| --- | --- |
| `nmcli dev wifi list` | Lista as Wi-Fi ao alcance: a em que a placa está marcada com uma estrela, o canal, o sinal e a segurança. |
| `nmcli dev wifi connect <nome> password <senha>` | Conecta a Wi-Fi e a guarda, para o computador se conectar a ela sozinho daí em diante. |
| `nmcli radio wifi off` | Desliga o rádio da placa; on o liga de novo. |
| `nmcli con show` | Lista as Wi-Fi que o computador guarda. |

O Linux da Legacy não tem NetworkManager. Ali, iwlist scan lista o que está ao alcance, e iwconfig mostra a placa e conecta uma Wi-Fi aberta pelo nome. Uma Wi-Fi com senha pede o wpa_supplicant:

1. Digite wpa_passphrase, o nome da Wi-Fi e a sua senha, com >> /etc/wpa_supplicant.conf depois deles, para acrescentar o bloco dela ao arquivo.
2. Digite wpa_supplicant -B -i wlan0 -c /etc/wpa_supplicant.conf. Ele conecta a primeira Wi-Fi do arquivo que está ao alcance.
3. Digite iwconfig para ver que a placa está nela: como as ferramentas de verdade, o wpa_supplicant não diz nada quando dá certo.

```command
id: jsc:command/linux/nmcli
```

```command
id: jsc:command/linux/wpa_supplicant
```

A Referência de Mesa do Linux tem cada ferramenta por inteiro ([](jsc:wifi_commands)).

> [!SEE] jsc:wifi_commands, jsc:wifi_prompt_bsd
