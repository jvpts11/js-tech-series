---
section: cryptocurrency
order: 121
icon: jsc:server
---
# OpenSouk: um mercado por TRC

O OpenSouk é um site de mercado que você roda num servidor seu. Os jogadores vendem nele itens, arquivos e qualquer outra coisa por TRC, e o site guarda cada pagamento até o comprador ter o que pagou. É um site como qualquer outro ([](jsc:websites)): qualquer um cuja rede alcance o servidor o abre num navegador, também através de federações.

> [!DEFINE] Custódia
> Os TRC que o site guarda entre o comprador e o vendedor: entram quando o comprador paga, saem para o vendedor quando o comprador tem a mercadoria, ou voltam ao comprador.

## Pondo o site no ar

1. Instale o OpenSouk num servidor do Standard ou posterior, como você instala qualquer programa ([](jsc:programs)). Ele é um serviço: começa com o servidor e roda sozinho.
2. Abra um navegador em qualquer computador que alcance o servidor e vá ao nome do servidor, como `srv-web` ou o nome que você deu a ele.
3. Nessa rede, crie a conta chamada `admin`: ela é a do próprio site. A página dela, Administração do site, define a taxa do site, de 0 a 100% de cada venda, paga na carteira do admin; ela começa em 2%.

O site responde nas portas 80 e 443 do servidor dele. Um navegador desenha as páginas; o curl as recebe como HTML simples.

## Sua conta

Crie a conta com um nome, uma senha e a carteira em que suas vendas são pagas, uma das carteiras do computador. Uma conta compra e vende. Na página Carteiras da conta, adicione outras carteiras do computador ou um Vaultis Coldkey: o site guarda só os endereços delas, nunca as chaves. Escolha ali aquela em que suas vendas são pagas.

## Vendendo

Aperte Vender algo, escolha o que é, dê um título, um preço em TRC e uma descrição, e aperte Anunciar.

Table: O que você pode vender

| Tipo | O que o site faz |
| --- | --- |
| Itens | Escolhidos do armazenamento da sua rede, vão na hora para o armazenamento da rede do site, guardados lá até a venda. De outra rede, vão pelo envio da federação: a rede do site precisa deixar a sua enviar ([](jsc:wan_gateways)). |
| Um arquivo | Até 64 KB, escolhido dos seus documentos. Cada venda entrega uma cópia ao comprador; defina quantas cópias no máximo, ou nenhum limite. |
| Qualquer outra coisa | Só em palavras: uma casa construída, uma escolta, um favor. Os TRC do comprador esperam até ele confirmar que foi feito. |

## Comprando

1. Ache o anúncio na página inicial, pelo tipo, ou pela busca.
2. Aperte Comprar e, na finalização, escolha para onde vão os itens: a sua própria rede, ou um dos Terminais de Loja Cripto do site ([](jsc:crypto_shop_terminal)).
3. Aperte Pagar com a Carteira Cripto. A Carteira Cripto do seu computador abre na janela Pagar: quem pede, pelo quê, o valor, a carteira que paga e o saldo dela depois.
4. Digite o PIN da carteira e aperte Pagar. Na primeira vez, você o escolhe aqui: pelo menos quatro caracteres ([](jsc:teracoin)). Um Coldkey assina no botão direito em vez disso.

Os TRC vão na hora para a custódia do site, sem taxa de rede. Os itens chegam na hora à sua rede quando ela é a do site, pela federação quando a sua rede deixa o site enviar, ou esperam no terminal que você escolheu, onde a carteira que pagou os retira. Um arquivo é salvo nos Downloads do computador, e Meus pedidos o baixa de novo quando quiser. Para qualquer outra coisa, aperte Confirmar em Meus pedidos quando estiver feito; depois de três dias de jogo ela é liberada sozinha.

O vendedor recebe, menos a taxa do site, assim que a mercadoria é sua. Na Carteira Cripto dele, o pagamento aparece com o pedido em que foi vendido. Avalie o vendedor em Meus pedidos com uma a cinco estrelas: as estrelas aparecem em todos os cartões dele.

## Contestações

Algo deu errado? Aperte Contestar no pedido antes de ele ser liberado, e diga por quê. O admin do site a vê na Administração do site e paga o vendedor ou reembolsa o comprador; um reembolso volta para a carteira que pagou.

## Se algo der errado

> [!PROBLEM] O site diz que está fora do ar.
> O servidor dele está desligado, ou o serviço OpenSouk parou. Ligue o servidor, ou o serviço pelo console do servidor.

> [!PROBLEM] Anunciar itens diz que a sua rede não consegue enviá-los.
> O site está em outra rede, cuja porta de federação não deixa a sua enviar. O dono dela permite isso na porta, ou venda a partir da própria rede do site.

> [!PROBLEM] A finalização diz que nenhuma das suas carteiras está neste computador.
> Adicione uma das carteiras deste computador na página Carteiras da sua conta, ou compre pelo computador que guarda a sua.

> [!PROBLEM] A janela Pagar diz que esse não é o PIN da carteira.
> Digite o PIN escolhido no primeiro pagamento da carteira.

> [!PROBLEM] A conta admin não pode ser criada.
> A conta chamada admin só é criada a partir da própria rede do site.

> [!SEE] jsc:teracoin, jsc:crypto_shop_terminal
