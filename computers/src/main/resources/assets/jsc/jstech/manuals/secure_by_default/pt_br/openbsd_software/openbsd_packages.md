---
section: openbsd_programs
order: 409
---
# Pacotes com o pkg_add

O gerenciador de pacotes do OpenBSD são três comandos. O pkg_add busca um pacote no Mirror da rede e o instala, o pkg_info lista o que está instalado, e o pkg_delete tira um pacote. O pkg_add também instala um programa do seu CD, quando você põe o CD num drive ligado ao computador.

Table: As três ferramentas

| Comando | O que faz |
| --- | --- |
| `pkg_add <pacote>` | Instala um pacote do Mirror. |
| `pkg_add -u` | Traz todo pacote instalado para a versão do Mirror. |
| `pkg_add -un` | Lista o que o pkg_add -u traria, cada pacote com as suas duas versões, e não instala nada. |
| `pkg_info` | Lista os pacotes instalados. |
| `pkg_info -Q <termo>` | Busca no Mirror. |
| `pkg_delete <pacote>` | Tira um pacote. |

1. Digite pkg_info -Q e uma palavra, como pkg_info -Q screen, para achar o nome de um pacote.
2. Digite pkg_add e o nome, como pkg_add screenfetch.
3. Digite o nome do programa para rodá-lo.

Um pacote que traz um daemon o instala desligado ([](jsc:openbsd_daemons)).

```command
id: jsc:command/openbsd/pkg_add
```

```command
id: jsc:command/openbsd/pkg_info
```

```command
id: jsc:command/openbsd/pkg_delete
```

> [!SEE] jsc:openbsd_ports, jsc:mirror
