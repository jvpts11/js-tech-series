---
section: frames_help_and_studio
order: 226
---
# Virtual Studio

O Virtual Studio é a oficina para programar em Sigma#, tudo numa janela só. Nele você abre uma solução ou uma pasta, escreve o código, compila e roda o programa. Ele também escreve em Sigma. As linguagens em si estão em O Livro do Sigma ([](jsc:book_of_sigma)).

Ele é um programa instalável, da Midsoft, e roda do Frames XP em diante. Vem num DVD: procure nas construções abandonadas da era Standard ([](jsc:abandoned_buildings)), ou compre de um Programador Especialista ([](jsc:computer_villagers)). Se a sua rede tem um Mirror com ele, pckmgr install virtualstudio também resolve ([](jsc:programs)). São 512 MB de espaço livre no disco. De memória, ele ocupa 256 MB num computador Legacy enquanto está aberto, e mais a cada era nova.

Dos dois jeitos, o instalador pergunta com o que você vai trabalhar: programas em Sigma#, trabalhos da rede, sites Blazar, serviços HTTP, apps de telefone, jogos. Marque o que for usar. A janela de Novo Projeto só oferece o que você marcou, e abrir o instalador de novo acrescenta o resto ([](jsc:programs)).

Não precisa de mais nada: ele compila sozinho, mesmo sem um compilador instalado, e o que ele compila roda pelo nome.

## Abrindo o seu trabalho

O Virtual Studio abre na Janela Inicial. A {{table}} mostra o que tem nela.

Table: As opções da Janela Inicial

| Opção | O que abre |
| --- | --- |
| Abrir um projeto ou solução | Um arquivo .sln desta máquina. |
| Abrir uma pasta local | Qualquer pasta de programas. |
| Abrir um arquivo | Um arquivo .sgs ou .sg, sem projeto. |

O Virtual Studio abre arquivos .sln, .sgproj, .sgsproj, .sg, .sgs e .asm.

A Janela Inicial guarda os seus projetos recentes de uma vez para a outra, separados pelo dia em que você abriu cada um: Hoje, Ontem, Mais cedo nesta semana e Mais antigos.

## Começando um projeto

Para começar um projeto, crie um novo, ou aperte [[Ctrl]]+[[Shift]]+[[N]], e o assistente Novo Projeto abre. Ele mostra todos os tipos de programa nas duas linguagens, Sigma# e Sigma, numa lista que rola. Dá para pesquisar nela, e filtrar por linguagem, plataforma e tipo.

Table: Os tipos de projeto

| Tipo | O que é |
| --- | --- |
| Aplicativo de Console | Um programa com um Main. Roda no terminal de onde foi chamado, vai escrevendo o que faz, e acaba quando o Main termina. |
| Script | Um programa que fica rodando: é preparado uma vez, chamado a cada tick, e avisado quando é parado. |
| Aplicativo Web Blazar | Um site que este computador serve, feito de componentes em Sigma# ([](jsc:blazar_sites)). |
| Biblioteca de Componentes Blazar | Componentes que vários sites Blazar usam. |
| Biblioteca de Classes | Classes que outros projetos usam. Não roda sozinha: é compilada dentro deles. |
| Aplicativo de área de trabalho | Um programa com janela, botões e listas próprios, que se abre pelo menu Iniciar ou pela área de trabalho. |
| Serviço | Um programa que roda em segundo plano desde que a máquina liga, sem janela. Você liga e desliga ele em Serviços. |
| App de Telefone | Um app para telefones e tablets, que você testa aqui mesmo num emulador ([](jsc:sigma_phone_apps)). |
| Pacote | Junta outros projetos num pacote que o gerenciador de pacotes instala, com ícone e atalhos. |
| Sistema operacional | Um sistema seu: compila a imagem do sistema e os arquivos que instalam ela. |
| Projeto Vazio | Um projeto sem arquivo nenhum, para começar do zero. |

## Propriedades

As Propriedades de um projeto se abrem pelo Gerenciador de Soluções. São cinco páginas: Aplicativo, Compilação, Memória, Depuração e Referências.

Table: As páginas das Propriedades

| Página | O que tem |
| --- | --- |
| Aplicativo | O Tipo do projeto, o que sai dele (a Saída), a Pasta de saída, a memória que ele pede e o Ícone. |
| Compilação | A plataforma de destino, e a versão da linguagem em que o projeto fica. Uma biblioteca não tem plataforma própria, então não mostra nenhuma das duas. |
| Memória | Quanto da memória livre o programa pode ocupar, no máximo: o padrão da máquina, ou um dos tamanhos dos botões. |
| Depuração | O que a compilação Debug define, e os símbolos do próprio projeto. A caixa ao lado de Iniciar escolhe entre Debug e Release. |
| Referências | Os projetos que este usa. |

## Compilando e rodando

1. Apertar [[Ctrl]]+[[Shift]]+[[B]] para compilar a solução.
2. Ler o resultado: Compilação bem-sucedida, ou Falha na compilação, com o número de erros.
3. Apertar Iniciar para rodar o projeto de inicialização, com a memória que ele pede. O [[Ctrl]]+[[F5]] roda sem o depurador, e o [[F5]] roda com ele ([](jsc:sigma_debugging)).

Cada programa compilado vai para a pasta `bin\Debug` ou `bin\Release` do projeto dele, conforme a caixa ao lado de Iniciar. Compilar leva o tempo que os processadores do computador precisam ([](jsc:sigma_compile)). Enquanto isso, a barra do pé fica roxa e vai enchendo, o Gerenciador de Soluções marca com um visto cada arquivo que já passou e com um quadrado o que está sendo compilado, e o Cancelar compilação fica no lugar do Iniciar.

Um projeto que não mudou desde a última compilação fica como está, e uma biblioteca usada por outros também, então a próxima compilação é mais curta. Limpar Solução apaga tudo o que os projetos compilaram, nas duas pastas, e Recompilar Solução compila todos de novo, tenham mudado ou não. Um projeto do tipo Pacote empacota cada projeto que está nas referências dele. Se não houver nenhum, o Virtual Studio avisa que não tem o que empacotar e pede uma referência.

Um Projeto Vazio só compila uma biblioteca, então o Iniciar não tem o que rodar. Mas se o projeto tem um Main, uma barra em cima do editor avisa e oferece Torná-lo um Aplicativo de console. Aperte, e ele vira um programa que o Iniciar roda.

Em um projeto Blazar, ao abrir uma folha de estilo como a Site.css, aparece uma prévia ao lado do código: uma das páginas do site, do jeito que um navegador mostraria com a folha que você está escrevendo. No lugar dos seus dados ficam palavras de exemplo. A prévia usa a última página que você olhou, e a roda do mouse rola ela ([](jsc:styling_a_site)).

```table
{"caption": "As teclas do Virtual Studio", "heads": ["Tecla", "O que faz"], "rows": [[{"literal": "Ctrl+Shift+N"}, {"words": "Abre o assistente Novo Projeto."}], [{"literal": "Ctrl+Shift+B"}, {"words": "Compila a solução."}], [{"literal": "Ctrl+S"}, {"words": "Salva o arquivo."}], [{"literal": "Ctrl+F"}, {"words": "Procura um texto."}], [{"literal": "Ctrl+G"}, {"words": "Vai até uma linha."}], [{"literal": "F5"}, {"words": "Compila o projeto de inicialização e roda com o depurador, ou continua depois de um ponto de parada."}], [{"literal": "Ctrl+F5"}, {"words": "Compila o projeto de inicialização e roda sem o depurador."}], [{"literal": "Ctrl+W"}, {"words": "Fecha a aba atual."}], [{"literal": "Ctrl+."}, {"words": "Implementa uma interface."}], [{"literal": "Ctrl+`"}, {"words": "Abre o terminal, pronto para digitar."}], [{"literal": "Ctrl+Space"}, {"words": "Mostra as sugestões, se elas estiverem ligadas."}]]}
```

A lista de sugestões diz quanto cada chamada vai custar para o programa, antes mesmo de você escrever a linha. O Livro do Sigma compara os editores ([](jsc:sigma_editors)).

> [!DEFINE] Solução
> Uma pasta que junta projetos. Ela tem um arquivo terminado em .sln.

> [!DEFINE] Projeto
> Os arquivos de código de um programa, e o arquivo que diz o que compilar.

> [!DEFINE] Modelo
> Um ponto de partida para um projeto, que o assistente Novo Projeto oferece.

> [!DEFINE] Compilação
> Transformar o código num programa. O Iniciar compila o projeto de inicialização e depois roda ele.

## Se algo der errado

> [!PROBLEM] O Virtual Studio não instala no Frames 95.
> Ele só roda do Frames XP em diante ([](jsc:frames_xp)).

> [!PROBLEM] O disco tem menos de 512 MB livres na hora de instalar.
> Libere espaço para os 512 MB, ou coloque um disco maior ([](jsc:disks)), e instale de novo.

> [!PROBLEM] Um balão diz "Pouca memória".
> O uso da memória passou de nove décimos. Feche outros programas, ou coloque mais memória, antes que ela acabe e o sistema caia ([](jsc:frames_memory)).

> [!PROBLEM] O resultado diz Falha na compilação.
> Corrija os erros que ele mostra e aperte [[Ctrl]]+[[Shift]]+[[B]] de novo.

> [!SEE] jsc:book_of_sigma, jsc:sigma_editors
