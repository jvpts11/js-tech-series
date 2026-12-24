---
section: openbsd_programs
order: 409
---
# Pacotes com o pkg_add

O gerenciador de pacotes do OpenBSD são três comandos. O pkg_add busca um pacote no Mirror da rede e instala, o pkg_info lista o que está instalado, e o pkg_delete remove um pacote. O pkg_add também instala um programa a partir do CD dele, se você colocar o CD numa unidade ligada ao computador.

Table: As três ferramentas

| Comando | O que ele faz |
| --- | --- |
| `pkg_add <pacote>` | Instala um pacote do Mirror. |
| `pkg_add -u` | Atualiza todos os pacotes instalados para a versão do Mirror. |
| `pkg_add -un` | Lista o que o pkg_add -u atualizaria, cada pacote com as duas versões, e não instala nada. |
| `pkg_info` | Lista os pacotes instalados. |
| `pkg_info -Q <termo>` | Procura no Mirror. |
| `pkg_delete <pacote>` | Remove um pacote. |

1. Digite pkg_info -Q e uma palavra, como pkg_info -Q screen, para achar o nome de um pacote.
2. Digite pkg_add e o nome, como pkg_add screenfetch.
3. Digite o nome do programa para rodar ele.

Se o pacote traz um daemon, ele vem desligado ([](jsc:openbsd_daemons)).

```command
id: jsc:command/openbsd/pkg_add
```

```command
id: jsc:command/openbsd/pkg_info
```

```command
id: jsc:command/openbsd/pkg_delete
```

## Se algo der errado

> [!PROBLEM] O pkg_add não acha o pacote.
> O Mirror não tem ele, ou o nome é outro. Procure com pkg_info -Q e um pedaço do nome. Se não estiver lá, coloque o CD do programa numa unidade ligada ao computador, ou leve ele para o Mirror ([](jsc:mirror)).

> [!PROBLEM] O serviço que eu instalei não está rodando.
> Ele veio desligado. Digite rcctl enable e o nome dele, e depois rcctl start e o nome dele.

> [!SEE] jsc:openbsd_ports, jsc:mirror
