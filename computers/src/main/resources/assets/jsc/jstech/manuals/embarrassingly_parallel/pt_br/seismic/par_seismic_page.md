---
section: par_seismic_parts
order: 630
---
# Um levantamento, do começo ao mapa

Cansou de cavar para descobrir o que tem lá embaixo? Um levantamento sísmico mostra cada corpo de minério debaixo de um quadrado de chão, até o fundo do mundo, e ainda imprime o mapa.

> [!DEFINE] Levantamento
> Os ecos de um quadrado de chão, guardados como um arquivo na rede, que um supercomputador transforma numa imagem dos minérios.

1. Coloque a Estação de Levantamento Sísmico em cima do terreno que interessa, ligada à sua rede por um cabo de dados ([](jsc:seismic_survey_station)). Dê um nome a ela com uma etiqueta ou uma bigorna.
2. Abra a janela dela, escolha o quadrado e um supercomputador com nós suficientes para fazer a imagem, e aperte INICIAR.
3. Espere: ela bate no chão 512 vezes, uma a cada meio segundo, enquanto os geofones escutam os ecos. Os vizinhos de baixo já devem ter reclamado com o síndico. Ela grava tudo num arquivo da rede e manda para o supercomputador, que faz a imagem de cima para baixo, uma camada por vez.
4. Abra o Seismic Viewer em qualquer computador da rede e, nele, abra a estação pelo nome ([](jsc:seismic_viewer)).

A {{table}} mostra quanto supercomputador cada quadrado pede.

Table: Os quadrados

| Quadrado | Nós para fazer a imagem |
| --- | --- |
| 32 x 32 | 4 |
| 64 x 64 | 16 |
| 128 x 128 | 48 |
| 256 x 256 | 48, de uma máquina Exa |

No visualizador, a aba Volume mostra os corpos de minério em 3D. Cortes mostra o chão bloco por bloco, de lado e de cima. Minérios lista cada corpo com o centro, a profundidade, o tamanho, quantos blocos tem e a certeza disso. E Levantamento guarda os dados e as vistas que você salvou.

"Exportar mapa..." imprime a faixa do corte como um Mapa Sísmico, na impressora da rede, e ele mostra o desenho na sua mão ou numa moldura ([](jsc:seismic_maps)).

> [!PROBLEM] A janela da estação diz que todos os supercomputadores são pequenos demais.
> Nenhum tem os nós que esse quadrado pede. Escolha um quadrado menor, ou acrescente nós.

> [!SEE] jsc:seismic_survey_station, jsc:seismic_viewer, jsc:seismic_maps
