---
section: wrk_excuse_parts
order: 751
---
# Quatro jeitos de separar dois programas

Você tem um servidor bom e duas coisas para ele fazer. Só que as duas querem a mesma porta, ou cada uma quer um sistema, ou uma delas come a memória em que a outra estava sentada. Dá para comprar outro servidor. Todo mundo que vende servidor concorda com esse plano.

Ou dá para dividir o que você já tem. São três jeitos, cada um mais barato e mais fininho que o anterior.

> [!DEFINE] Hospedeiro
> A máquina que carrega as outras. Ela guarda um pedaço para ela mesma, como todo dono de casa.

> [!DEFINE] Convidado
> Uma máquina virtual: um sistema inteiro rodando dentro do hospedeiro, com os processadores e a memória que ele deu.

> [!DEFINE] Contêiner
> Um programa em uma caixa com tudo de que ele precisa. A caixa tem parede, mas não tem chão: ela fica em cima do sistema do próprio hospedeiro.

Table: Quanto custa cada jeito

| Jeito | O que cada um tem só dele | O que você paga |
| --- | --- | --- |
| Outro servidor | Tudo | Um servidor, a energia dele e o lugar no rack |
| Uma máquina virtual | Sistema, nome, endereço e arquivos | A memória dela, e de 2% a 8% dos processadores |
| Uma zona, no Solarix | Nome, endereço, arquivos e serviços | 128 MB, porque ela divide o sistema |
| Um contêiner | O programa e os limites dele | O que o programa usar |

De cima para baixo, vai do mais seguro ao mais barato. Se você quer sistemas diferentes, precisa de máquinas virtuais. Se são dois sites teimando com a porta 80, cada um precisa do próprio endereço, então máquinas virtuais ou zonas. E se são dez cópias da mesma coisa, contêineres.

> [!NOTE] Nada disso deixa o servidor maior. Um servidor cortado em oito dá oito oitavos, menos as migalhas.

> [!PROBLEM] Você dividiu o servidor, e tudo ficou mais lento.
> Ele já estava fazendo tudo o que podia. Dê menos trabalho para cada parte, ou arrume o dinheiro do segundo servidor.

> [!SEE] jsc:virtual_machines, jsc:containers_and_helmsman, jsc:server_racks
