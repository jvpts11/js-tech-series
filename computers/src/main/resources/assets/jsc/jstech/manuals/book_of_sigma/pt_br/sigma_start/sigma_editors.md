---
section: sigma_start
order: 410
---
# Os editores

Você escreve um programa em Sigma em um editor de texto. Seis programas abrem código Sigma: o Editor, o vim, o Emacs, o Virtual Studio, o Virtual Studio Code e o Exposure. Eles diferem em onde rodam e em quanto ajudam você.

A {{table}} mostra onde cada editor roda.

Table: Onde cada editor roda

| Programa | Onde roda | Disco e memória |
| --- | --- | --- |
| Editor | As áreas de trabalho de Frames, Linux, FreeBSD e UNIX | Vem pré-instalado |
| vim | O terminal de todos os sistemas | 8 MB de disco, 4 MB de memória |
| Emacs | O terminal de todos os sistemas, dividido para ler juntos o código e o que o compilador disse | 24 MB de disco, 12 MB de memória |
| Virtual Studio | Somente Frames | 512 MB de disco, 256 MB de memória |
| Virtual Studio Code | Frames, Linux e FreeBSD | 128 MB de disco, 48 MB de memória |
| Exposure | Frames, Linux e FreeBSD | 192 MB de disco, 64 MB de memória |

O vim e o Emacs assumem o terminal de onde foram iniciados, então funcionam onde não há área de trabalho, em computadores de todas as eras desde a Vintage. O Virtual Studio, o Virtual Studio Code e o Exposure são instalados como qualquer outro programa ([](jsc:programs)). Os três precisam de um computador Legacy ou posterior. No Frames, também precisam do Frames XP ou posterior.

O Virtual Studio é a oficina completa do Sigma# em uma só janela, e roda somente no Frames. Ele trabalha com projetos e soluções, e você pode ler sobre ele em [](jsc:virtual_studio).

> [!DEFINE] solução
> Uma pasta que agrupa vários projetos, com um arquivo que os lista.

```drawing jsc:desktop 97 A Start Window do Virtual Studio no Frames 10.
{"system":"jsc:frames_10","windows":[{"program":"jsc:virtual_studio","x":10,"y":6,"w":360,"h":226}],"zoom":1.3}
```

A {{table}} mostra as teclas do Virtual Studio.

Table: Teclas do Virtual Studio

| Tecla | O que faz |
| --- | --- |
| `F5` | Compila o projeto de inicialização para o depurador e começa a depurar, ou continua até o próximo ponto de interrupção ([](jsc:sigma_debugging)). |
| `Ctrl+F5` | Iniciar sem depurar: compila o projeto de inicialização e depois o executa no terminal. |
| `Ctrl+Shift+B` | Compila, em sequência, cada projeto da solução que gera uma listagem, um pacote ou um sistema, e mostra a saída na aba Output; sem solução, compila o arquivo aberto. |
| `Ctrl+Shift+N` | Abre o assistente de Novo Projeto. |
| `Ctrl+S` | Salva o arquivo. |
| `Ctrl+F` | Procura um texto no arquivo. |
| `Ctrl+G` | Vai até uma linha. |
| `Ctrl+W` | Fecha a aba. |
| `Ctrl+.` | Implementa uma interface. |
| `Ctrl+Crase` | Abre o terminal, pronto para digitar. |
| `Ctrl+Space` | Mostra as complementações, se estiverem ativadas. |

A Janela Inicial do Virtual Studio guarda os seus projetos recentes entre as sessões. O Novo Projeto oferece toda forma nas duas linguagens, numa lista que rola: Aplicativo de Console, Script, Biblioteca de Classes, Aplicativo de área de trabalho, Serviço, Pacote, Sistema operacional e Projeto Vazio. As Propriedades de um projeto têm as páginas Aplicativo, Compilação, Memória, Depuração e Referências. A compilação grava o programa em `bin\Debug` ou `bin\Release`, e Limpar exclui os dois. O passeio completo está em [](jsc:virtual_studio).

O Virtual Studio Code é um editor leve com o terminal integrado, então você pode escrever, compilar e executar sem sair dele. Roda no Frames, no Linux e no FreeBSD.

> [!DEFINE] Virtual Studio Code
> Um editor leve com um terminal integrado, onde você escreve, compila e executa um programa em uma única janela.

Table: Teclas do Virtual Studio Code

| Tecla | O que faz |
| --- | --- |
| `F5` | Start Debugging: compila o arquivo aberto para o depurador e o inicia sob o depurador ([](jsc:sigma_debugging)). |
| `Ctrl+F5` | Run File: compila o arquivo, depois digita sigma run no terminal, com a listagem na pasta de compilação. Com uma pasta aberta, compila o programa da pasta na pasta bin dela e o inicia. |
| `Ctrl+Shift+B` | Build File: salva o arquivo, depois digita o comando do compilador, que escreve a sua listagem na pasta de compilação. |
| `Ctrl+Shift+P` | Abre a paleta de comandos, que lista todo comando com a sua tecla. |
| `Ctrl+Shift+M` | Alterna o painel de baixo entre Problemas e o terminal. |
| `Ctrl+P` | Vai até um arquivo pelo nome. |
| `Ctrl+G` | Vai até uma linha. |
| `Ctrl+F` | Procura um texto no arquivo. |
| `Ctrl+O` | Escolhe uma pasta para abrir como espaço de trabalho. |
| `Ctrl+S` | Salva o arquivo. |
| `Ctrl+,` | Abre as configurações. |
| `Ctrl+W` | Fecha a aba. |
| `Ctrl+.` | Implementa uma interface. |
| `Ctrl+Crase` | Vai para o terminal. |
| `Ctrl+Space` | Mostra as complementações. |

Uma pasta que você abre vira o espaço de trabalho, e Run compila o programa da pasta e o inicia. Selecionar modo de linguagem define a linguagem em que um arquivo é lido. Clique na linguagem na barra de status, aperte Ctrl+K e depois M, ou ache-o na paleta de comandos.

O Exposure compila todos os programas de uma pasta de uma vez, então uma mudança mostra o que mais ela quebrou. Ele não oferece nada enquanto você digita, e essa é a sua troca.

> [!DEFINE] Exposure
> Um editor que compila todos os programas de uma pasta de uma vez, para você ver o que mais a sua mudança quebrou.

A {{table}} mostra as teclas do Exposure.

Table: Teclas do Exposure

| Tecla | O que faz |
| --- | --- |
| `F5` | Faz o levantamento da pasta: pede todos os programas dela de uma vez e lista os problemas. |
| `F6` | Salva, compila e executa o arquivo no terminal, com a listagem escrita ao lado do arquivo-fonte. |
| `F11` | Executar como: com um projeto escolhido no Package Explorer, compila-o na pasta bin dele e o inicia no Console. |
| `Ctrl+N` | Cria um arquivo novo. |
| `Ctrl+O` | Abre um arquivo pelo nome. |
| `Ctrl+S` | Salva o arquivo. |
| `Ctrl+W` | Fecha a aba. |
| `Ctrl+.` | Implementa uma interface. |

A janela do Exposure mostra PROBLEMAS, a contagem dos problemas que o levantamento encontrou, O QUE O COMPILADOR DISSE, as próprias palavras do compilador sobre o problema, e CONSOLE, onde escreve um programa que você executa. O botão Rebuild all compila tudo de novo.

O assistente de Novo Projeto dele mostra uma árvore de todo tipo de projeto nas duas linguagens. O espaço de trabalho guarda projetos, cada um com as suas pastas src, res e bin. O Package Explorer os lista, e o menu de um projeto tem Executar como, Compilar projeto e Limpar, que remove a pasta bin do projeto e o que foi compilado nela.

Table: Qual editor abre qual arquivo

| Arquivo | Aberto primeiro por |
| --- | --- |
| `.sgs and .sg` | Virtual Studio Code, depois Virtual Studio, Exposure e o Editor |
| `.asm` | O runtime do Sigma, que o executa, depois o Virtual Studio Code e os outros |
| `.sgsproj, .sgproj and .sln` | Virtual Studio, depois o Editor |
| `.txt, .cfg, .csv, .cmd and .log` | O Editor |

## Se algo der errado

> [!PROBLEM] O Virtual Studio Code diz que o arquivo não é um programa para compilar.
> Abra um arquivo que termina em .sg ou .sgs, depois pressione [[Ctrl]]+[[Shift]]+[[B]] ou [[Ctrl]]+[[F5]].

> [!PROBLEM] "Nenhum projeto para iniciar: nenhum gera uma listagem" aparece no Virtual Studio.
> Escolha um projeto de inicialização na solução, um que gere uma listagem.

> [!PROBLEM] O Exposure diz que o arquivo não é um programa para executar.
> Abra um arquivo-fonte do Sigma, que termina em .sg ou .sgs.

> [!SEE] jsc:sigma_projects, jsc:sigma_compile
