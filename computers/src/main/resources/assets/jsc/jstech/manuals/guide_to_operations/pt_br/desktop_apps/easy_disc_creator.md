---
section: desktop_apps
order: 84
icon: jsc:cd_rom
---
# Easy Disc Creator

O Easy Disc Creator, da Roxa, faz cópias de discos: ele passa o que está em uma mídia para outra virgem, do mesmo formato ou de um maior. Serve para disquete, CD, DVD, Blu-ray, pen drive e até vinil, usando uma Unidade de Vinil RW ([](jsc:vinyl_rw_drives)). Assim um disco de instalação só já basta para dar uma cópia a cada computador seu.

Ele roda no Frames, do Frames 95 em diante, e ocupa 32 megabytes (MB) de disco. Nenhum sistema vem com ele: procure o CD nas construções abandonadas da era Legacy ([](jsc:abandoned_buildings)), compre de um Programador ([](jsc:computer_villagers)), ou instale `edc` se o Mirror da sua rede já tem ele ([](jsc:programs)). Você também vai precisar de uma mídia virgem e de uma unidade ligada ao computador que aceite essa mídia ([](jsc:drives)).

1. Escolha em Copiar de a unidade com o original, e em Gravar em a unidade com a mídia virgem. As duas listas mostram o que tem em cada unidade.
2. Escolha quantas cópias você quer, até 9 cópias.
3. Aperte Copiar. Ele lê a origem, grava a mídia virgem e confere a cópia, na velocidade de gravação da mídia virgem. Quando acaba, ele diz "A cópia terminou."

Se você só tem uma unidade, também dá certo: ele lê a origem primeiro e depois pede a mídia virgem. Aí é só tirar o original, colocar a virgem e apertar OK. Com mais de uma cópia, ele pede cada mídia seguinte do mesmo jeito. Discos de instalação copiam como qualquer outro, mas itens nunca: ele recusa os discos que guardam o armazenamento da rede e os arquivos .dat.

Para copiar um vinil, o programa grava a música e depois corta ela em outro disco. Em uma Unidade de Vinil RW, a gravação leva o tempo da própria música; depois ele pede um Disco de Vinil Virgem e corta a música nele.

O botão Gravar uma imagem... passa uma imagem de sistema, um arquivo .img que está no disco deste computador, para a mídia virgem escolhida em Gravar em. Uma imagem dessas é um sistema seu, que você montou em Sigma ([](jsc:sigma_projects)), e o disco gravado instala esse sistema.

## Se algo der errado

> [!PROBLEM] O Easy Disc Creator recusa o disco.
> Ele guarda o armazenamento da rede ou um arquivo .dat, e esses dois nunca copiam.

> [!PROBLEM] A mídia virgem é pequena demais.
> Use uma do mesmo formato do original, ou de um maior.

> [!PROBLEM] Ele diz que a unidade não tem mídia virgem para gravar.
> A mídia que está na unidade já tem alguma coisa. Coloque uma virgem.

> [!PROBLEM] A lista de unidades está vazia.
> Nenhuma unidade está ligada a este computador. Ligue uma com um cabo periférico, ou coloque uma em uma baia dele ([](jsc:drives)).

> [!PROBLEM] A cópia parou no meio.
> Uma unidade foi desligada do computador, ou a mídia foi tirada dela. Coloque tudo de volta e comece a cópia de novo.

> [!SEE] jsc:drives, jsc:extended_cd_drives, jsc:vinyl_rw_drives
