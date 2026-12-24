---
section: pk_ux_section
order: 380
---
# As edições do PK-UX e o Integrity VM

O PK-UX é o Unix da Pakard, para servidores que não podem parar. Ele só roda num processador Itanic, então você precisa de uma máquina da Pakard, ou de um servidor com esse processador ([](jsc:workstation_computers), [](jsc:processors)). Ele abre no CDE, com as cores da Pakard ([](jsc:cde)).

São três edições ({{table}}). Pegue a mais nova que a era do seu computador aceitar.

```table
{"caption": "As edições do PK-UX", "heads": ["Edição", "A partir da era", "Disco que ocupa", "Memória enquanto roda"], "rows": [[{"words": "PK-UX 11i v1.5"}, {"words": "Legacy"}, {"amount": 4096, "unit": "MB"}, {"amount": 256, "unit": "MB"}], [{"words": "PK-UX 11i v2"}, {"words": "Legacy"}, {"amount": 6144, "unit": "MB"}, {"amount": 384, "unit": "MB"}], [{"words": "PK-UX 11i v3"}, {"words": "Transition"}, {"amount": 10240, "unit": "MB"}, {"amount": 1024, "unit": "MB"}]]}
```

> [!DEFINE] PK-UX 11i v1.5
> O primeiro PK-UX para o Itanic, da era Legacy.

> [!DEFINE] PK-UX 11i v2
> O segundo PK-UX da era Legacy.

> [!DEFINE] PK-UX 11i v3
> O PK-UX da era Transition.

## Como instalar

Você instala pelo disco dele, que consegue como o de qualquer outro sistema ([](jsc:installing)), ou pela rede, a partir de um servidor Ignis-UX ([](jsc:pk_ux_admin)). O instalador pergunta tudo numa página só.

1. Inicie o computador pelo disco.
2. Escolha em qual disco instalar com CIMA e BAIXO. Se já tem outro sistema nele, aperte 1 para apagar, ou 2 para instalar ao lado.
3. Digite o nome do computador e aperte [[Enter]].
4. Espere a cópia, tire o disco de instalação e aperte [[Enter]] para reiniciar.

Deu certo quando o CDE abre. O System Administration Manager, nos Aplicativos dele, leva você a cada configuração, área por área.

## Integrity VM

O Integrity VM divide um servidor Itanic em máquinas virtuais, e cada uma é um computador próprio na rede ([](jsc:virtual_machines)). Ele já vem com o PK-UX. O servidor guarda 1 núcleo e 1,5 GB de memória para si, e cada convidado paga 8% dos processadores dele para rodar.

1. Crie um convidado: hpvmcreate -P web -c 1 -r 2G faz um chamado web, com 1 núcleo e 2 GB.
2. Inicie: hpvmstart -P web.
3. Digite hpvmstatus. Deu certo quando ele aparece rodando.

O hpvmconsole abre a tela do convidado, o hpvmstop para ele, o hpvmmodify muda os núcleos ou a memória com ele parado, e o hpvmremove apaga. O Integrity VM Manager faz o mesmo numa janela.

```command
id: jsc:command/pk_ux/hpvmstatus
```

```command
id: jsc:command/pk_ux/hpvmcreate
```

```command
id: jsc:command/pk_ux/hpvmstart
```

```command
id: jsc:command/pk_ux/hpvmstop
```

```command
id: jsc:command/pk_ux/hpvmmodify
```

```command
id: jsc:command/pk_ux/hpvmremove
```

```command
id: jsc:command/pk_ux/hpvmconsole
```

## Se algo der errado

> [!PROBLEM] O instalador diz que o PK-UX precisa de outro hardware.
> O processador não é um Itanic, ou o computador é mais antigo que a edição. Ele não roda em nenhum outro processador.

> [!PROBLEM] Um convidado não inicia.
> Ele pede mais núcleos ou memória do que o servidor tem livre. Pare outro convidado, ou dê menos para este com o hpvmmodify.

> [!SEE] jsc:pk_ux_admin, jsc:virtual_machines, jsc:the_systems
