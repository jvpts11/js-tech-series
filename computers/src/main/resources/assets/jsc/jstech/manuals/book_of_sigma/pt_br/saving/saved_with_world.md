---
section: saving
order: 483
---
# Programas e o save do mundo

Os programas que estão rodando são salvos junto com o mundo. Se você sair do jogo com um script vigiando o seu ferro e voltar amanhã, ele ainda vai estar vigiando. O computador guarda os programas na parte dele do save do mundo, que é a mesma em que ficam os discos e as configurações dele.

Cada programa é salvo por inteiro, justamente para poder continuar. Quando o mundo volta, ele segue de onde parou, nem que seja no meio de um loop, em vez de começar tudo de novo. E você não precisa fazer nada para isso: não existe chamada para salvar nem para carregar um programa. A mesma coisa acontece quando você vai para tão longe que o pedaço do mundo em que o computador está é descarregado: os programas ficam esperando ali, e continuam quando ele volta.

Table: O que o save guarda de cada programa

| Parte | O que quer dizer |
| --- | --- |
| Memória | Todos os objetos que o programa tem, e as ligações entre eles. |
| Threads | Cada thread, o que ela estava fazendo, e os locks que tinha. |
| Console | As linhas do console, e as que foram digitadas antes de o programa pedir. |
| Chamadas esperando | As chamadas que ainda iam rodar no programa. |
| Manipuladores | O que o programa pediu para ouvir: estoques vigiados, mensagens e canais. |
| Arquivos abertos | Em que ponto está cada arquivo que ele abriu, e o que ele escreveu e ainda não foi para o disco. |
| Janelas | As janelas que o programa tem abertas. |
| Listagem | A própria listagem do programa, do jeito que ela era quando ele começou. |
| Quem iniciou | O programa que iniciou ele, se foi outro programa. |

Como a listagem vai junto, o programa continua mesmo que você tenha editado ou apagado o arquivo dele nesse meio-tempo. Só que isso também quer dizer que mudar o código não muda nada em um programa que já está rodando: pare ele e inicie de novo.

O próximo número livre também é salvo, assim nenhum número se repete. O único que não é salvo é o programa que você está depurando: ele é do depurador, e some quando você sai ([](jsc:sigma_debugging)).

## Desligando o computador

Desligar o computador é outra história. Os programas são parados, cada um com a sua despedida, e não ficam guardados para quando ele ligar. Depois de ligar de novo, é você que inicia os programas. Se quer que um deles volte toda vez que o computador ligar, transforme ele em um serviço, que o próprio sistema inicia ([](jsc:services)).

E o que o programa precisa lembrar de uma vez para a outra tem que ir para um arquivo, ou para as configurações dele ([](jsc:settings_library)), porque a memória vai embora junto com ele.

## Na hora de carregar

Quando o mundo é carregado, o computador confere o que foi salvo. Se a parte dos programas está em um formato que esta versão do mod não lê, ou se uma listagem está danificada, o que a soma de verificação dela denuncia, o computador deixa de fora todos os programas dele. Os discos e o resto do computador não são afetados.

Um programa cuja linguagem não está mais instalada fica de fora sozinho, como quando você remove o mod que trouxe a linguagem. A mesma coisa vale para um programa que não deu para ler. Os outros continuam normalmente, e o log do servidor diz qual ficou de fora.

Um programa que foi iniciado por outro computador continua ligado a quem iniciou ele. Depois de carregar o mundo, esse outro programa ainda é avisado quando ele acaba.

> [!DEFINE] Soma de verificação
> Um número calculado a partir de um texto. O mesmo texto sempre dá o mesmo número, e um texto mudado dá outro.

## Se algo der errado

> [!PROBLEM] O prompt avisa, em inglês, que os programas que estavam rodando não puderam voltar do save.
> O save é de outra versão do mod, ou essa parte dele foi danificada. Inicie os programas de novo.

> [!PROBLEM] Um programa de uma linguagem que não está mais instalada sumiu quando o mundo foi carregado.
> O mod que trouxe a linguagem não está mais lá, então o programa ficou de fora. Coloque o mod de volta e inicie o programa de novo.

> [!PROBLEM] Um programa sumiu depois que o computador foi desligado.
> Ele foi parado, e não guardado. Inicie de novo, ou transforme ele em um serviço.

> [!PROBLEM] Você mudou o código, e o programa continua fazendo o que fazia antes.
> O que está rodando ainda é o antigo. Pare ele com sigma stop, compile e inicie de novo.

> [!SEE] jsc:sigma_run, jsc:running_programs
