---
section: shell_basics
order: 248
---
# O que é o shell, e o seu prompt

O shell é o programa que lê a linha que você digita, roda o comando que está nela e mostra a resposta. Você digita no terminal, que é a tela de texto do computador, e o lugar em que ele espera por você se chama prompt: aquele textinho antes do cursor. Pelo shell dá para fazer tudo o que a área de trabalho faz, e num computador sem área de trabalho ele é tudo o que você tem.

Você precisa de um computador com um sistema Unix e de um monitor. Se não há área de trabalho instalada, o prompt toma a tela inteira assim que o sistema inicia. Já numa área de trabalho, abra o terminal pelo menu de programas; cada uma dá um nome diferente para ele ([](jsc:desktop_program_names)).

O Linux, o FreeBSD, o OpenBSD, o NetBSD, o UNIX System V, o Solarix, o PK-UX e os sistemas da Quince do Quince OS X em diante usam os mesmos comandos e leem a linha do mesmo jeito. Quando um deles não tem um comando, é como se o comando não existisse: você digita, e o shell diz que não encontrou.

Experimente com duas linhas. Digite pwd e aperte [[Enter]], e aparece a pasta em que você está. Digite ls, e aparece o que tem dentro dela.

## O prompt em cada sistema

Você já entra como player, sem digitar nada, e quase todo prompt começa por esse nome. Depois do arroba vem o hostname do computador, que é o nome pelo qual a rede conhece ele. Um computador novo recebe um automático, como pc-3ee932, e para trocar é só digitar hostname e o nome novo ([](jsc:system_commands)).

Table: O prompt de cada sistema

| Sistema | Shell | Prompt |
| --- | --- | --- |
| Ubuntu, Debian, Fedora, Gentoo, Linux Mint e NixOS | bash | `player@<hostname>:<pasta>$` |
| Arch Linux, e Quince OS X em diante | zsh | `player@<hostname> <pasta> %` |
| CachyOS | fish | `player@<hostname> <pasta>>` |
| FreeBSD, NetBSD, UNIX System V, PK-UX e Solarix 2 | sh | `player@<hostname>:<pasta> $` |
| OpenBSD, e Solarix 8 em diante | ksh | `<hostname>$` |

A parte da pasta mostra onde você está. O sinal ~ é a sua pasta pessoal, onde ficam os seus arquivos ([](jsc:file_tree)). O prompt do ksh não mostra pasta nenhuma, então digite pwd para saber.

O comando su não existe, então você é sempre o player. No Linux, colocar sudo antes de um comando faz ele rodar como administrador ([](jsc:root_services_and_compressor)), e no OpenBSD quem faz isso é o doas.

## As teclas do prompt

Table: As teclas do prompt

| Tecla | O que faz |
| --- | --- |
| `Enter` | Roda a linha. |
| `Cima, Baixo` | Trazem de volta as linhas que você já digitou, uma de cada vez. |
| `Tab` | Completa a palavra que você está digitando. |
| `Ctrl+C` | Copia o texto selecionado com o mouse. Sem nada selecionado, para a ferramenta que está rodando. |
| `Ctrl+V` | Cola um texto de até 16 linhas. Todas menos a última rodam na hora em que chegam. |
| `Ctrl+L` | Limpa o terminal, como o clear. O que você estava digitando fica, e funciona também em uma sessão com outro computador. |
| `Page Up, Page Down` | Sobem e descem pelo que já foi respondido, uma página de cada vez. |
| Roda do mouse | Sobe pelo que já foi respondido. |

## Completando uma palavra com Tab

Aperte [[Tab]] e o shell completa a palavra que você está digitando. A primeira palavra da linha, e a que vem depois de um pipe, é um comando que este computador tem. Depois do cd ele oferece só pastas, e depois do cat, arquivos também; uma opção aparece assim que você digita o traço dela. Quando o comando pede um nome, é esse nome que vem: os pacotes do Mirror depois de apt install, os outros computadores depois de ssh, os serviços depois de systemctl restart.

Quando mais de um nome serve, o primeiro toque escreve as letras que eles têm em comum. Os toques seguintes passam por eles um de cada vez, e com [[Shift]] você volta. Os nomes aparecem embaixo da sua linha, com o escolhido marcado: são no máximo quatro linhas, e a última diz quantos faltam. Eles somem quando você digita qualquer coisa ou roda a linha. O [[Esc]] devolve o que você tinha digitado.

Maiúscula e minúscula são diferentes, menos nos sistemas da Quince, então cd doc não acha a pasta Documents. Um nome que começa com ponto só aparece depois que você digita o ponto, e um nome com espaço vai entre aspas. Numa sessão em outro computador, os nomes são os de lá.

> [!DEFINE] Shell
> O programa que lê as linhas que você digita e roda os comandos que estão nelas.

> [!DEFINE] Prompt
> O texto antes do cursor, que diz quem você é, em que computador e em que pasta.

> [!DEFINE] Root
> A conta que pode tudo num sistema. O prompt dela termina com o sinal # no lugar do $.

> [!DEFINE] Terminal
> A tela de texto de um computador, com teclado, onde você digita comandos e lê as respostas.

> [!DEFINE] Comando
> Um programa que você chama pelo nome, com as palavras que dizem com o que ele vai trabalhar logo depois.

## Se algo der errado

> [!PROBLEM] Não acho o comando de que preciso.
> Digite help para listar os comandos deste computador. O FreeBSD, o OpenBSD e o NetBSD não têm o help: neles, digite apropos e uma palavra, e ele procura os comandos pelo que eles fazem ([](jsc:whatis_and_apropos)).

> [!PROBLEM] O shell diz "comando não encontrado", ou "não encontrado", e o nome que você digitou.
> Confira primeiro se escreveu certo. Se escreveu, o comando é de outro sistema, ou de um programa que você ainda não instalou ([](jsc:software_commands)).

> [!PROBLEM] ssh, ping, iql e interac não são encontrados, e ontem funcionavam.
> Esses comandos só existem enquanto o computador está numa rede. Veja o cabo ou o Wi-Fi dele, e digite net para saber se ele voltou ([](jsc:network_commands)).

> [!PROBLEM] A linha que eu digitei ficou cortada.
> Uma linha tem no máximo 256 caracteres. Coloque o texto comprido num arquivo, ou divida em duas linhas.

> [!SEE] jsc:file_tree, jsc:help_command
