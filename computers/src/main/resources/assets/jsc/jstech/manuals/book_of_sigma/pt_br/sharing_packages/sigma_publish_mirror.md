---
section: sharing_packages
order: 495
---
# Publicando um pacote no Mirror

Publicar coloca um pacote compilado no [Mirror](jsc:mirror), o serviço de pacotes da rede: ele vai para um repositório de jogadores num dos Mirror Servers dela ([](jsc:mirror_servers)). Depois que ele está lá, qualquer computador da rede pode instalá-lo pelo nome.

Um repositório de jogadores diz quem pode publicar nele, e o seu pacote vai para o primeiro da rede que deixe você. Se a rede não tiver nenhum, crie um no mirror: digite mirror new e um nome. O Mirror serve o seu pacote enquanto o computador em que ele está roda.

Table: Os verbos do sgpack

| Verbo | O que faz |
| --- | --- |
| `init [name]` | Escreve um package.cpk para preencher. |
| `build` | Compila o pacote que o manifesto descreve. |
| `publish [file]` | Coloca no Mirror da rede. |
| `unpublish <name>` | Retira do Mirror. |

## Publicando um pacote compilado

1. Compile o pacote, para que o seu arquivo .cpk fique na pasta.
2. Digite sgpack publish e pressione [[Enter]]. O comando publica o pacote que o manifesto descreve.
3. Para publicar outro arquivo, digite sgpack publish e o nome dele, como mypkg-1.0.0.cpk.

Uma publicação bem-sucedida responde publicado mypkg 1.0.0 em web01/ppa/alex, com o nome, a versão, o mirror e o repositório. Publicar um nome que já existe responde substituído mypkg 1.0.0 em web01/ppa/alex, e a nova cópia toma o lugar da antiga em um único passo.

O Mirror guarda o texto inteiro de cada pacote, no disco do computador dele. Uma publicação bem-sucedida também concede a conquista Ship It ([](jsc:achievements_sigma)), que pede para você empacotar um programa com sgpack e publicá-lo no Mirror.

Publish confere o pacote antes de enviá-lo. Ele informa apenas o primeiro problema que encontra, então corrija essa linha e publique de novo.

## Se algo der errado

> [!PROBLEM] Publish diz não foi possível resolver mirror:// - conecte este computador a uma rede com um Mirror.
> Conecte este computador a uma rede com um Mirror, e ligue o computador em que ele roda ([](jsc:mirror)).

> [!PROBLEM] Publish diz mypkg-1.0.0.cpk: isto não é um pacote (compile um com 'sgpack build').
> Execute sgpack build primeiro, e depois publique o arquivo .cpk que ele cria.

> [!PROBLEM] Publish diz que nenhum Mirror Server desta rede guarda um repositório de jogadores onde você possa publicar.
> Digite mirror new e um nome no mirror, ou peça a quem criou os repositórios dele para deixar você publicar ([](jsc:mirror_servers)).

> [!PROBLEM] Publish diz informe o pacote a publicar, ou execute isto ao lado de um package.cpk.
> Informe o nome do arquivo, como sgpack publish mypkg-1.0.0.cpk, ou execute o comando na pasta que guarda o manifesto.

> [!SEE] jsc:sigma_unpublish, jsc:sigma_sharing_errors, jsc:mainframe_services
