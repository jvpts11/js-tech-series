---
section: system_v_tools
order: 354
---
# vi, lp e man no System V

O vi escreve textos, o lp imprime e o man explica os comandos. Os três já vêm com o UNIX System V, então não precisa instalar nada. Eles são os mesmos nos outros sistemas UNIX, e outras páginas explicam cada um por completo. Aqui você vê como começar com eles, e o que este sistema faz do jeito dele.

## vi

O vi é o editor, e o único que você tem até instalar outro. Digite vi e o nome de um arquivo, como vi notas.txt. Aperte [[i]] para escrever, [[Esc]] quando terminar, e depois :wq e [[Enter]] para salvar e sair.

As teclas são as do [vim](jsc:vim), com as mensagens do System V. A tela não tem cor, nem régua no canto, nem a linha que avisa que você está escrevendo. Se você se perder, aperte [[Esc]]. As teclas e os comandos com dois-pontos estão em [](jsc:vi).

Table: Mensagens quando um arquivo é aberto ou gravado

| Mensagem | O que quer dizer |
| --- | --- |
| `"<nome>" [Novo arquivo]` | O arquivo ainda não existe. Ele é criado quando você gravar. |
| `"<nome>" <linhas> linhas, <caracteres> caracteres` | O arquivo já existe, ou acabou de ser gravado. Os números são o tamanho dele. |

## lp

O lp manda um arquivo para uma impressora ligada ao computador ([](jsc:peripheral_cables)), como em lp notas.txt. Ele responde com uma linha que começa com "o id da requisição é", e o lpstat mostra o que ainda falta imprimir. Se você não disser qual impressora com -d, ele usa a padrão. As opções e as mensagens dele estão em [](jsc:printing).

## man

O man mostra a página de manual de um comando, como em man lp. Neste sistema ele também lê os manuais da série: man graphics-cards abre a página sobre placas de vídeo, na seção 7. O comando está explicado em [](jsc:man_pages), e o whatis e o apropos, que ajudam a achar um comando quando você não sabe o nome, em [](jsc:whatis_and_apropos).

## Se algo der errado

> [!PROBLEM] O vi diz "E37: nenhuma gravação desde a última alteração (adicione ! para forçar)".
> Grave o arquivo antes com :w, ou saia com :q! para jogar fora o que mudou.

> [!PROBLEM] As letras que você digita no vi movem o cursor em vez de escrever.
> Você está no modo de comandos. Aperte [[i]] e digite.

> [!PROBLEM] O lp diz "lp: nenhum destino padrão".
> Ligue uma impressora ao computador. A primeira que você ligar vira a padrão.

> [!PROBLEM] O man diz "Não há entrada no manual para intro".
> O UNIX System V não tem a página intro. Digite help para ver a lista de comandos, e man com o nome de um deles.

> [!PROBLEM] O man diz "Qual página do manual você quer?"
> Coloque o nome de um comando depois de man, como man graphics-cards.

> [!SEE] jsc:vi, jsc:printing, jsc:man_pages
