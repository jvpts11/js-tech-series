---
section: racks
order: 63
icon: jsc:pakard_ns16200
covers: [jsc:pakard_ns16200, jsc:pakard_ns16200_case]
---
# Neverstop: o Pakard NS16200

O Pakard NS16200 é um servidor de rack de 2U, da era Transition, feito para nunca parar. Você coloca dois no mesmo rack e eles trabalham como um só: todo processo roda nos dois ao mesmo tempo, então, se um cair, o outro continua e você não perde nada. Ele só aceita a placa-mãe zx2 da Pakard, com dois processadores, duas placas de expansão e dois discos, e roda o NonStop OS J06.14, que não roda em nenhuma outra máquina.

> [!DEFINE] NonStop OS J06.14
> O sistema da Pakard para o NS16200, que roda cada processo duas vezes: no servidor e no parceiro dele.

## Montando um par

1. Faça dois NS16200 na bancada da Transition, primeiro o gabinete e depois o servidor a partir dele ([](jsc:electronics_workbench)), e coloque as peças em cada um, como em qualquer servidor de rack ([](jsc:server_racks)): a Placa Pakard zx2, um Integra Itanic 2 da Transition, como o 9050, memória DDR2 e uma fonte. A zx2 não mostra imagem no monitor sozinha, então coloque uma placa de vídeo também. Use uma PCI, como a Atrion Rave Pro: os slots PCI Express dela são estreitos demais para as placas grandes. E se a placa-mãe saiu de uma Bancada de Eletrônica, ela ainda precisa do firmware ([](jsc:computer_making_machines)).
2. Coloque os dois no mesmo rack, com um disco numa baia de cada. Eles ocupam quatro das oito unidades. O par são os dois primeiros NS16200 de cima para baixo, e com um KVM Switch o seu monitor escolhe entre eles ([](jsc:kvm_switch)).
3. Instale o NonStop OS J06.14 em cada um, pelo DVD dele, como o sistema de qualquer servidor ([](jsc:installing)).
4. Ligue os dois. Na tela do rack, o cartão de cada um mostra NEVERSTOP, com o parceiro dele, e PAR, que diz "em sincronia". A lâmpada PAR, embaixo do botão de energia, fica verde.

```recipes
type: jsc:transition_electronics
making: jsc:pakard_ns16200_case
```

```recipes
type: jsc:transition_electronics
making: jsc:pakard_ns16200
```

## Instalando o NonStop OS

O instalador se chama SYSTEM GENERATION. É uma tela verde que se usa só com o teclado, e as teclas ficam escritas no pé dela.

1. Escolha com [[Up]] e [[Down]] o volume que vai virar o `$SYSTEM` e aperte [[F1]]. Se o disco tem alguma coisa, a tela avisa, e um segundo [[F1]] apaga.
2. Digite o nome do nó e aperte [[F1]].
3. Espere os cinco passos. Cada um aparece para a CPU 0 e a CPU 1, os dois processadores do servidor, e a caixa embaixo mostra as duas metades do volume espelhado enchendo. Dá para sair do monitor enquanto isso.
4. Aperte [[F1]] para carregar o sistema.

O [[F3]] sai do instalador, enquanto a cópia não começou.

```drawing jsc:installer 97 A geração do sistema, com as duas metades do volume pela metade.
{"system":"jsc:nonstop_os","page":"copy","at":52}
```

## Quando um deles cai

No NonStop OS, cada processo tem o primário num servidor e o backup no parceiro, e enquanto trabalha o primário vai mandando checkpoints para o backup. Então, quando um servidor do par cai, desligado ou com defeito, cada backup do outro continua de onde o primário parou, e nenhuma transação se perde.

O log de eventos da rede registra o failover. O cartão do servidor que sobrou diz "rodando sozinho", ÚLTIMO FAILOVER guarda o dia e a hora, e a lâmpada PAR fica âmbar. Ligue o outro de novo, e os dois voltam a rodar em sincronia.

## No prompt do TACL

O NonStop OS fala TACL, e o prompt dele é `TACL>`. Ali, o status lista os processos, cada um com o backup dele, e `status pair` diz como o par está, sem você precisar da tela do rack.

```command
id: jsc:command/nonstop/status
```

```command
id: jsc:command/nonstop/peek
```

O mesmo prompt tem o fetch, que toma o terminal inteiro e gira o logo do sistema em três dimensões, sombreado com caracteres, ao lado de um resumo da máquina. Qualquer tecla devolve o terminal.

```command
id: jsc:command/nonstop/fetch
```

## Se algo der errado

> [!PROBLEM] O cartão diz "sem parceiro".
> Só tem um NS16200 no rack. Coloque o segundo no mesmo rack.

> [!PROBLEM] O cartão diz "rodando sozinho" com os dois no rack.
> O outro está desligado, ou o sistema dele ainda não subiu. Ligue a baia dele e espere o NonStop OS iniciar.

> [!PROBLEM] O NonStop OS não instala num servidor.
> Ele só roda no Pakard NS16200, e o NS16200 não roda mais nada.

> [!PROBLEM] O NS16200 recusa uma placa-mãe.
> Ele só aceita a zx2 da Pakard.

> [!SEE] jsc:server_types, jsc:server_racks, jsc:failover
