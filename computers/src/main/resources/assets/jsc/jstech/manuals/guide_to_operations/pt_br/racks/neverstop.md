---
section: racks
order: 63
icon: jsc:pakard_ns16200
covers: [jsc:pakard_ns16200, jsc:pakard_ns16200_case]
---
# Neverstop: o Pakard NS16200

O Pakard NS16200 é um servidor de rack 2U da era Transition feito para nunca parar. Dois deles no mesmo rack rodam como um só, em sincronia: todo processo roda nos dois, e quando um cai o outro segue e você não perde nada. Ele aceita só a placa zx2 da Pakard, com dois processadores, duas placas de expansão e dois drives, e roda o NonStop OS J06.14, que não roda em nenhuma outra máquina.

> [!DEFINE] NonStop OS J06.14
> O sistema da Pakard para o NS16200, que roda todo processo duas vezes, no servidor e no parceiro dele.

## Montando um par

1. Faça dois NS16200 na bancada da Transition, primeiro o gabinete e depois o servidor a partir dele ([](jsc:electronics_workbench)), e equipe cada um com a placa zx2, processadores, memória e drives, como qualquer servidor de rack ([](jsc:server_racks)).
2. Ponha os dois no mesmo rack. Os dois primeiros NS16200 a partir do topo do rack formam o par.
3. Instale o NonStop OS J06.14 em cada um, a partir da mídia dele, como o sistema de qualquer servidor ([](jsc:installing)).
4. Ligue os dois. A tela do rack mostra o cartão de cada servidor com NEVERSTOP, o parceiro com quem está em par e PAR em sincronia, e uma lâmpada PAR acende na frente de cada servidor.

```recipes
type: jsc:transition_electronics
making: jsc:pakard_ns16200_case
```

```recipes
type: jsc:transition_electronics
making: jsc:pakard_ns16200
```

## Quando um cai

Cada processo do NonStop OS tem o primário num servidor e o backup no parceiro, e o primário envia checkpoints ao backup enquanto trabalha. Quando um servidor de um par cai, desligado ou com falha, cada backup no outro assume de onde o seu primário parou: nenhuma transação é perdida. O log de eventos do rack registra o failover, o cartão diz rodando sozinho e guarda o dia do último failover, e a lâmpada PAR apaga. Ligue o servidor de novo, e os dois voltam a rodar em sincronia.

## No prompt do TACL

O NonStop OS fala TACL; o prompt dele é `TACL>`.

```command
id: jsc:command/nonstop/status
```

```command
id: jsc:command/nonstop/peek
```

O mesmo prompt tem o fetch. Ele toma o terminal inteiro e gira o logo do sistema em três dimensões, sombreado com caracteres, ao lado de um resumo da máquina. Qualquer tecla devolve o terminal.

```command
id: jsc:command/nonstop/fetch
```

## Se algo der errado

> [!PROBLEM] O cartão diz sem parceiro.
> Só um NS16200 está no rack. Ponha o segundo no mesmo rack.

> [!PROBLEM] O NonStop OS não instala num servidor.
> Ele só roda no Pakard NS16200, e o NS16200 não roda mais nada.

> [!PROBLEM] O NS16200 recusa uma placa.
> Ele aceita só a placa zx2 da Pakard.

> [!SEE] jsc:server_types, jsc:server_racks, jsc:failover
