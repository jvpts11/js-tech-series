---
section: sigma_start
order: 410
---
# Os editores

Um programa em Sigma é escrito em um editor de texto. Seis programas abrem código Sigma: o Editor, o vim, o Emacs, o Virtual Studio, o Virtual Studio Code e o Exposure. A diferença entre eles é onde cada um roda e o quanto ele ajuda você.

A {{table}} mostra onde cada editor roda.

Table: Onde cada editor roda

| Programa | Onde roda | Disco e memória |
| --- | --- | --- |
| Editor | Em toda área de trabalho | Já vem com o sistema |
| vim | No terminal de qualquer sistema | 8 MB de disco, 4 MB de memória |
| Emacs | No terminal de qualquer sistema, dividido em dois para você ler o código junto com o que o compilador disse | 24 MB de disco, 12 MB de memória |
| Virtual Studio | Só no Frames | 512 MB de disco, 256 MB de memória |
| Virtual Studio Code | Frames, Linux, os BSDs, Solarix, PK-UX e os sistemas da Quince | 128 MB de disco, 48 MB de memória |
| Exposure | Frames, Linux, os BSDs, Solarix, PK-UX e os sistemas da Quince | 192 MB de disco, 64 MB de memória |

A memória da tabela é a que cada um usa em um computador Legacy. Como em todo programa, ela dobra a cada era depois dessa.

O vim e o Emacs tomam conta do terminal de onde foram abertos, por isso funcionam mesmo onde não existe área de trabalho, e em computadores de qualquer era, a partir da Vintage. Cada um tem uma página só para as teclas dele ([](jsc:vim), [](jsc:emacs)). Já o Virtual Studio, o Virtual Studio Code e o Exposure são instalados como qualquer outro programa ([](jsc:programs)), e os três precisam de um computador Legacy ou mais novo. No Frames, também precisam do Frames XP ou mais novo.

E qual usar? Em um Vintage, vim ou Emacs. No Frames, o Virtual Studio faz o serviço inteiro sozinho, com projetos e tudo. Nas outras áreas de trabalho, o Virtual Studio Code é o mais leve para escrever um programa, e o Exposure é o melhor para cuidar de muitos.

A {{table}} mostra o que mais cada um precisa para compilar e rodar um programa.

Table: O que cada editor precisa para compilar e rodar

| Programa | O que instalar junto |
| --- | --- |
| Editor, vim e Emacs | O compilador da sua linguagem. Você compila e roda pelo prompt; o Emacs também compila com M-x compile. |
| Virtual Studio | Nada: ele compila por conta própria, e o programa pronto roda pelo nome. |
| Virtual Studio Code e Exposure | O compilador da sua linguagem e o Sigma Runtime, porque eles digitam os comandos deles no terminal ([](jsc:sigma_installing)). |

## Virtual Studio

O Virtual Studio, da Midsoft, é a oficina completa do Sigma# em uma janela só, e roda apenas no Frames. Ele trabalha com projetos e soluções, e é o único editor que diz quanto uma chamada vai custar antes de você escrever ela. Veja mais em [](jsc:virtual_studio).

> [!DEFINE] solução
> Uma pasta que junta vários projetos, com um arquivo que lista todos eles.

```drawing jsc:desktop 97 A Janela Inicial do Virtual Studio no Frames 10.
{"system":"jsc:frames_10","windows":[{"program":"jsc:virtual_studio","x":10,"y":6,"w":360,"h":226}],"zoom":1.3}
```

A {{table}} mostra as teclas do Virtual Studio.

Table: Teclas do Virtual Studio

| Tecla | O que faz |
| --- | --- |
| `F5` | Compila o projeto de inicialização para o depurador e começa a depurar, ou continua até o próximo ponto de parada ([](jsc:sigma_debugging)). |
| `Ctrl+F5` | Iniciar Sem Depurar: compila o projeto de inicialização e roda ele no terminal. |
| `Ctrl+Shift+B` | Compila, um por um, os projetos da solução que geram um programa, um pacote ou um sistema, e mostra o resultado na aba Saída. Sem solução, compila o arquivo aberto. |
| `Ctrl+Shift+N` | Abre o assistente de Novo Projeto. |
| `Ctrl+S` | Salva o arquivo. |
| `Ctrl+F` | Procura um texto no arquivo. |
| `Ctrl+G` | Vai para uma linha. |
| `Ctrl+W` | Fecha a aba. |
| `Ctrl+.` | Implementa uma interface. |
| `Ctrl+Crase` | Abre o terminal, pronto para você digitar. |
| `Ctrl+Space` | Mostra as sugestões do que pode vir a seguir, se elas estiverem ligadas. |

A Janela Inicial guarda os seus projetos recentes de uma sessão para a outra. O Novo Projeto traz todos os tipos de projeto em uma lista que rola. Nas duas linguagens: Aplicativo de Console, Aplicativo de área de trabalho, Script, Serviço, Biblioteca de Classes, Pacote, Sistema operacional e Projeto Vazio. Só em Sigma#: Aplicativo Web Blazar, Biblioteca de Componentes Blazar e App de Telefone. As Propriedades de um projeto têm as páginas Aplicativo, Compilação, Memória, Depuração e Referências. Compilar grava o programa em `bin\Debug` ou em `bin\Release`, e Limpar apaga os dois. O passeio completo está em [](jsc:virtual_studio).

## Virtual Studio Code

O Virtual Studio Code, também da Midsoft, é um editor leve que já vem com o terminal dentro, então você escreve, compila e roda sem sair dele.

> [!DEFINE] Virtual Studio Code
> Um editor leve com um terminal embutido, em que você escreve, compila e roda um programa em uma janela só.

Table: Teclas do Virtual Studio Code

| Tecla | O que faz |
| --- | --- |
| `F5` | Iniciar Depuração: compila o arquivo aberto para o depurador e começa a depurar ele ([](jsc:sigma_debugging)). |
| `Ctrl+F5` | Executar Arquivo: compila o arquivo e digita o sigma run no terminal, com a listagem na pasta build. Se você abriu uma pasta, compila o programa dela na pasta bin e roda. |
| `Ctrl+Shift+B` | Compilar Arquivo: salva o arquivo e digita o comando do compilador, que grava a listagem na pasta build. |
| `Ctrl+Shift+P` | Abre a paleta de comandos, que lista todos os comandos com as teclas deles. |
| `Ctrl+Shift+M` | Troca o painel de baixo entre Problemas e o terminal. |
| `Ctrl+P` | Vai para um arquivo pelo nome. |
| `Ctrl+G` | Vai para uma linha. |
| `Ctrl+F` | Procura um texto no arquivo. |
| `Ctrl+O` | Escolhe uma pasta para abrir como espaço de trabalho. |
| `Ctrl+S` | Salva o arquivo. |
| `Ctrl+,` | Abre as configurações. |
| `Ctrl+W` | Fecha a aba. |
| `Ctrl+.` | Implementa uma interface. |
| `Ctrl+Crase` | Vai para o terminal. |
| `Ctrl+Space` | Mostra as sugestões do que pode vir a seguir. |

A pasta que você abre vira o espaço de trabalho, e Executar compila o programa dela e já roda. Selecionar modo de linguagem troca a linguagem em que um arquivo é lido: clique na linguagem na barra de status, aperte Ctrl+K e depois M, ou procure na paleta de comandos.

## Exposure

O Exposure, da Daylight Foundation, compila de uma vez todos os programas de uma pasta, e assim você vê o que mais uma mudança quebrou. Em troca, ele não sugere nada enquanto você digita.

> [!DEFINE] Exposure
> Um editor que compila todos os programas de uma pasta de uma vez, para você ver o que mais a sua mudança quebrou.

A {{table}} mostra as teclas do Exposure.

Table: Teclas do Exposure

| Tecla | O que faz |
| --- | --- |
| `F5` | Confere a pasta: compila todos os programas dela de uma vez e lista os problemas. |
| `F6` | Salva, compila e roda o arquivo no terminal, com a listagem gravada ao lado do arquivo-fonte. |
| `F11` | Executar como: com um projeto escolhido no Package Explorer, compila ele na pasta bin e roda no Console. |
| `Ctrl+N` | Cria um arquivo novo. |
| `Ctrl+O` | Abre um arquivo pelo nome. |
| `Ctrl+S` | Salva o arquivo. |
| `Ctrl+W` | Fecha a aba. |
| `Ctrl+.` | Implementa uma interface. |

A janela do Exposure tem três painéis: PROBLEMAS, com a contagem do que foi encontrado; O QUE O COMPILADOR DISSE, com as palavras do próprio compilador sobre o problema; e CONSOLE, onde aparece o que o programa escreve quando você roda ele. O botão Reconstruir tudo compila tudo de novo.

O assistente de Novo projeto dele mostra uma árvore com os tipos de projeto, nas duas linguagens. O espaço de trabalho guarda os projetos, cada um com as pastas src, res e bin. O Package Explorer lista eles, e o menu de um projeto tem Executar como, Compilar projeto e Limpar, que apaga a pasta bin do projeto com tudo que foi compilado nela.

## Qual programa abre um arquivo

Com um clique duplo no arquivo, quem abre é o primeiro programa da linha dele que estiver instalado.

Table: Qual editor abre qual arquivo

| Arquivo | Quem abre primeiro |
| --- | --- |
| `.sgs and .sg` | O Virtual Studio Code, depois o Virtual Studio, o Exposure e o Editor |
| `.asm` | O runtime do Sigma, que roda ele, depois o Virtual Studio Code e os outros |
| `.sgsproj, .sgproj and .sln` | O Virtual Studio, depois o Editor |
| `.txt, .cfg, .csv, .cmd and .log` | O Editor |

## Se algo der errado

> [!PROBLEM] O Virtual Studio Code diz que o arquivo não é um programa para compilar.
> Abra um arquivo que termine em .sg ou .sgs, e aí aperte [[Ctrl]]+[[Shift]]+[[B]] ou [[Ctrl]]+[[F5]].

> [!PROBLEM] O terminal do Virtual Studio Code ou do Exposure não conhece o scc, o sgsc ou o sigma.
> O compilador ou o runtime não está instalado neste computador. Instale o que falta ([](jsc:sigma_installing)).

> [!PROBLEM] Aparece "Nenhum projeto para iniciar: nenhum gera uma listagem" no Virtual Studio.
> Escolha na solução um projeto de inicialização que gere um programa.

> [!PROBLEM] O Exposure diz que o arquivo não é um programa para executar.
> Abra um arquivo-fonte do Sigma, que termina em .sg ou .sgs.

> [!SEE] jsc:sigma_projects, jsc:sigma_compile
