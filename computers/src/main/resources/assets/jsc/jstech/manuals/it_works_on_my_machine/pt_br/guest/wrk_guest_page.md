---
section: wrk_guest_parts
order: 753
---
# Uma máquina que não está lá

Todo Linux da era Transition em diante sabe rodar convidados, sem instalar nada. Quem faz isso é o KVM, que já existia antes da maioria das brigas sobre ele.

> [!DEFINE] KVM
> O hipervisor que mora dentro do Linux: é ele que divide a máquina entre os convidados, e não deixa um encontrar o outro.

Digamos que você queira uma máquina chamada shop. É só isto, no prompt do servidor:

```text
virt-install --name shop --vcpus 2 --memory 4096 --os-variant debian
virsh start shop
virsh list --all
```

1. A primeira linha cria o convidado, com 2 processadores, 4.096 MB de memória e o Debian. Sem os números, ele ganha 1 processador e 2 GB. Não tem disco para colocar nem instalador para aguentar, e só nisso ele já ganha dos computadores de verdade.
2. A segunda liga ele. É só aqui que ele pega os processadores e a memória do hospedeiro.
3. A terceira lista os convidados, e shop aparece rodando.
4. De qualquer outro computador da rede, digite `ssh shop`. Pronto, você está dentro de uma máquina em que ninguém nunca vai tropeçar ([](jsc:remote_access)).

Daqui para a frente é um computador como os outros. Ele tem nome e endereço, e você instala programas nele pelo nome, a partir do Mirror da rede ([](jsc:programs)).

## Quantos cabem

O hospedeiro separa 1 núcleo e 1 GB para ele antes de qualquer um sentar. Em um servidor de 8 núcleos e 16 GB, sobram 7 núcleos e 15 GB. Três convidados iguais ao shop levam 6 núcleos e 12 GB, e o quarto ouve que não tem lugar. E um hospedeiro aguenta no máximo 16 convidados, não importa o que você tinha planejado.

Para mudar o tamanho de um, desligue antes. Você também não troca a memória de um computador ligado. Ou troca, uma vez.

```text
virsh shutdown shop
virsh setvcpus shop 4 --config
virsh setmem shop 8G --config
virsh start shop
```

> [!WARNING] Quando o hospedeiro reinicia, os convidados ficam desligados até você ligar um por um. Cole um bilhete ao lado do botão.

> [!PROBLEM] O convidado não liga.
> Ele pediu mais do que o hospedeiro tem livre, e a resposta diz o que falta. Desligue outro, ou diminua este.

> [!PROBLEM] O ssh não acha a máquina.
> Ela está desligada. É difícil diferenciar uma máquina que não existe de uma que está desligada, então pergunte com virsh list --all.

> [!SEE] jsc:virtual_machines, jsc:remote_access, jsc:mirror
