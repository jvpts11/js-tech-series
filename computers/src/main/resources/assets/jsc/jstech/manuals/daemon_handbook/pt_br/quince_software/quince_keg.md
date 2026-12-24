---
section: quince_software
order: 361
---
# keg, no Terminal

Com o keg você instala programas do Mirror da rede pelo Terminal do Quince OS X, do Server dele e do quinceOS. É o mesmo que a Quince Store faz, só que digitando em vez de clicar ([](jsc:quince_programs)). Ele chegou na era Standard: num computador mais antigo o Terminal não tem o comando keg, e os programas vêm de mídias.

A rede precisa de um Mirror com os programas da Quince, que ficam no repositório quince ([](jsc:mirror)). O keg chama cada programa de fórmula.

1. Abra o Terminal e digite keg search e uma palavra do nome do programa.
2. Digite keg install e o nome que você achou.
3. Espere terminar. Deu certo quando o programa aparece no keg list.

O keg uninstall remove um programa, o keg outdated lista os que têm versão nova, e o keg upgrade atualiza todos.

> [!DEFINE] keg
> O gerenciador de pacotes da Quince, que instala os programas do Mirror pelo Terminal.

```command
id: jsc:command/quince/keg
```

## Se algo der errado

> [!PROBLEM] comando não encontrado: keg
> O computador é mais antigo que a era Standard. Instale o programa pela mídia dele ([](jsc:programs)).

> [!PROBLEM] não foi possível resolver mirror://
> O computador não está numa rede com um Mirror ligado. Coloque ele em uma.

> [!SEE] jsc:quince_programs, jsc:mirror
