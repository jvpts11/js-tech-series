---
section: freebsd_tools
order: 339
---
# Editores no FreeBSD

Para escrever um arquivo de texto no prompt você usa um editor, um programa que ocupa a tela inteira até você sair dele. O FreeBSD já traz dois: o ee, o mais simples, e o vi, o editor clássico do UNIX. Se você nunca usou nenhum, vá de ee, que mostra as teclas na própria tela. O vim e o emacs você pode instalar como pacotes ([](jsc:pkg)).

A {{table}} mostra os dois.

Table: Os dois editores

| Editor | Como ele é no FreeBSD |
| --- | --- |
| `ee <arquivo>` | O editor do próprio FreeBSD. As teclas aparecem nas primeiras linhas da tela. |
| `vi <arquivo>` | O vi do FreeBSD é o nvi. Ele não tem cores nem régua. |

As teclas e os passos de cada um estão nas páginas deles, [ee](jsc:ee) e [vi](jsc:vi), dentro de [Editores no prompt](jsc:editors_overview). Aqui fica só o que muda no FreeBSD.

## As mensagens de cada um

O ee mostra "<nome>" [Novo arquivo] quando o arquivo que você pediu ainda não existe. Depois de salvar, ele mostra o nome com o número de linhas e de caracteres.

O vi mostra <nome>: novo arquivo: linha 1 quando o arquivo é novo, e <nome>: sem alterações: linha 1 quando ele já existe. Depois de gravar, ele mostra quantas linhas e caracteres foram.

Para sair do ee, aperte [[Esc]] para abrir o menu, e [[Enter]] para escolher sair do editor. A própria tela lembra disso: ESC-Enter: sair. No vi, aperte [[Esc]] para voltar ao modo normal, e digite :wq para gravar e sair.

## Se algo der errado

> [!PROBLEM] O ee diz Comando desconhecido no prompt de comando dele.
> Esse prompt só aceita write, quit e exit. Digite um deles.

> [!PROBLEM] O vi diz E37: nenhuma gravação desde a última alteração (adicione ! para forçar).
> Digite :w para gravar antes, ou :q! para sair sem gravar.

> [!PROBLEM] O vi diz E492: não é um comando do editor.
> Digite um dos comandos da página do vi ([](jsc:vi)).

> [!PROBLEM] No vi, o que você digita não aparece como texto.
> Aperte i para começar a escrever, e Esc quando terminar.

> [!SEE] jsc:ee, jsc:vi, jsc:editors_overview
