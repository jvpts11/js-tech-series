---
section: fed_rights_parts
order: 605
---
# O que uma porta deixa passar

Cada porta decide o que a rede da outra ponta pode fazer aqui. Você define os direitos neste gateway, na porta por onde a outra rede entra, então quem decide é sempre a dona dos itens. Uma porta nova deixa a outra rede ver, e mais nada.

A {{table}} mostra os direitos de uma porta.

Table: Os direitos de uma porta

| Na janela | No prompt | O que a outra rede pode fazer aqui |
| --- | --- | --- |
| Ver os nossos itens | `see` | Ver o que esta rede guarda, sem mexer em nada. |
| Pegar itens | `take` | Tirar itens do armazenamento desta rede. |
| Enviar itens | `send` | Colocar itens no armazenamento desta rede. |
| Craftar aqui | `craft` | Mandar craftar itens aqui, que ficam aqui mesmo. |
| Abastecer as encomendas dela | `fill` | Completar as encomendas dela com o estoque daqui, quando falta alguma coisa. |
| Craftar para as encomendas dela | `craftfor` | Mandar craftar aqui o que falta para as encomendas dela, quando nenhuma rede tem. |
| Guardar o excedente dela | `store` | Guardar aqui o que não cabe mais lá. |
| Chamar nossos servidores | `call` | Alcançar os servidores desta rede pelos programas dela: os sites, a área de trabalho remota, os grupos do Gerenciador de Cluster. |

Porta ligada vale para a porta inteira: desligada, não passa nada.

Cada direito vale num sentido só. Para duas redes pegarem itens uma da outra, ligue take nos dois gateways. E libere só o que você não se importaria de perder: quem pode pegar, pode pegar tudo, e a rede de um amigo também tem amigos dele.

> [!SEE] jsc:fed_relay, jsc:fed_orders_across
