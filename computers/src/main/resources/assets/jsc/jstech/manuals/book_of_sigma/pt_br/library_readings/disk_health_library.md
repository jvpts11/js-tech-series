---
section: library_readings
order: 458
---
# DiskHealth: o que aconteceu com os discos

Com o DiskHealth, o seu programa lê a saúde dos discos da máquina em que roda, do mesmo jeito que o Defrag lê: se um disco morreu, quanto dele está corrompido, quantos setores defeituosos ele tem e quando foi a última passada do Defrag. Assim, ele consegue avisar você enquanto ainda dá para salvar alguma coisa. O DiskHealth é um tipo que já vem na biblioteca, em System.Machine, então escreva using System.Machine.\*; no topo do arquivo. Ele existe desde o Sigma# 3 ([](jsc:sigma_version_three)).

A {{table}} mostra os membros do DiskHealth. Of e All você chama no próprio tipo, e cada disco que eles devolvem tem todos os outros.

Table: Membros do DiskHealth

| Membro | O que devolve |
| --- | --- |
| `DiskHealth.Of(drive)` | A saúde do disco daquela unidade, que você indica pela letra, como "C", maiúscula ou minúscula. Se não houver disco ali, devolve null. |
| `DiskHealth.All()` | Uma List com a saúde de cada unidade que tem um disco, na ordem das letras. |
| `DiskHealth.Drive` | A letra da unidade. |
| `DiskHealth.Dead` | True quando o disco morreu e não guarda mais nada. |
| `DiskHealth.DamagePercent` | Quanto do conteúdo do disco está corrompido, de 0 a 100. |
| `DiskHealth.BadSectorsPercent` | Quanto do disco os setores defeituosos já tomaram, de 0 a 100. |
| `DiskHealth.CorruptedItems` | Quantos itens e arquivos corrompidos estão no disco, esperando o Defrag. |
| `DiskHealth.LastDefragTick` | O tick do mundo em que terminou a última passada do Defrag nesse disco, para você comparar com Time.Tick. Se nunca houve uma, é -1. |

Assim que um disco mostrar itens corrompidos, rode o Defrag nele. Com mais de 50% de dano, o disco ganha setores defeituosos, e com mais de 90% ele morre ([](jsc:corruption_and_the_defrag)).

> [!DEFINE] Setor defeituoso
> Uma parte do disco que não guarda mais o que se grava nela. Cada passada do Defrag conserta um quarto dos que restam.

Estas linhas vão dentro de um método do programa, e dizem quais discos precisam do Defrag:

```sgs Health.sgs
foreach (DiskHealth disk in DiskHealth.All()) {
    if (disk.CorruptedItems > 0) {
        Console.PrintLine(disk.Drive + ": run the Defrag");
    }
}
```

## Se algo der errado

> [!PROBLEM] DiskHealth.Of devolve null.
> Não tem disco nessa unidade. Confira as letras com Computer.Disks(): o Mount de cada disco é a letra dele.

> [!PROBLEM] O programa para e diz que não há nada aqui para acessar.
> Ele tentou ler um membro do null que o DiskHealth.Of devolveu. Antes de usar a resposta, confira se ela não é null.

> [!PROBLEM] DiskHealth.LastDefragTick devolve -1.
> Nenhuma passada do Defrag terminou nesse disco nesta máquina. Uma passada feita em outro computador não conta.

> [!SEE] jsc:corruption_and_the_defrag, jsc:disks, jsc:computer_info
