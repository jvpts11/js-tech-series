---
section: sharing_packages
order: 495
---
# Publicando um pacote no Mirror

Publicar é colocar um pacote pronto no [Mirror](jsc:mirror), o serviço de pacotes da rede. Ele vai para um repositório de jogadores, em um dos Mirror Servers dela ([](jsc:mirror_servers)), e a partir daí qualquer computador da rede instala ele pelo nome ([](jsc:sigma_install_community)).

Cada repositório de jogadores diz quem pode publicar nele, e o seu pacote vai para o primeiro da rede que aceitar você. Quem você é, ele sabe pela linha house do manifesto, então escreva ali o nome que o repositório aceita ([](jsc:sigma_package_manifest)). Se a rede não tem nenhum, crie um no computador do Mirror: digite mirror new e um nome, e qualquer um vai poder publicar nele. O Mirror só entrega o seu pacote enquanto o computador dele estiver ligado.

Table: Os comandos do sgpack

| Comando | O que faz |
| --- | --- |
| `init [nome [programa]]` | Escreve um package.cpk para você preencher. |
| `build` | Monta o pacote que o manifesto descreve. |
| `publish [arquivo]` | Coloca o pacote no Mirror da rede. |
| `unpublish <nome>` | Tira o pacote do Mirror. |
| `--publish <pasta>` | Coloca no Mirror o sistema ou o desktop que você compilou a partir dessa pasta ([](jsc:system_os_library)). |

## Publicando

1. Monte o pacote, para o arquivo .cpk dele ficar na pasta ([](jsc:sigma_build_package)).
2. Digite sgpack publish e aperte [[Enter]]. Ele publica o pacote que o manifesto descreve.
3. Para publicar outro arquivo, digite sgpack publish e o nome dele, como mypkg-1.0.0.cpk.

Se deu certo, a resposta é mypkg 1.0.0 publicado em web01/ppa/alex, com o nome, a versão, o mirror e o repositório. Para lançar uma versão nova, monte o pacote com um número maior na linha version e publique do mesmo jeito. A resposta passa a ser mypkg 1.0.1 substituído em web01/ppa/alex: a cópia nova entra no lugar da antiga, e quem já tem o programa recebe ela na próxima atualização.

No Virtual Studio, Empacotar, no menu Compilar, monta o pacote, e depois você digita sgpack publish no terminal ali embaixo ([](jsc:virtual_studio)). Só um app de telefone tem uma opção de publicar no próprio menu ([](jsc:phone_apps_made)).

O Mirror guarda o texto inteiro de cada pacote, no disco do computador dele. E publicar o primeiro também dá a conquista Ship It ([](jsc:achievements_sigma)), que pede justamente para empacotar um programa com o sgpack e publicar no Mirror.

Antes de enviar, o publish confere o pacote. Ele só mostra o primeiro problema que acha, então corrija essa linha e publique de novo.

## Se algo der errado

> [!PROBLEM] Aparece não foi possível resolver mirror:// - conecte este computador a uma rede com um Mirror.
> Coloque este computador em uma rede que tenha um Mirror, e ligue o computador em que ele roda ([](jsc:mirror)).

> [!PROBLEM] Aparece mypkg-1.0.0.cpk: isto não é um pacote (monte um com 'sgpack build').
> Rode o sgpack build primeiro, e então publique o arquivo .cpk que ele gerar.

> [!PROBLEM] Aparece que nenhum Mirror Server desta rede guarda um repositório de jogador em que você possa publicar.
> Digite mirror new e um nome no computador do Mirror, ou peça para quem criou os repositórios dele liberar você ([](jsc:mirror_servers)). Se você já está liberado, confira o nome na linha house.

> [!PROBLEM] Aparece nomeie o pacote a publicar, ou execute isto ao lado de um package.cpk.
> Diga o arquivo, como em sgpack publish mypkg-1.0.0.cpk, ou rode o comando na pasta em que está o manifesto.

> [!SEE] jsc:sigma_unpublish, jsc:sigma_sharing_errors, jsc:mainframe_services
