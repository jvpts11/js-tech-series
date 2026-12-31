---
section: disk_tools
order: 305
---
# Como dividir um disco (fdisk)

O fdisk é o editor da tabela de partições, que é a lista de onde cada partição do disco começa e termina. Você abre ele em um disco inteiro, e ele vai perguntando o que fazer. Só quem tem UEFI (Unified Extensible Firmware Interface) precisa deste passo. Se o seu computador tem BIOS, pule esta página e use o disco inteiro ([](jsc:firmware_for_install)).

O editor trabalha só na memória. Nada chega ao disco enquanto você não digitar w, então dá para testar e desistir à vontade. Se você sair com q, ou com [[Ctrl]]+[[C]], tudo o que digitou desde que abriu o editor se perde.

> [!WARNING] Gravar com w substitui a tabela de partições que você tinha criado antes por esta mídia, e as partições que estavam nela somem.

A {{table}} mostra os comandos do fdisk.

Table: Os comandos do fdisk

| Letra | O que faz |
| --- | --- |
| `m` | Mostra o menu de comandos. O help faz o mesmo. |
| `g` | Cria uma tabela GPT (GUID Partition Table) nova e vazia, e tira as partições que estavam ali. |
| `n` | Cria uma partição, pelo tamanho ou por três perguntas. |
| `t` | Muda o tipo de uma partição. |
| `d` | Apaga uma partição. |
| `p` | Mostra a tabela: o disco, o rótulo dele e as partições. |
| `w` | Grava a tabela no disco e sai do editor. |
| `q` | Sai do editor sem gravar nada. |

## Os passos para um disco com UEFI

Duas partições bastam: uma pequena, que o firmware lê, e o resto do disco para o sistema.

1. Digite fdisk /dev/sda e aperte [[Enter]], com o nome que o lsblk deu ao seu disco.
2. Digite g e aperte [[Enter]], para criar uma GPT.
3. Digite n +512M e aperte [[Enter]], para a primeira partição.
4. Digite t e aperte [[Enter]], depois 1 e [[Enter]], para ela virar a partição de sistema EFI.
5. Digite n e aperte [[Enter]] quatro vezes, para a segunda partição ficar com o resto do disco: uma é do próprio comando, e as outras respondem às três perguntas dele.
6. Digite p e aperte [[Enter]], e confira se a primeira linha termina em EFI System e a segunda em Linux filesystem.
7. Digite w e aperte [[Enter]], para gravar a tabela e sair.

Agora digite lsblk. Deu certo se o sda1 e o sda2 aparecem embaixo do sda. O próximo passo é dar um sistema de arquivos a cada um ([](jsc:filesystems_and_mkfs)).

## Criar uma tabela nova (g)

Um disco novo não tem tabela de partições, e o fdisk avisa isso quando abre. Digite g para criar uma GPT, que é o tipo moderno, o que as máquinas com UEFI leem. O tipo antigo, que o p mostra como dos, este editor não cria.

A linha que o g mostra traz o GUID do disco, um identificador comprido que é sempre o mesmo naquele disco. Depois que você grava a GPT, o fdisk encontra ela de novo quando você abrir o mesmo disco.

## Criar uma partição (n)

Com um tamanho na mesma linha, o n cria a partição na hora. Digite n +512M para 512 megabytes, ou n +1G para um gigabyte. Um número sozinho, como "n 1024", também vale em megabytes. O tamanho é sempre um número inteiro: para um giga e meio, digite n +1536M.

Sozinho, o n faz três perguntas. Nas duas primeiras, só aperte [[Enter]]: o editor escolhe o número e o setor inicial, e não aceita outros. A terceira pergunta onde a partição termina, e mostra o intervalo possível. Em um disco de 1G, ela aparece assim:

"Último setor, +/-setores ou +/-tamanho{K,M,G,T,P} (2048-2097118, padrão 2095103):"

Aperte [[Enter]] para usar o resto do disco, ou digite um tamanho, como +512M. A pergunta também aceita o número de um setor. Um setor tem 512 bytes, e um megabyte tem 2.048 setores.

Quando a partição fica pronta, o editor diz: "Criada uma nova partição 1 do tipo 'Linux filesystem' e de tamanho 512 MiB." Toda partição nasce como Linux filesystem. A que vai ser a partição de sistema EFI (Extensible Firmware Interface) você muda depois, com o t.

E que tamanho dar para a raiz? O sistema base precisa de 1.464 MB nela no Arch Linux, e de 1.024 MB no Gentoo, então é melhor dar logo o resto do disco.

## Escolher o tipo (t)

Table: As palavras que definem um tipo

| Tipo | O que você pode digitar |
| --- | --- |
| EFI System | `1, uefi, efi, ef` |
| Linux filesystem | `20, linux, 83` |

Digite L para ver os tipos que o editor conhece. Ele mostra duas linhas, EFI System e Linux filesystem, e pergunta de novo. Se o disco só tem uma partição, o t já escolhe ela e pergunta o tipo. Se tem mais, ele pergunta antes qual delas, e o [[Enter]] fica com a última. Também dá para dizer tudo em uma linha só: t 1 uefi muda o tipo da partição 1.

Quando dá certo, o editor mostra o tipo antigo e o novo: "Tipo da partição 'Linux filesystem' alterado para 'EFI System'."

## Mostrar, apagar e gravar (p, d, w)

O p mostra a tabela como ela está no editor, antes de gravar. Primeiro vem o tamanho do disco, e depois uma linha para cada partição, com as colunas Device, Start, End, Sectors, Size e Type, nessa ordem.

O d apaga uma partição, e as outras continuam com o número que tinham. Um disco pode ficar com a 1 e a 3, por exemplo, e a próxima que você criar pega o número que sobrou. Ele responde "A partição 2 foi excluída.", com o número da que você escolheu.

O w grava a tabela no disco. O editor avisa que ela foi alterada e que está sincronizando os discos. A partir daí as partições aparecem no lsblk, e o mkfs já pode usar elas.

> [!DEFINE] GPT
> O tipo moderno de tabela de partições, que as máquinas com UEFI leem.

> [!DEFINE] GUID
> Um identificador único no mundo todo: um código comprido, com cara de aleatório, que uma tabela de partições ou uma partição recebe para não ser confundida com outra.

> [!DEFINE] Setor
> O menor pedaço de disco que a tabela conta: 512 bytes.

> [!DEFINE] Partição de sistema EFI
> Uma partição pequena onde o firmware procura o bootloader. Só as máquinas com UEFI precisam dela.

## O mesmo em quatro linhas (parted)

O parted é outra ferramenta para o mesmo trabalho. Ele não faz perguntas: você diz tudo numa linha, e ela vale na hora, sem um w no fim. É o que o disco do NixOS usa, e os outros discos também têm.

```text
parted /dev/sda -- mklabel gpt
parted /dev/sda -- mkpart ESP fat32 1MB 512MB
parted /dev/sda -- set 1 esp on
parted /dev/sda -- mkpart root ext4 512MB 100%
```

A primeira linha cria uma GPT nova, e pergunta antes de levar embora o que o disco tinha. A segunda cria a partição pequena, e a terceira diz que o firmware lê ela. A última dá o resto do disco ao sistema. Digite parted /dev/sda -- print para ver a tabela.

## Num disco que já tem alguma coisa

O primeiro p mostra as partições que estão no disco agora, não importa quem criou. Só olhar não estraga nada: quem muda o disco é o w.

Dois avisos merecem uma parada. "Este disco está em uso agora" quer dizer que algum sistema de arquivos dele está montado, então desmonte antes com umount. "O dispositivo contém uma assinatura", com o nome de uma tabela ou de um sistema de arquivos, quer dizer que o w vai substituir aquilo, e o que estava lá vai junto. Se você não esperava achar nada ali, digite q e confira o nome do disco com lsblk.

## Se algo der errado

> [!PROBLEM] fdisk: uso incorreto
> Faltou dizer o disco. Digite fdisk /dev/sda, com o nome que o lsblk deu ao seu.

> [!PROBLEM] fdisk: não foi possível abrir /dev/sda2: Arquivo ou diretório inexistente
> O fdisk só abre um disco inteiro, e não uma partição. Use o nome do disco, como sda.

> [!PROBLEM] O dispositivo não contém uma tabela de partições reconhecida.
> É só um aviso: o disco ainda não tem partições. Digite g para criar uma GPT, e depois n.

> [!PROBLEM] Nenhuma partição foi definida ainda!
> O t e o d precisam de uma partição para trabalhar. Crie uma antes, com n.

> [!PROBLEM] Valor fora do intervalo.
> O tamanho ou o número não cabe neste disco, ou o tamanho tem casa decimal. Use um tamanho menor e inteiro, ou aperte [[Enter]] para ficar com o que sobrou.

> [!PROBLEM] Nenhum setor livre disponível.
> O disco está cheio, uma partição anterior ficou com o resto dele, ou já existem 128 partições. Apague a última com d. Se uma delas ficou com o resto, apague e crie de novo com um tamanho.

> [!PROBLEM] Falha ao interpretar o tipo de partição 'swap'.
> Digite 1 ou uefi para uma partição de sistema EFI, 20 ou linux para um Linux filesystem, ou L para ver a lista.

> [!PROBLEM] x: comando desconhecido
> A letra x não é um comando do editor. Digite m para ver quais existem.

> [!PROBLEM] mkfs.fat: sda1 não é uma partição EFI System.
> Faltou mudar o tipo da partição. Abra fdisk /dev/sda, digite t 1 uefi e depois w.

> [!PROBLEM] Você saiu com q ou [[Ctrl]]+[[C]], e as mudanças sumiram.
> Os dois saem sem gravar. Só o w guarda as mudanças, então digite w antes de sair.

> [!SEE] jsc:firmware, jsc:eras, jsc:arch_bootloader
