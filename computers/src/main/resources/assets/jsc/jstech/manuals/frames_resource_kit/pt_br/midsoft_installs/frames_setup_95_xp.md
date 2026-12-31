---
section: midsoft_installs
order: 198
icon: jsc:cd_rom
---
# Instalando o Frames 95 e o XP

O Setup é o instalador que coloca o Frames num disco: ele pergunta onde o sistema vai ficar e como o computador vai se chamar, e depois copia os arquivos. O Frames 95 e o Frames XP vêm cada um no seu CD, então você precisa de uma Unidade de CD ligada ao computador, ou de uma interna no próprio gabinete ([](jsc:drives)), e de um disco com espaço ([](jsc:frames_which_machine)).

O começo é igual nos dois. Coloque o CD na unidade, ligue o computador e aperte [[F12]] durante o autoteste. Vai abrir o Menu de Inicialização, e nele você escolhe "instalador do Frames 95" ou "instalador do Frames XP" ([](jsc:boot_menu)). Se o computador ainda não tem sistema nenhum, ele vai sozinho para o firmware, e é de lá que você abre o instalador ([](jsc:setup_utility)).

Dá para fechar o monitor quando quiser com o [[Esc]]. O Setup fica parado na mesma página, e uma cópia que já começou continua sem você.

## Frames 95

1. Leia a verificação da primeira página e aperte [[Enter]] para continuar, ou [[F3]] para sair.
2. Escolha o disco do sistema com [[Cima]] e [[Baixo]] e aperte [[Enter]].
3. Digite o nome do computador e aperte [[Enter]].
4. Espere os arquivos serem copiados, sem tirar o CD.
5. Quando a página disser "O Setup terminou.", tire o CD e aperte [[Enter]] para reiniciar já no Frames.

Table: As páginas do Frames 95

| Página | O que mostra |
| --- | --- |
| Boas-vindas | "O Setup está verificando este computador antes de começar.", com a Geração, o Processador, a Memória, o disco e a Mídia de instalação, cada um com a sua resposta. |
| Disco | "Escolha um Disco", com os discos da máquina, o que cada um guarda e quanto tem livre. |
| Nome | "Nome do Computador": é como o computador aparece no prompt e na rede. Cabem até 256 letras. |
| Cópia | "Copiando Arquivos". |
| Fim | "O Setup terminou." |

O Setup já sugere o primeiro disco em que o sistema cabe. Se o disco está vazio, ele usa o disco todo. Se já tem alguma coisa ali, ele usa o espaço livre ao lado e não mexe no resto. Uma linha embaixo da lista diz qual das duas coisas vai acontecer.

Quando o disco que você quer não tem espaço, a página diz "Sem espaço aqui. Apague este disco, ou escolha outro." Para apagar, aperte [[E]]. O Setup pergunta "Apagar o Disco 0?", com o número do seu disco, e o [[Y]] confirma. Nada é apagado nessa hora: isso só acontece quando a cópia começa, e escolher outro disco antes disso cancela tudo.

## Frames XP

O Setup do Frames XP começa numa tela azul de texto e continua numa janela depois que os arquivos são copiados. Só que ele não pergunta em qual disco, e sim em qual parte dele: a lista mostra cada partição de cada disco e o espaço livre entre elas ([](jsc:partitions)).

1. Escolha onde o sistema vai ficar com [[Cima]] e [[Baixo]]: uma partição ou um espaço não particionado. Num disco novo, esse espaço é a única linha. Aperte [[Enter]].
2. Escolha como formatar e aperte [[Enter]] de novo. Na dúvida, fique com a primeira linha, a NTFS rápida.
3. Espere a primeira cópia, sem tirar o CD.
4. Digite o nome do computador quando a janela pedir e aperte [[Enter]].
5. Espere o resto da cópia.
6. Quando a página disser "O Setup terminou.", tire o CD e aperte [[Enter]] para reiniciar já no Frames.

A {{table}} mostra as teclas das duas páginas de texto:

Table: As teclas do Setup do Frames XP

| Tecla | O que faz |
| --- | --- |
| `CIMA, BAIXO` | Escolhem uma linha da lista. |
| `ENTER` | Segue com a linha escolhida. |
| `C` | Num espaço não particionado, cria uma partição ali, do tamanho que você disser. |
| `D` | Numa partição, pergunta se é para excluir, numa página só para isso. Lá, a tecla L exclui. Todo arquivo e item dela se perde. |
| `ESC` | Volta para a lista, de qualquer uma das outras páginas. |
| `F3` | Sai do Setup, enquanto a cópia não começou. |

Estas são as páginas dele, na ordem:

Table: As páginas do Frames XP

| Página | O que mostra |
| --- | --- |
| Partições | "A lista a seguir mostra as partições existentes e o espaço não particionado neste computador." A faixa cinza marca a linha escolhida. |
| Criar | "Você pediu ao Setup para criar uma partição", com o tamanho em MB, que já vem com o maior que cabe. Digite outro e aperte ENTER. |
| Excluir | "Você pediu ao Setup para excluir a partição", com o nome e o tamanho dela. Só o L exclui: aqui o ENTER não faz nada. |
| Formatação | Os sistemas de arquivos que você pode usar na partição: NTFS ou FAT, cada um com a opção rápida. Numa partição que o Frames consegue usar como está, aparece uma última linha, "Deixar o sistema de arquivos atual intacto (sem alterações)". |
| Cópia | "Aguarde enquanto o Setup copia os arquivos para o disco." |
| Nome | "Nome do Computador", já na janela. |
| Instalação | Os passos Instalando Frames e Finalizando a instalação. |
| Fim | "O Setup terminou.", e a tecla ENTER reinicia o computador. |

```drawing jsc:installer 97 O Setup do Frames XP pergunta pelo disco.
{"system":"jsc:frames_xp","page":"disk"}
```

O sistema de arquivos para usar é o NTFS. O FAT é o mais antigo: acima de 2 GB ele vira FAT32, que não guarda nenhum arquivo com mais de 4 GB. Aqui não existe tecla para apagar um disco inteiro. Exclua as partições dele uma por uma com [[D]] e [[L]], e elas viram espaço livre.

O [[C]] só faz falta para dividir um disco, por exemplo com uma partição para o Frames e outra para os seus itens. Com o espaço inteiro, o [[Enter]] em cima dele já cria a partição sozinho.

O Frames Server 2003 tem as mesmas páginas azuis ([](jsc:frames_servers)). Depois delas ele segue com uma roupa própria: na esquerda ficam os cinco passos da instalação e quantos segundos ainda faltam, e na direita, o que um servidor sabe fazer.

> [!DEFINE] Setup
> O programa instalador que copia um sistema para um disco.

## Se algo der errado

> [!PROBLEM] O Frames 95 diz: "Nenhum disco desta máquina tem espaço para ele."
> Apague um disco de que você não precisa mais, ou coloque um maior ([](jsc:disks)).

> [!PROBLEM] O Frames 95 diz: "Sem espaço aqui. Apague este disco, ou escolha outro."
> Escolha outro disco da lista, ou aperte [[E]] para apagar este, se o que está nele não faz falta.

> [!PROBLEM] O Frames XP diz: "Não há espaço para o Frames XP aqui."
> Escolha uma partição ou um espaço livre maior, ou exclua com [[D]] e [[L]] uma partição que você não usa mais.

> [!PROBLEM] O Frames XP diz: "A tabela de partições do disco não tem espaço para outra partição."
> Um disco dessa era guarda no máximo quatro partições. Exclua uma, ou instale numa partição que já existe.

> [!PROBLEM] O firmware não oferece o instalador e diz: "Nenhuma mídia de instalação está em uma unidade conectada a esta máquina."
> Coloque o CD numa Unidade de CD ligada ao computador e feche a bandeja dela ([](jsc:peripheral_cables)).

> [!PROBLEM] A cópia para e diz: "A mídia foi retirada antes que o sistema fosse gravado."
> Coloque o CD de volta na unidade e comece o Setup de novo. Só tire o CD quando a cópia terminar.

> [!SEE] jsc:frames_setup_7_10_11, jsc:frames_95, jsc:frames_xp, jsc:installing
