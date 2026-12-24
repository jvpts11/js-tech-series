---
section: shell_software
order: 261
---
# O Midsoft Lithography no prompt

O Midsoft Lithography é o programa do computador ligado numa Estação de Litografia da Legacy em diante. Ele mostra a estação e grava as máscaras dela, que são os desenhos de onde saem os chips ([](jsc:mask_writing)). Numa área de trabalho ele é uma janela. Num terminal, digite litho e ele ocupa a tela inteira.

Antes, você precisa instalar ele. Ele vem num disquete, achado nas construções abandonadas da era Vintage ou comprado de um Programador, ou pelo nome, litho, num Mirror que tenha ele ([](jsc:software_commands)).

1. Coloque uma Máscara Virgem na estação.
2. Digite litho e aperte [[Enter]].
3. Aperte [[Tab]] até acender o tipo de chip que você quer, e escolha a máscara com as setas para cima e para baixo. Se tiver mais de uma máquina ligada, [[S]] passa para a próxima.
4. Aperte [[W]] para gravar a máscara. Leva o tempo de uma exposição, 20 segundos.
5. Aperte [[F3]] para devolver o terminal. A máscara fica no lugar da virgem.

Com uma impressora ligada, a mesma tela imprime os filmes com que as placas são gravadas ([](jsc:film_printing)).

```command
id: jsc:command/linux/litho
```

## Se algo der errado

> [!PROBLEM] O shell não encontra o litho.
> O Midsoft Lithography não está instalado neste computador. Instale ele e digite litho de novo.

> [!PROBLEM] O W não grava nada.
> Não há Máscara Virgem na estação, ou ela está expondo um wafer. Coloque uma virgem, ou espere o wafer sair.

> [!SEE] jsc:mask_writing, jsc:lithography_stations
