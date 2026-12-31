---
section: freebsd_software
order: 336
---
# pkg, verbo por verbo

O pkg é o gerenciador de pacotes do FreeBSD: é com ele que você instala, remove e atualiza programas pelo nome. Um pacote é um programa que já vem compilado, pronto para instalar, então você não precisa compilar nada. Os pacotes vêm do Mirror da rede. Digite pkg, um verbo e o nome do programa.

Para isso, a rede precisa de um Mirror com os pacotes do FreeBSD: coloque o CD do FreeBSD na unidade do computador do Mirror e digite lá mirror upload freebsd ([](jsc:mirror)). Esse computador pode até ser um FreeBSD.

> [!DEFINE] Pacote da comunidade
> Um pacote que outro jogador publicou no Mirror.

> [!DEFINE] Desatualizado
> Um pacote instalado que não está na mesma versão que o Mirror tem agora.

Table: Os verbos do pkg

| Comando | O que faz |
| --- | --- |
| `pkg install <pacote>` | Baixa o pacote do Mirror e instala. |
| `pkg delete <pacote>` | Remove um pacote instalado. |
| `pkg search [termo]` | Lista os pacotes que têm o termo, um por linha. |
| `pkg info` | Lista todos os pacotes instalados, com a descrição. |
| `pkg update` | Atualiza a lista de pacotes do Mirror, sem mexer em nada que está instalado. |
| `pkg upgrade` | Instala as versões novas dos pacotes que você tem. |
| `pkg version -vRL=` | Lista os pacotes que precisam de atualização, cada um com a versão que o Mirror tem. |

Três palavras mais curtas também funcionam: add é o mesmo que install, remove é delete, e query é info.

No pkg search, [instalado] marca os que você já tem, e [comunidade] os que outro jogador publicou. O pkg upgrade troca cada pacote desatualizado pela versão nova.

```command
id: jsc:command/freebsd/pkg
```

## Instalando um pacote

1. Digite pkg install e o nome do pacote.
2. Leia as linhas que dizem quais pacotes entram e o tamanho do download.
3. Espere o pacote ser configurado. Dá para acompanhar o progresso.

Deu certo quando o nome do programa abre ele no prompt, ou quando ele aparece no menu da área de trabalho.

```listing
{"lines": ["Updating Mirror repository catalogue...", "Mirror repository is up to date.", "The following 1 package(s) will be affected (of 0 checked):", "New packages to be INSTALLED:", "        <name>: <version>", "Number of packages to be installed: 1", "<n> MiB to be downloaded.", "[1/1] Fetching <name>-<version>.pkg from mirror://network"], "name": "pkg install"}
```

Com o jogo em português, essas mesmas linhas aparecem traduzidas. Ao remover, ele lista os pacotes que vão sair e diz quanto espaço libera, como em "A operação liberará <n> MiB."

## As mensagens do pkg

Table: As mensagens do pkg

| Mensagem | O que significa |
| --- | --- |
| `pkg: não foi possível resolver mirror://` | O computador não está numa rede com um Mirror. |
| `pkg: não foi possível localizar o pacote <nome>` | O nome está errado, ou o Mirror ainda não tem esse pacote. |
| `<nome>: não há espaço livre no disco: 0 MB de 8 MB` | O primeiro número é o que o disco tem livre, e o segundo é o que o pacote precisa. |
| `<nome>: o processador é lento demais: 40 MHz de 300 MHz` | O primeiro número é a velocidade do processador, e o segundo é a que o pacote precisa. |
| `<nome>: falta memória de vídeo: 0 MB de 64 MB` | O primeiro número é a memória das placas de vídeo, e o segundo é a que o pacote precisa. |
| `pkg: <nome> não está instalado.` | Você tentou remover um pacote que não tem. |
| `pkg: <nome> vem com todo sistema.` | O programa já está aí, então não tem o que instalar. |
| `pkg: <nome> já está instalado.` | O pacote já está no computador. |
| `pkg: <nome> precisa de hardware <era> ou posterior` | O computador é de uma era mais antiga que a do pacote. |
| `pkg: <nome> só instala no Mainframe` | O pacote só roda naquele tipo de computador: o Mainframe, um servidor em um rack, um Computador de Gerenciamento de Cluster ou um Computador Pessoal. |
| `pkg: este computador não pode armazenar programas instalados` | O computador não tem disco para guardar programas. |
| `nenhum pacote instalado` | O pkg info não tem nada para listar. |
| `nenhum pacote corresponde a '<termo>'` | O pkg search não achou nenhum pacote com essa palavra. |

## Se algo der errado

> [!PROBLEM] O pkg diz que não foi possível resolver mirror://.
> Coloque o computador numa rede com um Mirror.

> [!PROBLEM] O pkg diz que não foi possível localizar o pacote.
> Digite pkg search e uma palavra para achar o nome certo. Se ele não aparecer, o Mirror não tem: leve para lá o disco em que o programa vem.

> [!PROBLEM] O pkg diz que não há espaço no disco, que o processador é lento demais ou que falta memória de vídeo.
> A mensagem mostra o que o computador tem e o que o pacote precisa. Libere espaço no disco, ou coloque um processador mais rápido ou uma placa de vídeo com mais memória.

> [!PROBLEM] Você quer remover um pacote, e o pkg diz que ele não está instalado.
> Digite pkg info para ver o nome exato.

> [!PROBLEM] O pkg diz que o programa vem com todo sistema.
> Você não precisa fazer nada, porque ele já está no computador.

> [!SEE] jsc:programs, jsc:software_commands, jsc:ports_tree
