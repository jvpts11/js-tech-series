---
section: frames_machine_tools
order: 224
---
# O Monitor do Sistema

O Monitor do Sistema mostra como a máquina está, tudo numa tela só: o processador, a memória, os gráficos, os discos, a energia e a temperatura. Ele só lê, então não dá para mudar nada nele. Para encerrar um programa, o lugar é o Gerenciador de Tarefas ([](jsc:task_manager)).

Vale abrir ele antes de um programa pesado, para ver se sobra memória. A parte da memória mostra quanto da RAM os programas ocupam e quanto está livre. Ele vem em todas as edições, no menu Iniciar.

## O que ele mostra

Table: As partes do Monitor do Sistema

| Parte | O que mostra |
| --- | --- |
| Processador | O nome, o conjunto de instruções e a velocidade dele. |
| Memória | Quanto está em uso, do total em MB, e quanto está livre. Embaixo, quanto cada programa ocupa, e o swap, que é o pedaço de um disco que faz as vezes de memória quando ela falta ([](jsc:swap)). |
| Gráficos | A memória de vídeo em uso, do total, e a carga da placa, em por cento. Aparece "sem GPU" quando a máquina não tem placa de vídeo nem gráficos no processador. |
| Armazenamento | Uma barra para cada disco, com o do sistema marcado (sistema), e quantos programas estão instalados. |
| Energia | Quanto as peças consomem perto do que a fonte aguenta, e quanto vem da linha, em FE por tick, com um gráfico pequeno. |
| Temperatura | O calor do processador perto dos 90 graus Celsius, que é quando ele começa a ficar lento, com um gráfico pequeno. |

O período dos gráficos se escolhe no menu ao lado de Energia: a última hora, o último dia ou os últimos 7 dias do jogo.

Uma barra quase cheia já diz o que fazer. Se falta memória, feche programas ou coloque mais módulos ([](jsc:frames_memory)). Se falta espaço, coloque um disco maior ([](jsc:disks)).

> [!DEFINE] Carga
> O quanto uma parte da máquina está ocupada, em por cento.

> [!DEFINE] Em uso
> A memória que os programas já pegaram para eles. O que sobra é a memória livre.

## Se algo der errado

> [!PROBLEM] Uma barra demora um pouco para mudar.
> A janela lê a máquina de novo a cada 40 quadros da tela, mais ou menos. Espere um instante e olhe de novo.

> [!PROBLEM] A temperatura está perto dos 90 graus, e a máquina ficou lenta.
> O processador está quente demais e diminui o ritmo sozinho. Coloque um cooler melhor ([](jsc:cooling)).

> [!SEE] jsc:task_manager, jsc:this_pc
