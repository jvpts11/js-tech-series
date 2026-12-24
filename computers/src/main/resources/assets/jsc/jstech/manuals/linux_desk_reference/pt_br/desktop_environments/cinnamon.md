---
section: desktop_environments
order: 266
icon: jsc:monitor
---
# Cinnamon

O Cinnamon é a área de trabalho do Linux Mint, feita pela mesma casa, a Spearmint Linux. Ele tem um painel embaixo e um menu na esquerda, bem familiar para quem vem dos Frames. Roda no Linux e nos BSDs, mas só em hardware Standard ou mais novo, porque é uma área de trabalho mais recente que as outras.

A cara dele é sempre a mesma, em qualquer computador, e o pacote se chama cinnamon. No Linux Mint ele já vem instalado ([](jsc:mint_overview)).

O menu tem três partes: uma coluna de favoritos na esquerda, as categorias no meio e os programas da categoria escolhida na direita. O botão embaixo dos favoritos desliga o computador. A primeira categoria, Tudo, mostra todos os programas.

```drawing jsc:desktop 97 O Cinnamon no Linux Mint.
{"system":"jsc:linux_mint","desktop":"jsc:cinnamon"}
```

A {{table}} mostra o que tem em cada categoria.

Table: As categorias

| Categoria | O que tem nela |
| --- | --- |
| Sistema | Arquivos, Este Computador, Discos, o Monitor do Sistema, o Prompt de Comando, Rede, Ajuda e as outras ferramentas do sistema e da rede |
| Acessórios | Todo o resto: a Calculadora, os editores, os jogos |
| Escritório | Exceed, Workshop, Gerenciador de Crafting, Estúdio de Patterns, Planejador de Crafting, Análise de Armazenamento e Gerenciador de Automação |
| Preferências | Configurações |

Ele também chama os programas do jeito dele: Arquivos é o Nemo, o Editor é o xed, o Prompt de Comando é o Terminal, Configurações são as Configurações do Sistema, Este Computador são as Informações do Sistema e o Reprodutor de Mídia é o Celluloid. A lista completa está em [](jsc:desktop_program_names).

Para instalar, use o comando do seu sistema, em [](jsc:install_a_desktop). Nas linhas de boot ele aparece como "Starting cinnamon Display Manager...".

## Nemo, o gerenciador de arquivos

O Nemo tem uma barra de menus com Arquivo, Editar, Exibir, Ir e Ajuda. A lateral começa por Meu computador, com a sua pasta pessoal, as pastas dela, Recentes, o Sistema de arquivos e o lixo. Depois vêm Dispositivos e Rede, e cada unidade tem uma barrinha que mostra o quanto está cheia. A vista Computador mostra cada unidade como um ícone, com o nome, a barra e duas linhas dizendo quanto está livre e de quanto. Dentro de uma pasta, o espaço livre do disco aparece no fim da barra de status.


## Se algo der errado

> [!PROBLEM] O gerenciador de pacotes diz "cinnamon precisa de hardware Standard ou posterior".
> O computador é mais antigo que a era Standard. Use um Standard ou mais novo.

> [!PROBLEM] O instalador não oferece o Cinnamon num computador Legacy.
> Ele só é oferecido em hardware Standard ou mais novo. No Legacy, escolha outra área de trabalho.

> [!SEE] jsc:install_a_desktop, jsc:desktop_program_names, jsc:eras
