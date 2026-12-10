---
section: sharing_knot
order: 499
---
# Knot

O Knot é um programa de área de trabalho que guarda o histórico do código-fonte que você ainda está escrevendo. Um repositório é uma pasta do seu computador. Cada vez que você faz um commit, o Knot lê os arquivos da pasta no disco do sistema, salva os que você marcou como um só commit no KnotHub da rede, e numera o commit r1, r2 e assim por diante. Uma revisão guarda um estado salvo de um arquivo, com o seu autor, a sua mensagem e a hora em que foi salvo.

Em seguida, o Knot mostra o que mudou, linha por linha. Ele só funciona onde um KnotHub está em execução na rede ([](jsc:knothub_service)). O Knot não é um gerenciador de pacotes: um pacote é um programa pronto entregue a outros, e o Knot guarda o código-fonte antes disso.

## A janela

O repositório e o seu branch, main, ficam no alto, com Pull e Atualizar. À esquerda ficam duas abas, Alterações e Histórico. À direita fica o que mudou no arquivo que você escolheu, ou o que o commit que você escolheu salvou, como uma árvore das suas pastas.

A {{table}} mostra as partes da janela.

Table: Partes da janela

| Parte | O que faz |
| --- | --- |
| Repositório | O nome da cópia de trabalho, com o seu caminho. Abra o menu dele para trocar por outra cópia de trabalho deste computador, para escolher Outro repositório para clonar, ou para adicionar uma pasta que já é um. A janela lembra as últimas cópias de trabalho. |
| Pull | Grava os arquivos mais novos do repositório na cópia de trabalho, cada arquivo que difere. |
| Atualizar | Pergunta ao KnotHub o estado de novo. |
| Alterações | Lista todo arquivo que a cópia de trabalho alterou, pelo caminho, cada um com uma marca: arquivo novo, modificado ou excluído. Um visto numa linha diz que o arquivo entra no próximo commit. |
| Resumo e Descrição | A mensagem do commit. O resumo é obrigatório. |
| Botão de commit | Diz "Fazer commit de" e o número de arquivos marcados. Ele os salva como um só commit. |
| Histórico | Lista os commits, do mais novo ao mais antigo, cada um com a sua mensagem, o seu autor, a sua hora e quantos arquivos salvou. |
| Comparação | As linhas do arquivo escolhido que mudaram: um sinal de mais para uma linha acrescentada, um sinal de menos para uma linha removida, e linhas simples que não mudaram. |

## Fazendo um commit

1. Pressione Alterações e leia a lista de arquivos alterados. Todo arquivo começa marcado.
2. Clique no visto de um arquivo para deixá-lo fora do commit, ou para pô-lo de volta.
3. Clique no nome de um arquivo para ver o que mudou nele.
4. Digite um Resumo, e uma Descrição se quiser.
5. Pressione o botão de commit.
6. Leia a resposta, como `Commit de 3 arquivos feito como r12`.

Um commit vai para o hub na hora. O hub guarda a única cópia do histórico. O Knot lê os arquivos do disco do sistema do computador em que você está, não de texto na janela, então o hub guarda o que a máquina realmente tem. Os arquivos que uma compilação escreve, nas pastas bin e obj, não são código-fonte e ficam fora de um repositório.

## O histórico

Pressione Histórico para listar os commits. Clique num commit para ver os arquivos que ele salvou, cada um marcado como novo ou alterado, e clique num desses arquivos para ver as suas linhas.

## Fazendo um repositório e clonando um

Uma máquina sem cópia de trabalho ainda oferece três botões. Fazer um repositório de uma pasta pede uma pasta, e põe todos os arquivos dela num primeiro commit com o nome da pasta. O KnotHub o recusa quando já guarda um repositório com esse nome. Adicionar uma pasta que já é um repositório abre uma pasta que já é uma cópia de trabalho. Clonar um repositório lista os repositórios do KnotHub, com os seus commits. Filtre a lista, escolha um, dê um caminho local, que começa como uma pasta com o nome do repositório dentro da pasta progs, e pressione Clonar. O Knot traz a árvore inteira do repositório para essa pasta.

Table: Respostas na linha de status

| Resposta | Quando você a vê |
| --- | --- |
| `Nenhum computador` | A janela não está num computador. |
| `Nenhum disco de sistema` | O computador não tem disco de sistema. |
| `Nenhum arquivo está marcado` | Você pressionou o commit sem nada marcado. |
| `Nada mudou desde a última revisão` | Os arquivos marcados têm o texto que o hub já guarda. |
| `Commit de <n> arquivos feito como r<número>` | O commit foi salvo. |
| `<n> arquivos trazidos para <pasta>` | O Pull gravou os arquivos que diferiam. |
| `<nome> clonado em <pasta>` | O Clonar trouxe o repositório. |
| `Repositório <nome> feito com <n> arquivos` | A pasta virou um repositório. |
| `O KnotHub não guarda nenhum repositório chamado <nome>` | Você clonou um nome que o hub não guarda. |
| `Espaço livre insuficiente` | O Pull ou o Clonar não conseguiu gravar: o disco está cheio. |
| `Não foi possível gravar <arquivo>` | O Pull ou o Clonar falhou por outro motivo. |
| `O KnotHub guarda tantos arquivos quanto pode` | O hub não tem espaço para os arquivos novos. |

## Revisões e a comparação

O número de um commit cresce em todo o KnotHub, e um número nunca é reutilizado enquanto o hub vive. Um arquivo que é novo num commit é comparado com texto vazio, então toda linha dele aparece como acrescentada.

A comparação corre linha por linha, na ordem de leitura. Uma linha que as duas versões compartilham aparece como está. Uma linha só na versão mais antiga é removida, e uma linha só na versão mais nova é acrescentada. Ela não procura o menor conjunto de mudanças, então pode mostrar mais linhas do que isso.

Table: Limites

| Limite | Valor |
| --- | --- |
| Revisões guardadas por arquivo | 64 revisões |
| Arquivos em um KnotHub | 256 arquivos |
| Arquivos que um commit pode levar | 64 arquivos |
| Arquivos lidos de uma cópia de trabalho | 128 arquivos |
| Caminho na janela | 160 caracteres |
| Mensagem | 256 caracteres |

> [!WARNING] Quando um arquivo já tem 64 revisões, o próximo commit dele descarta a mais antiga, e nada avisa você disso.

> [!DEFINE] Knot
> O programa de área de trabalho que salva os commits de uma pasta e mostra o que mudou entre eles.

> [!DEFINE] Repositório
> O armazenamento de todos os arquivos e de todas as revisões que um KnotHub guarda para uma pasta.

> [!DEFINE] Revisão
> Um estado salvo de um arquivo no repositório, com o seu autor, a sua mensagem e a hora em que foi salvo.

> [!DEFINE] Diff
> A lista das linhas que mudaram entre uma revisão e a anterior.

## Se algo der errado

> [!PROBLEM] O commit diz "Nenhum disco de sistema".
> Coloque um disco do sistema no computador. O Knot lê os arquivos dele.

> [!PROBLEM] O commit diz "Nenhum arquivo está marcado".
> Clique no visto de pelo menos um arquivo alterado e digite um Resumo.

> [!PROBLEM] O commit diz "Nada mudou desde a última revisão".
> Os arquivos marcados têm o mesmo texto da revisão mais nova do hub. Altere um arquivo e faça o commit de novo.

> [!PROBLEM] O Pull ou o Clonar diz "Espaço livre insuficiente".
> O disco do sistema está cheio. Libere espaço nele e tente de novo.

> [!PROBLEM] A janela diz "Nenhum KnotHub alcança esta rede".
> Nenhum Servidor com KnotHub está em execução. Veja a entrada do KnotHub ([](jsc:knothub_service)).

> [!PROBLEM] O commit diz que a rede do KnotHub não deixa esta enviar a ele.
> O KnotHub pertence a outra rede, cuja porta não deixa a sua enviar. Veja a entrada do KnotHub ([](jsc:knothub_service)).

> [!SEE] jsc:knothub_service, jsc:sigma_projects
