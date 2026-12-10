---
section: shell_commands
order: 259
---
# Wi-Fi pelo prompt

Um computador com placa Wi-Fi entra na rede por um access point em vez de um cabo ([](jsc:wireless)). Ele só entra numa rede Wi-Fi que você escolheu, dando a senha uma vez; daí em diante entra sozinho sempre que ela está ao alcance. Num desktop, você a escolhe pelo ícone de rede do painel. No prompt, cada época do Linux tem as suas ferramentas.

> [!DEFINE] SSID
> O nome de uma rede Wi-Fi, como os access points dela o levam. O Network Manager do Mainframe da rede o define.

## nmcli, a partir do Transition

O comando nmcli do NetworkManager lista as redes ao alcance, a mais forte primeiro, e entra numa. Dê a senha uma vez, depois da palavra password; uma rede em que já entrou precisa só do nome. Digitado sozinho, o nmcli diz em que rede a placa está.

A {{table}} mostra o que o nmcli faz.

Table: O que o nmcli faz

| Palavras | O que faz |
| --- | --- |
| `dev wifi list` | Lista as redes ao alcance: a da placa marcada com uma estrela, o canal, o sinal e a segurança. |
| `dev wifi connect <ssid> password <senha>` | Entra na rede e a guarda, para o computador entrar sozinho daí em diante. |
| `radio wifi off` | Desliga o rádio da placa e sai da rede. on o liga de novo. |
| `con show` | Lista as redes que o computador guarda. |

```command
id: jsc:command/linux/nmcli
```

## As wireless tools e o wpa_supplicant, no Legacy

O Linux do Legacy não tem NetworkManager. O comando iwlist procura as redes ao alcance, e o iwconfig mostra a placa e a rede em que ela está. O iwconfig também entra numa rede aberta pelo nome, como em iwconfig wlan0 essid "Village Library".

Numa rede com senha quem entra é o wpa_supplicant. Primeiro o comando wpa_passphrase calcula a chave da rede a partir da senha e a mostra como um bloco; acrescente o bloco ao arquivo que o wpa_supplicant lê, com wpa_passphrase Workshop tin-roof-7 >> /etc/wpa_supplicant.conf. Depois wpa_supplicant -B -i wlan0 -c /etc/wpa_supplicant.conf entra na primeira rede do arquivo que estiver ao alcance. Como as ferramentas de verdade, o iwconfig e o wpa_supplicant não dizem nada quando dão certo: digite iwconfig para ver a rede em que a placa está.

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

> [!PROBLEM] O nmcli diz que segredos eram necessários, mas não foram fornecidos.
> A senha não é a da rede. O Mainframe da rede a mostra na aba Sem fio do seu Network Manager ([](jsc:network_manager)).

> [!PROBLEM] O nmcli diz que nenhuma rede com o SSID foi encontrada.
> A rede não está ao alcance, ou o nome dela se escreve de outro jeito. Rode nmcli dev wifi list e copie o nome como aparece.

> [!PROBLEM] O iwconfig mostra Not-Associated depois do wpa_supplicant.
> A chave em /etc/wpa_supplicant.conf não é a da rede, ou nenhuma rede que o arquivo nomeia está ao alcance. Escreva o bloco de novo com o wpa_passphrase e rode iwlist scan para ver o que está ao alcance.

> [!SEE] jsc:wireless, jsc:network_commands
