---
section: desktop_settings
order: 215
icon: jsc:monitor
---
# Efeitos visuais e o visual básico

Efeitos são as animações e os enfeites da área de trabalho do Frames: o vidro do Frames 7, as coisas que aparecem e somem aos poucos, as sombras e o movimento de uma janela que abre. Eles só mexem na aparência, então, se você prefere uma área de trabalho simples, pode desligar tudo. Cada edição tem a sua página de efeitos, e ela fica dentro de outra página das [Configurações](jsc:frames_settings). Para chegar nela, você deve:

1. Abrir as Configurações, ou o Painel de Controle no Frames 7.
2. Abrir a página que a {{table}} dá para a sua edição.
3. Apertar o botão que fica à direita do título dessa página, com o nome da página de efeitos.

Table: Onde fica a página de efeitos

| Edição | Fica em | Título da página |
| --- | --- | --- |
| Frames 95 | Tela | Efeitos |
| Frames XP | Sistema | Opções de desempenho |
| Frames 7 | Sistema | Opções de desempenho |
| Frames 10 | Personalizar | Personalizar > Efeitos |
| Frames 11 e 12 | Personalizar | Personalizar > Efeitos visuais |

No Frames 7 também dá para chegar nela pela página inicial do Painel de Controle, em Facilidade de Acesso.

## O que cada página de efeitos tem

A {{table}} mostra o que dá para ligar e desligar. Nas edições com botões no rodapé, a mudança só vale quando você aperta OK ou Aplicar, e Cancelar desiste dela.

Table: As opções de cada página de efeitos

| Edição | As opções |
| --- | --- |
| Frames 95 | Uma caixa: "Animar janelas ao minimizar e restaurar". No rodapé, OK, Cancelar e Aplicar. |
| Frames XP | Quatro escolhas prontas, de "Deixar o Frames escolher a melhor opção para o computador" até "Personalizar:". Quatro caixas: animar janelas, menus que aparecem ou deslizam, dicas de tela que aparecem ou deslizam, e sombras nos rótulos dos ícones. No rodapé, OK, Cancelar e Aplicar. |
| Frames 7 | As mesmas escolhas prontas, mais "Habilitar vidro transparente" e as caixas das animações, dos menus, das dicas de tela e das sombras dos ícones. Em Facilidade de Acesso, uma opção: "Desativar todas as animações desnecessárias (quando possível)". |
| Frames 10 | Duas chaves: "Efeitos de transparência" e "Reproduzir animações no Frames". Não tem botões, a mudança vale na hora. |
| Frames 11 e 12 | Uma chave: "Efeitos de animação". Não tem botões, a mudança vale na hora. |

No Frames 10, com Reproduzir animações no Frames desligado, as janelas abrem, fecham e minimizam de uma vez, e os blocos dinâmicos param de virar.

## O visual básico do Frames 7

O vidro do Frames 7 exige bastante da placa de vídeo, então o computador confere os gráficos antes. Se eles forem fracos demais, o Frames 7 cai no visual básico: as mesmas janelas e os mesmos botões, só que opacos, sem vidro. Essa conferência só vale para computadores montados com peças.

O que conta é a nota de gráficos do computador. Ela vem da melhor placa de vídeo, ou dos gráficos do processador se não houver placa. E a memória de vídeo (VRAM), que é a memória da placa, limita a nota que a placa consegue tirar:

Table: A maior nota por memória de vídeo

| Memória de vídeo da placa | Maior nota |
| --- | --- |
| Abaixo de 128 MB | 2,9 |
| 128 MB a 255 MB | 4,9 |
| 256 MB a 511 MB | 5,9 |
| 512 MB a 1.023 MB | 6,9 |
| 1.024 MB ou mais | 7,9 |

O visual básico entra quando a nota fica abaixo de 3,0. Na prática, uma placa com menos de 128 MB de memória de vídeo sempre cai nele no Frames 7, e um computador sem placa, só com os gráficos do processador, também.

O Frames 10 e o Frames 11 fazem a mesma conferência, mas a cara deles não muda: só os efeitos desligam. Já o Frames 95, o XP e o 12 rodam os efeitos com qualquer placa.

Enquanto os gráficos forem fracos demais, todos os efeitos ficam desligados, e a página mostra este aviso: "Gráficos fracos demais para estes efeitos: estão todos desligados. Uma placa mais forte traz de volta o que se escolhe aqui." O que você escolheu continua guardado.

Quando o Frames 7 cai no visual básico, um balão com o título "Frames 7 Basic" avisa, uma vez só.

## A classificação do computador

A página Sistema do Frames 7 mostra uma classificação do computador, com cinco notas: processador, memória, gráficos, jogos e disco. A nota final é a menor das cinco.

## Se algo der errado

> [!PROBLEM] No Frames 7, o vidro ficou opaco e os efeitos sumiram.
> Os gráficos são fracos demais para o vidro, e o Frames 7 está no visual básico. Coloque uma placa de vídeo melhor, com 128 MB de memória de vídeo ou mais ([](jsc:graphics_cards)), e confira a nota de gráficos na página Sistema: ela precisa chegar a 3,0.

> [!PROBLEM] As animações pararam no Frames 10 ou no 11.
> A chave das animações está desligada na página de efeitos, então ligue ela. Se a página disser que os gráficos são fracos demais, coloque uma placa de vídeo melhor.

> [!PROBLEM] As animações pararam no Frames 7.
> A opção "Desativar todas as animações desnecessárias (quando possível)", da Facilidade de Acesso, está ligada. Desligue ela.

> [!DEFINE] Visual básico
> A cara opaca que o Frames 7 usa quando os gráficos do computador não dão conta do vidro.

> [!SEE] jsc:personalize, jsc:graphics_cards, jsc:frames_settings
