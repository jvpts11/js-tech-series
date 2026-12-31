---
section: social_and_media
order: 91
icon: jsc:cd_rom
---
# Knot e KnotHub

O Knot guarda a história de uma pasta, como o git faz fora do jogo. Você salva um conjunto de mudanças com uma frase sobre elas, vê quem mudou o quê, volta atrás e trabalha em duas ideias ao mesmo tempo. O KnotHub é onde os jogadores de uma rede põem essas pastas para compartilhar. Eles foram feitos para programas em Sigma, mas funcionam com qualquer arquivo de texto.

Os dois são da Daylight Foundation e da era Standard. O Knot é o programa no seu computador, e o KnotHub é o serviço num servidor de um rack da rede, com um site só dele ([](jsc:server_racks)).

> [!DEFINE] Commit
> Um estado salvo de uma pasta no Knot, com o autor, a mensagem e a hora.

> [!DEFINE] Push
> Mandar os seus commits para o KnotHub.

> [!DEFINE] Pull
> Trazer os commits que os outros mandaram.

A história mora na própria pasta, então o Knot funciona sem rede. Você só precisa do KnotHub para o push, para o pull e para ler o que os outros estão fazendo.

## Onde conseguir

O Knot vem em um DVD, e o KnotHub em um pen drive. Um escritório de software da era Standard só tem os programas da Daylight Foundation, então é o melhor lugar para procurar ([](jsc:abandoned_buildings)); o Programador também vende os dois ([](jsc:computer_villagers)). Se o Mirror da sua rede já tem eles, instale `knot` e `knothub`.

1. Instale o KnotHub em um servidor de rack, e deixe o servidor ligado. Ele ocupa 64 megabytes (MB) de disco, e mais conforme guarda commits.
2. Instale o Knot em cada computador que vai mexer nos arquivos. Ele ocupa 48 MB, e a janela dele pede o Frames XP ou mais novo, ou outra área de trabalho.
3. Num navegador, digite o nome do servidor, como `http://srv-1`. A página do KnotHub abre. Aperte o + para criar um repositório e copie o endereço que ela mostra.
4. No Knot, escolha Novo repositório... e a pasta. Marque os arquivos, escreva um Resumo e faça o commit.
5. Escolha Dar um endereço, cole e aperte Push.

Deu certo quando a página do repositório mostra os seus arquivos. O Livro do Sigma explica o programa e o site por inteiro ([](jsc:knot), [](jsc:knothub_service)).

## Para que serve o site

Qualquer um da rede pode ler um repositório público, escrever uma issue sobre ele ou pegar uma cópia para mexer, que se chama fork. Quando a mudança fica pronta, a pessoa pede um merge, e o dono junta. Um release marca um commit como uma versão pronta, e também pode pôr um pacote no Mirror para todo mundo instalar ([](jsc:mirror)).

Uma rede federada com a sua também alcança o KnotHub, pelo nome do servidor junto com o da sua rede. A porta do seu gateway decide se ela pode só ler, ou também fazer push ([](jsc:wan_gateways)).

## No prompt

O Knot também funciona no prompt de comando, com as mesmas palavras do git. Digite estes comandos dentro da pasta do repositório.

Table: O Knot no prompt

| Comando | O que ele faz |
| --- | --- |
| knot init | Transforma a pasta num repositório. |
| knot add . | Marca todos os arquivos para o próximo commit. |
| knot commit -m "primeira versão" | Faz o commit do que está marcado, com uma mensagem. |
| knot push | Manda os seus commits para o KnotHub. |
| knot pull | Traz os commits que os outros mandaram. |
| knot log --graph | Lista os commits e desenha os branches. |

```command
id: jsc:command/mc_net/knot
```

## Se algo der errado

> [!PROBLEM] O navegador não acha nada no nome do servidor.
> Instale o KnotHub nesse servidor e deixe ele rodando. Nenhum outro programa do servidor pode estar usando as portas web.

> [!PROBLEM] O commit diz que nada mudou desde o último.
> Salve a sua mudança no disco primeiro, e faça o commit de novo.

> [!PROBLEM] O push foi recusado porque o KnotHub tem commits que você não tem.
> Alguém fez push antes de você. Faça um pull, resolva o que os dois mudaram e faça o push de novo.

> [!PROBLEM] O pull foi recusado porque apagaria as suas mudanças.
> Faça um commit delas, ou volte os arquivos como estavam, e tente de novo.

> [!SEE] jsc:knot, jsc:server_racks, jsc:programs
