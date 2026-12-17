---
section: shell_commands
order: 262
---
# Máquinas virtuais, contêineres e arrays

Um servidor Linux a partir da era Transition roda máquinas virtuais com o KVM, contêineres com o Harborer e clusters com o Helmsman, e espelha os seus discos com o mdadm. Cada um está descrito no Guia de Operações ([](jsc:virtual_machines), [](jsc:containers_and_helmsman), [](jsc:md_raid), [](jsc:courier_and_beacon)); aqui estão os seus comandos como você os digita.

O virsh lista os convidados do KVM e inicia, para e remove um; o virt-install cria um convidado novo com os núcleos e a memória que você lhe dá.

```command
id: jsc:command/linux/virsh
```

```command
id: jsc:command/linux/virt-install
```

O harborer roda contêineres a partir de imagens e os lista; o helmsman junta máquinas num cluster e mantém deployments rodando sobre ele.

```command
id: jsc:command/linux/harborer
```

```command
id: jsc:command/linux/helmsman
```

O mdadm cria, aumenta e para arrays RAID 1 de dois discos; o courier-play roda um playbook sobre as máquinas de um inventário.

```command
id: jsc:command/linux/mdadm
```

```command
id: jsc:command/linux/courier-play
```
