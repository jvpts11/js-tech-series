---
section: prompt_programs_and_network
order: 248
---
# Comandos de wi-fi: netsh wlan

O netsh é o shell de rede do Frames, e a parte wlan dele mostra as redes wi-fi ao alcance e entra numa delas, direto do prompt. Para isso o computador precisa de uma placa wireless e de um access point por perto: é assim que ele entra na rede sem cabo ([](jsc:wireless)).

Um computador só entra numa rede wi-fi que você escolheu. Na primeira vez, escolha pelo ícone de rede da bandeja, que pede a chave da rede. Daí em diante o computador guarda um perfil dela, e entra sozinho sempre que ela estiver ao alcance.

O netsh vem no Frames XP e nos mais novos, só que a parte wlan chegou com o Frames 7. No XP, o netsh diz que não encontrou o comando wlan, e aí o caminho é a bandeja.

> [!DEFINE] Perfil
> O que o Frames guarda de uma rede wi-fi em que já entrou: o nome e a chave.

A {{table}} mostra os comandos do wlan.

Table: Os comandos do wlan

| Comando | O que faz |
| --- | --- |
| `netsh wlan show networks` | Lista as redes ao alcance, com a segurança de cada uma. |
| `netsh wlan show profiles` | Lista as redes de que o computador guarda um perfil. |
| `netsh wlan show interfaces` | Diz se a placa está numa rede, em qual, e a força do sinal. |
| `netsh wlan connect name=<rede>` | Entra numa rede de que o computador guarda um perfil. |

Uma rede nova para o computador não tem perfil, e o netsh não pergunta a chave. Entre nela uma vez pela bandeja, e depois disso o netsh também consegue. Quando dá certo, ele diz "A solicitação de conexão foi concluída com êxito."

O netsh tem uma segunda parte, a advfirewall, que cuida das regras do firewall deste computador ([](jsc:firewalls)). Ela existe em toda edição que tem o netsh. O netsh advfirewall firewall show rule name=all lista as regras.

```command
id: jsc:command/frames/netsh
```

## Se algo der errado

> [!PROBLEM] O netsh diz "Não há nenhuma interface sem fio no sistema."
> O computador não tem placa wireless. Coloque uma nos slots de expansão dele ([](jsc:wireless)).

> [!PROBLEM] O netsh diz "Não há perfil", o nome da rede, e "atribuído à interface especificada."
> O computador nunca entrou nessa rede, ou o nome não está escrito como aparece na lista. Entre nela pelo ícone de rede da bandeja, com a chave.

> [!PROBLEM] O netsh wlan show networks não lista nenhuma.
> Não tem access point ao alcance. Chegue o computador mais perto de um, ou monte outro ([](jsc:wireless)).

> [!PROBLEM] O netsh wlan show interfaces diz "rádio desligado".
> O rádio da placa está desligado. Ligue o wi-fi pelo ícone de rede da bandeja.

> [!SEE] jsc:wireless, jsc:wifi_desktop_frames, jsc:wifi_prompt_frames, jsc:network_verbs
