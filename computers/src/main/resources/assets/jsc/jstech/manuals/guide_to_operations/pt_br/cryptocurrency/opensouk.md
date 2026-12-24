---
section: cryptocurrency
order: 121
icon: jsc:server
---
# OpenSouk: um mercado que aceita TRC

O OpenSouk é um site de compra e venda que você coloca no ar num servidor seu. Nele os jogadores vendem itens, arquivos e qualquer outra coisa por TRC, e o site segura cada pagamento até o comprador receber o que comprou. Para comprar ou vender, você precisa da Carteira Cripto e de uma carteira nela ([](jsc:teracoin)). É um site como qualquer outro ([](jsc:websites)): quem estiver numa rede que alcança o servidor abre ele num navegador, até por uma federação.

> [!DEFINE] Custódia
> Os TRC que o site segura entre o comprador e o vendedor. Eles entram quando o comprador paga, e vão para o vendedor quando a mercadoria chega, ou voltam para o comprador.

## Colocando o site no ar

1. Instale o OpenSouk num servidor de rack da era Standard em diante, como qualquer serviço de um servidor ([](jsc:network_services)). Ele inicia junto com o servidor e roda sozinho.
2. Em qualquer computador que alcance o servidor, abra um navegador e vá até o nome dele, como `srv-web` ou o nome que você deu.
3. Ainda nessa rede, crie a conta chamada `admin`, que é a do próprio site. A página dela, Administração do site, define a taxa que o site cobra em cada venda, de 0 a 100%, paga na carteira do admin. Ela começa em 2%.

O site responde nas portas 80 e 443 do servidor. O navegador desenha as páginas, e o curl recebe tudo como HTML puro.

## A sua conta

Crie a conta com um nome, uma senha de pelo menos quatro letras e a carteira em que você quer receber pelas vendas, que é uma das carteiras do computador. A mesma conta compra e vende. Na página Carteiras dela, você pode adicionar outras carteiras do computador ou um Vaultis Coldkey. O site só guarda os endereços, nunca as chaves. É ali também que você escolhe em qual delas as vendas são pagas.

## Vendendo

Aperte Vender algo, escolha o que é, dê um título, um preço em TRC e uma descrição, e aperte Anunciar.

Table: O que dá para vender

| Tipo | O que o site faz |
| --- | --- |
| Itens | Você escolhe do armazenamento da sua rede, e eles vão na hora para o armazenamento da rede do site, onde ficam até serem vendidos. De outra rede, eles vão pelo envio da federação, e para isso a rede do site precisa deixar a sua enviar ([](jsc:wan_gateways)). |
| Um arquivo | De até 64 KB, escolhido nos seus documentos. Cada venda entrega uma cópia ao comprador. Defina o máximo de cópias, ou deixe Sem limite. |
| Qualquer outra coisa | Só palavras: uma casa construída, uma escolta, um favor. Os TRC do comprador ficam esperando até ele confirmar que foi feito. |

## Comprando

1. Ache o anúncio na página inicial, pelo tipo ou pela busca.
2. Aperte Comprar e, na hora de finalizar, escolha para onde os itens vão: para a sua própria rede, ou para um dos Terminais de Loja Cripto do site ([](jsc:crypto_shop_terminal)).
3. Aperte Pagar com a Carteira Cripto. A Carteira Cripto do seu computador abre na janela Pagar, que mostra quem está cobrando, pelo quê, o valor, a carteira que paga e quanto sobra nela.
4. Digite o PIN da carteira e aperte Pagar. Na primeira vez, é aqui que você escolhe o PIN, com pelo menos quatro letras ou números ([](jsc:teracoin)). Se for um Coldkey, é o botão direito dele que assina.

Os TRC vão na hora para a custódia do site, sem taxa de rede. Os itens chegam na sua rede na mesma hora, se ela for a do site, ou pela federação, se a sua rede deixar o site enviar. Ou então ficam esperando no terminal que você escolheu, e quem retira é a carteira que pagou. Um arquivo é salvo nos Downloads do computador, e em Meus pedidos você pode baixar ele de novo quando quiser. Para qualquer outra coisa, aperte Confirmar em Meus pedidos quando estiver feito. Se você não confirmar, depois de três dias de jogo o pagamento é liberado sozinho.

O vendedor recebe, já sem a taxa do site, assim que a mercadoria é sua. Quando os itens vão para outra rede, eles só são seus quando todos chegaram nela. Se o seu armazenamento encher no meio do caminho, ou a linha entre as redes cair, o que não chegou volta para o site e é enviado de novo a cada poucos segundos, e o pedido continua como pago até o último item chegar. Na Carteira Cripto do vendedor, o pagamento aparece com o número do pedido. Em Meus pedidos você avalia o vendedor, de uma a cinco estrelas, e essas estrelas aparecem em todos os anúncios dele.

## Contestações

Alguma coisa deu errado? Aperte Contestar no pedido, antes de ele ser liberado, e diga por quê. O admin do site vê a contestação na página Administração do site, e decide se paga o vendedor ou se reembolsa o comprador. O reembolso volta para a carteira que pagou, e os itens que ainda não tinham chegado em você voltam para o vendedor.

## Se algo der errado

> [!PROBLEM] O site diz que está fora do ar.
> O servidor dele está desligado, ou o serviço OpenSouk parou. Ligue o servidor, ou inicie o serviço pelo console dele.

> [!PROBLEM] Na hora de anunciar itens, aparece que a sua rede não consegue enviar.
> O site está em outra rede, e a porta de federação dela não deixa a sua enviar. Quem libera isso é o dono dela, na porta. Ou então venda de dentro da própria rede do site.

> [!PROBLEM] O meu pedido continua como pago e os itens não chegam.
> A sua rede está sem espaço para eles, ou a porta de federação dela não deixa mais o site enviar. Abra espaço, ou libere: o resto chega sozinho, e o vendedor não recebe antes disso.

> [!PROBLEM] Na hora de finalizar, aparece que nenhuma das suas carteiras está neste computador.
> Adicione uma carteira deste computador na página Carteiras da sua conta, ou compre pelo computador que guarda a sua.

> [!PROBLEM] A janela Pagar diz que esse não é o PIN da carteira.
> Digite o PIN que você escolheu no primeiro pagamento dela.

> [!PROBLEM] A conta admin não é criada.
> A conta chamada admin só pode ser criada de dentro da própria rede do site.

> [!SEE] jsc:teracoin, jsc:crypto_shop_terminal
