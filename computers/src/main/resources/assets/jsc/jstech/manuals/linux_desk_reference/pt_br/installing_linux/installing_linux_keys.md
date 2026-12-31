---
section: installing_linux
order: 289
---
# As teclas dos instaladores, os discos e a área de trabalho

Os instaladores do Ubuntu, do Debian e do Fedora usam as mesmas teclas. As páginas anteriores dizem qual apertar em cada passo, e esta junta todas, com o que cada uma faz. Clicar numa linha de uma lista também escolhe ela.

A {{table}} mostra as teclas dos instaladores do Linux.

Table: As teclas dos instaladores do Linux

| Tecla | O que faz |
| --- | --- |
| `CIMA e BAIXO` | Andam pela lista de discos, pela de áreas de trabalho e pelo hub do Fedora. |
| `ESQUERDA e DIREITA` | Na página do disco do Ubuntu, mudam quanto espaço fica para o sistema ao lado, 1 GB por vez. |
| `ENTER` | Passa para a próxima página. Na última, reinicia. No hub do Fedora, abre a pergunta marcada. Na página do disco do Ubuntu, primeiro marca a opção. |
| `1 a 9` | No hub do Fedora, abre a pergunta com esse número. |
| `Letras` | Na página do nome, escrevem o nome do computador, com até 256 letras. |
| `BACKSPACE` | Apaga a última letra do nome. |
| `E` | Na página dos discos do Debian e do Fedora, pede para apagar o disco escolhido. |
| `Y` | Na pergunta de apagar, apaga o disco. ENTER também apaga, e qualquer outra tecla cancela. |
| `B` | No hub do Fedora, começa a instalação. |
| `C` | Nas páginas do disco e da área de trabalho do Fedora, volta para o hub. |
| `Q` | No Fedora, sai da instalação, como o F3. |
| `F3` | Sai da instalação, mas só enquanto nada foi gravado no disco. |
| `ESC` | Fecha o monitor. A instalação continua rodando. |

## O disco

No Debian e no Fedora, a página lista cada disco com o que ele contém e quanto tem livre, e as partições embaixo. Depois da lista vem quanto o sistema precisa, e o que o instalador vai fazer com o disco escolhido:

- um disco sem nada, ele usa inteiro;
- num disco com espaço livre, ele coloca o sistema ali e não mexe nas outras partições;
- num disco que já tem o mesmo sistema, ele grava de novo na mesma partição.

Se sobrar espaço, ele também cria uma partição de swap do tamanho da memória ([](jsc:swap)). O Ubuntu pergunta as mesmas coisas do jeito dele ([](jsc:install_ubuntu)).

Para apagar um disco, aperte E na página dos discos. A pergunta é "Apagar o Disco N?", em que N é o número dele. Ela avisa que todos os arquivos vão embora, e que "Isso não pode ser desfeito." Embaixo, "Y = apagar" e "N = cancelar" mostram as teclas. Um disco marcado para apagar já conta como vazio, com o tamanho todo livre.

> [!WARNING] Apagar um disco leva embora todos os arquivos dele, e não tem como desfazer.

> [!DEFINE] Apagar
> Tirar todos os arquivos de um disco, para ele ficar vazio antes de receber um sistema. Não tem volta.

## O nome

A página do nome diz "Esse nome identifica o computador no prompt e na rede." É com ele que os outros computadores acham este, e é ele que aparece no prompt. O campo já vem com o nome que o computador tem.

## A área de trabalho

A página lista as áreas de trabalho que este computador roda: KDE Plasma, GNOME e CDE da era Legacy em diante, e Cinnamon da Standard em diante. Elas vêm no próprio disco do sistema, então você não precisa de rede para ter uma. "Nenhuma, somente o terminal" deixa o sistema no prompt. Já um sistema instalado pela rede só traz as que o Mirror da rede tiver.

## A cópia

A página da cópia mostra as etapas ou uma barra, e "Cerca de <n> segundos restantes". Não tire a mídia antes do fim. Quando acaba, o instalador diz que o sistema está instalado, e "Você já pode retirar a mídia de instalação: a máquina agora inicia pelo seu disco." Para abrir o instalador de novo, escolha a mídia no menu de boot ([](jsc:boot_menu)).

## Se algo der errado

> [!PROBLEM] A página dos discos diz "Não há espaço para o" e o nome do sistema.
> Escolha um disco com espaço livre, coloque um maior, ou aperte E para apagar o que você escolheu.

> [!PROBLEM] A página diz "A tabela de partições do disco não tem espaço para outra partição."
> O disco usa a tabela antiga, que só aceita quatro. Exclua uma partição de que não precisa, ou use outro disco ([](jsc:partitions)).

> [!PROBLEM] O monitor fechou no meio da cópia.
> Você não perdeu nada, porque a cópia continua sozinha. Clique no monitor para ver de novo.

> [!SEE] jsc:install_ubuntu, jsc:install_debian, jsc:install_fedora
