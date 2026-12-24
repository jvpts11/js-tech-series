---
section: disks_and_partitions
order: 35
icon: jsc:disk_vaultis_trench_20m
---
# Arrays RAID 1 no Linux

Um array RAID 1 guarda os seus itens em dois discos ao mesmo tempo, a mesma cópia nos dois. Se um deles falhar, o array continua funcionando com o outro, e quando você coloca um disco novo no lugar, a cópia é refeita nele.

Você precisa de um computador com Linux e dois discos. Já um servidor num rack consegue fazer o mesmo com os discos dele usando uma placa, seja qual for o sistema ([](jsc:raid_arrays)).

> [!DEFINE] RAID 1
> Dois discos com os mesmos dados, para que perder um não seja perder nada. RAID vem de redundant array of independent disks.

Só que ele copia apenas itens, mais nada. O sistema, os programas e os arquivos de cada disco existem só naquele disco, então, se ele morrer, os arquivos vão junto. Os que forem importantes você deve guardar num backup ([](jsc:backups)).

Você cuida dos arrays num prompt do Linux, com o mdadm:

- `mdadm --create /dev/md0 --level=1 --raid-devices=2 /dev/sda /dev/sdb` cria um array com os dois primeiros discos. Cabe nele o mesmo que no menor dos dois, e os itens que já estão nos discos precisam caber ali. Um computador pode ter no máximo quatro arrays.
- `mdadm --detail /dev/md0` mostra como ele está: "clean" (tudo certo), "clean, degraded" (funcionando com um disco só), "clean, degraded, recovering" (refazendo a cópia, com quanto já foi e quantos minutos faltam) ou "inactive" (sem nenhum disco).
- `mdadm --add /dev/md0 /dev/sdc` coloca um disco no lugar de um que saiu, e a cópia é refeita nele a 210 MB por segundo. O disco novo precisa ser pelo menos do tamanho do array.
- `mdadm --stop /dev/md0` desfaz o array e libera os discos. Os itens ficam em um deles, e o outro fica sem nenhum.

No GNOME, o programa Discos lista os arrays acima dos discos. A página de um array mostra o nível, o tamanho e o estado dele, o andamento da cópia quando ela está sendo refeita e a situação de cada disco. O botão Parar o array desfaz o array.

> [!DEFINE] Degradado
> Um array que está funcionando com um disco só, porque o outro saiu.

## Tirando um disco

Quando você tira um disco de um array, os itens ficam no array, no outro disco. O que está na sua mão leva só os arquivos dele e nenhum daqueles itens, porque senão eles existiriam em dobro. A exceção é quando o outro disco ainda está recebendo a cópia: como ele não tem tudo ainda, os itens vão com o disco que você tirou.

Se você colocar o disco de volta, ele é tratado como um disco novo: o `mdadm --add` faz ele entrar de novo no array, e a cópia é refeita.

## Se algo der errado

> [!PROBLEM] O mdadm diz que o que os dois discos guardam não cabe no menor deles.
> Tire itens deles até caber, e digite o comando de novo.

> [!PROBLEM] O mdadm diz que um disco tem dados corrompidos.
> Itens estragados não são copiados. Rode o Defrag nesse disco antes ([](jsc:corruption_and_the_defrag)).

> [!PROBLEM] Um disco do array morreu, e os arquivos dele sumiram.
> O array só copia itens. Restaure os arquivos de um backup, ou instale o sistema de novo num disco novo.

> [!SEE] jsc:disks_and_partitions, jsc:raid_arrays, jsc:backups
