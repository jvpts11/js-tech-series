---
section: hardware
order: 30
---
# Benchmarks

Um benchmark dá ao computador uma série de tarefas, mede quanto tempo cada uma leva e transforma isso numa nota. Serve para comparar dois computadores, para ver o que uma peça nova rendeu e, principalmente, para conferir um overclock: se o computador ficou mesmo mais rápido e se ele aguenta ([](jsc:overclocking)).

Existe um para cada época dos computadores.

> [!DEFINE] Morton SysInfo
> O benchmark do tempo do MC-DOS. Mostra o que o computador é e quantas vezes ele vale um IMB PC XT.

> [!DEFINE] 3DMarc 2001
> Um benchmark de placas de vídeo para o Frames, do Legacy em diante. Roda quatro jogos na velocidade em que a placa consegue desenhar.

> [!DEFINE] Nerdbench 6
> Um benchmark de processador e de vídeo para qualquer sistema com janelas, do Transition em diante, com um teste de estresse.

Table: Os três benchmarks

| Programa | Roda em | Como abrir |
| --- | --- | --- |
| Morton SysInfo | MC-DOS, e Frames pelo prompt, do Vintage em diante | digite `si` no prompt |
| 3DMarc 2001 | Frames, do Legacy em diante | pelo ícone |
| Nerdbench 6 | Qualquer sistema com janelas, do Transition em diante | pelo ícone |

Você consegue os três como qualquer programa ([](jsc:programs)). Cada um quer o computador só para ele: enquanto mede, todos os núcleos trabalham no máximo, então o computador gasta todos os seus watts e esquenta o quanto pode. A nota é o que o computador fez de verdade naquele tempo. Se o calor reduziu a velocidade no meio do caminho, a nota cai ([](jsc:cooling)).

> [!NOTE]
> O teste continua com a janela fechada. Ele só para se o computador for desligado ou se o sistema travar, e aí o programa avisa que o sistema caiu no meio.

## Conferindo um overclock com o Nerdbench

1. Abra o Nerdbench e clique em Fazer um teste, antes de mexer no clock. Leva uns trinta segundos.
2. Ajuste o clock no firmware, ligue o computador de novo e repita o teste.
3. Veja a página Resultados. Cada nota diz quanto está acima do mesmo computador nas configurações dele.
4. Abra Teste de estresse e clique em 30 minutos. Se acabar sem nenhum núcleo errar, o clock aguenta.

Um minuto aqui é um minuto do relógio do jogo: 30 minutos passam em 25 segundos, e as 8 horas do teste mais longo em menos de sete minutos.

### A página Resultados

As três notas do topo são Um núcleo, Todos os núcleos e Vídeo. Um núcleo importa para trabalho que faz uma coisa de cada vez. Todos os núcleos importa para um computador com muita coisa ao mesmo tempo. Embaixo, cada teste tem duas barras: a laranja é agora, a cinza é o mesmo computador nas configurações dele. Memória e Disco quase não mudam com o clock, porque o processador espera por eles por mais rápido que seja.

A faixa no rodapé diz se o calor reduziu a velocidade em algum teste. Se não reduziu, diz quantos graus e quantos watts ainda sobram.

Minhas medições guarda as últimas 24 deste computador. Clique numa para vê-la inteira, ou com o botão direito para apagá-la.

### O teste de estresse

Ele mantém todos os núcleos trabalhando e desenha o clock, a temperatura e os watts ao longo do tempo. Os quadradinhos são os núcleos. Todo processador tem um núcleo mais fraco que os outros, e é ele que falha primeiro: quando o clock está perto do que o processador aguenta, esse núcleo erra uma conta de vez em quando, muito antes de o sistema travar. O Nerdbench diz qual é e o que resolveria, em milivolts a mais ou em clock a menos.

A {{table}} mostra o que a linha do rodapé pode dizer.

Table: O que o teste de estresse diz

| Ele diz | Faça isto |
| --- | --- |
| Que aguenta, e aguentaria mais clock. | Suba esse tanto, se quiser. |
| Que um núcleo é o mais fraco. | Dê os milivolts que ele pede, ou baixe o clock naquele tanto. |
| Que o calor segurou. | Melhore o resfriamento, ou baixe o clock. |
| Que não aguenta essas configurações. | O sistema caiu. Faça o que ele diz antes de voltar a usar o computador. |

## A lista do servidor

O Nerdbench e o 3DMarc mantêm uma lista com as notas de quem joga no servidor. Ninguém entra nela sozinho: clique em Mandar a minha para a lista, na página Resultados, e a sua nota ocupa o seu lugar. Mandar outra substitui a anterior. A página Lista do servidor mostra quem está lá, com o processador e o resfriamento que cada um usou. Clique numa coluna para ordenar por ela.

## 3DMarc 2001

Clique em Benchmark. Ele roda a galeria de uma mina, um dirigível, uma vila e uma ilha no mar, depois mede a velocidade com que a placa preenche a tela e quantos triângulos ela desenha. A imagem anda nos quadros por segundo que a sua placa faz de verdade, então uma placa lenta engasga. A nota sai de tudo isso junto.

Demo passeia pelos jogos sem medir nada. Clique num jogo da lista para ver só aquele. Meus resultados guarda as notas deste computador e manda uma para a lista do servidor. Num computador sem placa de vídeo e sem vídeo no processador, ele não tem com o que desenhar.

## Morton SysInfo

Digite `si` no prompt. À esquerda ele lista as peças do computador, e à direita o índice de computação: quantas vezes o processador é mais rápido que o de um IMB PC XT, ao lado de outras três máquinas mais ou menos da mesma época. O gráfico embaixo é o índice das últimas cem medições. Ele sobe um degrau onde você aumentou o clock no firmware, e afunda onde o calor toma o clock de volta.

Table: As teclas do Morton SysInfo

| Tecla | O que faz |
| --- | --- |
| `F1` | Explica como ler a tela. |
| `F2` | Mede o índice de novo, dez vezes. |
| `F3` | Mede por uma hora do relógio do jogo, 50 segundos. |
| `F5` | Imprime a folha na impressora do computador ([](jsc:printers)). |
| `Esc` | Devolve o prompt. |

## Se algo der errado

> [!PROBLEM] A nota ficou menor do que antes de eu subir o clock.
> O calor reduziu a velocidade do computador. A faixa da página Resultados diz em quantos testes. Melhore o resfriamento, ou tire um pouco de tensão ([](jsc:cooling)).

> [!PROBLEM] O programa diz que o sistema caiu no meio do último teste.
> O clock passou do que o processador aguenta. Baixe um passo, ou ponha mais 25 mV, e faça o teste de estresse de novo.

> [!PROBLEM] As barras de agora e das configurações dele são iguais.
> O computador está nas configurações dele. Primeiro aumente o clock no firmware ([](jsc:overclocking)).

> [!PROBLEM] O 3DMarc diz que não há vídeo aqui.
> Ponha uma placa de vídeo no computador, ou um processador que já venha com vídeo ([](jsc:graphics_cards)).

> [!PROBLEM] O comando `si` não existe.
> O Morton SysInfo não está instalado neste computador, ou o sistema não é o MC-DOS nem o Frames.

> [!SEE] jsc:overclocking, jsc:cooling, jsc:graphics_cards, jsc:processors
