---
section: sharing_knot
order: 500
---
# KnotHub

O KnotHub é o serviço que guarda os repositórios que você envia com o Knot ([](jsc:knot)), e também um site para ler, conversar sobre eles e distribuir o que ficou pronto. Um só basta para a rede toda.

> [!DEFINE] KnotHub
> O serviço que, num servidor, guarda repositórios e os mostra como um site.

## Colocando um para rodar

Ele é instalado num Servidor, um dos computadores de um Rack de Servidores ([](jsc:server_racks)). Não roda no Mainframe nem num computador de mesa.

1. Ponha um Servidor num Rack de Servidores que esteja na rede, instale um sistema nele ([](jsc:installing)) e ligue.
2. Instale o KnotHub nele. Ele vem num pendrive da era Standard, ou de um Mirror que o tenha, com o nome knothub ([](jsc:knot_and_knothub)). Ocupa 64 megabytes (MB) de disco.
3. Deixe o Servidor ligado. Em qualquer computador da rede, abra um navegador e digite o nome do Servidor, como `http://srv-1`.

Deu certo quando o navegador mostra a página do KnotHub. Os repositórios ficam no disco desse Servidor: se você tirar o Servidor do rack, eles vão junto.

> [!NOTE]
> O site responde nas portas web do Servidor enquanto nada mais dele estiver usando essas portas. Se um site seu roda no mesmo Servidor, ponha o KnotHub em outro.

## O site

O seu nome lá é o nome do seu jogo, e não há conta para criar. A sua página lista os seus repositórios, quanto do que você escreve é em cada linguagem e os dias em que você fez commits.

Para criar um repositório, aperte o + no alto, dê um nome e diga para que ele serve. Um público aparece para quem alcançar o KnotHub. Um privado aparece só para você e para quem você adicionar. A página dele mostra o endereço para o push.

Table: As páginas de um repositório

| Página | Para que serve |
| --- | --- |
| Código | Os arquivos de um branch, os commits e, embaixo, o README.md já formatado. Baixar como .ark põe tudo no seu computador. |
| Issues | Uma lista do que está errado ou faltando. Qualquer um pode escrever uma e responder. |
| Merges | Um branch, ou um fork de outra pessoa, que espera para entrar. |
| Releases | As versões que você considera prontas. |
| Configurações | Quem pode escrever, quem pode ver, os temas e apagar o repositório. |

Só o dono escreve num repositório, até ele adicionar outros em Quem pode escrever. Para mudar algo de outra pessoa, aperte Fork: você ganha uma cópia sua. Envie as mudanças para ela e peça um merge. O dono lê o que mudou e junta com um clique, a não ser que os dois lados tenham mexido nas mesmas linhas. Aí alguém faz o merge num computador, resolve essas linhas e faz o push.

O sino no alto abre Esperando você: as issues e os merges abertos dos seus repositórios.

### Um release que se instala

Um release é um commit a que você dá uma versão, como 1.0. Se o commit tiver um `package.cpk`, o release também pode pôr esse pacote no Mirror, e daí em diante qualquer um instala o seu programa com o gerenciador de pacotes do próprio sistema, como pckmgr install relay no Frames ou apt install relay no Debian ([](jsc:sigma_install_community)). O nome é o que está no package.cpk, não o do repositório.

## De outras redes

Uma rede federada com a sua alcança o KnotHub pelo nome completo, o do Servidor e o da sua rede, como `http://srv-1.old-iron.com`. Quem decide o que ela pode é a porta do seu gateway: com permissão para ver, ela lê, clona e faz pull, e com permissão para enviar, ela faz push ([](jsc:fed_rights_table)).

> [!WARNING] Desinstalar o KnotHub apaga todos os repositórios que ele guarda, com as issues e os releases. Os computadores que clonaram um deles continuam com a cópia, e podem enviá-la para um KnotHub novo.

## Se algo der errado

> [!PROBLEM] O navegador não acha nada no nome do Servidor.
> O Servidor está desligado, o KnotHub não está instalado nele, ou outro programa do Servidor está usando as portas web.

> [!PROBLEM] Meu push foi recusado: não posso escrever ali.
> O repositório é de outra pessoa. Peça ao dono para adicionar você, ou faça um fork.

> [!PROBLEM] A página diz que não há nada nesse endereço.
> Ele foi apagado, ou é privado e você não está entre quem pode ver.

> [!PROBLEM] O release saiu, mas não está no Mirror.
> A página diz por quê: o commit não tem package.cpk, falta um arquivo que ele cita, ou nenhum Mirror da rede aceita o que você publica.

> [!SEE] jsc:knot, jsc:server_racks, jsc:sigma_package_manifest
