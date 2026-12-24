---
section: desktop_apps
order: 83
icon: jsc:cd_rom
---
# 67ark

O 67ark é o programa que compacta arquivos: ele junta vários em um pacote só, que pesa menos, e depois tira tudo de volta. É assim que você faz um disco pequeno render, já que o pacote ocupa menos espaço do que os arquivos ocupavam soltos. O que mais encolhe é texto que se repete, como um log.

> [!DEFINE] Pacote
> Um arquivo que guarda outros arquivos dentro, compactados para pesar menos. Termina em .ark.

> [!DEFINE] Empacotar
> Colocar arquivos em um pacote, onde eles ocupam menos espaço.

> [!DEFINE] Extrair
> Copiar arquivos de um pacote de volta para o disco.

## Onde conseguir

O 67ark é da Vaultis e não vem com nenhum sistema. Ele precisa de 24 megabytes (MB) de disco e de um sistema com área de trabalho, qualquer um. O CD dele é da era Legacy: procure nos baús das construções abandonadas dessa era ([](jsc:abandoned_buildings)), ou compre de um Programador ([](jsc:computer_villagers)). Se a rede do computador tem um Mirror com ele, dá para instalar pelo nome, que é `ark` ([](jsc:programs)).

## A janela

A janela faz duas coisas, uma de cada vez, e sempre mostra em qual delas você está. Ou tem um pacote aberto, com o conteúdo na lista, ou você está montando um pacote com arquivos que escolheu no disco.

Table: Colunas da lista do pacote

| Coluna | O que mostra |
| --- | --- |
| Nome | O nome do arquivo dentro do pacote. |
| Tamanho | Quanto o arquivo pesa fora do pacote, em bytes, kilobytes ou megabytes. |
| Economizado | Quanto a compactação economizou naquele arquivo, em porcentagem. A economia do pacote inteiro fica no pé da janela. |

Para montar um pacote:

1. Aperte Novo.
2. Aperte Adicionar e escolha um arquivo, uma vez para cada arquivo que vai entrar. Remover tira da lista o que estiver selecionado.
3. Olhe o último botão da barra. Ele vem em Manter originais; aperte para mudar para Excluir originais, se você quer que os arquivos sumam do disco depois de empacotados.
4. Aperte Empacotar e escolha o nome e a pasta do pacote.

Deu certo quando o pacote abre na própria janela, com a porcentagem que ele economizou no pé dela. Para tirar os arquivos:

1. Aperte Abrir e escolha o pacote.
2. Selecione um arquivo e aperte Extrair, ou aperte Extrair tudo.
3. Escolha a pasta para onde eles vão.

Com o 67ark instalado existe também um caminho mais curto. No programa Arquivos, clique com o botão direito em um arquivo, ou em uma pasta inteira, e escolha Compactar para; se for um pacote, escolha Extrair aqui ([](jsc:this_pc_and_desktop_tools)).

## No prompt

O 67ark também funciona no prompt de comando, com as mesmas letras do 7-Zip. Assim um programa seu consegue empacotar os próprios arquivos.

A {{table}} mostra o 67ark no prompt.

Table: O 67ark no prompt

| Comando | O que faz |
| --- | --- |
| 67ark a logs.ark ops.txt | Empacota ops.txt em logs.ark. Se logs.ark já existe, o arquivo entra nele, no lugar de outro com o mesmo nome, se houver. |
| 67ark x logs.ark | Extrai tudo na pasta em que o prompt está. Para extrair em outra, escreva a pasta depois do nome do pacote. Um arquivo que já existe no lugar fica como está. |
| 67ark l logs.ark | Lista os arquivos do pacote, com os tamanhos. |

Como tudo é compactado junto, só o pacote inteiro tem um tamanho compactado. Se o pacote tem um arquivo só, a lista mostra esse tamanho ao lado dele; se tem mais, mostra na linha do total.

```command
id: jsc:command/mc_net/67ark
```

## Se algo der errado

> [!PROBLEM] O 67ark diz que o arquivo não é um pacote.
> Ele só abre arquivos que terminam em .ark.

> [!PROBLEM] O 67ark diz que um pacote comporta no máximo 512 arquivos.
> Divida os arquivos em dois pacotes.

> [!PROBLEM] O 67ark diz que é demais para empacotar em um só pacote.
> Os arquivos são longos demais para ficarem juntos. Divida em dois pacotes.

> [!PROBLEM] O 67ark diz que outro arquivo com o mesmo nome já está na lista.
> O pacote guarda só o nome de cada arquivo, sem a pasta, então dois nomes iguais não cabem no mesmo. Renomeie um deles, ou faça outro pacote.

> [!PROBLEM] O prompt não conhece o comando 67ark.
> O 67ark não está instalado neste computador. Instale ele primeiro.

> [!SEE] jsc:programs, jsc:this_pc_and_desktop_tools
