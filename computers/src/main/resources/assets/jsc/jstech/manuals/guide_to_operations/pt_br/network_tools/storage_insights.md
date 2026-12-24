---
section: network_tools
order: 88
icon: jsc:cd_rom
---
# Análise de Armazenamento

Para onde foi todo o espaço da rede? A Análise de Armazenamento responde. É um painel com o que a rede guarda: os totais, os tipos de item que mais ocupam, os que estão acabando e quanto cada servidor tem. Abra ela quando quiser saber o que está faltando na rede.

O programa é da Vaultis, a mesma dos discos, e não vem em uma área de trabalho nova. Procure o DVD dele nas construções abandonadas da era Standard ([](jsc:abandoned_buildings)), compre de um Programador ([](jsc:computer_villagers)) ou instale pelo Mirror da rede, onde o nome dele é insights ([](jsc:programs)). Serve qualquer computador da rede com o Frames XP ou um mais novo, ou com a área de trabalho de outro sistema.

A {{table}} mostra os números do alto da janela:

Table: Blocos da Análise de Armazenamento

| Bloco | O que conta |
| --- | --- |
| TIPOS | Quantos tipos de item a rede guarda. |
| TOTAL | Tudo o que a rede guarda, somado. |
| BAIXO | Quantos tipos de item estão com estoque baixo. |

Embaixo deles, a janela se divide assim:

Table: Seções da Análise de Armazenamento

| Seção | O que mostra |
| --- | --- |
| PRINCIPAIS ITENS | Os 16 tipos com mais itens, em um gráfico de barras. |
| ESTOQUE BAIXO | Os tipos que estão abaixo do limite, até 24 deles, ou tudo em estoque quando não há nenhum. |
| POR SERVIDOR | Quanto cada servidor guarda. A barra é uma comparação com o servidor que guarda mais. |

> [!DEFINE] Limite
> A quantidade abaixo da qual um tipo de item conta como estoque baixo. Começa em 64 itens.

Os botões - e + ao lado de Limite mudam a quantidade de 16 em 16 itens, de 1 a 4.096 itens. Em PRINCIPAIS ITENS, a marquinha no começo da linha fixa aquele tipo: os fixados ficam em primeiro na lista até você fechar a janela. Já o campo buscar item... procura entre os tipos que estão nessa lista.

Clique em um tipo para ver os detalhes dele: o total, onde ele está ARMAZENADO EM, o que ele é USADO PARA FAZER, e os [barramentos](jsc:buses) que filtram ele. Se nenhum barramento filtra o item, a janela avisa que ele não está em nenhum filtro de barramento. Você pode clicar em algo que ele faz para ver os detalhes daquilo também, e o botão Voltar leva de volta ao painel.

Se a corrupção atingiu um servidor, a ponta da barra dele fica vermelha, e uma linha embaixo da lista diz quanto está corrompido e à espera do Defrag, ou que um disco falhou ([](jsc:storage_trouble)). Os números se atualizam sozinhos de tempos em tempos, então dá para deixar a janela aberta e ir acompanhando.

## Se algo der errado

> [!PROBLEM] A lista diz que não há nenhum resultado.
> Nenhum tipo que a rede guarda combina com a busca. Tente uma palavra mais curta, ou procure o item na janela Rede ([](jsc:network_interactor)).

> [!PROBLEM] O painel não mostra nenhum número.
> A rede ainda não guarda nada, ou este computador não está em rede nenhuma. Coloque itens na rede, e os números aparecem.

> [!SEE] jsc:buses, jsc:items_as_data, jsc:storage
