---
section: sharing_knot
order: 499
---
# Knot

O Knot guarda a história de uma pasta. Com ele você vê o que mudou e quando, volta atrás, testa uma ideia sem estragar o que funciona e escreve o mesmo programa junto com outra pessoa. Ele foi feito para código, mas serve para qualquer arquivo de texto.

> [!DEFINE] Knot
> O programa que guarda a história de uma pasta e os branches dela, e troca tudo isso com um KnotHub.

> [!DEFINE] Repositório
> Uma pasta cuja história o Knot guarda, numa pasta escondida chamada .knot dentro dela.

> [!DEFINE] Commit
> Um estado salvo da pasta inteira, com o autor, a mensagem e a hora. Ele tem um nome curto, como 3f9a1c2.

> [!DEFINE] Branch
> Uma linha separada de commits, para você mexer em algo novo enquanto o main fica do jeito que estava.

> [!DEFINE] Remoto
> O endereço do mesmo repositório num KnotHub.

A história inteira fica no seu computador. Você faz commits, olha para trás e troca de branch sem rede nenhuma, e manda o trabalho quando quiser ([](jsc:knothub_service)).

O Knot é um programa da Daylight Foundation, da era Standard. O DVD dele fica nas construções abandonadas dessa era, um Programador vende, e um Mirror que o tenha instala pelo nome ([](jsc:knot_and_knothub)). A janela precisa de um sistema com área de trabalho, e no Frames, do XP em diante. O comando funciona em qualquer prompt.

## Seu primeiro repositório

1. Abra o Knot e escolha Novo repositório..., depois a pasta do seu programa. Um projeto do Virtual Studio já tem a dele ([](jsc:sigma_projects)).
2. Todos os arquivos da pasta aparecem em Mudanças, marcados. Escreva um Resumo, como "Primeira versão", e aperte Commit no main.
3. Escreva mais um pouco e salve os arquivos no editor. O Knot mostra o que mudou, linha por linha: em vermelho a linha que saiu, em verde a que entrou.
4. Faça outro commit.

Deu certo quando a aba Histórico mostra dois commits. Os arquivos que uma compilação escreve, nas pastas bin e obj, já ficam de fora sozinhos.

O tique ao lado de um arquivo diz que ele entra no próximo commit. Desmarque os que são de outro assunto. Voltar como estava joga fora o que você mudou num arquivo desde o último commit: como esse trabalho não está em commit nenhum, ele se perde de vez.

## Branches

Digamos que o seu programa funciona e você quer testar algo que pode quebrá-lo.

1. Abra o menu Branch e escolha Novo branch... Dê um nome, como faster-sort.
2. Trabalhe e faça commits como antes. Eles ficam no faster-sort, e o main não saiu do lugar.
3. Para voltar, escolha main no menu Branch. Os arquivos da pasta mudam para o que o main tem.
4. Quando a ideia funcionar, fique no main e escolha Fazer merge no main em cima do branch. Os commits dele entram no main.

Se a ideia não deu certo, fique no main e esqueça o branch.

### Quando os dois lados mexeram nas mesmas linhas

O Knot faz o merge sozinho enquanto os dois branches mudaram linhas diferentes. Quando os dois mudaram as mesmas, só você sabe qual está certa. O arquivo fica então marcado como a resolver.

1. Clique no arquivo. A janela mostra as duas versões lado a lado, e embaixo o arquivo como vai ficar.
2. Em cada lugar, aperte Ficar com este no lado que você quer, ou nos dois. Também dá para escrever direto no resultado.
3. Aperte Resolver este arquivo e passe para o próximo.
4. Aperte Fazer commit do merge.

Desistir do merge põe tudo de volta como estava antes.

## Compartilhando

Um repositório vai para um KnotHub pelo remoto dele.

1. Crie um repositório vazio no site do KnotHub ([](jsc:knothub_service)) e copie o endereço que a página mostra.
2. No Knot, escolha Dar um endereço e cole.
3. Aperte Push. Seu branch vai para lá, com todos os commits.

Em outro computador, escolha Clonar..., dê o mesmo endereço e uma pasta, e o repositório inteiro vem, com história e tudo. Daí em diante:

Table: Trocando com um remoto

| Botão | O que ele faz |
| --- | --- |
| Fetch | Olha o que há de novo lá, sem mexer nos seus arquivos. |
| Pull | Faz o fetch e junta o que há de novo ao seu branch. |
| Push | Manda os seus commits. Se alguém fez push antes de você, ele é recusado: faça o pull primeiro, depois o push. |

## No prompt

Vá até a pasta e digite knot e um destes. Eles fazem o mesmo que a janela, e dá para usar os dois alternando.

Table: O comando knot

| Comando | O que ele faz |
| --- | --- |
| `knot init` | Transforma a pasta em que você está num repositório. |
| `knot clone <endereço>` | Traz um repositório de um KnotHub para uma pasta nova. |
| `knot status` | Diz em qual branch você está e o que mudou. |
| `knot add <arquivo>` | Marca um arquivo para o próximo commit. Um ponto marca todos. |
| `knot commit -m <mensagem>` | Faz o commit do que está marcado. |
| `knot log` | Lista os commits. Com --graph, desenha os branches. |
| `knot diff` | Mostra o que mudou, linha por linha. |
| `knot branch <nome>` | Cria um branch. Sem nome, lista todos. |
| `knot switch <branch>` | Vai para um branch. Com -c, cria antes. |
| `knot merge <branch>` | Junta um branch ao que você está. |
| `knot remote add origin <endereço>` | Dá um remoto ao repositório. |
| `knot fetch`, `knot pull`, `knot push` | Trocam com o remoto, como na janela. |
| `knot tag <nome>` | Dá um nome ao commit em que você está, como v1.0. |

> [!NOTE]
> Fora de um repositório, knot push <arquivo> -m <mensagem>, knot pull <arquivo>, knot log e knot status continuam guardando arquivos soltos no KnotHub da rede, como sempre fizeram.

Um programa também pode usar o Knot, pelas chamadas da biblioteca ([](jsc:book_of_sigma)). O que ele envia sozinho sai assinado com o nome do computador.

## Se algo der errado

> [!PROBLEM] O botão de commit está apagado.
> Marque pelo menos um arquivo e escreva um Resumo.

> [!PROBLEM] Ele diz que nada mudou desde o último commit.
> O Knot lê os arquivos do disco. Salve o arquivo no editor primeiro.

> [!PROBLEM] O push foi recusado porque o remoto tem commits que você não tem.
> Alguém fez push antes de você. Aperte Pull, resolva o que os dois mudaram e faça o push de novo.

> [!PROBLEM] Ele diz que nenhum KnotHub responde no endereço.
> O servidor que guarda tudo está desligado, ou o endereço está errado. Abra o endereço num navegador para conferir.

> [!PROBLEM] Não consigo trocar de branch.
> Você tem mudanças que o outro branch apagaria. Faça um commit delas, ou volte os arquivos como estavam.

> [!PROBLEM] O commit saiu com o nome de outro jogador.
> Quem assina o commit é quem está no computador. O seu nome é o do seu jogo.

> [!SEE] jsc:knothub_service, jsc:sigma_projects, jsc:sigma_publish_mirror
