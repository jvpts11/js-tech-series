---
section: pk_ux_section
order: 381
---
# Depósitos, pacotes e clusters no PK-UX

Com o PK-UX rodando, o prompt dele faz quatro trabalhos para você: instala o PK-UX em outras máquinas, coloca programas, mostra o quanto a máquina está ocupada e mantém os serviços de um cluster no ar. Cada um também tem uma janela, nos Aplicativos do CDE.

## Instalando pela rede com o Ignis-UX

O Ignis-UX instala o PK-UX desta máquina em outras máquinas Itanic, sem ninguém no teclado delas.

1. Digite make_depots. Esta máquina vira um servidor de instalação.
2. Digite add_new_client e o nome da máquina que vai ser instalada: o que você deu na janela dela, ou o hostname, se ela já tiver um sistema.
3. Inicie essa máquina pela rede, no firmware dela ([](jsc:network_boot)). Ela acha o servidor e se instala sozinha.

O remove_client tira uma máquina da lista.

> [!WARNING] A instalação vai para o disco da máquina sem perguntar nada, então só coloque na lista as que você quer mesmo instalar.

```command
id: jsc:command/pk_ux/make_depots
```

```command
id: jsc:command/pk_ux/add_new_client
```

```command
id: jsc:command/pk_ux/remove_client
```

## Colocando programas

Os programas vêm como pacotes do Software Distributor, que o PK-UX chama de bundles. O swinstall instala um a partir do Mirror da rede, que ele chama de depósito, o swremove remove, e o swlist lista o que está instalado. O Mirror precisa ter os pacotes do PK-UX: envie o disco dele para o Mirror, no repositório pkux ([](jsc:mirror)).

```command
id: jsc:command/pk_ux/swinstall
```

```command
id: jsc:command/pk_ux/swremove
```

```command
id: jsc:command/pk_ux/swlist
```

## Vendo o quanto a máquina está ocupada

O glance mostra o uso dos processadores, do disco e da memória, e depois cada processo. O GlancePlus mostra a mesma coisa em gráficos.

```command
id: jsc:command/pk_ux/glance
```

## Conhecendo a máquina

Seis comandos contam do que uma máquina com PK-UX é feita, e nenhum deles muda nada. O machinfo mostra os processadores, a memória, a placa e o sistema. O ioscan lista cada dispositivo com o driver dele, e ioscan -C disk lista só os discos. O bdf diz o quanto cada sistema de arquivos está cheio, em kilobytes; o df diz a mesma coisa em unidades maiores.

```command
id: jsc:command/pk_ux/machinfo
```

```command
id: jsc:command/pk_ux/ioscan
```

```command
id: jsc:command/pk_ux/bdf
```

O parstatus mostra em quantas partições físicas a máquina está dividida, que é uma só quando ela tem uma placa. O kctune lista os limites do kernel, como quantos processos e arquivos abertos pode haver, e eles crescem com a memória. O setboot diz de qual disco a máquina inicia, e qual ela tenta quando esse falha. Quem escolhe os dois é você, na configuração do firmware ([](jsc:firmware)).

```command
id: jsc:command/pk_ux/parstatus
```

```command
id: jsc:command/pk_ux/kctune
```

```command
id: jsc:command/pk_ux/setboot
```

## Mantendo os serviços de um cluster no ar

O Serviceward cuida dos pacotes de um cluster: quando o servidor que roda um deles cai, o próximo assume ([](jsc:courier_and_beacon)). Aqui, um pacote é um serviço, como o Serviço de Backup, instalado em dois servidores ou mais.

1. Digite cmapplyconf, o nome do cluster e os hostnames dos nós, na ordem que você quer, como em cmapplyconf web pk-1 pk-2.
2. Digite cmmakepkg e o nome completo do serviço, como em cmmakepkg backup_service.
3. Digite cmviewcl. Deu certo quando o pacote aparece up, running, com o nó em que está.

O cmdeleteconf desfaz o cluster, e os serviços continuam instalados.

```command
id: jsc:command/pk_ux/cmapplyconf
```

```command
id: jsc:command/pk_ux/cmmakepkg
```

```command
id: jsc:command/pk_ux/cmviewcl
```

```command
id: jsc:command/pk_ux/cmdeleteconf
```

## Se algo der errado

> [!PROBLEM] A máquina que você quer instalar fica esperando, e nenhum servidor responde.
> O nome dela não está na lista do servidor, ou as duas não estão na mesma rede. Digite add_new_client e o hostname dela no servidor.

> [!PROBLEM] O cmviewcl diz "nenhum cluster neste nó; cmapplyconf cria um."
> Crie o cluster antes, com o cmapplyconf.

> [!PROBLEM] O cmviewcl mostra um pacote como down.
> Nenhum nó que responde tem esse serviço instalado, ou o nome foi digitado errado: escreva ele inteiro, em letras minúsculas e com sublinhado.

> [!SEE] jsc:pk_ux_editions, jsc:courier_and_beacon, jsc:network_boot
