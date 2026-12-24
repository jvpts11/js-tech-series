---
section: fed_trouble_parts
order: 613
---
# Cada mensagem, e o que fazer

Uma Operation que atravessa uma linha diz por que parou nos detalhes dela, na aba Operations, e o log do BorderLink diz quando uma linha subiu ou caiu. Aqui está cada mensagem e o que você faz com ela.

Table: O que uma Operation pela linha diz

| Mensagem | O que fazer |
| --- | --- |
| `... não deixa esta rede ...` | A porta da outra rede não permite. No gateway de lá, ligue o direito para a porta por onde a sua rede entra. |
| `Recusado: ... a porta ... do gateway dele não permite. No gateway de ...: borderlink port ... on` | A mesma coisa, e o final da mensagem já é o comando exato para digitar no prompt do gateway de lá. |
| `Recusado: ... não tem espaço para ... (o seu armazenamento está cheio). Nada foi movido; ...` | A outra rede está cheia. Libere espaço lá, ou mande menos. |
| `esta rede não está federada com nenhuma rede chamada ...` | Escreva o nome da rede do jeito que a aba Federated mostra. |
| `esta rede não tem um Mainframe ligado ...` | O seu próprio Mainframe está desligado. Ligue ele. |
| `... não está carregada: espera pelos chunks dela` | Ela continua sozinha quando os chunks da outra ponta carregarem. Se eles já estão carregados, é o Mainframe de lá que está desligado: ligue ele. |
| `A linha até ... caiu: interrompida` | Coloque a linha no ar de novo ([](jsc:fed_line_lost)). |
| `A linha caiu: ... itens em trânsito se perderam` | Esses já eram. Coloque a linha no ar e mande de novo. |
| `... não está ao alcance agora: o que a encomenda precisava dela não chegou` | A outra rede saiu do ar; rode a encomenda de novo quando a linha voltar. |

> [!PROBLEM] Uma linha não sobe de jeito nenhum.
> Confira se os dois gateways estão ligados e com o BorderLink, se o cabo está na porta de uma placa, e se cada placa é tão nova quanto a linha. As duas portas precisam estar ligadas.

> [!PROBLEM] A linha está no ar, mas uma rede não vê os itens da outra.
> Elas só se federam com um Mainframe de cada lado. Se for o caso, confira no BorderLink do gateway de lá o que a porta dele deixa a sua rede fazer.

> [!PROBLEM] Faltam itens numa encomenda, e ela não recorre à outra rede.
> Quem decide é o gateway de lá: ligue nele o fill para a sua porta, e o craftfor para ele craftar para as suas encomendas.

> [!PROBLEM] O que não cabe na sua rede não vai para a outra.
> Ligue o store para a sua porta no gateway de lá. A outra rede também precisa ter espaço.

> [!PROBLEM] Um site, uma área de trabalho remota ou um programa da outra rede recusa a sua.
> Ligue o call para a sua porta no gateway de lá.

> [!PROBLEM] Os itens atravessam devagar, e a linha é rápida.
> Um gateway não passa por tick mais do que os processadores dele aguentam. Coloque mais processadores, ou melhores, no mais fraco dos dois ([](jsc:fed_gateway_computer)).

> [!SEE] jsc:fed_rights_table, jsc:wan_gateways
