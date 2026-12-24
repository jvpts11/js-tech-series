---
section: sharing_packages
order: 498
---
# Erros ao empacotar e publicar

Aqui estão as mensagens do comando sgpack e da instalação quando alguma coisa dá errado, para você procurar a sua e resolver. O começo da linha diz de onde ela veio. Um erro do próprio comando pode começar com sgpack:. Se a linha começa com package.cpk:, o problema está em uma linha do seu manifesto. E, se começa com o nome de um pacote, como mypkg-1.0.0.cpk:, ela veio do publish e fala desse arquivo.

A {{table}} mostra cada mensagem como aparece no jogo, com o que ela quer dizer e como resolver.

Table: Os erros do comando sgpack

| A mensagem | O que quer dizer, e como resolver |
| --- | --- |
| `uso: sgpack init [nome] \| build \| publish [arquivo] \| unpublish <nome> \| --publish <pasta>` | Você não digitou um comando, ou digitou um que não existe. Escolha um dos cinco. |
| `package.cpk já está aqui; edite-o, ou apague-o para recomeçar` | O init achou um manifesto. Edite ele, ou apague para começar do zero. |
| `nenhum package.cpk aqui; execute 'sgpack init' primeiro` | O build não achou um manifesto. Rode o sgpack init nesta pasta ([](jsc:sigma_package_manifest)). |
| `sgpack: <arquivo> está indicado no manifesto, mas não está aqui` | Falta um arquivo da lista. Copie ele para a pasta, ou tire a linha file dele. |
| `package.cpk: <problema>` | O manifesto ou um arquivo não passou na conferência. Corrija a linha que a mensagem cita ([](jsc:sigma_package_manifest)). |
| `nomeie o pacote a publicar, ou execute isto ao lado de um package.cpk` | O publish não tem um arquivo nem um manifesto. Diga o arquivo, ou rode o comando na pasta do manifesto. |
| `não foi possível resolver mirror:// - conecte este computador a uma rede com um Mirror` | Nenhum Mirror atende esta rede. Entre em uma que tenha ([](jsc:mirror)). |
| `mypkg-1.0.0.cpk: isto não é um pacote (monte um com 'sgpack build')` | O arquivo não é um pacote montado. Rode o sgpack build, e publique o .cpk que sair. |
| `nenhum Mirror Server desta rede guarda um repositório de jogador em que <autor> possa publicar: crie um lá com Novo repositório, ou mirror new no prompt dele` | Nenhum repositório de jogadores da rede aceita o nome da sua linha house. Crie um no computador do Mirror, ou peça para liberarem você ([](jsc:mirror)). |
| `uso: sgpack unpublish <nome>` | Faltou o nome. Digite o nome do pacote depois de unpublish. |
| `o Mirror não está servindo <nome>` | Esse nome não está no Mirror. Confira se escreveu certo. |
| `não foi possível resolver mirror://` | O unpublish não achou um Mirror nesta rede. Veja [o Mirror](jsc:mirror). |
| `nada foi compilado a partir de <pasta> aqui: compile primeiro com 'sigma build --os <pasta>'` | O --publish é para um sistema ou um desktop, e nenhum foi compilado a partir dessa pasta. Compile primeiro ([](jsc:system_os_library)). |

A {{table}} mostra o que o gerenciador de pacotes diz quando você instala o pacote de um jogador.

Table: Os erros ao instalar o pacote de um jogador

| A mensagem | O que quer dizer, e como resolver |
| --- | --- |
| `mypkg é um programa Σ#; instale o sigma primeiro` | O pacote roda uma listagem, e este computador não tem o Sigma Runtime. Instale ele primeiro ([](jsc:sigma_installing)). |
| `a cópia deste pacote no Mirror não pode ser lida` | A cópia está quebrada. Peça para quem fez publicar de novo. |
| `isto é um sistema operacional: inicialize o instalador dele pelo firmware, pela rede` | Instale pelo firmware ([](jsc:network_boot)). |
| `isto é um app para telefones: pegue-o na loja de um` | Instale pela loja do seu telefone ([](jsc:phone_apps_made)). |
| `nenhum disco de sistema para instalar` | O computador não tem um disco com sistema. Coloque um. |

> [!SEE] jsc:sigma_package_manifest, jsc:sigma_build_package, jsc:sigma_publish_mirror
