---
section: mc_net_terminal
order: 114
---
# O Compressor de Dados no terminal MC-NET

O Compressor de Dados é um serviço que faz os discos de um servidor de armazenamento renderem mais: cabe um quinto a mais de itens em cada disco das baias, e em troca cada leitura demora dois ticks a mais. Num disco rígido isso compensa. Num NVMe, que lê muito rápido, a troca é ruim ([](jsc:network_services)). Ele funciona numa máquina com MC-NET como em qualquer outra, e quem conta como ele está é o comando datacomp.

É um programa da era Standard, feito pela Vaultis, e você instala no próprio servidor ([](jsc:network_services)). Não tem nada para ajustar: ele começa a compactar assim que é instalado.

Digite datacomp status no prompt do servidor para ver se ele está compactando, em quais discos, e quanto já compactou. Ele só mexe nos discos que estão nas baias. Num servidor sem baias, dá para instalar do mesmo jeito, mas ele avisa que não tem o que fazer e fica parado.

```command
id: jsc:command/mc_net/datacomp
```
