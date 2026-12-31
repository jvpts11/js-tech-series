---
section: starting_a_computer
order: 11
icon: jsc:mainframe
---
# O firmware da Sun, da Pakard, da IMB e da Quince

Quase todo computador tem o firmware de um PC ([](jsc:firmware)). As máquinas de quatro casas não: a Sun, a Pakard, a IMB e a Quince escreveram o próprio firmware, e cada um se usa de um jeito. Tudo o que dá para mudar no Setup de um PC dá para mudar neles também: o que a máquina inicia primeiro, se ela inicia sozinha, iniciar algo só desta vez, instalar um sistema e apagar um disco.

Table: De quem é o firmware de cada máquina

| Máquina | O firmware dela |
| --- | --- |
| Os computadores e servidores da Sun, e o Starflare | O OpenBoot, um prompt que diz `ok` |
| Os Hyperdomes da Pakard | O console de inicialização, um menu de comandos |
| As outras máquinas da Pakard com um Itanic | O EFI Boot Manager, uma lista |
| Um Mainframe da Vintage, da Legacy ou da Transition | O console do operador, um painel que você preenche |
| Um Mainframe da Standard em diante | O Hardware Management Console, com botões |
| Um Quince | Um para cada geração, no fim desta página |

## Como entrar, e como sair

Aperte qualquer tecla enquanto a máquina faz o autoteste. Num Quince, aperte [[DEL]] ou [[F12]], ou ligue a máquina agachado. Na janela das peças dele, segurar [[Shift]] e clicar em POWER dá no mesmo.

A partir daí a máquina **fica parada no firmware**: ela não iniciou nada, e espera você dizer o que iniciar, mesmo que você feche o monitor ou saia do mundo. Uma máquina que não acha nada para iniciar também para ali, e diz por quê.

> [!DEFINE] Ficar parada no firmware
> Estar ligada sem nenhum sistema rodando, esperando você. A máquina que só parou ali porque não havia o que iniciar segue sozinha assim que você dá a ela um sistema ou uma mídia.

Você também pode mandar a máquina parar ali toda vez que é ligada. Cada firmware tem um ajuste para isso, e a tabela de cada um, mais abaixo, diz qual é.

## Sun: o OpenBoot

```drawing jsc:firmware 97 O OpenBoot, depois de perguntarem à máquina o que ela tem ligado.
{"house":"openboot"}
```

Você digita uma palavra e aperta [[Enter]]. Cada dispositivo tem um nome curto: `disk0` e `disk1` são os discos, pela posição, `cdrom` é a unidade e `net` é a rede.

Table: As palavras do OpenBoot

| Palavra | O que ela faz |
| --- | --- |
| `boot` | Inicia o que a máquina inicia sozinha |
| `boot disk1` | Inicia por aquele dispositivo, só desta vez. `boot cdrom` instala o que está no disco |
| `probe-scsi` | Lista os discos e as unidades que respondem |
| `devalias` | Lista os nomes curtos, e o que há em cada dispositivo |
| `printenv` | Mostra os ajustes |
| `setenv boot-device disk1` | Põe aquele disco em primeiro |
| `setenv auto-boot? false` | Faz a máquina parar aqui toda vez. Com `true`, volta ao normal |
| `format disk1` | Apaga um disco. É preciso pedir duas vezes |
| `raid raid1` | Escolhe o arranjo dos discos de um servidor ([](jsc:raid_arrays)) |
| `reset-all` | Faz o autoteste de novo |
| `power-off` | Desliga a máquina |

## Pakard: o console de inicialização e o Boot Manager

O console do Hyperdome lista as **células**, que são as duas metades do gabinete. A primeira que tiver processador e memória é a máquina. A segunda aparece vazia até ter os dois, e aí fica de reserva.

```drawing jsc:firmware 97 O console de um Hyperdome com as duas metades preenchidas.
{"house":"pakard_console"}
```

Embaixo delas há um menu de comandos. Só as letras maiúsculas precisam ser digitadas, então `bo` basta para `BOot`. `sea` lista os dispositivos como `P0`, `P1` e assim por diante, `bo p1` inicia por um deles, e `pa pri p1` põe um disco em primeiro. `co` abre um segundo menu, onde `au off` faz a máquina parar aqui toda vez; `ser` abre o menu onde `fo p2` apaga um disco; e `ma` volta. E `he` com um comando, como em `he bo`, diz para que ele serve.

As outras máquinas da Pakard têm uma lista. As setas escolhem uma linha e [[Enter]] inicia. [[B]] abre a ordem dos discos: [[Enter]] põe o escolhido em primeiro e [[F]], duas vezes, apaga o disco. A primeira linha dali diz se a máquina inicia sozinha. Num servidor, [[S]] escolhe o arranjo.

```drawing jsc:firmware 97 O EFI Boot Manager.
{"house":"pakard_efi"}
```

## IMB: os consoles de um Mainframe

Os Mainframes mais antigos têm um **console do operador**. Os dispositivos que responderam ficam embaixo, cada um com um endereço. Escolha um com as setas, ou digite o endereço dele, e aperte [[F5]], que o painel chama de PF5.

```drawing jsc:firmware 97 O console do operador de um Mainframe dos primeiros.
{"house":"imb_console"}
```

Table: O painel do console do operador

| No painel | O que é |
| --- | --- |
| ENDEREÇO DE CARGA | O dispositivo por onde iniciar. PF6 guarda esse endereço como o primeiro |
| TIPO DE CARGA | NORMAL inicia na hora; LIMPA faz o autoteste antes |
| PARÂMETRO DE CARGA | Qual sistema do disco, quando ele tem mais de um |
| CARGA AUTOMÁTICA | Com NÃO, a máquina para aqui toda vez |
| PF9, PF10 | Faz o autoteste de novo; apaga o disco, apertando duas vezes |

Da Standard em diante, quem configura um Mainframe é o **Hardware Management Console**. Ele mostra a máquina como uma partição, a `LP1`, com os processadores e a memória que ela tem. **Carregar** inicia pelo dispositivo que está no painel, e clicar nele troca de dispositivo. **Ativar** testa tudo e depois inicia o que a máquina inicia sozinha. **Parar** corta a energia, **Reiniciar** só faz o autoteste de novo, e **Discos** lista os discos, com um botão para apagar cada um. O quadro da direita avisa o que está errado: uma carga que falhou, uma fonte gasta, baias vazias.

```drawing jsc:firmware 97 O Hardware Management Console de um Mainframe da Exa.
{"house":"imb_hmc"}
```

## Quince: um para cada geração

Table: O firmware de cada Quince

| Era | O que ele tem |
| --- | --- |
| Vintage | Setup nenhum. Sem ter o que iniciar, mostra um disquete com um ponto de interrogação até você dar um disco a ele |
| Legacy | O Open Firmware, um prompt |
| Transition, Standard | O Startup Manager, uma fileira de desenhos |
| Advanced, Exa | A recuperação, com o Disco de Inicialização e a Segurança da Inicialização |

No prompt do Open Firmware, `q-boot` segue com a inicialização e `shut-down` desliga a máquina. `printenv` e `setenv` funcionam como na Sun, mas o nome de um dispositivo termina em dois-pontos: `hd:` é o primeiro disco, `hd1:` o segundo, `cd:` o CD e `enet:` a rede. `dir hd:,\` lista o que há num disco.

No Startup Manager, a seta embaixo de um desenho inicia por ele só desta vez. Segure [[Ctrl]] e a máquina passa a iniciar sempre por ele.

```drawing jsc:firmware 97 O Startup Manager de um qRusset branco.
{"house":"quince_efi"}
```

Na Advanced e na Exa, a engrenagem das opções de inicialização abre a recuperação ([](jsc:quince_installing)). Nela, a **Segurança da Inicialização** diz quais sistemas a máquina pode iniciar:

Table: Os três níveis da Segurança da Inicialização

| Nível | O que inicia |
| --- | --- |
| Segurança Total | Só o mais novo dos sistemas da Quince que a máquina roda. Uma máquina nova vem assim |
| Segurança Reduzida | Qualquer sistema da Quince |
| Sem Segurança | Tudo: Linux, e um sistema que você mesmo escreveu |

```drawing jsc:firmware 97 A Segurança da Inicialização.
{"house":"quince_chip"}
```

## Se algo der errado

> [!PROBLEM] Pus Linux num Quince novo e ele não inicia.
> A Segurança da Inicialização não deixa. Ligue a máquina agachado, escolha Opções, abra a Segurança da Inicialização e escolha Sem Segurança.

> [!PROBLEM] A máquina para no firmware toda vez.
> Ou ela não acha o que iniciar, e diz isso, ou alguém mandou que ela parasse ali: ponha `auto-boot?` em `true`, digite `au on`, ponha CARGA AUTOMÁTICA em SIM, ou marque a opção de carregar sozinha quando é ligada.

> [!PROBLEM] O prompt responde com um ponto de interrogação, ou diz que não conhece a palavra.
> Ele não tem essa palavra. Digite `help` para ver as que ele tem.
