---
section: shell_commands
order: 262
---
# Máquinas virtuais, contêineres e arrays

Estes são os comandos de um servidor Linux que faz o trabalho de vários: máquinas virtuais com o KVM, contêineres com o Harborer, clusters de máquinas com o Helmsman, discos que se espelham com o mdadm, e muitas máquinas configuradas de uma vez com o Courier. Cada assunto tem a sua página no Guia de Operações, que explica a ideia e vai passo a passo; aqui estão os comandos como você digita.

A {{table}} diz o que cada um precisa para existir no seu prompt.

Table: O que cada comando precisa

| Comando | Para que serve | De onde ele vem |
| --- | --- | --- |
| `virsh, virt-install` | Máquinas virtuais ([](jsc:virtual_machines)) | Do sistema, num computador da era Transition em diante |
| `harborer` | Contêineres ([](jsc:containers_and_helmsman)) | Do programa Harborer |
| `helmsman` | Um cluster que roda contêineres ([](jsc:containers_and_helmsman)) | Do programa Helmsman |
| `mdadm` | Arrays RAID 1 ([](jsc:md_raid)) | Do sistema |
| `courier-play` | A mesma configuração em muitas máquinas ([](jsc:courier_and_beacon)) | Do programa Courier |

Um programa você instala pelo disco dele, ou pelo nome, a partir do Mirror ([](jsc:software_commands)).

## Máquinas virtuais

O virsh lista os convidados do KVM e inicia, para e remove um deles; o virt-install cria um convidado com os núcleos e a memória que você disser.

```command
id: jsc:command/linux/virsh
```

```command
id: jsc:command/linux/virt-install
```

## Contêineres e clusters

O harborer roda contêineres a partir de imagens e lista todos; o helmsman junta máquinas num cluster e mantém os deployments rodando nele.

```command
id: jsc:command/linux/harborer
```

```command
id: jsc:command/linux/helmsman
```

## Discos espelhados, e muitas máquinas

O mdadm cria arrays RAID 1 de dois discos, coloca um disco no lugar de outro que falhou e desfaz um array; o courier-play roda um playbook nas máquinas de um inventário.

```command
id: jsc:command/linux/mdadm
```

```command
id: jsc:command/linux/courier-play
```

## Se algo der errado

> [!PROBLEM] O shell não encontra o virsh.
> O KVM pede Linux num computador da era Transition ou mais novo. O PK-UX e o Solarix têm os hipervisores deles ([](jsc:virtual_machines)).

> [!PROBLEM] O shell não encontra o harborer, o helmsman ou o courier-play.
> O programa não está instalado neste computador. Instale ele primeiro ([](jsc:software_commands)).

> [!SEE] jsc:virtual_machines, jsc:containers_and_helmsman, jsc:md_raid, jsc:courier_and_beacon
