---
section: shell_commands
order: 263
---
# A área de trabalho pelo prompt

Um terminal numa janela consegue abrir coisas na área de trabalho em volta dele. Diga um arquivo, e ele abre no programa que cuida daquele tipo, como num clique duplo. Diga uma pasta, e ela abre no gerenciador de arquivos. Esses comandos precisam de uma área de trabalho, e funcionam num terminal dentro dela.

## Abrindo um arquivo ou uma pasta

O xdg-open abre o que você disser nos Linux, nos BSDs e no Solarix. O open faz a mesma coisa em todo Unix, e é a palavra dos Quinces. Então xdg-open notes.txt abre as suas anotações no editor, e xdg-open . abre a pasta em que você está.

```command
id: jsc:command/linux/xdg-open
```

```command
id: jsc:command/linux/open
```

## O gerenciador de arquivos pelo nome

Cada área de trabalho tem um gerenciador de arquivos, e o nome dele é um comando. Digite só o nome para abrir uma janela na sua pasta pessoal, ou coloque uma pasta depois para abrir nela. A {{table}} mostra qual é o da sua.

Table: O gerenciador de arquivos de cada área de trabalho

| Comando | A área de trabalho que vem com ele |
| --- | --- |
| `nautilus` | GNOME |
| `konqueror` | KDE 2 e KDE 3 |
| `dolphin` | KDE 4 e Plasma |
| `nemo` | Cinnamon |
| `dtfile` | CDE |
| `filemgr` | OpenWindows |

```command
id: jsc:command/linux/nautilus
```

```command
id: jsc:command/linux/konqueror
```

```command
id: jsc:command/linux/dolphin
```

```command
id: jsc:command/linux/nemo
```

```command
id: jsc:command/linux/dtfile
```

```command
id: jsc:command/linux/filemgr
```

## Iniciando a área de trabalho

Não existe um comando que inicia a área de trabalho: ela sobe junto com o sistema. O startx só avisa isso, ou diz quais você pode instalar quando o computador não tem nenhuma ([](jsc:install_a_desktop)).

```command
id: jsc:command/linux/startx
```

## Se algo der errado

> [!PROBLEM] O shell não encontra o xdg-open, ou o nautilus.
> O computador não tem área de trabalho, ou tem outra, com outro gerenciador de arquivos. Use ls e cat para ver arquivos pelo prompt ([](jsc:file_commands)).

> [!PROBLEM] A resposta diz que o arquivo não existe.
> Confira o nome com ls. Um nome com espaço vai entre aspas.

> [!SEE] jsc:file_commands, jsc:install_a_desktop
