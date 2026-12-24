---
section: prompt_programs_and_network
order: 244
---
# Instalando e removendo programas

Dá para instalar e remover programas no prompt, sem abrir janela nenhuma. Um programa chega ao computador de dois jeitos: pela mídia dele, como um disco numa unidade ligada ao computador, ou pelo Mirror, que é o serviço de pacotes da rede ([](jsc:programs)). O install trabalha com a mídia, em qualquer sistema. Já o pckmgr trabalha com o Mirror, nas edições do Frames.

> [!DEFINE] Mirror
> O serviço de pacotes da rede, que oferece programas para você instalar.

> [!DEFINE] Pacote
> Um programa que o Mirror oferece, pronto para baixar e instalar.

Table: Os comandos de programas

| Comando | As palavras depois dele, e o que ele faz |
| --- | --- |
| `programs (apps)` | Nenhuma. Lista os programas instalados neste computador, com o id de cada um. |
| `store (available)` | Nenhuma. Lista todos os programas que existem para instalar, com a linha que instala cada um. |
| `install` | O nome de um programa. Instala ele a partir da mídia. |
| `uninstall` | O nome de um programa. Remove um programa instalado. |
| `pckmgr` | install, remove, search, list, update ou source, e um nome. Trabalha com o Mirror, e só existe nas edições do Frames. |

## Instalando a partir da mídia

As mídias de programas estão nos baús das construções abandonadas ([](jsc:abandoned_buildings)), e um Programador também vende ([](jsc:computer_villagers)).

1. Coloque o disco do programa numa unidade ligada ao computador ([](jsc:drives)).
2. Digite install, um espaço e [[Tab]]: o prompt oferece os programas que estão nos discos das unidades.
3. Aperte [[Enter]]. A linha mostra Configurando, o programa e a mídia, e uma porcentagem vai subindo.
4. Só tire o disco quando a linha disser que o programa está instalado.

O [[Ctrl]]+[[C]] cancela uma instalação no meio, e aí nada fica instalado. O computador instala um programa de cada vez. Depois de instalado, abra ele pela área de trabalho, ou digite o nome dele se for um programa do prompt.

O store não olha para o seu computador: ele lista todos os programas, até os que o seu sistema ou o seu hardware não rodam. Quem avisa isso, e diz o motivo, é o install.

```command
id: jsc:command/mc_dos/programs
```

```command
id: jsc:command/mc_dos/install
```

```command
id: jsc:command/mc_dos/store
```

```command
id: jsc:command/mc_dos/uninstall
```

## O pckmgr, nas edições do Frames

O pckmgr busca os pacotes no Mirror, sem precisar de disco nenhum. Ele vem em todo Frames. O que ele precisa é de uma rede com um Mirror Server, que alguém tem que instalar e encher antes ([](jsc:mirror)). No MC-NET, o mesmo gerenciador se chama netgetter. O MC-DOS não tem nenhum: lá os programas só entram pela mídia.

Table: Os comandos do pckmgr

| Comando | O que faz |
| --- | --- |
| `install NOME` | Baixa e instala um pacote. |
| `remove NOME` | Desinstala um pacote. |
| `search [texto]` | Procura entre os pacotes que o Mirror oferece. Sem texto, mostra todos. |
| `list [--available]` | Lista os pacotes instalados, ou tudo que está disponível, com --available. |
| `update` | Atualiza os pacotes instalados para a versão atual. |
| `source list` | Lista os Mirrors que este computador consulta, na ordem. source add com um nome e um endereço coloca mais um, e source remove com o nome tira. |

Um pacote marcado como comunidade foi publicado por outro jogador ([](jsc:sigma_publish_mirror)). Sem nenhuma fonte na lista, o pckmgr pergunta para os Mirror Servers da própria rede, e é disso que quase todo computador precisa.

```command
id: jsc:command/frames/pckmgr
```

## O screenfetch, nas edições do Frames

O screenfetch é um programinha para as edições do Frames. Depois de instalar, digite screenfetch no Prompt de Comando e ele mostra o logo do Frames com um resumo da sua máquina ao lado: o sistema, o kernel, há quanto tempo ela está ligada, os pacotes e o shell.

```command
id: jsc:command/frames/screenfetch
```

## O fetch, do Frames 7 em diante

O fetch já vem no Frames 7 e em todas as edições depois dele, então não precisa instalar nada. Ele toma o Prompt de Comando inteiro e fica girando o logo do Frames em três dimensões, desenhado com caracteres, ao lado de quem está usando a máquina e dos dados dela. Qualquer tecla devolve o prompt.

```command
id: jsc:command/frames/fetch
```

## Se algo der errado

> [!PROBLEM] programa inexistente: NOME
> Digite programs ou store para ver os nomes, e confira se escreveu certo.

> [!PROBLEM] NOME precisa do disco de instalação em uma unidade conectada
> Coloque o disco desse programa numa unidade ligada a este computador ([](jsc:drives)). Se você não tem o disco, pegue o programa no Mirror com pckmgr install.

> [!PROBLEM] NOME precisa de hardware Transition ou mais novo. Este computador é Legacy.
> O programa é mais novo que o computador. Instale num computador da era que a mensagem diz ([](jsc:eras)).

> [!PROBLEM] NOME roda em um sistema, não em outro.
> O programa não foi feito para este sistema. A mensagem diz em quais ele roda.

> [!PROBLEM] não foi possível resolver mirror://
> O computador não está numa rede com um Mirror. Ligue ele a uma ([](jsc:mirror)).

> [!PROBLEM] não foi possível localizar o pacote NOME, ou Nenhum pacote corresponde a NOME.
> O Mirror da sua rede não tem esse pacote. Digite pckmgr search sem texto para ver o que ele oferece.

> [!PROBLEM] pckmgr: este verbo precisa de um nome de pacote
> Digite o nome de um pacote depois de install ou remove.

> [!PROBLEM] Este computador ainda está configurando NOME.
> Espere essa instalação terminar, ou cancele com [[Ctrl]]+[[C]].

> [!PROBLEM] NOME precisa de 200 MB livres no disco. Há 40 MB.
> Libere espaço no disco, ou use um disco maior.

> [!SEE] jsc:programs, jsc:mirror, jsc:programs_by_name
