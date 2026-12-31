---
section: supercomputing
order: 50
icon: jsc:seismic_survey_station
---
# O Seismic Viewer

O Seismic Viewer mostra o que um levantamento achou: todos os corpos de minério embaixo de uma Estação de Levantamento Sísmico, em 3D, em cortes e em uma lista com as coordenadas ([](jsc:seismic_survey_station)). Você abre uma estação da rede pelo nome dela, e ele mostra o último levantamento. A de uma rede federada também abre, se aquela rede deixar a sua chamar.

Ele é um programa à parte, que nenhum sistema traz. Procure o DVD dele nas construções abandonadas da era Standard ([](jsc:abandoned_buildings)), compre de um Programador ([](jsc:computer_villagers)) ou instale pelo Mirror da rede, onde o nome dele é seisview ([](jsc:programs)). Ele roda no Frames 7 em diante e nas áreas de trabalho dos outros sistemas. Ele já abre na lista das estações: escolha uma e aperte Abrir. Para trocar de estação depois, use o botão "Abrir estação...", embaixo na janela.

Table: As abas

| Aba | O que mostra |
| --- | --- |
| Volume | Os corpos de minério em 3D, dentro da caixa de chão em que eles estão, com as coordenadas nas bordas e o norte marcado. Arraste para girar, e use a roda do mouse para chegar perto. Enquanto a imagem está sendo feita, aparece o chão por fora, uma linha amarela na camada em que ela está, e o que falta fica tracejado. |
| Cortes | O chão como o levantamento encontrou, com os blocos encolhidos: de lado, por um z, e de cima, em uma altura. O controle muda a profundidade, e as caixinhas mostram ou escondem cada minério. Clicar em um corte move o outro para aquele ponto, e a linha de status diz o que está embaixo do ponteiro. |
| Minérios | Cada corpo: o minério, o centro, a profundidade, a extensão, os blocos e a certeza. "Mostrar no volume" aponta a câmera para ele, "Marcar no mapa" marca ele no mapa de um mod de mapas, como o JourneyMap ou o Xaero's, e "Copiar coordenadas" copia o centro. |
| Levantamento | Os dados do levantamento: a estação, a área, a profundidade, quando foi gravado, a malha e a imagem, e também as vistas salvas dele. |

Então, para ir atrás do que você achou, abra a aba Minérios, escolha o maior corpo, copie o centro dele e vá cavar.

> [!DEFINE] Vista
> Um arquivo .svw que guarda o que você estava vendo em um Seismic Viewer: o levantamento, a aba, a câmera ou o corte, a profundidade e os minérios mostrados.

"Salvar vista..." salva uma vista em um arquivo, e "Abrir vista..." abre ela em qualquer computador seu que alcance o levantamento. "Exportar mapa..." imprime a faixa do corte como um Mapa Sísmico, na impressora ligada ao computador ([](jsc:seismic_maps)).

Tenha em mente que o levantamento mostra o chão do dia em que foi gravado, então o minério que você já tirou continua aparecendo. E o número de blocos de cada corpo é uma estimativa feita pelos ecos: com mais nós, a certeza é maior.

## Se algo der errado

> [!PROBLEM] Ele diz "Ainda nenhuma estação de levantamento na rede."
> Nenhuma estação da sua rede está carregada. Confira o cabo de dados dela, e se o chunk dela está carregado.

> [!PROBLEM] Abrir não abre a estação, e diz que ela "ainda não tem levantamento".
> Vá até a estação, escolha um quadrado e aperte INICIAR ([](jsc:seismic_survey_station)).

> [!PROBLEM] Abrir diz que a estação "está gravando o primeiro levantamento".
> Espere os quatro minutos dos golpes. A própria lista mostra quando ele estiver gravado.

> [!PROBLEM] Metade do chão está tracejada.
> O supercomputador ainda não chegou lá, porque ele trabalha de cima para baixo. A janela diz quanto tempo falta.

> [!PROBLEM] Ele diz que não há impressora para imprimir o mapa.
> Ligue uma impressora neste computador, com papel dentro ([](jsc:printers)).

> [!SEE] jsc:seismic_survey_station, jsc:seismic_maps
