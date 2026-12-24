---
section: sharing_knot
order: 499
---
# Knot

O Knot é um programa com janela que guarda o histórico do código que você ainda está escrevendo. Assim você vê o que mudou e quando, e consegue escrever o mesmo programa junto com outra pessoa. Um repositório é uma pasta do seu computador. Cada vez que você faz um commit, o Knot lê os arquivos da pasta no disco do sistema, salva de uma vez os que você marcou no KnotHub da rede, e dá um número ao commit: r1, r2 e assim por diante. Uma revisão é um estado salvo de um arquivo, com quem salvou, a mensagem e a hora.

Ele só funciona se tiver um KnotHub rodando na rede ([](jsc:knothub_service)). E não confunda ele com um gerenciador de pacotes: um pacote é um programa pronto, para entregar aos outros ([](jsc:sigma_package_manifest)), e o Knot cuida do código antes disso.

O Knot é da Daylight Foundation, da era Standard. O DVD dele fica nas construções abandonadas dessa era, o aldeão Programador vende, e um Mirror que tenha ele instala pelo nome ([](jsc:knot_and_knothub)). Instale em cada computador em que você escreve código. Ele precisa de um sistema com área de trabalho e, no Frames, do XP ou mais novo.

## O seu primeiro repositório

1. Escreva o programa em uma pasta só dele. Um projeto do Virtual Studio já tem a sua ([](jsc:sigma_projects)).
2. Abra o Knot. Em uma máquina que ainda não tem nenhum repositório, ele mostra três botões: aperte Fazer um repositório de uma pasta e escolha a pasta. Todos os arquivos dela entram no primeiro commit.
3. Continue escrevendo, abra o Knot de novo e faça um commit do que mudou, como explicado mais abaixo.
4. Em outro computador da rede, aperte Clonar um repositório e escolha o seu. Agora ele tem os mesmos arquivos, e faz commits no mesmo histórico.

## A janela

Em cima ficam o repositório e o branch dele, main, com os botões Pull e Atualizar. À esquerda ficam duas abas, Alterações e Histórico. À direita aparece o que mudou no arquivo que você escolheu, ou o que o commit escolhido salvou, na forma de uma árvore de pastas.

A {{table}} mostra as partes da janela.

Table: As partes da janela

| Parte | O que faz |
| --- | --- |
| Repositório | O nome da pasta em que você está trabalhando, com o caminho. No menu dele você troca para outra pasta deste computador, escolhe Outro repositório... para clonar um, ou adiciona uma pasta que já é um repositório. A janela lembra das últimas 8. |
| Pull | Traz para a pasta os arquivos mais novos do repositório, só os que estão diferentes. |
| Atualizar | Pergunta de novo ao KnotHub como está tudo. |
| Alterações | Lista os arquivos que mudaram na pasta, pelo caminho, cada um com uma marca: arquivo novo, modificado ou excluído. Os que estão marcados entram no próximo commit. |
| Resumo e Descrição | A mensagem do commit. O resumo é obrigatório. |
| Botão do commit | Mostra "Fazer commit de 3 arquivos em main", com o número de arquivos marcados. Ele salva todos em um commit só. |
| Histórico | Lista os commits, do mais novo para o mais antigo, com a mensagem, quem fez, a hora e quantos arquivos ele salvou. |
| Comparação | As linhas que mudaram no arquivo escolhido: com um sinal de mais, a linha entrou; com um sinal de menos, ela saiu; sem sinal, ela não mudou. |
| Linha de status | Lá embaixo: o KnotHub em que você está, e a resposta à última coisa que você fez. |

## Fazendo um commit

1. Aperte Alterações e leia a lista de arquivos que mudaram. Todos começam marcados.
2. Clique na caixinha de um arquivo para deixar ele fora do commit, ou para colocar de volta.
3. Clique no nome de um arquivo para ver o que mudou nele.
4. Digite um Resumo e, se quiser, uma Descrição.
5. Aperte o botão do commit.
6. Leia a resposta, como `Commit de 3 arquivos feito como r12`.

O commit vai para o hub na hora, e é o hub que guarda a única cópia do histórico. O Knot lê os arquivos do disco do sistema do computador em que você está, e não do que está aberto em alguma janela. Então salve tudo no editor antes. Já os arquivos que a compilação gera, nas pastas bin e obj, não são código e ficam de fora do repositório.

Se outra pessoa fez commits no mesmo repositório, aperte Pull para trazer os arquivos dela. O Pull nunca passa por cima do seu trabalho: se um arquivo tem mudanças suas sem commit, ele não traz nada e diz qual é o arquivo. Faça o commit primeiro, e depois o Pull.

## O histórico

Aperte Histórico para ver a lista de commits. Clique em um para ver os arquivos que ele salvou, cada um marcado como novo, modificado ou excluído, e clique em um desses arquivos para ver as linhas dele.

## Criando e clonando um repositório

Em uma máquina que ainda não tem nenhum repositório, aparecem três botões. Fazer um repositório de uma pasta pede uma pasta e põe todos os arquivos dela no primeiro commit. O repositório fica com o nome da pasta, e o KnotHub recusa se já tiver um com esse nome. Adicionar uma pasta que já é um repositório abre uma pasta que já está ligada a um. E Clonar um repositório mostra os que o KnotHub tem, com os commits de cada um: filtre a lista, escolha um, diga em que pasta ele vai ficar e aperte Clonar. O caminho sugerido é uma pasta com o nome do repositório dentro da pasta progs. O Knot traz o repositório inteiro para lá, mas a pasta precisa ser nova ou estar vazia.

Table: As respostas na linha de status

| Resposta | Quando aparece |
| --- | --- |
| `Nenhum computador` | A janela não está em um computador. |
| `Nenhum disco de sistema` | O computador não tem um disco de sistema. |
| `Nenhum arquivo está marcado` | O commit não tinha nenhum arquivo. |
| `Nada mudou desde o último commit` | Os arquivos marcados estão iguais aos que o hub já tem. |
| `Commit de <n> arquivos feito como r<número>` | O commit foi salvo. |
| `<n> arquivos trazidos para <pasta>` | O Pull trouxe os arquivos que estavam diferentes. |
| `Não puxado: suas mudanças em <arquivo> não têm commit` | O Pull passaria por cima do seu trabalho. Faça o commit, e depois o Pull. |
| `<nome> clonado em <pasta>` | O repositório foi clonado. |
| `<pasta> já tem arquivos; um repositório é clonado numa pasta nova ou vazia` | Escolha outra pasta para clonar. |
| `Repositório <nome> feito com <n> arquivos` | A pasta virou um repositório. |
| `O KnotHub já guarda um repositório chamado <nome>` | Você tentou criar um com um nome que já existe. Mude o nome da pasta, ou clone o que está lá. |
| `O KnotHub não guarda nenhum repositório chamado <nome>` | Você tentou clonar um que o hub não tem. |
| `Espaço livre insuficiente` | O Pull ou o Clonar não conseguiu gravar, porque o disco está cheio. |
| `Não foi possível gravar <arquivo>` | O Pull ou o Clonar falhou por outro motivo. |
| `O KnotHub guarda tantos arquivos quanto pode` | O hub não tem espaço para os arquivos novos. |
| `A rede desse KnotHub não deixa esta enviar a ele` | O hub é de uma rede federada com a sua, e você só pode ler ele. |

## No prompt

Com o Knot instalado, o prompt também ganha o comando knot. Ele trabalha com um arquivo por vez, e consegue trazer de volta uma revisão antiga de um arquivo que você enviou por ele:

Table: O comando knot

| Comando | O que faz |
| --- | --- |
| `knot push <arquivo> -m <mensagem>` | Salva o arquivo como uma revisão nova, com a mensagem. |
| `knot pull <arquivo> [revisão]` | Grava aqui a revisão mais nova do arquivo, ou a que tiver esse número. |
| `knot log [arquivo]` | Lista as revisões do arquivo, da mais nova para a mais antiga, ou as últimas 20 do repositório inteiro. |
| `knot status` | Diz em qual KnotHub você está, e lista cada arquivo com quantas revisões ele tem. |

O comando guarda o arquivo só pelo nome, sem a pasta. Por isso, o histórico dele é separado do dos repositórios da janela: para cada arquivo, use um ou o outro. O knot pull também não passa por cima de um arquivo com mudanças que você não enviou. Envie elas antes, ou apague o arquivo.

## As revisões e a comparação

O número dos commits vai subindo no KnotHub inteiro, e um número nunca se repete enquanto o hub existir. Um arquivo novo é comparado com um texto vazio, então todas as linhas dele aparecem como novas.

A comparação vai linha por linha, na ordem de leitura. Uma linha igual nas duas versões aparece normal, uma que só existe na antiga aparece como removida, e uma que só existe na nova, como acrescentada. Ela não procura o menor conjunto de mudanças, então às vezes mostra mais linhas do que precisava.

Table: Os limites

| Limite | Valor |
| --- | --- |
| Revisões guardadas por arquivo | 64 revisões |
| Arquivos em um KnotHub, somando todos os repositórios | 256 arquivos |
| Arquivos que a janela lista como alterados, e que cabem em um commit | 64 arquivos |
| Commits que o Histórico lista | 64 commits |
| Linhas de uma comparação | 128 linhas |
| Caminho na janela | 160 caracteres |
| Mensagem | 256 caracteres |

> [!WARNING] Quando um arquivo já tem 64 revisões, o próximo commit dele joga fora a mais antiga, sem avisar.

> [!DEFINE] Knot
> O programa que salva os commits de uma pasta e mostra o que mudou entre eles.

> [!DEFINE] Repositório
> O lugar em que um KnotHub guarda todos os arquivos de uma pasta, com todas as revisões.

> [!DEFINE] Revisão
> Um estado salvo de um arquivo do repositório, com quem salvou, a mensagem e a hora.

> [!DEFINE] Diff
> A lista das linhas que mudaram entre uma revisão e a anterior.

## Se algo der errado

> [!PROBLEM] O botão do commit está apagado.
> Marque pelo menos um arquivo alterado e digite um Resumo. Ele também fica apagado enquanto nenhum KnotHub responde.

> [!PROBLEM] O commit diz "Nenhum disco de sistema".
> Coloque um disco com sistema no computador. É dele que o Knot lê os arquivos.

> [!PROBLEM] O commit diz "Nada mudou desde o último commit".
> Os arquivos marcados estão iguais à revisão mais nova do hub. Salve o arquivo no editor, ou mude alguma coisa nele, e faça o commit de novo.

> [!PROBLEM] O Pull diz que as suas mudanças não têm commit.
> Faça um commit do arquivo que ele citou, e depois o Pull. Se quiser jogar as suas mudanças fora, apague o arquivo e faça o Pull.

> [!PROBLEM] O Pull ou o Clonar diz "Espaço livre insuficiente".
> O disco do sistema está cheio. Libere espaço nele e tente de novo.

> [!PROBLEM] A janela diz "Nenhum KnotHub alcança esta rede".
> Nenhum servidor com KnotHub está ligado. Veja a página do KnotHub ([](jsc:knothub_service)).

> [!PROBLEM] O commit diz que a rede do KnotHub não deixa esta enviar a ele.
> O KnotHub é de outra rede, e a porta dela não deixa a sua enviar. Veja a página do KnotHub ([](jsc:knothub_service)).

> [!SEE] jsc:knothub_service, jsc:sigma_projects
