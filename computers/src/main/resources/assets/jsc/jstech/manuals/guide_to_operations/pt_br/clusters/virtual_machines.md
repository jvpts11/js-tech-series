---
section: clusters
order: 67
icon: jsc:server_rack
---
# Máquinas virtuais e zonas

Um hipervisor divide um servidor em máquinas virtuais, cada uma com o próprio sistema, e cada uma um computador da sua rede. Assim um servidor forte faz o trabalho de vários, com os sites, serviços e programas separados. Você não gasta mais hardware, mas também não ganha: o que um convidado tem, mais ninguém tem.

> [!DEFINE] Convidado
> Uma máquina virtual: um sistema rodando dentro de um servidor, com os processadores e a memória que o servidor dá a ele.

Cada família de sistemas já vem com o seu hipervisor, sem nada para instalar ({{table}}). Um computador comum roda convidados do mesmo jeito que um servidor de rack.

Table: Os hipervisores

| Hipervisor | Onde roda | O que o hospedeiro guarda para ele | O que um convidado paga para rodar |
| --- | --- | --- | --- |
| Integrity VM | PK-UX, num servidor Itanic | 1 núcleo e 1,5 GB | 8% dos processadores dele |
| Logical Domains | Solarix, num servidor SPARC T | um oitavo das threads e 4 GB | uns 2%: quem divide é o firmware |
| KVM | Linux, da era Transition em diante | 1 núcleo e 1 GB | 6% dos processadores dele |

Então um servidor de 4 núcleos e 8 GB tem 3 núcleos e 7 GB para os convidados do KVM, menos o que os programas dele estiverem usando.

## Como fazer um convidado

1. No prompt do servidor, crie o convidado com os processadores e a memória dele ({{table}}). Se você não der números, ele recebe 1 núcleo e 2 GB, e, se não disser qual sistema, ele roda o mesmo do servidor, ou o Debian no Linux. Não precisa de disco nenhum.
2. Inicie ele. É nessa hora que ele recebe os processadores e a memória, e devolve tudo quando para.
3. Veja se ele está rodando, com o comando que lista os convidados.
4. Acesse ele pelo nome, de qualquer computador da rede, com ssh ([](jsc:remote_access)). Aí é só instalar programas e serviços nele, como em qualquer computador.

Table: Os comandos de cada hipervisor

| Para | PK-UX | Solarix | Linux |
| --- | --- | --- | --- |
| Criar um | `hpvmcreate -P web -c 1 -r 2G` | `ldm add-domain web` | `virt-install --name web --vcpus 1 --memory 1024 --os-variant debian` |
| Iniciar | `hpvmstart -P web` | `ldm start web` | `virsh start web` |
| Listar todos | `hpvmstatus` | `ldm list` | `virsh list --all` |
| Parar | `hpvmstop -P web` | `ldm stop web` | `virsh shutdown web` |
| Mudar o tamanho, com ele parado | `hpvmmodify -P web -c 2 -r 4G` | `ldm set-vcpu 2 web` e `ldm set-memory 4G web` | `virsh setvcpus web 2 --config` e `virsh setmem web 4G --config` |
| Apagar, com ele parado | `hpvmremove -P web` | `ldm remove-domain web` | `virsh undefine web` |
| Ver a tela dele | `hpvmconsole -P web` | nenhum | `virsh console web` |

Um servidor guarda no máximo 16 convidados. Se você inicia um que pede mais do que está livre, ele não inicia, e diz o que falta. Eles param quando o servidor reinicia, então inicie de novo quando ele voltar.

> [!DEFINE] Integrity VM Manager
> A janela do PK-UX com os convidados dele e os processadores de cada um na última hora, onde você cria, inicia e para cada um.

> [!DEFINE] Console da Máquina Virtual
> A janela que mostra a tela de um convidado: o firmware enquanto ele inicia e, depois, o login.

## Na rede

Todo convidado que está rodando, seja máquina virtual ou zona, é um computador próprio na rede. Ele tem o próprio endereço, o próprio hostname e os próprios arquivos, que ficam numa pasta do disco do servidor. Os programas e serviços que você inicia nele respondem ali, seja um site, uma porta ou o ssh, como os de qualquer máquina, então dois convidados podem ter dois sites na mesma porta. Quando ele para, some da rede até você iniciar de novo.

## Zonas

Do Solarix 10 em diante, um servidor também pode ter zonas: ambientes com nome e serviços próprios, no mesmo sistema. Elas custam menos que uma máquina virtual, justamente porque dividem o sistema, e uma zona rodando ocupa só 128 MB para os serviços dela.

1. Crie a zona: `zonecfg -z web create`.
2. Se quiser limites, defina: `zonecfg -z web set cpu-shares=20` e `zonecfg -z web set capped-memory=2G`.
3. Instale: `zoneadm -z web install`.
4. Inicie: `zoneadm -z web boot`. Com `zoneadm list -cv` você vê ela rodando.
5. Entre nela: `zlogin web` abre um shell lá dentro, até você digitar exit ([](jsc:solarix_zones)).

As cotas de CPU de uma zona dizem que parte dos processadores ela recebe quando eles estão ocupados com as outras, e o limite de memória é o máximo que os programas dela podem usar.

> [!DEFINE] Solaris Container Manager
> O console web do Solarix para as zonas: quanto cada uma usa das cotas e do limite dela, e os alarmes.

## Se algo der errado

> [!PROBLEM] Um convidado não inicia.
> O servidor tem poucos núcleos ou pouca memória livre. Pare outro convidado, ou dê menos a este.

> [!PROBLEM] Os comandos do hipervisor não são encontrados, ou a resposta é "Esta máquina não pode rodar máquinas virtuais."
> Cada um só roda na família e no hardware dele: o Integrity VM no PK-UX, o Logical Domains no Solarix com um SPARC T, e o KVM no Linux, da Transition em diante.

> [!PROBLEM] Um convidado sumiu da rede.
> O servidor dele reiniciou, e os convidados pararam junto. Inicie ele de novo.

> [!SEE] jsc:containers_and_helmsman, jsc:datacenters, jsc:remote_access
