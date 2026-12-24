---
section: wrk_iron_parts
order: 755
---
# Servidores que se desmontam

O Linux divide uma máquina porque alguém achou que ia ser útil. Os fabricantes grandes dividem as deles porque alguém estava pagando. Neste mundo existem dois, cada um no próprio hardware.

Table: Dois servidores, dois jeitos de dividir

| | Integrity VM | Logical Domains |
| --- | --- | --- |
| Roda em | PK-UX, em um servidor Itanic | Solarix, em um servidor SPARC T |
| O hospedeiro guarda | 1 núcleo e 1,5 GB | Um oitavo das threads, e 4 GB |
| Um convidado paga | 8% dos processadores dele | Uns 2% |
| Criar um | `hpvmcreate -P shop -c 1 -r 2G` | `ldm add-domain shop` |
| Dar o tamanho | `hpvmmodify -P shop -c 2 -r 4G` | `ldm set-vcpu 16 shop`, depois `ldm set-memory 8G shop` |
| Ligar | `hpvmstart -P shop` | `ldm bind shop`, depois `ldm start shop` |
| Listar | `hpvmstatus` | `ldm list` |

O Integrity VM é um programa, então cobra 8% de cada convidado pelo trabalho. No SPARC T quem divide é o firmware, muito antes de o sistema acordar, e o convidado só paga uns 2%. Essa diferença é a conversa inteira do vendedor, e você acabou de ouvir de graça.

`hpvmconsole -P shop` abre uma janela com a tela de um convidado do PK-UX, do firmware até o login. É uma máquina fingindo que é uma máquina, e tão dedicada que até faz você esperar ela ligar.

> [!PROBLEM] A resposta é "Esta máquina não pode rodar máquinas virtuais."
> Cada hipervisor só conhece o hardware do próprio fabricante. Se o seu servidor não é nenhum dos dois, use o Linux.

> [!SEE] jsc:virtual_machines, jsc:solarix_zones, jsc:pk_ux_editions
