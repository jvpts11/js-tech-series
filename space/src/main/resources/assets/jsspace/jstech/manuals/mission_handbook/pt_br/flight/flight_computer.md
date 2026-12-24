---
section: flight
order: 1
icon: jsspace:flight_computer
covers: [jsspace:flight_computer]
---
# Computador de Voo

## O que é

O Computador de Voo é o piloto do foguete. Toda [cápsula](jsspace:capsule) e toda cabine de [módulo lunar](jsspace:lander) tem um: uma tela plana, com teclas em cima e dos dois lados, em que você planeja o voo, e depois é ele quem pilota.

## Para que serve

Para ir de um mundo a outro. Ele cuida da viagem, do pouso, da volta e de para onde vai cada estágio que o foguete larga no caminho.

## Como conseguir

Ele é um dos blocos da cápsula e da cabine do módulo lunar, então um foguete montado no [hangar](jsspace:hangar) já vem com o seu. Também está no menu criativo, aba J's Space.

## Como usar

Clique nele com a mão vazia para abrir a tela, e lá dentro clique nas teclas ou nas palavras ao lado delas. As de cima abrem as páginas. SIS e COM ainda não abrem nada, e LANÇ só abre com o foguete em cima da plataforma móvel, que é quando o computador já começa nela.

Table: As páginas

| Página | O que as teclas fazem |
| --- | --- |
| LANÇ | É a mesma contagem que aparece no [painel de lançamento](jsspace:launch_panel). Esquerda: MEST é a chave MESTRE; IGN é a IGNIÇÃO, que já levanta a tampa junto; DLV, o dilúvio; GARR, as garras; ESPERA segura a contagem. Direita: CONTAR começa ou retoma a contagem, VOLTAR leva uma espera abaixo de T-10 de volta para T-10, CANCELAR desiste, e LANÇAR, que acende em T-10, lança até T-6. |
| TRAN | Esquerda: para qual mundo ir; JAN - e JAN + escolhem a janela de partida, de agora até a quarta à frente. Direita: DV gasta mais delta-v para chegar antes, e TV gasta menos; ASSIST passa por outro mundo no caminho, o que sai mais barato e demora mais; AERO freia no ar da chegada em vez de queimar; EXEC marca o plano. |
| POUS | Clique no mapa para marcar onde pousar. Esquerda: ZOOM +, ZOOM -, MARCA, LIMPAR. Direita: PERIGO mostra o chão íngreme demais, GRADE desenha a grade, e FIXAR manda pousar na marca. GUIA fica aceso quando uma plataforma de guiagem está ajudando. A parte cinza é chão que a sua equipe ainda não viu. |
| EST | Esquerda: o estágio. Direita: QQR, ZONA, PLAT, PLAT + e RAIO + dizem para onde ele vai depois de gasto. O estágio de cima não tem destino para marcar, porque é nele que o computador viaja. |

1. Ainda no chão, marque para onde vai cada estágio em EST, a viagem em TRAN, com EXEC, e o pouso em POUS, com FIXAR. Quando aparecer PLANO MARCADO, a viagem está valendo.
2. Lance pelo [painel de lançamento](jsspace:launch_panel), ou de dentro mesmo, em LANÇ, sem painel nenhum. O computador vai soltando os estágios que acabam e, passado o topo do céu, o foguete para na órbita baixa do mundo. Só a subida já custa 9.400 m/s saindo do Overworld, 1.700 saindo da Lua e 4.100 saindo de Marte, que é a conta que o hangar faz. Se o foguete não tiver isso, ele cai de volta.
3. Quando a janela chega, ele acende o motor e parte. Entre o Overworld e a Lua não existe janela, dá para ir quando quiser. A viagem até a Lua leva mais ou menos um minuto e a de Marte uns oito, ou menos, se você usar DV. E se todo mundo a bordo dormir, a viagem passa na hora: sente num assento da tripulação e aperte [[Z]].
4. Na órbita do outro mundo, ele [desce](jsspace:coming_down).
5. Para voltar, marque outro plano com EXEC, já no chão de lá. Ele decola quando a janela chegar, e da Lua, que não tem janela, decola na hora.

A {{table}} mostra quanto custa cada pedaço da viagem.

Table: O preço de cada trecho, em m/s de delta-v

| Trecho | m/s |
| --- | --- |
| Da órbita baixa do Overworld até a Lua | 4.100 |
| Da órbita baixa do Overworld até Marte, na janela | 3.600 |
| Captura em Marte sem AERO | 2.000 |
| Descer até o chão da Lua | 1.700 |
| Descer até o chão de Marte, depois dos paraquedas | 600 |
| Da órbita da Lua para casa | 900 |
| Captura no Overworld sem AERO | 3.100 |

> [!SEE] jsspace:landing_platform, jsspace:rocket_wreckage

## O que pode dar errado

> [!CAUTION]
> Escolher outro mundo em TRAN apaga o plano, a marca e o pouso.

> [!PROBLEM] TRAN mostra SEM TRANSFERÊNCIA DAQUI.
> Ele planeja do chão de um mundo ou da órbita dele, e sempre para outro mundo. Escolha um em que você não esteja, ou espere o foguete ficar sobre algum.

> [!PROBLEM] TRAN mostra FALTA DV.
> Os estágios que sobraram não pagam a partida e a captura, então o foguete nem sai. Gaste menos com TV, ligue AERO ou ASSIST, ou espere uma janela em vez de sair agora. Lembre que os dois estágios do módulo lunar não entram nessa conta: eles ficam guardados para o pouso e a volta.

> [!PROBLEM] POUS mostra ÓRBITA LARGA e manda capturar primeiro.
> O foguete chegou com delta-v de menos para entrar na órbita baixa, e de uma órbita larga ele não desce. Vá em TRAN, aperte CAPT, a primeira tecla da esquerda, e depois EXEC. Com AERO ligado e o escudo térmico inteiro, a captura sai de graça.

> [!PROBLEM] EST mostra SEM PLANO DE FOGUETE.
> O computador só recebe o plano quando o foguete sai do hangar, em cima do [transportador](jsspace:crawler).

> [!PROBLEM] No meio da viagem, o casco fura ou uma peça queima.
> Micrometeoritos, falhas e tempestades solares aparecem de vez em quando, a não ser que o servidor desligue. Use um Remendo de Traje no furo antes que o ar acabe, ponha de volta o bloco que se perdeu e, na tempestade, fique atrás dos tanques e da carga.
