---
section: disks_and_partitions
order: 35
icon: jsc:disk_vaultis_trench_20m
---
# Arrays RAID 1 no Linux

Um array RAID 1 guarda a mesma cópia em dois discos. Quando um falha, o array continua rodando no outro; um disco novo posto no seu lugar reconstrói a cópia.

Num prompt Linux, você cuida dos arrays com o mdadm:

- `mdadm --create /dev/md0 --level=1 --raid-devices=2 /dev/sda /dev/sdb` cria um array dos dois primeiros discos. Ele guarda tanto quanto o menor deles.
- `mdadm --detail /dev/md0` mostra como está: limpo, degradado (rodando num disco), reconstruindo com até onde chegou e os minutos que faltam, ou falhado (nenhum disco restante).
- `mdadm --add /dev/md0 /dev/sdc` põe um disco no lugar de um que sumiu; a sua cópia se reconstrói a 210 MB por segundo.
- `mdadm --stop /dev/md0` libera os discos, sem tocar no que guardam.

O GNOME Disks lista os arrays acima dos discos. A página de um array mostra o seu nível, o seu tamanho e o seu estado, a reconstrução com a sua barra enquanto uma corre, e cada disco com como está; Parar o array o para.

> [!DEFINE] Degradado
> Um array rodando num disco, o seu outro disco ausente.

> [!SEE] jsc:disks_and_partitions
