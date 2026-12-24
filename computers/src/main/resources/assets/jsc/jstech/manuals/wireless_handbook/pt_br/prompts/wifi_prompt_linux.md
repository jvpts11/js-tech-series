---
section: wifi_prompt_tools
order: 519
---
# Linux: o nmcli e as ferramentas sem fio

Num computador sem área de trabalho, ou quando você prefere digitar, dá para entrar no Wi-Fi pelo prompt. Da era Transition em diante, o Linux tem o NetworkManager, e é com o nmcli dele que você lista as redes e conecta. A senha você passa uma vez só, depois da palavra password. Num Wi-Fi em que o computador já entrou antes, basta o nome.

A {{table}} mostra o que o nmcli faz.

Table: O que o nmcli faz

| O que você digita | O que faz |
| --- | --- |
| `nmcli dev wifi list` | Lista os Wi-Fi ao alcance, com o canal, o sinal e a segurança de cada um. O que a placa está usando tem uma estrela. |
| `nmcli dev wifi connect <nome> password <senha>` | Entra no Wi-Fi e guarda ele, então o computador passa a entrar sozinho. |
| `nmcli radio wifi off` | Desliga o rádio da placa. Com on, ele liga de novo. |
| `nmcli con show` | Lista os Wi-Fi que o computador guarda. |

O Linux da era Legacy não tem NetworkManager. Nele, iwlist scan lista o que está ao alcance, e iwconfig mostra a placa e entra num Wi-Fi aberto, pelo nome. Se o Wi-Fi tiver senha, é com o wpa_supplicant:

1. Digite wpa_passphrase, o nome do Wi-Fi e a senha dele, e no final >> /etc/wpa_supplicant.conf, para acrescentar o bloco dele ao arquivo.
2. Digite wpa_supplicant -B -i wlan0 -c /etc/wpa_supplicant.conf. Ele entra no primeiro Wi-Fi do arquivo que estiver ao alcance.
3. Digite iwconfig para ver se a placa entrou: como na ferramenta de verdade, o wpa_supplicant não diz nada quando dá certo.

```command
id: jsc:command/linux/nmcli
```

```command
id: jsc:command/linux/wpa_supplicant
```

Guia de Referência do Linux traz todas essas ferramentas por completo ([](jsc:wifi_commands)).

> [!SEE] jsc:wifi_commands, jsc:wifi_prompt_bsd
