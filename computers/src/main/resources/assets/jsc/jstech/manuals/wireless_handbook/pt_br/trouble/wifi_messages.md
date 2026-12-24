---
section: wifi_trouble_messages
order: 527
---
# Todas as mensagens, e o que fazer

Aqui estão as mensagens do jeito que elas aparecem na tela, e o que fazer com cada uma. Estas são as de uma área de trabalho:

Table: Numa área de trabalho

| Mensagem | O que fazer |
| --- | --- |
| `A senha não está certa.` | Digite a senha do Wi-Fi de novo. A aba Sem fio do Gerenciador de Rede mostra qual é. |
| `As chaves de rede não coincidem.` | O Frames XP pede a chave duas vezes: digite a mesma nas duas caixas. |
| `Nenhuma rede Wi-Fi ao alcance` | Leve o computador para o alcance de um access point, ou coloque um perto dele. |
| `O Wi-Fi está desligado` | Ligue o Wi-Fi no botão da própria lista. |

No prompt, o nmcli e o sistema respondem com estas:

Table: No prompt

| Mensagem | O que fazer |
| --- | --- |
| `Erro: Falha na ativação da conexão: Segredos eram necessários, mas não foram fornecidos.` | A senha não é a desse Wi-Fi: digite o connect do nmcli de novo, com a certa. |
| `Erro: Nenhuma rede com SSID '...' encontrada.` | Rode nmcli dev wifi list e copie o nome do jeito que ele aparece. |
| `Erro: Nenhum dispositivo Wi-Fi encontrado.` | O computador não tem placa Wi-Fi: coloque uma. |
| `Erro: Falha na ativação da conexão: O Wi-Fi está desativado.` | O rádio da placa está desligado: digite nmcli radio wifi on. |
| `Não há nenhuma interface sem fio no sistema.` | O computador não tem placa Wi-Fi: coloque uma. |
| `Não há perfil "..." atribuído à interface especificada.` | Entre uma vez no Wi-Fi pelo ícone de rede, digitando a chave. |
| `ifconfig: interface wlan0 does not exist` | O computador não tem placa Wi-Fi: coloque uma. |

Um portátil tem as dele:

Table: Num portátil

| Mensagem | O que fazer |
| --- | --- |
| `A senha não está certa.` | Digite de novo, do jeito que a aba Sem fio do Gerenciador de Rede mostra. |
| `Nenhum Wi-Fi ao alcance` | Chegue mais perto de um access point, ou coloque um perto de você. |
| `O Wi-Fi está desligado: o aparelho não fica em nenhuma rede até ser ligado.` | Ligue o Wi-Fi, nessa mesma página. |

Colocar um access point também tem duas mensagens próprias ([](jsc:wifi_mounting)).

> [!PROBLEM] Um computador com placa não entra na rede, e o Wi-Fi dela está na lista.
> Você ainda não escolheu esse Wi-Fi nesse computador, ou a senha mudou: escolha de novo e digite a senha.

> [!PROBLEM] O painel de um computador não mostra lista de Wi-Fi nenhuma.
> O sistema dele nunca teve Wi-Fi ([](jsc:wifi_network_icon)). Instale um mais novo, ou ligue o computador por cabo.

> [!PROBLEM] O computador está no Wi-Fi, mas lento.
> Quem manda na velocidade é a ponta mais antiga, então uma placa ou um access point de uma era anterior segura o outro ([](jsc:wifi_reach_and_speed)).

> [!PROBLEM] Um computador com placa e cabo nunca usa o Wi-Fi.
> Quem leva a conexão é o cabo. Tire o cabo, se quiser que ele use o Wi-Fi.

> [!SEE] jsc:wifi_network_icon, jsc:wifi_portable_join
