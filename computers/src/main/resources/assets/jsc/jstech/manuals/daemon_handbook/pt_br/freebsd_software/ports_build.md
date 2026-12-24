---
section: freebsd_software
order: 338
---
# Compilando ports: make, e o programa 10% mais leve

Um programa que você compila pede 10% menos do computador do que o pacote pronto. Você faz isso na pasta do port, com o comando make, que lê a receita dele. Como ele compila o código ali mesmo, no seu computador, demora um pouco.

Antes, a árvore de ports precisa estar no disco ([](jsc:ports_tree)), e a rede precisa de um Mirror, porque é dele que vem o código.

> [!DEFINE] Compilação
> Transformar o código de um programa num programa pronto para rodar, neste computador.

> [!DEFINE] Distfile
> O arquivo com o código, que a compilação baixa do Mirror.

A linha de uso do make é: uso: make [build] [install | reinstall | deinstall] [clean].

1. Digite cd e a pasta do port, como em /usr/ports/sysutils/screenfetch.
2. Digite make install clean para compilar, instalar e limpar a pasta.
3. Espere: o terminal mostra cada etapa, e no fim devolve o prompt.

Para tirar o programa do computador, digite make deinstall na mesma pasta.

```command
id: jsc:command/freebsd/make
```

A {{table}} mostra o que o make aceita.

Table: O que o make faz

| Palavra | O que faz |
| --- | --- |
| `build` | Compila o port neste computador. É o que o make faz quando você não diz nada. |
| `install` | Compila o port, se ainda não foi compilado, e instala. |
| `reinstall` | Compila e instala por cima do que já está instalado. |
| `deinstall` | Tira o port instalado do computador. Com clean, ele limpa antes. |
| `clean` | Apaga a pasta de trabalho que a compilação deixou. |

Dá para juntar várias numa linha, como em make install clean. Uma compilação leva entre 5 segundos e 30 minutos. Ela roda uma tarefa por núcleo do processador, então quanto mais rápido ele for, menos você espera.

## Por que ele sai 10% mais leve

O que você compila aqui é feito para este computador, e por isso pede 10% menos do que o pacote do mesmo programa. No fim da compilação aparece Compilado para esta máquina:, e embaixo 10% menos memória, disco e processador que o pacote.

Table: O que você economiza compilando

| O quê | Quanto |
| --- | --- |
| Velocidade de processador para rodar | 10% menos |
| Espaço em disco para instalar | 10% menos |
| Memória enquanto roda | 10% menos |
| Memória de vídeo | A mesma |

## As mensagens do make

```table
{"caption": "As mensagens do make", "heads": ["Mensagem", "O que significa"], "rows": [[{"literal": "make: nenhum alvo para compilar."}, {"words": "Você não está na pasta de um port."}], [{"literal": "make: não sei como fazer <palavra>. Parando"}, {"words": "O make não conhece essa palavra."}], [{"literal": "===>  <pacote> já está instalado"}, {"words": "O port já está no computador. A mensagem sugere make deinstall e make install, ou make reinstall."}], [{"literal": "===>  <pacote> está marcado como quebrado: <motivo>."}, {"words": "Alguma exigência impede a instalação, como a era ou o tipo do computador."}], [{"literal": "===>  <pacote> não pode ser instalado: os serviços de um Mainframe já vêm prontos; use pkg install <nome>."}, {"words": "O port é um serviço do Mainframe, então instale com o pkg."}], [{"literal": "===>  <pacote> não pode ser instalado: este computador não pode armazenar programas instalados."}, {"words": "O computador não tem disco para guardar programas."}], [{"literal": "===>  <pacote> não pode ser instalado: esta máquina não tem o processador ou o espaço livre em disco necessário."}, {"words": "O computador é fraco demais para o port, ou falta disco."}], [{"literal": "fetch: mirror://network/distfiles/<distfile>: No address record"}, {"words": "A compilação precisa do código, e nenhum Mirror responde."}]]}
```

## Se algo der errado

> [!PROBLEM] O make diz que não tem nenhum alvo para compilar.
> Entre primeiro na pasta do port, como /usr/ports/sysutils/screenfetch.

> [!PROBLEM] O make diz que o programa já está instalado.
> Digite make reinstall, ou make deinstall e depois make install.

> [!PROBLEM] O fetch não consegue o endereço do Mirror.
> O Mirror não está ao alcance. Coloque o computador numa rede com um, e tente de novo.

> [!PROBLEM] O make diz que falta processador ou espaço em disco.
> Use um computador com um processador mais rápido, ou libere espaço no disco.

> [!SEE] jsc:ports_tree, jsc:pkg, jsc:processors
