---
section: pk_ux_section
order: 381
---
# Depósitos, pacotes e clusters no PK-UX

O Ignis-UX instala o PK-UX pela rede. O make_depots faz desta máquina um servidor de instalação, o add_new_client nomeia uma máquina a instalar, e o remove_client esquece uma.

```command
id: jsc:command/pk_ux/make_depots
```

```command
id: jsc:command/pk_ux/add_new_client
```

```command
id: jsc:command/pk_ux/remove_client
```

Você acrescenta programas como pacotes do Software Distributor: o swinstall instala um a partir do depósito da rede, o swremove o remove, e o swlist lista o que está instalado.

```command
id: jsc:command/pk_ux/swinstall
```

```command
id: jsc:command/pk_ux/swremove
```

```command
id: jsc:command/pk_ux/swlist
```

O glance mostra o quanto os processadores, o disco e a memória estão ocupados, e depois cada processo. O Serviceward mantém rodando os pacotes de um cluster ([](jsc:courier_and_beacon)): o cmapplyconf nomeia o cluster e os seus nós, o cmmakepkg acrescenta um pacote, o cmviewcl mostra como estão, e o cmdeleteconf desfaz o cluster.

```command
id: jsc:command/pk_ux/glance
```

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
