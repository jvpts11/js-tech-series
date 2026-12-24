---
section: network_remote
order: 110
icon: jsc:server
---
# Pastas compartilhadas

Quer passar um arquivo de um computador para outro sem carregar disquete nem pendrive? Compartilhe uma pasta: tudo o que você deixar nela fica ao alcance dos outros computadores da rede. Só vale para arquivos, porque os itens têm o próprio armazenamento da rede ([](jsc:items_as_data)).

Uma pasta compartilhada tem um caminho que começa com duas barras invertidas, seguidas do nome do computador e do nome do compartilhamento: \\\\computador\\nome. No Linux, nos BSDs e nos outros UNIX, a mesma pasta fica em /net/computador/nome.

## Compartilhando uma pasta

Em uma área de trabalho, abra as Configurações, vá até a página Rede, digite a pasta em Pastas compartilhadas, como C:\\pub, e aperte Compartilhar somente leitura ou Compartilhar para escrita. No Frames, dá para fazer isso direto no programa Arquivos: é o Compartilhar esta pasta no Frames XP, o Compartilhar com no Frames 7 e a guia Compartilhar no Frames 10. Já no prompt, o comando é o config, em qualquer sistema que guarde arquivos.

Table: Os comandos de compartilhamento

| Comando | O que faz |
| --- | --- |
| `config share <folder> [read\|write]` | Compartilha a pasta. Fica somente leitura, a não ser que você ponha write. |
| `config unshare <name>` | Fecha esse compartilhamento. |
| `config` | Mostra as configurações do computador, e entre elas os compartilhamentos, ou none quando não há nenhum. |
| `config netshare <0-1000>` | Define o compartilhamento público do disco de sistema, de 0 a 1000 por mil: quanto dos itens dele a rede pode pegar. |

O nome do compartilhamento é a última parte do caminho da pasta, então C:\\docs\\plans vira plans. A raiz de uma unidade, como C:, vira c. Duas pastas não podem ficar com o mesmo nome, e um computador compartilha no máximo 16 pastas. Para liberar a escrita em uma pasta que já está compartilhada, compartilhe ela de novo com write.

O netshare é outra história: ele trata de itens, e não de arquivos, e tem uma página só dele ([](jsc:local_storage)).

## Abrindo uma pasta de outro computador

No programa Arquivos, procure a rede na árvore de pastas: ela se chama Rede, ou Meus locais de rede e Ambiente de rede nos Frames mais antigos. Ali aparecem os computadores que compartilham alguma coisa, e dentro de cada um, as pastas dele. No prompt, use o caminho como usaria o de uma pasta sua, como em dir \\\\vault\\pub ou ls /net/vault/pub.

Quem lê e grava o disco é o computador do dono, como se você tivesse digitado o comando no prompt dele. Por isso ele precisa estar ligado. E ninguém sobe além da pasta que foi compartilhada.

## Se algo der errado

> [!PROBLEM] O compartilhamento é recusado, com uma mensagem de que a pasta não existe.
> Confira o nome. Só dá para compartilhar uma pasta que já existe.

> [!PROBLEM] Outra pasta já está compartilhada com esse nome.
> Duas pastas não podem ficar com o mesmo nome. Feche antes o compartilhamento da outra com config unshare.

> [!PROBLEM] Este computador já compartilha 16 pastas.
> Esse é o máximo. Feche um dos compartilhamentos com config unshare antes.

> [!PROBLEM] A resposta é "a máquina está desligada" ou "host não encontrado nesta rede".
> O computador que compartilha está desligado, ou o nome dele é outro. Digite só ssh para ver os nomes ([](jsc:remote_access)).

> [!PROBLEM] A resposta é "tempo de conexão esgotado", ou a pasta não aparece na rede.
> Um firewall fecha a porta das pastas compartilhadas: 445 em um computador Frames, 2049 em um Linux, um BSD ou outro UNIX. Libere a entrada dela no computador que compartilha e a saída no seu ([](jsc:firewalls)).

> [!PROBLEM] Você não consegue gravar na pasta.
> Ela foi compartilhada somente para leitura. Peça ao dono que compartilhe de novo com write.
