---
section: supercomputing
order: 40
icon: jsc:seismic_survey_station
shows: [jsc:seismic_survey_station, jsc:geophone]
covers: [jsc:seismic_survey_station, jsc:geophone]
---
# A Estação de Levantamento Sísmico

Cansou de cavar no escuro? A Estação de Levantamento Sísmico descobre onde estão os minérios embaixo do chão. Ela golpeia o chão várias e várias vezes, os geofones dela escutam os ecos que voltam da rocha e dos minérios, e tudo isso vira um arquivo de levantamento na rede. Depois, um supercomputador transforma o arquivo em uma imagem dos corpos de minério.

> [!DEFINE] Levantamento
> Os ecos de um quadrado de chão, do ponto mais alto do terreno até o fundo do mundo, guardados em um arquivo na rede.

> [!DEFINE] Imagem
> O trabalho do supercomputador que transforma os ecos de um levantamento nos corpos de minério, de cima para baixo, uma camada por vez.

Você vai precisar da estação, de uma rede, de um supercomputador nela com nós suficientes para o quadrado ([](jsc:supercomputers)) e do Seismic Viewer para ver o resultado ([](jsc:seismic_viewer)). A estação não gasta energia.

Table: Até onde vai um levantamento

| Quadrado | Nós para fazer a imagem |
| --- | --- |
| 32 x 32 | 4 |
| 64 x 64 | 16 |
| 128 x 128 | 48 |
| 256 x 256 | 48, de um supercomputador Exa |

A estação fica no meio do quadrado que ela examina. Ela encontra todo bloco que o jogo considera minério, inclusive os de outros mods. E não importa em que rocha ele está: ferro em ardósia profunda conta como ferro.

## Fazendo um levantamento

1. Coloque a estação em cima do chão que você quer conhecer. Ela tem dois blocos de comprimento.
2. Ligue um cabo de dados na porta que fica atrás do bloco traseiro dela. Serve um cabo de acesso ou de backbone, até os da era Standard ([](jsc:data_cables)).
3. Abra a janela dela. Ali estão o nome e o endereço da estação, o quadrado, os supercomputadores que podem fazer a imagem (basta ou pequeno demais) e o levantamento em andamento.
4. Escolha o quadrado, e o supercomputador, se você tiver mais de um. Enquanto você não escolhe, a estação já deixa marcado o maior quadrado que os seus supercomputadores aguentam. Se nenhum der conta do que você escolheu, a janela avisa em âmbar: o INICIAR grava mesmo assim, e o arquivo fica esperando um supercomputador maior.
5. Aperte INICIAR. São 512 golpes, um a cada meio segundo, então leva pouco mais de quatro minutos. PARAR joga fora o que já foi gravado.
6. Espere a imagem. A estação manda o arquivo sozinha, como um trabalho SEISMIC ([](jsc:slurry)), e mostra o quanto já andou. Um quadrado de 64 x 64 leva uns 12 minutos em nós comuns da era Standard.
7. Quando a janela disser que a imagem está completa, abra o resultado no Seismic Viewer.

A estação usa o nome que você der para ela com uma etiqueta ou em uma bigorna, e os levantamentos dela também. A rede guarda os últimos 12 levantamentos, e um novo toma o lugar do mais antigo.

## Como fazer

Um Geofone é uma estaca de aço embaixo de uma bobina, com um ímã de ferrite. A receita da estação leva oito deles. Os dois são feitos na Bancada de Eletrônica Standard ([](jsc:electronics_workbench)).

```recipes
type: jsc:standard_electronics
making: jsc:geophone
```

```recipes
type: jsc:standard_electronics
making: jsc:seismic_survey_station
```

## Se algo der errado

> [!PROBLEM] A janela diz "pequeno demais" do lado de todos os supercomputadores.
> Nenhum tem os nós que o quadrado pede, ligados e com sistema. Escolha um quadrado menor, ou coloque mais nós.

> [!PROBLEM] A janela diz "Gravado; esperando um supercomputador com nós suficientes".
> O levantamento já está salvo na rede. Ele é enviado assim que um supercomputador tiver os nós: ligue eles, ou escolha outra máquina.

> [!PROBLEM] INICIAR não faz nada, e a janela diz "Sem rede: ligue um cabo de dados".
> A estação não está em rede nenhuma. O cabo entra atrás do bloco traseiro, e em nenhuma outra face.

> [!SEE] jsc:seismic_viewer, jsc:seismic_maps, jsc:slurry
