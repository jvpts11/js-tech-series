---
section: supercomputing
order: 50
icon: jsc:seismic_survey_station
---
# O Seismic Viewer

O Seismic Viewer abre uma estação de levantamento da rede pelo nome que ela usa, da sua própria rede ou de uma federada alcançada pelo direito call, e mostra o seu último levantamento.

Table: As abas

| Aba | O que mostra |
| --- | --- |
| Volume | Os corpos de minério em 3D, na caixa de chão onde estão, com as arestas nomeadas pelas suas coordenadas e o norte marcado. Arraste para girar, a roda para aproximar. Enquanto a imagem é feita: o exterior do terreno, uma linha amarela na camada alcançada e o chão abaixo dela tracejado. |
| Cortes | O chão como o levantamento o encontrou, os blocos encolhidos: de lado por um z, e de cima a uma altura. O controle deslizante define a profundidade; as marcas mostram ou escondem cada minério. Um clique num corte move para lá o corte do outro; a linha de estado diz o que está sob o ponteiro. |
| Minérios | Cada corpo de minério: o seu minério, centro, profundidade, extensão, blocos e certeza. "Mostrar no volume" aponta a câmera para ele, "Marcar no mapa" põe-no nos seus mapas, "Copiar coordenadas" copia o seu centro. |
| Levantamento | Os dados do levantamento: a estação, a área, a profundidade, quando foi gravado, a malha e a imagem; e as vistas guardadas dele. |

> [!DEFINE] Vista
> Um arquivo .svw que guarda o levantamento que um Seismic Viewer mostra, a aba, a câmera ou o corte, a profundidade e os minérios mostrados.

"Guardar vista..." escreve uma vista num arquivo; "Abrir vista..." abre-a em qualquer computador seu que alcance o levantamento. "Exportar mapa..." imprime a faixa do corte como um Mapa Sísmico na impressora da rede ([](jsc:seismic_maps)).

O número de blocos de cada corpo é uma estimativa pelos ecos: mais nós tornam-na mais segura.

> [!SEE] jsc:seismic_survey_station, jsc:seismic_maps
