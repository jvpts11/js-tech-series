---
section: shell_commands
order: 259
---
# Wi-Fi pelo prompt

Um computador com placa Wi-Fi entra na rede por um access point, no lugar de um cabo ([](jsc:wireless)). Ele só entra num Wi-Fi que você escolheu, com a senha dada uma vez; daí em diante, entra sozinho sempre que esse Wi-Fi está ao alcance. Numa área de trabalho, você escolhe pelo ícone de rede do painel. No prompt, cada época do Linux tem as suas ferramentas, e todas já vêm com o sistema. As dos BSDs são outras ([](jsc:wifi_prompt_bsd)).

Você precisa da placa no computador, de um access point ao alcance, e do nome e da senha do Wi-Fi. Quem mostra os dois é o Gerenciador de Rede do Mainframe da rede, na aba Sem fio ([](jsc:network_manager)).

> [!DEFINE] SSID
> O nome de um Wi-Fi, que os access points dele anunciam. Quem define é o Gerenciador de Rede do Mainframe da rede.

## nmcli, da Transition em diante

Num computador da era Transition ou mais novo, o nmcli, do NetworkManager, lista os Wi-Fi ao alcance, o mais forte primeiro, e entra num deles. Num em que ele já entrou antes, basta o nome.

1. Digite nmcli dev wifi list e ache o seu.
2. Digite nmcli dev wifi connect, o nome, a palavra password e a senha, como em nmcli dev wifi connect Workshop password tin-roof-7. Um nome com espaços vai entre aspas.
3. O nmcli responde que o wlan0 foi ativado. Digitado sozinho, ele diz a qualquer hora em que Wi-Fi a placa está.

A {{table}} mostra o que o nmcli faz.

Table: O que o nmcli faz

| Palavras | O que faz |
| --- | --- |
| `dev wifi list` | Lista os Wi-Fi ao alcance: o que a placa está usando, com uma estrela, o canal, o sinal e a segurança. |
| `dev wifi connect <ssid> password <senha>` | Entra no Wi-Fi e guarda ele, então o computador passa a entrar sozinho. |
| `radio wifi off` | Desliga o rádio da placa e sai do Wi-Fi. Com on, ele liga de novo. |
| `con show` | Lista os Wi-Fi que o computador guarda. |

```command
id: jsc:command/linux/nmcli
```

## As ferramentas sem fio e o wpa_supplicant, na Legacy

O Linux num computador da Legacy não tem NetworkManager. O iwlist procura os Wi-Fi ao alcance, e o iwconfig mostra a placa e o Wi-Fi em que ela está. O iwconfig também entra num Wi-Fi aberto, pelo nome, como em iwconfig wlan0 essid "Village Library".

Quando o Wi-Fi tem senha, quem entra é o wpa_supplicant:

1. Digite iwlist scan para ver os Wi-Fi ao alcance.
2. Digite wpa_passphrase Workshop tin-roof-7 >> /etc/wpa_supplicant.conf, com o nome e a senha do seu. Ele calcula a chave a partir da senha e acrescenta no arquivo que o wpa_supplicant lê.
3. Digite wpa_supplicant -B -i wlan0 -c /etc/wpa_supplicant.conf. Ele entra no primeiro Wi-Fi do arquivo que estiver ao alcance.
4. Digite iwconfig para ver em que Wi-Fi a placa está. Como as ferramentas de verdade, o iwconfig e o wpa_supplicant dizem pouco ou nada quando dão certo.

```command
id: jsc:command/linux/iwlist
```

```command
id: jsc:command/linux/iwconfig
```

```command
id: jsc:command/linux/wpa_passphrase
```

```command
id: jsc:command/linux/wpa_supplicant
```

## Se algo der errado

> [!PROBLEM] O shell não encontra o nmcli.
> O computador é da era Legacy. Use o iwlist, o iwconfig e o wpa_supplicant.

> [!PROBLEM] O nmcli diz "Nenhum dispositivo Wi-Fi encontrado".
> O computador não tem placa Wi-Fi. Coloque uma num slot da placa-mãe dele ([](jsc:wireless)).

> [!PROBLEM] O nmcli diz "Segredos eram necessários, mas não foram fornecidos".
> A senha não é a desse Wi-Fi. O Mainframe da rede mostra ela na aba Sem fio do Gerenciador de Rede ([](jsc:network_manager)).

> [!PROBLEM] O nmcli diz que nenhuma rede com esse SSID foi encontrada.
> O Wi-Fi não está ao alcance, ou o nome dele se escreve de outro jeito. Digite nmcli dev wifi list e copie o nome como aparece.

> [!PROBLEM] O nmcli diz "O Wi-Fi está desativado".
> O rádio da placa está desligado. Digite nmcli radio wifi on.

> [!PROBLEM] O iwconfig mostra Not-Associated depois do wpa_supplicant.
> A chave no /etc/wpa_supplicant.conf não é a desse Wi-Fi, ou nenhum dos que o arquivo diz está ao alcance. Escreva o bloco de novo com o wpa_passphrase, e digite iwlist scan para ver o que está ao alcance.

> [!SEE] jsc:wireless, jsc:network_commands
