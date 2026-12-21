---
section: supercomputing
order: 40
icon: jsc:seismic_survey_station
shows: [jsc:seismic_survey_station, jsc:geophone]
covers: [jsc:seismic_survey_station, jsc:geophone]
---
# A Estação de Levantamento Sísmico

A Estação de Levantamento Sísmico encontra o minério sob o chão. Golpeia o chão vezes sem conta; os seus geofones escutam os ecos da rocha e dos minérios lá embaixo, e ela escreve-os num arquivo de levantamento na rede. Um supercomputador faz depois a imagem do arquivo: uma figura dos corpos de minério.

> [!DEFINE] Levantamento
> Os ecos de um quadrado de chão, do terreno mais alto até ao fundo do mundo, guardados como arquivo na rede.

> [!DEFINE] Imagem
> O trabalho do supercomputador que transforma os ecos de um levantamento nos corpos de minério, de cima para baixo, uma camada de cada vez.

A estação tem dois blocos de comprimento. Entra na rede pela porta de dados na traseira do seu bloco de trás, como qualquer máquina, e chama-se pelo nome que recebeu com uma etiqueta de nome ou uma bigorna.

Table: Até onde chega um levantamento

| Quadrado | Nós para a imagem |
| --- | --- |
| 32 x 32 | 4 |
| 64 x 64 | 16 |
| 128 x 128 | 48 |
| 256 x 256 | 48, de um supercomputador Exa |

A sua janela mostra o nome e o endereço da estação, o quadrado que você escolhe, os supercomputadores que podem fazer a imagem (basta ou pequeno demais) e o levantamento em curso. INICIAR grava 512 golpes, com meio segundo entre eles; depois a estação envia o arquivo para a imagem e mostra-a à medida que avança. Abra o resultado no Seismic Viewer ([](jsc:seismic_viewer)).

Um Geofone é uma estaca de aço sob uma bobina num ímã de ferrite; a linha da estação leva oito deles.

> [!PROBLEM] A janela diz "pequeno demais" ao lado de todos os supercomputadores.
> Nenhum tem os nós de que o quadrado precisa. Escolha um quadrado menor, ou acrescente nós.

> [!SEE] jsc:seismic_viewer, jsc:seismic_maps, jsc:slurry
