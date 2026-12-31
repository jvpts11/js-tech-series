---
section: midsoft_installs
order: 199
icon: jsc:dvd_rom
---
# Instalando o Frames 7, 10, 11 e 12

Do Frames 7 em diante, o Setup é uma janela que você usa com o mouse: ele pergunta onde o sistema vai ficar e como o computador vai se chamar, e copia os arquivos. As perguntas são as mesmas em todas as edições, só mudam a aparência e as palavras.

O Frames 7 vem em DVD, que vai numa Unidade de DVD. Já o Frames 10, o 11 e o 12 vêm em pen drive, que vai na porta USB de uma Dock Station ligada ao computador, ou numa porta USB da frente do gabinete, se ele for da Transition em diante ([](jsc:drives), [](jsc:dock_station), [](jsc:case_front)).

## Abrindo o Setup

1. Coloque o DVD na unidade, ou espete o pen drive.
2. Ligue o computador e aperte [[F12]] durante o autoteste. Vai abrir o Menu de Inicialização ([](jsc:boot_menu)).
3. Escolha o instalador da sua edição, como "instalador do Frames 10".
4. Siga as páginas, que estão nas tabelas abaixo. O [[Enter]] faz o mesmo que o botão Avançar.
5. Quando a página disser "O Setup terminou.", tire a mídia e clique em Reiniciar.

Um computador sem sistema nenhum vai sozinho para o firmware, e é de lá que você abre o instalador ([](jsc:setup_utility)). O [[F3]] sai do Setup enquanto a cópia não começou. Já o [[Esc]] só fecha o monitor: o Setup fica onde estava, e a cópia continua sem você.

## Frames 7

O Setup do Frames 7 é uma janela de vidro com o título "Instalar o Frames". Ele só pergunta o nome depois da cópia, e mostra no pé da tela as duas fases da instalação: "Coletando informações" e "Instalando o Frames".

Table: As páginas do Frames 7

| Página | O que mostra |
| --- | --- |
| Boas-vindas | Um botão grande, "Instalar agora", e o disco que o Setup achou para o sistema. |
| Disco | "Onde você quer instalar o Frames?" |
| Cópia | "Instalando o Frames...", com os passos Copiando arquivos do Frames, Expandindo arquivos do Frames, Instalando recursos, Instalando atualizações e Concluindo a instalação. |
| Nome | "Escolha um nome para o computador para distingui-lo na rede." |
| Fim | "O Setup terminou." |

## Frames 10

A janela do Frames 10 é branca e tem o título "Setup do Frames". Depois que os arquivos são copiados, a página do nome toma a tela inteira, em azul.

Table: As páginas do Frames 10

| Página | O que mostra |
| --- | --- |
| Boas-vindas | Um botão grande, "Instalar agora", e o disco que o Setup achou para o sistema. |
| Disco | "Onde você quer instalar o Frames?" |
| Cópia | "Instalando Frames", com os passos Copiando arquivos do Frames, Preparando arquivos para instalação, Instalando recursos, Instalando atualizações e Concluindo. |
| Nome | "Dê um nome ao seu PC": é o nome que o computador usa na rede. |
| Fim | "O Setup terminou." |

## Frames 11

O Frames 11 usa cartões claros, numa janela com o título "Setup do Frames 11", e cada cartão tem os botões Avançar e Voltar. Aqui o nome vem antes da cópia, então depois que ela começa você não precisa responder mais nada.

Table: As páginas do Frames 11

| Página | O que mostra |
| --- | --- |
| Boas-vindas | "Instalar o Frames 11", e o disco que o Setup achou para o sistema. O Avançar segue. |
| Disco | "Onde você quer instalar o Frames 11?" |
| Nome | "Nomeie este PC". |
| Cópia | "Instalando Frames 11", com os passos Copiando arquivos, Criando as pastas do sistema, Adicionando os programas embutidos e Configurando a entrada de boot. |
| Fim | "O Setup terminou." O botão deste cartão é Reiniciar. |

```drawing jsc:installer 97 O Frames 11 instalando, com os passos marcados conforme terminam.
{"system":"jsc:frames_11","page":"copy","at":50}
```

## Frames 12

O Frames 12 tem um instalador só dele: um cartão numa tela escura, com os quatro passos escritos no alto, Idioma, Onde vai ficar, Colocando lá e Seu nome.

Table: As páginas do Frames 12

| Página | O que mostra |
| --- | --- |
| Olá | O idioma, que é o do seu jogo, quanto do disco o Frames ocupa, e se o processador neural (NPU) deste computador dá conta do Autopilot. |
| Onde o Frames vai ficar? | Cada disco como uma barra, cortada onde ficam as partições. Clique num pedaço para escolher: a linha embaixo diz o que acontece com o que está ali. |
| Colocando o Frames 12 lá | Quanto da cópia já foi. Dá para sair do monitor enquanto isso. |
| Como se chama este PC? | O nome que os outros computadores da rede veem. |
| O Frames 12 está pronto | O botão "Reiniciar agora" inicia ele. |

Num disco novo, deixe o espaço livre escolhido e clique em Instalar. Para mexer nas partições antes, clique em Mudar: aparecem Excluir, Formatar, Nova e Estender para o pedaço escolhido, e as que perdem arquivos perguntam primeiro.

```drawing jsc:installer 97 O Frames 12 pergunta onde vai ficar, com cada disco numa barra.
{"system":"jsc:frames_12","page":"disk"}
```

## A página do disco do Frames 7, 10 e 11

Num disco novo só existe uma linha, "Disco 0, espaço não alocado". Deixe ela escolhida e clique em Avançar: o Setup cria as partições de que precisa e instala ali. Na maioria dos computadores é só isso.

Já num disco que tem alguma coisa, é nesta página que você diz exatamente onde o sistema vai ficar. Ela lista os discos e as partições de cada um ([](jsc:partitions)) numa tabela com as colunas Disco, Tamanho, Livre e Contém. Uma linha embaixo da tabela diz o que o Avançar vai fazer com a linha escolhida, e vale a pena ler antes de clicar.

Entre a tabela e essa linha ficam cinco links, a {{table}}. Cada um também tem uma tecla.

Table: Os links embaixo da lista de partições

| Link | Tecla | Quando funciona |
| --- | --- | --- |
| Atualizar | `R` | Sempre. Ele lê os discos de novo. |
| Excluir | `D` | Numa partição. Ele pergunta antes, porque todo arquivo e item dela se perde. |
| Formatar | `F` | Numa partição. Ele pergunta antes, pelo mesmo motivo. |
| Novo | `N` | Num espaço livre, enquanto o disco aceita mais uma partição. Ele abre uma caixa de tamanho. |
| Estender | `X` | Numa partição com espaço livre logo depois, quando o sistema de arquivos dela consegue crescer. |

O Novo abre uma linha com a caixa de tamanho, a unidade MB e os botões Aplicar e Cancelar. Digite quanto do espaço livre a nova partição vai usar. O resto fica não alocado, para outra partição mais tarde. Enquanto essa caixa está aberta, só o Atualizar e o próprio Novo ficam acesos, e o Avançar espera você aplicar ou cancelar.

Uma partição pequena, que Contém "As entradas de inicialização", é por onde a UEFI inicia o computador. O Setup cria essa partição quando o disco não tem uma. Não mexa nela: todos os sistemas do disco iniciam por ali.

```drawing jsc:installer 97 A página do disco do Frames 10, com os links embaixo da lista.
{"system":"jsc:frames_10","page":"disk"}
```

## Se algo der errado

> [!PROBLEM] O firmware não oferece o instalador e diz: "Nenhuma mídia de instalação está em uma unidade conectada a esta máquina."
> A Unidade de DVD ou a Dock Station não está ligada ao computador, ou a mídia não está nela. Coloque a mídia e ligue a unidade ([](jsc:peripheral_cables)).

> [!PROBLEM] A página do disco diz: "Não há espaço para o Frames 10 aqui."
> Escolha uma partição ou um espaço livre maior. Se o disco está cheio de partições que você não usa, tire elas com o link Excluir e escolha o espaço livre que sobrar.

> [!PROBLEM] A página do disco diz que o Frames não pode ser instalado nesta partição como ela está: formate-a primeiro.
> A partição tem outro sistema, ou usa um sistema de arquivos em que o Frames não roda. Escolha outra linha se quiser guardar o que está ali, ou clique em Formatar para perder tudo e instalar nela.

> [!PROBLEM] A cópia para e diz: "A mídia foi retirada antes que o sistema fosse gravado."
> Coloque a mídia de volta, comece o Setup de novo e só tire ela quando a cópia terminar.

> [!SEE] jsc:frames_setup_95_xp, jsc:two_systems, jsc:dock_station, jsc:drives
