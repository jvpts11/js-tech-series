---
section: prompt_programs_and_network
order: 249
---
# Abrindo programas pelo nome

No Prompt de Comando você abre a janela de um programa digitando o nome do arquivo dele, como na caixa Executar do Menu Iniciar: taskmgr abre o Gerenciador de Tarefas, e notepad abre o editor. A janela aparece na área de trabalho e o prompt continua onde estava. É bom para não sair procurando uma ferramenta pelos menus.

A {{table}} mostra os nomes. Cada um só existe nas edições que têm o programa, e só enquanto ele está no computador: o Paint, por exemplo, precisa ser instalado antes ([](jsc:software_verbs)).

Table: Os nomes, e o que cada um abre

| Nome | O que abre | A partir de |
| --- | --- | --- |
| `taskmgr` | O Gerenciador de Tarefas ([](jsc:task_manager)) | Frames XP |
| `diskmgmt.msc` | O Gerenciamento de Disco ([](jsc:prompt_partitions)) | Frames XP |
| `devmgmt.msc` | O Gerenciador de Dispositivos ([](jsc:device_manager)) | Frames XP |
| `services.msc` | O Serviços ([](jsc:services)) | Frames XP |
| `eventvwr` | O Visualizador de Eventos ([](jsc:event_viewer)) | Frames XP |
| `wf.msc` | O Frames Firewall com Segurança Avançada ([](jsc:firewalls)) | Frames 7 |
| `control` | As configurações | Frames 95 |
| `explorer` | O gerenciador de arquivos | Frames 95 |
| `calc` | A calculadora | Frames 95 |
| `notepad` | O editor | Frames 95 |
| `mspaint` | O Paint, depois de instalado | Frames 95 |

Para qualquer outro programa, digite run e o nome que aparece embaixo do ícone dele, como run Calculadora. O run sozinho lista os programas que ele pode abrir.

```command
id: jsc:command/frames/taskmgr
```

```command
id: jsc:command/frames/diskmgmt.msc
```

```command
id: jsc:command/frames/devmgmt.msc
```

```command
id: jsc:command/frames/eventvwr
```

```command
id: jsc:command/frames/control
```

```command
id: jsc:command/frames/explorer
```

```command
id: jsc:command/frames/calc
```

```command
id: jsc:command/frames/notepad
```

```command
id: jsc:command/frames/mspaint
```

## O Megashell e o modo MC-DOS

O Megashell é o segundo shell do Frames, do Frames 7 em diante, com comandos próprios, chamados cmdlets, e scripts próprios. Digite megashell, e a mesma janela vira um Megashell; o exit traz você de volta para o Prompt de Comando. Os comandos do prompt também funcionam nele.

```command
id: jsc:command/frames/megashell
```

O Frames 95 pode reiniciar no modo MC-DOS, pela janela de desligar dele ([](jsc:shutting_down)). Aí ele fica no prompt do MC-DOS, sem área de trabalho, até você digitar win, que liga a máquina de novo no Frames.

```command
id: jsc:command/frames/win
```

## Se algo der errado

> [!PROBLEM] O prompt não conhece o nome.
> Esta edição do Frames não tem esse programa, ou ele não está instalado. Procure ele no Menu Iniciar ([](jsc:start_menus)).

> [!PROBLEM] O run diz: "Programa inexistente: NOME (digite 'run' para listá-los)"
> O nome não está escrito como aparece na área de trabalho. Digite run sozinho e copie o nome da lista.

> [!SEE] jsc:software_verbs, jsc:frames_program_list
