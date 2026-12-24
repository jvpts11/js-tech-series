---
section: solarix_section
order: 371
---
# Zonas e domínios lógicos

Um servidor com mais força do que um trabalho pede pode fazer o trabalho de vários. Do Solarix 10 em diante, você divide ele em zonas: ambientes com nome, endereço e serviços próprios, no mesmo sistema ([](jsc:virtual_machines)). Uma zona custa menos que uma máquina virtual, porque divide o sistema com as outras: rodando, ela segura 128 MB para os próprios serviços.

1. Crie a zona: zonecfg -z web create.
2. Defina os limites, se quiser: zonecfg -z web set cpu-shares=20, e zonecfg -z web set capped-memory=2G.
3. Instale: zoneadm -z web install.
4. Inicie: zoneadm -z web boot. Deu certo quando zoneadm list -cv mostra ela rodando.

As cotas de CPU dizem que parte dos processadores ocupados a zona ganha em relação às outras. O teto de memória é o máximo que os programas dela podem segurar. Com o zoneadm você também para, reinicia e desinstala uma zona, e com o zonecfg apaga.

```command
id: jsc:command/solarix/zonecfg
```

```command
id: jsc:command/solarix/zoneadm
```

Uma zona rodando é um computador próprio na rede, com o próprio endereço. O que você inicia nela responde ali, seja um site, uma porta ou o ssh, como em qualquer máquina. O zlogin com o nome da zona abre um shell dentro dela, onde os arquivos são os dela, guardados no zonepath, até você digitar exit.

```command
id: jsc:command/solarix/zlogin
```

Se o servidor tem uma área de trabalho, o Solaris Container Manager mostra as zonas numa janela, com o que cada uma usa da cota e do teto dela.

## Domínios lógicos

Num servidor SPARC T, quem divide a máquina é o firmware, em domínios lógicos, cada um com um sistema inteiro só dele. O primeiro, o primary, é o do servidor, e fica com um oitavo das threads e 4 GB de memória. O ldm list mostra todos.

1. Crie um domínio: ldm add-domain web.
2. Dê threads e memória para ele: ldm set-vcpu 16 web, e ldm set-memory 8G web.
3. Prepare e inicie: ldm bind web, e depois ldm start web.

```command
id: jsc:command/solarix/ldm
```

## Se algo der errado

> [!PROBLEM] O zlogin diz "login permitido só em zonas em execução".
> A zona está instalada, mas não foi iniciada. Digite zoneadm -z, o nome dela e boot.

> [!PROBLEM] O zlogin diz que a zona é desconhecida.
> Não existe zona com esse nome. O zoneadm list -cv mostra todas.

> [!PROBLEM] O ldm não faz nada no seu servidor.
> Só um servidor SPARC T tem domínios lógicos. Use zonas, que funcionam em qualquer máquina com o Solarix 10 ou mais novo.

> [!SEE] jsc:virtual_machines, jsc:solarix_editions, jsc:workstation_computers
