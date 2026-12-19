---
section: clusters
order: 67
icon: jsc:server_rack
---
# Máquinas virtuais e zonas

Um hipervisor divide um servidor em máquinas virtuais, cada uma com um sistema próprio. Cada família traz o seu: o Integrity VM no PK-UX, num servidor Itanic; o Logical Domains no Solarix, num servidor SPARC T; e o KVM no Linux, a partir da era Transition.

Um convidado recebe os seus processadores e a sua memória enquanto roda, e mais ninguém os tem. O hospedeiro guarda uma parte para si: o Integrity VM guarda um núcleo e 1,5 GB, o Logical Domains um oitavo das threads e 4 GB, o KVM um núcleo e 1 GB. Um convidado também paga uma parte dos seus processadores para rodar: 8 por cento no Integrity VM, 6 no KVM, quase nada no Logical Domains, cujo firmware faz a divisão. Um convidado que você inicia e que pede mais do que está livre não inicia, e diz o que lhe falta.

> [!DEFINE] Convidado
> Uma máquina virtual: um sistema rodando dentro de um servidor, nos processadores e na memória que o servidor lhe dá.

No prompt, o PK-UX tem `hpvmstatus`, `hpvmcreate`, `hpvmstart`, `hpvmstop`, `hpvmmodify`, `hpvmremove` e `hpvmconsole`; o Solarix tem `ldm`; o Linux tem `virsh` e `virt-install`.

> [!DEFINE] Integrity VM Manager
> A janela do PK-UX com os seus convidados, com os processadores de cada um na última hora, onde você os cria, inicia e para.

> [!DEFINE] Virtual Machine Console
> A janela que mostra a própria tela de um convidado: o seu firmware enquanto inicia, e depois o seu login.

Os convidados param quando o seu servidor inicia de novo. Eles vivem dentro dele: não são máquinas da rede.

## Zonas

A partir do Solarix 10, um servidor guarda zonas: ambientes com nome e serviços próprios, no mesmo sistema. `zonecfg -z <zona> create` cria uma, `zoneadm -z <zona> install` e `boot` a iniciam. As cotas de CPU de uma zona dizem que parte dos processadores ocupados ela recebe ao lado das outras; o seu teto de memória é o máximo que os seus programas podem ocupar. Uma zona em execução ocupa 128 MB para os seus próprios serviços.

Todo convidado em execução, uma zona ou uma máquina virtual, é um computador próprio na rede: tem o seu próprio endereço, e os programas e serviços que você inicia nele respondem ali, um site, uma porta ou ssh, como os de uma máquina. zlogin e o nome de uma zona dão a você um shell dentro da zona ([](jsc:solarix_zones)).

> [!DEFINE] Solaris Container Manager
> O console web do Solarix para as suas zonas: o seu uso diante das suas cotas e tetos, e os seus alarmes.

## Se algo der errado

> [!PROBLEM] Um convidado não inicia.
> O servidor tem poucos núcleos livres ou pouca memória livre: pare outro convidado, ou dê menos a este.

> [!PROBLEM] Os comandos do hipervisor não são encontrados.
> Cada um roda na sua família e hardware: o Integrity VM no PK-UX, o Logical Domains no Solarix num SPARC T, o KVM no Linux a partir da era Transition.

> [!SEE] jsc:containers_and_helmsman, jsc:datacenters
