---
section: shell_basics
order: 249
---
# A árvore de pastas e os caminhos

No Unix, tudo o que o computador guarda aparece como uma única árvore de pastas. Ela começa na pasta raiz, escrita /, e todo arquivo está em algum lugar dentro dela. Aqui você não escolhe entre letras de unidade: o disco do sistema é a árvore, e um segundo disco, um CD ou um pen drive aparece como mais uma pasta.

Os seus arquivos ficam na sua pasta pessoal. Dentro dela já vêm a Desktop, que a área de trabalho mostra como ícones, e a Documents. O lugar da pasta pessoal e das outras unidades muda de um sistema para outro.

A {{table}} mostra os dois.

Table: Onde cada sistema guarda as coisas

| Sistema | A sua pasta pessoal | As outras unidades, uma pasta para cada |
| --- | --- | --- |
| Linux, FreeBSD, OpenBSD, NetBSD e PK-UX | `/home/player` | `/media` |
| UNIX System V | `/usr/player` | `/mnt` |
| Solarix | `/export/home/player` | `/mnt` |
| Quince OS X em diante | `/Users/player` | `/Volumes` |

Por baixo, o armazenamento ainda usa as letras de unidade do DOS (Disk Operating System), e o shell traduz. O disco do sistema é a unidade C:, que é a própria raiz. A unidade seguinte é a D:, e a pasta dela se chama d: no Linux, /media/d. Para ver todas as unidades do computador e a pasta de cada uma, digite df ([](jsc:file_commands)).

Na raiz ficam também as pastas do próprio sistema. A que você mais vai ver é a /etc, onde os programas guardam as configurações, como o arquivo /etc/wpa_supplicant.conf. Os arquivos do sistema que ficam lá dizem o que o computador é, e o cat mostra cada um: /etc/hosts tem o endereço e o nome, /etc/fstab os discos com que ele liga, e /etc/passwd as contas. Os logs, em /var/log, contam como foi o boot.

## Os caminhos

Para dizer uma pasta ou um arquivo, você digita o caminho até ele. O primeiro caractere diz ao shell de onde começar.

Table: Como um caminho começa

| O que você digita | O que significa |
| --- | --- |
| `/x/y` | Um caminho absoluto: começa na raiz e dá o endereço inteiro. |
| `x/y` | Um caminho relativo: começa na pasta em que você está. |
| `~` | A sua pasta pessoal. A forma ~/x é uma pasta dentro dela. |
| `..` | A pasta acima da que você está. |
| `/media/d/x` | O arquivo x na unidade D:, no Linux e nos BSDs. |
| `/net/desk/pub/x` | O arquivo x de pub, uma pasta que o computador chamado desk compartilha com a rede ([](jsc:shared_folders)). |

Então cd ~/Documents leva você para a Documents de onde quer que esteja, e cd .. sobe uma pasta.

Os comandos que mexem com discos usam o nome do dispositivo no lugar da pasta. No Linux, o sistema roda de uma partição do sda, normalmente a sda1; os discos seguintes são sdb e sdc, e um disco numa unidade óptica é o sr0. O df e o lsblk mostram todos ([](jsc:disk_commands)).

> [!DEFINE] Caminho
> O endereço de um arquivo ou de uma pasta: os nomes das pastas até chegar nele, com barras entre eles.

## Se algo der errado

> [!PROBLEM] Não consigo achar o meu arquivo.
> Digite pwd para ver em que pasta você está. Um caminho que começa com barra parte da raiz, e não da sua pasta.

> [!PROBLEM] A resposta termina em "Arquivo ou diretório inexistente".
> Não existe pasta com esse nome ali. Digite ls para ver os nomes, e escreva o seu com as mesmas maiúsculas.

> [!PROBLEM] O df mostra uma unidade com "(sem mídia)" no fim da linha.
> A unidade está vazia. Coloque um disco nela e digite df de novo.

> [!SEE] jsc:shell_prompt, jsc:file_commands
