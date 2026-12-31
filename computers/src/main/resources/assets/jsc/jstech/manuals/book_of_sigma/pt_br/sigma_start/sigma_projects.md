---
section: sigma_start
order: 411
---
# Projetos e versões

Um projeto junta os arquivos de um programa com as configurações usadas para compilar ele. Você vai precisar de um quando o programa passar de um arquivo só, quando usar uma biblioteca sua, ou quando for empacotar para outros jogadores. Quem cria e compila projetos é o Virtual Studio ([](jsc:virtual_studio)). Um arquivo sozinho não precisa de projeto: o sgsc ou o scc compila ele do jeito que está.

As configurações ficam no arquivo de projeto, um arquivo de texto dentro da pasta dele. No Sigma# o arquivo se chama NAME.sgsproj, e no Sigma, NAME.sgproj.

Cada linha desse arquivo é uma configuração: uma chave, dois-pontos e um valor. Se uma linha estiver escrita de outro jeito, ela é ignorada. Mas você não precisa escrever nada disso à mão, porque o Virtual Studio faz isso pelo assistente de Novo Projeto e pelas Propriedades do projeto.

Table: O que um arquivo de projeto guarda

| Chave | O que guarda |
| --- | --- |
| `name` | O nome do projeto. |
| `kind` | O tipo: console, script, library, empty, desktop, service, package, system, web_app ou phone_app. |
| `language` | jsc:sigma para o Sigma, jsc:sigma_sharp para o Sigma#, ou jsc:blazar para um site Blazar. |
| `source` | Uma linha para cada arquivo-fonte, com o caminho a partir da pasta do projeto. |
| `reference` | Uma linha para cada projeto de biblioteca que ele usa. |
| `entry` | A listagem que ele gera, como build/NAME.asm. Em uma biblioteca, fica vazio. |
| `platform` | O conjunto de instruções para o qual ele é compilado, como jsc:x86. |
| `langversion` | A versão da linguagem em que ele está preso. Só aparece quando você escolhe uma. Sem ela, o projeto acompanha o compilador instalado. |
| `define` | Uma linha para cada símbolo que o projeto define para as diretivas dele ([](jsc:sigma_directives)). O DEBUG não precisa: a compilação Debug já define ele. |
| `heap` | A memória que o programa pede, em megabytes. Só aparece quando você escolhe uma. |
| `icon` | A imagem usada como ícone do programa. Só aparece quando você escolhe uma. |

## Os tipos de projeto

O tipo diz ao Virtual Studio o que sai da compilação. No assistente de Novo Projeto, eles aparecem pelo nome.

Table: Os tipos de projeto

| No assistente | No arquivo | O que ele faz |
| --- | --- | --- |
| Aplicativo de Console | `console` | Um programa que roda no terminal e termina. |
| Script | `script` | Um programa que fica rodando, chamado a cada tick do jogo. |
| Aplicativo de área de trabalho | `desktop` | Um programa com janela própria, na área de trabalho. |
| Serviço | `service` | Um programa que roda em segundo plano desde que o computador liga, sem janela. |
| Biblioteca de Classes | `library` | Classes que outros projetos aproveitam, e que não começam sozinhas. |
| Aplicativo Web Blazar | `web_app` | Um site que um servidor entrega para os navegadores da rede dele, só em Sigma# ([](jsc:blazar_sites)). |
| Biblioteca de Componentes Blazar | `library` | Componentes compartilhados entre sites Blazar, só em Sigma#. |
| Serviço HTTP | `service` | Um serviço que responde a pedidos numa porta, para outros programas e outras redes, só em Sigma# ([](jsc:http_library)). |
| Jogo | `desktop` | Uma janela que se redesenha muitas vezes por segundo, com alguma coisa nela para clicar, só em Sigma#. |
| App de Telefone | `phone_app` | Um app para um portátil, só em Sigma# ([](jsc:sigma_phone_apps)). |
| Pacote | `package` | Um pacote só, com os projetos que ele referencia ([](jsc:sigma_sharing)). |
| Sistema operacional | `system` | Uma imagem de um sistema só seu ([](jsc:system_os_library)). |
| Projeto Vazio | `empty` | Nada ainda: é um projeto sem nenhum arquivo. |

O Sigma não desenha janelas. Por isso, um Aplicativo de área de trabalho escrito nele aparece em um terminal, como um programa de console.

Uma solução junta vários projetos, cada um na própria pasta. O arquivo dela, que termina em .sln, lista o caminho de cada projeto e diz qual é o de inicialização, aquele que o botão Iniciar roda. Se ela não disser nenhum, Iniciar usa o primeiro que der para rodar.

Um projeto é compilado para um conjunto de instruções, e você escolhe qual em Plataforma de destino, na página Compilação das Propriedades dele. As outras páginas são Aplicativo, com o tipo, a saída, a pasta de saída, a memória e o ícone; Memória; Depuração; e Referências ([](jsc:virtual_studio)).

O programa compilado vai para `bin\Debug` ou `bin\Release`, na pasta do projeto. Quem escolhe entre os dois é a caixa ao lado de Iniciar: a versão Debug leva o que o depurador precisa ler ([](jsc:sigma_debugging)), e a Release é a que você entrega para os outros.

## Versões da linguagem

> [!DEFINE] langversion
> A versão da linguagem em que um projeto está preso. A versão 1 é a primeira, e a 3 é a mais nova.

> [!DEFINE] versão em uso
> A versão que a compilação usa de verdade: a menor entre a langversion do projeto e a versão do compilador instalado.

O Sigma e o Sigma# dividem os números de versão. O Sigma 3 e o Sigma# 3 saíram juntos, então o projeto tem um número só, que vale para os dois.

Table: O que cada versão trouxe

| Versão | O que trouxe |
| --- | --- |
| 1 | O primeiro lançamento. |
| 2 | Os tipos para os barramentos, a rede de crafting, a redstone e o som, como Bus e CraftInterface; mais widgets, como Table e Chart; quase todos os nomes antigos; o Main que devolve um int e recebe os argumentos; e o Random no Sigma. |
| 3 | const, goto, as diretivas e os ponteiros nas duas linguagens, e junto com os ponteiros vieram os arrays e o texto do Sigma; exceções, tuplas e outras formas no Sigma#; e uma biblioteca bem maior ([](jsc:sigma_version_three)). |

Uma versão só acrescenta: um programa escrito para uma antiga compila igual em uma nova. Só vale prender o projeto em uma versão mais antiga se ele precisar compilar em um computador com um compilador mais antigo.

## Escolhendo a versão da linguagem

1. No Virtual Studio, abra as Propriedades do projeto e vá para a página Compilação.
2. Ache a linha Versão da linguagem.
3. Clique em Padrão para acompanhar o compilador instalado, ou em um dos números para prender o projeto naquela versão.

Embaixo dos botões, o Virtual Studio explica a escolha. A primeira dica é "Padrão acompanha o compilador instalado (sgsc 3.0).", e a segunda é "Uma versão mais baixa recusa o que veio depois dela:". Depois que você escolhe um número, aparece "Gravado no projeto como langversion", com o número.

Escolher Padrão apaga a linha langversion do arquivo de projeto, e a compilação passa a usar a versão do compilador instalado. Já com um número, ela usa o menor entre esse número e a versão do compilador.

Na linha de comando, o arquivo de projeto não é lido. Lá, quem escolhe a versão é a opção --lang, e só para aquela compilação ([](jsc:sigma_compile)). E o sigma run, quando recebe um arquivo-fonte, usa sempre a versão mais nova, não a do projeto.

## Se algo der errado

> [!PROBLEM] Aparece "'puts' precisa do Σ# 2; este projeto é Σ# 1".
> Mude a Versão da linguagem do projeto para Padrão, ou para a 2 ou mais nova.

> [!PROBLEM] Aparece "'ponteiros' precisa do Σ 3; este projeto é Σ 2", em um array ou em um texto de um programa em Sigma.
> Os arrays do Sigma ficam na memória, e isso chegou na versão 3. Mude a Versão da linguagem para Padrão, ou para a 3.

> [!PROBLEM] Aparece "este compilador conhece o Σ# 1 no máximo; o Σ# 2 precisa de um mais novo".
> Atualize o pacote do compilador, ou use uma versão menor depois de --lang.

> [!PROBLEM] Aparece "'4' não é uma versão do Σ#; existem da 1 à 3".
> Use 1, 2 ou 3 depois de --lang.

> [!SEE] jsc:sigma_sharing, jsc:sigma_compile
