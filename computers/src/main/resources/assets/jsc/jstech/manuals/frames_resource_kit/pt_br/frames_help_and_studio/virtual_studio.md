---
section: frames_help_and_studio
order: 226
---
# Virtual Studio

O Virtual Studio é a oficina dos programas Sigma#, em uma única janela. Você abre uma solução ou uma pasta, escreve o código-fonte, compila-o e inicia o programa. A própria linguagem é explicada em O Livro do Sigma ([](jsc:book_of_sigma)).

É um programa instalável, para o Frames XP ou uma versão mais recente. A instalação exige 512 MB de espaço livre em disco, e ele retém 256 MB de memória enquanto estiver aberto.

## Abrindo o seu trabalho

Table: Os cartões da Janela Inicial

| Cartão | O que abre |
| --- | --- |
| Abrir um projeto ou uma solução | Um arquivo .sln nesta máquina. |
| Abrir uma pasta local | Qualquer pasta de programas. |
| Abrir um arquivo | Um arquivo .sgs ou .sg, sem projeto. |

O Virtual Studio abre arquivos .sln, .sgproj, .sgsproj, .sg, .sgs e .asm.

A Janela Inicial guarda os seus projetos recentes entre as sessões. Ela os agrupa pelo momento em que você os abriu: Hoje, Ontem, Mais cedo nesta semana e Mais antigos.

## Começando um projeto

Criar um novo projeto, ou [[Ctrl]]+[[Shift]]+[[N]], abre o assistente Novo Projeto. Ele lista toda forma de programa nas duas linguagens, Sigma# e Sigma, numa lista que rola. Você pode pesquisar na lista e filtrá-la por linguagem, plataforma e tipo.

Table: As formas de projeto

| Forma | O que é |
| --- | --- |
| Aplicativo de Console | Um programa com um Main que roda no terminal de onde foi iniciado, imprime enquanto anda e some quando retorna. |
| Script | Um programa que fica no ar: é preparado uma vez, chamado a cada tick e avisado quando é parado. |
| Biblioteca de Classes | Classes compartilhadas por outros projetos. Não tem ponto de entrada próprio e é compilada dentro dos deles. |
| Aplicativo de área de trabalho | Um programa com janela, botões e listas próprios, iniciado pelo Menu Iniciar ou pela área de trabalho. |
| Serviço | Um programa que roda em segundo plano desde a inicialização, sem janela, iniciado e parado em Serviços. |
| Pacote | Reúne outros projetos num pacote que o gerenciador de pacotes instala, com o seu ícone e os seus atalhos. |
| Sistema operacional | Um sistema só seu: ele compila uma imagem de sistema e os arquivos que a instalam. |
| Projeto Vazio | Um projeto sem arquivos, para começar do zero. |

## Propriedades

Abra as Propriedades de um projeto pelo Gerenciador de Soluções. Elas têm cinco páginas: Aplicativo, Compilação, Memória, Depuração e Referências.

Table: As páginas das Propriedades

| Página | O que guarda |
| --- | --- |
| Aplicativo | O Tipo do projeto, qual é a sua Saída, a pasta de saída, a memória que ele pede e o seu Ícone. |
| Compilação | A plataforma de destino, e a versão da linguagem a que o projeto fica preso. Uma biblioteca não tem plataforma própria, então não mostra nenhuma das duas. |
| Memória | O máximo que o programa pode tomar da memória livre: o padrão da máquina, ou um dos tamanhos que os botões oferecem. |
| Depuração | O que a compilação Debug define, e os símbolos próprios do projeto. A caixa ao lado de Iniciar escolhe Debug ou Release. |
| Referências | Os projetos que este usa. |

## Compilando e iniciando

1. Pressione [[Ctrl]]+[[Shift]]+[[B]] para compilar a solução.
2. Leia o resultado: ele diz Compilação bem-sucedida, ou Falha na compilação com o número de erros.
3. Pressione Iniciar para executar o projeto de inicialização com a memória que ele pede. [[Ctrl]]+[[F5]] o inicia sem o depurador. [[F5]] o inicia sob o depurador ([](jsc:sigma_debugging)).

A compilação grava cada programa na pasta `bin\Debug` ou `bin\Release` do seu projeto, conforme a caixa ao lado de Iniciar. Limpar Solução exclui o que todo projeto compilou, nas duas pastas. Recompilar Solução limpa e depois compila. Quando um projeto Pacote compila, ele empacota cada projeto que referencia. Se não referencia nenhum, o Virtual Studio diz que ele não empacota projeto algum e pede que você adicione uma referência.

Um Projeto Vazio compila só uma biblioteca dos seus códigos-fonte, então o Iniciar não tem o que executar. Quando o projeto tem um Main, uma barra sobre o editor diz isso e oferece Torná-lo um Aplicativo de console. Pressione-a, e o projeto vira um programa que o Iniciar executa.

```table
{"caption": "Chaves no Virtual Studio", "heads": ["Chave", "O que faz"], "rows": [[{"literal": "Ctrl+Shift+N"}, {"words": "Abre o assistente Novo Projeto."}], [{"literal": "Ctrl+Shift+B"}, {"words": "Compila a solução."}], [{"literal": "Ctrl+S"}, {"words": "Salva o arquivo."}], [{"literal": "Ctrl+F"}, {"words": "Procura texto."}], [{"literal": "Ctrl+G"}, {"words": "Vai para uma linha."}], [{"literal": "F5"}, {"words": "Compila o projeto de inicialização e o inicia sob o depurador, ou continua a partir de um ponto de interrupção."}], [{"literal": "Ctrl+F5"}, {"words": "Compila o projeto de inicialização e o executa sem o depurador."}], [{"literal": "Ctrl+W"}, {"words": "Fecha a aba atual."}], [{"literal": "Ctrl+."}, {"words": "Implementa uma interface."}], [{"literal": "Ctrl+`"}, {"words": "Abre o terminal, pronto para digitar."}], [{"literal": "Ctrl+Space"}, {"words": "Mostra as complementações, se estiverem ativadas."}]]}
```

A lista do que pode vir depois de um nome mostra quanto cada chamada custa ao programa, antes de você escrever a linha. O Livro do Sigma explica os editores ([](jsc:sigma_editors)).

> [!DEFINE] Solução
> Uma pasta que agrupa projetos. Ela tem um arquivo que termina em .sln.

> [!DEFINE] Projeto
> Os arquivos de código-fonte de um programa, e o arquivo de projeto que diz o que compilar.

> [!DEFINE] Modelo
> Um ponto de partida para um novo projeto, oferecido pelo assistente Novo Projeto.

> [!DEFINE] Compilação
> Transformar o código-fonte em um programa. Iniciar compila o projeto de inicialização e depois o executa.

## Se algo der errado

> [!PROBLEM] O Virtual Studio não pode ser instalado no Frames 95.
> Ele exige o Frames XP ou uma versão mais recente ([](jsc:frames_xp)).

> [!PROBLEM] O disco tem menos de 512 MB de espaço livre quando você o instala.
> Libere 512 MB de espaço em disco e depois instale-o.

> [!PROBLEM] Um balão diz "Pouca memória".
> A memória passou de nove décimos. Feche outros programas, ou adicione memória, antes que o sistema fique sem memória e caia ([](jsc:frames_memory)).

> [!PROBLEM] O resultado diz Falha na compilação.
> Corrija os erros que a compilação informa e pressione [[Ctrl]]+[[Shift]]+[[B]] de novo.

> [!SEE] jsc:book_of_sigma, jsc:sigma_editors
