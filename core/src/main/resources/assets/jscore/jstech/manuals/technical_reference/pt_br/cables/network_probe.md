---
section: cables
order: 17
icon: jscore:network_probe
covers: [jscore:network_probe]
---
# Sonda de Rede

## O que é

É um aparelho de mão, num coldre laranja, que lê uma linha inteira de uma vez, seja ela de energia, de líquidos, de gases ou de itens. Se algum mod seu tiver eixos e engrenagens, ela também lê esse conjunto, como uma linha que leva potência.

![Sonda de Rede](item:jscore:network_probe)

## Para que serve

Para descobrir o que está ligado numa linha, o que passa por ela, onde ela aperta e quanto se perde no caminho. É ela que você pega quando a máquina lá do fim recebe menos do que devia, ou quando você já não lembra mais para onde uma linha vai.

A {{table}} mostra as quatro páginas dela.

Table: As páginas da sonda

| Propriedade | Valor |
| --- | --- |
| Resumo | O que passou no último minuto comparado com o cabo mais estreito, quanto os consumidores pedem, as perdas, e quantas fontes, consumidores e armazéns a linha junta |
| Membros | Todos os blocos ligados nela, separados pelo que fazem ali e por tipo, com o que cada um dá ou recebe |
| Fluxo | Cada segundo do último minuto, com o máximo, o mínimo e a média |
| Perdas | O que os cabos perderam, comparado com o que as fontes mandaram |

## Como conseguir

Ela não tem receita. Pegue na aba criativa J's Tech.

## Como usar

1. Use a sonda num fio ou cano da linha para ligar ela a essa linha. O texto acima da hotbar diz em que ela ficou ligada.
2. Use a sonda no ar para levantar ela e ler o visor. As teclas embaixo do visor trocam de página.
3. Fique com ela na mão enquanto ela lê: ela só conta o último minuto enquanto você segura, e começa de novo quando você guarda ou liga ela outra vez.
4. Na página dos membros, escolha uma linha da lista com o direcional e aperte OK. Aqueles blocos ficam contornados no mundo por dez segundos, e dá para ver até através das paredes.
5. HOLD congela a leitura, MOSTRAR deixa ela ao lado da mira enquanto você segura a sonda, LUZ acende o visor e LIGA liga e desliga o aparelho.

Se no resumo aparecer CHEIA, o cabo mais estreito já está levando tudo o que aguenta: a sonda diz qual cabo é e onde ele está. Troque por um que leve mais, ou passe uma segunda linha ao lado.

## O que pode dar errado

> [!PROBLEM] O visor diz que não tem nada para ler.
> O fio em que ela estava ligada foi tirado, ou o chunk dele não está carregado. Chegue mais perto, ou ligue a sonda de novo.

> [!PROBLEM] Ela diz que a linha não leva nada, só junta.
> Você ligou a sonda numa linha de dados, ou em outra que não leva recurso nenhum. Use ela numa linha de energia, de líquidos, de gases ou de itens.

> [!SEE] jscore:clamp_meter, jscore:signal_probe
