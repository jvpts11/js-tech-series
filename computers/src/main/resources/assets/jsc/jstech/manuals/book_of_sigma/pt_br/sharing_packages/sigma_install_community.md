---
section: sharing_packages
order: 497
---
# Instalando um pacote de outro jogador

Os jogadores publicam pacotes para a rede inteira usar. Você instala um deles como qualquer outro programa: com o comando de instalar do gerenciador de pacotes do seu sistema e o nome do pacote, como apt install mypkg no Debian ou no Ubuntu ([](jsc:software_commands)), ou pckmgr install mypkg no Frames. Para isso, o seu computador precisa estar em uma rede com um Mirror que tenha o pacote ([](jsc:mirror)).

Um pacote que roda uma listagem, que é um arquivo terminado em .asm, precisa do Sigma Runtime no seu computador ([](jsc:sigma_installing)). Sem ele, a instalação para e pede para você instalar o sigma primeiro. Já um pacote com um programa compilado para .exe ou .app não precisa de mais nada.

O jogo põe cada pacote em uma pasta só dele, no lugar em que o seu sistema guarda os programas. A {{table}} mostra onde. Como a pasta só tem os arquivos daquele pacote, um nunca passa por cima do outro. Depois de instalado, ele aparece na área de trabalho com o ícone dele, e é só abrir.

Table: Onde o pacote fica

| Sistema | Pasta |
| --- | --- |
| Frames | `C:\Program Files\mypkg` |
| Linux, os BSDs e os UNIX | `/opt/mypkg` |
| Qualquer outro, e os ambientes de desktop em todos | `PROGRAMS` e o nome do pacote, na raiz do disco |

1. Digite o comando de instalar do seu gerenciador de pacotes, com o nome do pacote.
2. Leia a resposta: instalado mypkg 1.0.0 em, e a pasta.
3. Abra o programa na área de trabalho.

Quando o autor lança outra versão, ela vem junto com a atualização do seu gerenciador de pacotes, como a de qualquer programa.

Para tirar um pacote, digite o comando de remover do seu gerenciador, com o nome dele, como apt remove mypkg. O jogo apaga a pasta do pacote com tudo o que tem dentro, e responde removido mypkg. Isso inclui o que o próprio programa gravou ali, então copie antes o que você quiser guardar.

E é seguro? O pacote é só texto, e os arquivos dele ficam na própria pasta quando você instala. Só que o programa que está lá dentro pode fazer no seu computador tudo o que um programa seu faria, desde mexer nos seus arquivos até pedir Operations na rede. Por isso, instale o que vem de jogadores em quem você confia.

## Se algo der errado

> [!PROBLEM] Aparece que este sistema instala programas a partir de mídia de instalação, não de um gerenciador de pacotes.
> Instale o programa pela mídia de instalação dele ([](jsc:installing)).

> [!PROBLEM] Aparece que a cópia deste pacote no Mirror não pode ser lida.
> Peça para quem publicou publicar de novo, a partir de um pacote montado.

> [!PROBLEM] Aparece que mypkg é um programa Σ#; instale o sigma primeiro.
> Instale o Sigma Runtime neste computador ([](jsc:sigma_installing)), e depois instale o pacote de novo.

> [!PROBLEM] Aparece que isto é um sistema operacional, ou um app para telefones.
> Um sistema é instalado pelo firmware, pela rede ([](jsc:network_boot)). Já um app vem da loja de um telefone ([](jsc:phone_apps_made)).

> [!PROBLEM] Aparece nenhum disco de sistema para instalar.
> Coloque um disco com sistema no computador, e instale de novo.

> [!PROBLEM] Aparece que este sistema não tem pastas para instalar.
> Confira o disco do sistema, e instale de novo.

> [!SEE] jsc:software_commands, jsc:sigma_installing, jsc:sigma_sharing_errors
