---
section: prompt_files
order: 238
---
# Partições: FDISK e diskpart

Um disco pode ter várias partições, e cada uma vira uma unidade separada ([](jsc:partitions)). É assim que um disco só guarda dois sistemas, ou que os seus arquivos ficam longe do sistema. O MC-DOS divide um disco com o FDISK, e o Frames, com o diskpart; do Frames XP em diante, o Gerenciamento de Disco faz a mesma coisa numa janela. Os três já vêm com o sistema.

Você só precisa deles quando quer mexer num disco por conta própria: um instalador cria sozinho as partições do sistema dele ([](jsc:installing)).

> [!DEFINE] Gerenciamento de Disco
> A janela do Frames XP ao 12 que cria, formata, muda de tamanho e exclui os volumes de cada disco.

> [!WARNING] Excluir ou formatar uma partição apaga o que está nela, arquivos e itens, e não tem como desfazer. Olhe a lista antes de escolher.

## O FDISK, no MC-DOS

O FDISK abre um menu, e você digita o número do que quer. Apertar Enter sem número sai dele.

Table: O menu do FDISK

| Opção | O que faz |
| --- | --- |
| `1` | Cria uma partição DOS no espaço livre, do tamanho que você digitar em megabytes, com no máximo 2.048. |
| `2` | Define a partição ativa, que é a que a máquina inicia. |
| `3` | Exclui uma partição. |
| `4` | Mostra as partições, com um A ao lado da ativa. |
| `5` | Passa para o próximo disco, quando o computador tem mais de um. |

```command
id: jsc:command/mc_dos/fdisk
```

## O diskpart, no Frames

O diskpart recebe os comandos no prompt dele, o DISKPART>. Ele trabalha com o que está selecionado, então você sempre diz antes qual é o disco. Para criar uma partição nova num segundo disco, pronta para usar:

1. Digite diskpart e aperte [[Enter]].
2. Digite list disk. Ele mostra os discos do computador, numerados a partir de 0.
3. Digite select disk 1, com o número do seu disco.
4. Digite create partition primary. Ela ocupa o maior espaço livre; coloque size=4096 no fim para usar só esse tanto de megabytes.
5. Digite format fs=ntfs quick.
6. Digite exit.

```session
{"lines": [{"prompt": "DISKPART> ", "text": "select disk 1", "typed": true}, {"text": "Disk 1 is now the selected disk."}, {"prompt": "DISKPART> ", "text": "create partition primary", "typed": true}, {"text": "DiskPart succeeded in creating the specified partition."}], "look": "jsc:guide/terminal/dos", "title": "Frames"}
```

A {{table}} mostra os outros comandos dele. O help lista todos.

Table: Os comandos do diskpart

| Comando | O que faz |
| --- | --- |
| `list volume` | Mostra todos os volumes de todos os discos. |
| `select volume 0` | Escolhe um deles, e o disco dele junto. |
| `list partition` | Mostra as partições do disco selecionado. |
| `select partition 1` | Escolhe uma delas. |
| `detail disk, detail volume` | Mostra mais do que está selecionado: o tipo, a capacidade e o espaço livre. |
| `format fs=fat32 label=DATA` | Formata a partição selecionada: ntfs, fat, fat32 ou exfat, com um nome se você der um. |
| `extend` | Aumenta a partição para o espaço livre depois dela, ou em size=N megabytes. |
| `shrink desired=N` | Diminui a partição nesse tanto de megabytes. |
| `active` | Faz dela a que a máquina inicia, num disco MBR. |
| `delete partition` | Exclui a partição. |
| `convert gpt, convert mbr` | Troca a tabela de partições de um disco vazio. |

```command
id: jsc:command/frames/diskpart
```

## Se algo der errado

> [!PROBLEM] O diskpart diz: "Não há nenhum disco selecionado. Selecione um disco e tente novamente."
> Antes digite select disk e o número que o list disk mostra. Com as partições é igual, só que com select partition.

> [!PROBLEM] O diskpart diz: "Erro do Serviço de Disco Virtual:", e depois "Está em uso pelo sistema em execução."
> Nenhuma ferramenta exclui ou formata a partição em que o sistema está rodando. Escolha outra, ou mexa nela a partir de outro sistema.

> [!PROBLEM] A ferramenta diz: "Não há espaço livre suficiente ali."
> As partições já ocupam o disco inteiro. Diminua ou exclua uma delas primeiro.

> [!PROBLEM] A ferramenta diz: "A tabela de partições deste disco não tem espaço para outra partição."
> Um disco MBR guarda quatro. Exclua uma, ou converta o disco para GPT enquanto ele está vazio.

> [!SEE] jsc:partitions, jsc:format_a_drive, jsc:disk_tools_of_each_system
