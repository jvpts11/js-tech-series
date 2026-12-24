---
section: starting_a_computer
order: 3
icon: jsc:personal_computer
---
# Ligando o computador

Quando você liga um computador, dá para acompanhar tudo pelo monitor: primeiro ele confere as peças, depois procura um sistema para iniciar, e por fim o sistema carrega.

Essa conferência é o autoteste de inicialização (POST). Nele, o firmware ([](jsc:firmware)) testa cada peça que encontra. É também o único momento em que dá para entrar nas telas do próprio firmware, então fique de olho.

Antes de tudo, você precisa de um computador com a montagem completa ([](jsc:first_computer)), de energia chegando nele ([](jsc:power_supplies)) e de um monitor ligado a ele ([](jsc:monitors)).

## Apertando o botão

1. Aperte o botão de energia na frente do gabinete ([](jsc:case_front)).
2. Clique na tela do monitor e acompanhe o autoteste.
3. Durante o autoteste, aperte [[DEL]] para entrar no Setup ou [[F12]] para abrir o Menu de Inicialização. Se não apertar nada, o computador segue para o sistema dele.

Se você desligar o computador no meio do autoteste, a tela continua aberta até você apertar [[Esc]].

Table: As teclas enquanto o computador inicia

| Tecla | O que faz |
| --- | --- |
| `DEL` | Entra no Setup, enquanto o autoteste roda. |
| `F12` | Abre o Menu de Inicialização, quando há um disco ou uma mídia que possa iniciar o computador. |
| Qualquer tecla | Depois de um autoteste que não achou nada para iniciar, vai para o Setup. |

## O que aparece na tela

As placas mais antigas, Vintage, Legacy e Transition, vão escrevendo o que encontram, uma linha por vez. Aparece uma linha nova a cada 0,15 segundo, mais ou menos, e um bipe curto no final avisa que está tudo certo. A {{table}} mostra as linhas, na ordem.

```drawing jsc:post 97 O autoteste de uma máquina Vintage.
{"era":"vintage","at":90}
```

```table
{"caption": "As linhas da inicialização", "heads": ["Linha", "O que ela diz"], "rows": [[{"literal": "Processador :"}, {"words": "O nome do processador, os núcleos e o clock dele, ou \"não detectado\". Nas máquinas Legacy e Transition a linha é Processador Principal."}], [{"literal": "Placa :"}, {"words": "O nome da placa-mãe. Nas máquinas Legacy e Transition ele aparece do lado do nome do computador."}], [{"literal": "Memória :"}, {"words": "A memória contada até ali, que vai subindo durante o teste, e no fim OK. Nas máquinas Legacy e Transition a linha é Teste de Memória."}], [{"literal": "Vídeo :"}, {"words": "O nome da placa de vídeo, ou nenhum quando não há placa. Nas máquinas Legacy e Transition a linha é Adaptador de Vídeo."}], [{"literal": "Detectando unidades"}, {"words": "O firmware procura os discos e as unidades, e mostra cada um que acha."}], [{"literal": "Inicializando a partir de"}, {"words": "O disco por onde o computador vai iniciar, quando ele já achou um sistema."}]]}
```

Da Standard em diante, o firmware esconde tudo isso atrás de uma imagem: a marca dele, o nome do computador e uma barra que vai enchendo. As peças ficam resumidas numa linha só, embaixo, à esquerda, e as duas teclas piscam à direita.

```drawing jsc:post 97 O autoteste de uma máquina Standard.
{"era":"standard","at":90}
```

Em qualquer placa, é aqui que aparece um aviso quando alguma peça precisa de atenção: uma fonte gasta ([](jsc:power_supplies)), um computador que se desligou por causa do calor ([](jsc:cooling)) ou um overclock que falhou ([](jsc:overclocking)). Mesmo com o aviso, ele continua iniciando.

## Quanto tempo leva

O autoteste leva de 2 a 12 segundos. Quanto mais módulos de memória e dispositivos ele achar, mais demora, e quanto mais nova a era, mais rápido termina.

Depois do autoteste o sistema carrega, e isso leva de 2 a 20 segundos. Demora mais com um sistema grande, um disco lento ou pouca memória. Desligar leva um terço do tempo de ligar, mas nunca menos de 1 segundo nem mais de 5 segundos.

> [!DEFINE] Autoteste de inicialização (POST)
> A conferência que o firmware faz toda vez que o computador liga, peça por peça, antes de procurar um sistema.

> [!DEFINE] Setup
> As telas de ajustes do próprio firmware. As páginas dele mostram os discos e as peças que o firmware encontrou.

> [!DEFINE] Menu de Inicialização
> A lista que o firmware abre com o F12, para iniciar um disco ou uma mídia só desta vez.

## Se algo der errado

> [!PROBLEM] Nada acontece quando você aperta o botão de energia.
> Ou não está chegando energia no computador, ou ele ainda está quente demais depois de ter se desligado. Leve um cabo de energia até ele ([](jsc:power_supplies)), ou espere esfriar ([](jsc:cooling)). Sem placa-mãe ou sem fonte ele também não dá sinal de vida ([](jsc:first_computer)).

> [!PROBLEM] O botão liga, mas o computador não roda.
> As peças não formam uma montagem válida. Veja o que cada recusa quer dizer ([](jsc:build_refusals)).

> [!PROBLEM] As ventoinhas giram, mas não há imagem.
> Ou a placa-mãe está sem firmware, ou o computador não tem saída de vídeo. Clique no monitor, e a linha que aparece em cima da hotbar diz qual dos dois é ([](jsc:firmware), [](jsc:graphics_cards)).

> [!PROBLEM] O DEL não faz nada.
> Ele só funciona enquanto o autoteste roda. Desligue o computador, ligue de novo e aperte DEL a tempo.

> [!PROBLEM] O F12 não faz nada.
> O Menu de Inicialização só abre quando há um disco ou uma mídia que possa iniciar o computador ([](jsc:no_bootable_device)).

> [!SEE] jsc:firmware, jsc:setup_utility, jsc:boot_menu
