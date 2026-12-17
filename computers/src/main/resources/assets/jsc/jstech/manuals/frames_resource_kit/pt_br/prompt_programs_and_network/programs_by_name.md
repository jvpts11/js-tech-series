---
section: prompt_programs_and_network
order: 249
---
# Abrir programas pelo nome

No Prompt de Comando você abre um programa na sua janela pelo nome do arquivo de onde ele roda, como faz a caixa Executar do menu Iniciar: o taskmgr abre o Gerenciador de Tarefas ao lado do prompt, o notepad o editor. A janela abre na área de trabalho; o prompt fica onde estava.

| Nome | O que abre |
| --- | --- |
| `taskmgr` | O Gerenciador de Tarefas |
| `diskmgmt.msc` | O Gerenciamento de Disco |
| `devmgmt.msc` | O Gerenciador de Dispositivos |
| `control` | As configurações |
| `explorer` | O gerenciador de arquivos |
| `calc` | A calculadora |
| `notepad` | O editor |
| `mspaint` | O Paint |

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

O Megashell é o segundo shell do Frames, com os seus cmdlets e os seus próprios scripts. Você o inicia na mesma janela com megashell, e o exit leva você de volta ao Prompt de Comando. O Frames 95 reiniciado no modo MC-DOS fica no seu prompt até você digitar win, que inicia a máquina de novo no Frames.

```command
id: jsc:command/frames/megashell
```

```command
id: jsc:command/frames/win
```

> [!SEE] jsc:software_verbs
