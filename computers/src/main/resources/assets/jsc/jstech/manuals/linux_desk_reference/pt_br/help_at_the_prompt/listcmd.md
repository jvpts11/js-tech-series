---
section: help_at_the_prompt
order: 284
icon: jsc:guide_to_operations
---
# O comando listcmd

O listcmd lista tudo o que este computador sabe rodar: os comandos, seja qual for o sistema deles, e os programas instalados. É uma lista só, e nada fica de fora. E a palavra é a mesma em todos os sistemas, então você não precisa lembrar qual tem o help e qual tem o apropos.

Normalmente o listcmd não existe, porque cada sistema ensina os comandos dele do seu jeito. Se você prefere ler uma lista só, o dono do servidor pode ligar ele para todos os computadores.

## Ligando o listcmd

Dentro do jogo, quem liga é um operador do servidor, pelo chat. No seu próprio mundo, dá para ligar se os cheats estiverem ativados:

1. Aperte [[T]] para abrir o chat.
2. Digite /jstech config set jscomputers-server prompt.list_commands true e aperte [[Enter]].
3. No prompt de um computador, digite listcmd. Ele responde com a lista.

Também dá para escrever direto no arquivo de configurações. A {{table}} mostra onde:

Table: Onde fica a opção

| Configuração | Valor |
| --- | --- |
| Arquivo | `jscomputers-server.toml` |
| Pasta | config, na pasta do jogo ou do servidor |
| Seção | `[prompt]` |
| Chave | `list_commands` |
| Padrão | `false` |

Uma cópia do arquivo na pasta serverconfig de um mundo vale só para esse mundo, no lugar da que está em config.

## Lendo a lista

A lista tem duas partes:

Table: As duas partes da lista

| Título | O que lista |
| --- | --- |
| `COMANDOS` | Uma linha para cada comando deste computador, com o resumo dele. |
| `PROGRAMAS` | Uma linha para cada programa instalado, com o nome e o id. |

Os comandos dependem do sistema do computador, e os programas, do que está instalado nele. Com o listcmd ligado, ele também aparece na lista do help, como qualquer outro comando.

```command
id: jsc:command/linux/listcmd
```

## Se algo der errado

> [!PROBLEM] O shell não encontra o listcmd.
> Ele está desligado neste servidor, então o comando não existe. Peça ao dono do servidor para ligar.

> [!PROBLEM] A lista é mais curta num computador do que em outro.
> Cada computador lista só o que ele tem. Um programa aparece em PROGRAMAS depois que você instala ele naquele computador.

> [!SEE] jsc:help_command, jsc:programs
