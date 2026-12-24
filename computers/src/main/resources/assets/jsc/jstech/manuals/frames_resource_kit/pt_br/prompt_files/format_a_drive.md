---
section: prompt_files
order: 237
---
# Formatando uma unidade

Formatar apaga tudo que está numa unidade, para você usar ela de novo como se fosse nova: um segundo disco do computador, um disco na Dock Station ou uma mídia gravável na unidade dela ([](jsc:drives)). Use quando o que está ali não serve mais para nada. Se o disco só está sem espaço, não precisa: apague alguns arquivos ([](jsc:working_with_files)).

> [!DEFINE] Formatar
> Apagar tudo de uma unidade e deixar ela pronta para uso de novo.

> [!DEFINE] Volume
> O disco como a máquina enxerga, com o que está nele.

> [!WARNING] Formatar apaga todos os arquivos da unidade, o sistema que estiver nela e os itens que a rede guarda ali, e não tem como desfazer. Confira a letra da unidade antes de rodar a linha.

1. Digite dir e a unidade, como dir D:, e olhe o que tem lá.
2. Digite format, um espaço, a letra da unidade e dois-pontos, como format D:.
3. Leia o aviso. Ele diz qual unidade vai ser apagada.
4. Digite a mesma linha com /y no fim, como format D: /y, e aí ele formata.

O format não faz nada sem o /y. Se você não coloca, ele só mostra o aviso em vermelho e, embaixo, apagadinha, a linha que você tem que digitar.

```session
{"lines": [{"prompt": "C:\\> ", "text": "format D:", "typed": true}, {"text": "WARNING: ALL DATA ON DRIVE D: WILL BE LOST!"}, {"text": "Run 'format D: /y' to proceed."}], "look": "jsc:guide/terminal/dos", "title": "MC-DOS"}
```

Table: As mensagens do format

| Mensagem | O que quer dizer |
| --- | --- |
| uso: format <unidade>: [/y] | Você digitou format sem dizer a unidade. |
| format: unidade inválida: NOME | A primeira palavra não é a letra de uma unidade. |
| format: unidade D: unidade não está pronta | Essa unidade está sem disco. |
| format: unidade D: não encontrada | Este computador não tem unidade com essa letra. |
| format: não é possível formatar a unidade C: - o sistema em execução está nela | O disco do sistema não pode ser formatado pelo próprio prompt dele. |
| Formatando a unidade D: ... concluído | Pronto, a unidade foi formatada. A linha de baixo diz: Todos os dados do volume foram apagados. |

O format apaga a unidade do jeito que ela está. Para dividir um disco, ou escolher o sistema de arquivos, use a ferramenta de disco do seu sistema ([](jsc:prompt_partitions)). E um disco novo não precisa de nada disso antes de receber um sistema: o instalador prepara ele ([](jsc:installing)).

```command
id: jsc:command/mc_dos/format
```

## Se algo der errado

> [!PROBLEM] O format diz que não é possível formatar a unidade C:.
> O sistema está rodando nela. Para começar o computador do zero, instale um sistema de novo e deixe o instalador apagar o disco ([](jsc:installing)).

> [!PROBLEM] O format diz que a unidade não está pronta.
> Coloque um disco nela ([](jsc:drives)) e tente de novo.

> [!PROBLEM] O format diz que a unidade não foi encontrada.
> Nenhuma unidade do computador tem essa letra. O Este Computador, no Frames, mostra cada unidade com a letra dela ([](jsc:this_pc)).

> [!SEE] jsc:prompt_partitions, jsc:disks, jsc:drives
