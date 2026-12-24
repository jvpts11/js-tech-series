---
section: racks
order: 57
icon: jsc:vaultis_array_pcie3
covers_family: jsc:raid_arrays
---
# Modos RAID

O RAID junta os discos de um servidor num array só, então a rede enxerga um disco grande no lugar de vários. Com ele você ganha velocidade ou ganha segurança: no modo certo, um disco pode queimar ou ser arrancado, e os itens continuam lá.

Para isso o servidor precisa de uma controladora RAID, que é uma placa de expansão: a Vaultis Array de cada era, num dos slots de expansão dele. Enquanto você não escolher um modo, os discos ficam separados. O modo é escolhido no firmware do servidor, na página de armazenamento do Setup ([](jsc:firmware)), e fica guardado na placa, então ele vai junto com ela.

A {{table}} mostra as placas de armazenamento. O cache de leitura, a Vaultis Cache de cada era, é o outro tipo: ele não tem modo nenhum e diminui o tempo de cada leitura dos discos do servidor, mais a cada era mais nova. Um servidor pode ter uma placa de cada tipo.

```table
source: jsc:storage_cards
caption: Placas de armazenamento
heads: Placa | O que é | Slot | Era | Corte na latência de leitura
```

## Escolhendo um modo

A placa junta os discos em um destes modos:

Table: Modos de array

| Modo | Discos necessários | Aguenta perder um disco | Vazão |
| --- | --- | --- | --- |
| NONE | 1 | Não | 100% |
| RAID 0 | 2 | Não | 125% |
| RAID 1 | 2 | Sim, até sobrar um disco | 100% |
| RAID 5 | 3 | Sim, um disco | 100% |

O RAID 0 usa o espaço de todos os discos e é o mais rápido, só que ele não guarda cópia nenhuma: se um disco se perde, vai tudo junto. O RAID 1 guarda cada item em todos os discos, então o espaço dele é o do menor. Já o RAID 5 dá o espaço de todos os discos menos um, no tamanho do menor: três discos de 4.096 itens viram um array de 8.192. Para os itens que você não quer perder, o RAID 5 costuma ser a melhor escolha.

Contam para o modo os discos das baias do próprio servidor e os de uma Gaveta de Discos logo embaixo dele ([](jsc:rack_equipment)).

## Como configurar

1. Tire o servidor do rack e coloque uma Vaultis Array num dos slots de expansão, na Montagem de Servidor dele ([](jsc:assembly_screen)). Depois ponha ele de volta no rack, com os discos nas baias.
2. Abra o Setup do servidor: com um monitor mostrando ele ([](jsc:server_racks)), ligue a baia e aperte [[DEL]] enquanto ele faz o autoteste ([](jsc:setup_utility)).
3. Vá até a página da controladora. Dependendo da placa-mãe, ela se chama Controladora de Discos, Armazenamento (RAID) ou Discos, e o [[Tab]] passa de uma página para a outra.
4. Use as setas para cima e para baixo até chegar no modo que você quer. Cada linha diz quantos itens o array guardaria, e do lado aparece "+25% de taxa de transferência" no RAID 0, "sobrevive com 1 disco" no RAID 1 e "sobrevive a 1 perda" no RAID 5. O modo que está valendo tem uma estrela.
5. Aperte [[Enter]] para aplicar. Se o array já tem um modo, a primeira vez só pergunta, e no pé da tela aparece "Enter de novo muda o array e mantém o que está nele." Aperte [[Enter]] de novo para mudar.

Deu certo quando a estrela passa para o modo que você escolheu, e o cartão do servidor, na tela do rack, mostra ele em RAID.

> [!CAUTION] Escolha o modo antes de encher os discos. O que está neles continua lá quando você muda o modo, mas um modo com menos espaço não recebe nada novo até você tirar o bastante.

Fora de um servidor, uma placa de armazenamento fica no slot sem fazer nada. O que acontece com um array quando você tira um disco está explicado junto com as baias ([](jsc:rack_drive_bays)). E um computador com Linux também consegue fazer um array RAID 1 sem placa nenhuma ([](jsc:md_raid)).

## Se algo der errado

> [!PROBLEM] Os discos do servidor não se juntam.
> Ninguém escolheu um modo ainda, então eles continuam separados. Escolha um na página de armazenamento.

> [!PROBLEM] O firmware diz "Nenhuma controladora de armazenamento instalada."
> Coloque uma placa Vaultis Array num dos slots de expansão desta máquina.

> [!PROBLEM] O firmware diz que o modo precisa de mais discos, como "precisa de 3 discos".
> Coloque mais discos nas baias do servidor, ou escolha um modo que peça menos.

> [!PROBLEM] O rack diz que o array está DEGRADADO.
> Falta um disco. O array continua funcionando, mas pode não aguentar perder outro. Ponha um disco na baia vazia, que ele se reconstrói ([](jsc:rack_drive_bays)).

> [!SEE] jsc:rack_drive_bays, jsc:setup_utility, jsc:md_raid
