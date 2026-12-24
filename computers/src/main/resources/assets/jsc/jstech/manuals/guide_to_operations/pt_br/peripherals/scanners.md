---
section: peripherals
order: 74
icon: jsc:scanner
shows: [jsc:scanner]
covers_family: jsc:scanners
---
# Scanners

O scanner lê o que você coloca no vidro dele e transforma num arquivo, no computador que está do outro lado do cabo periférico. Junto com uma impressora, ele serve para copiar livros, mapas e livros encantados, e um livro escaneado ainda pode ser editado. O item não é gasto, já que o scanner só lê. Tem um scanner de mesa em cada era.

```scene
{"blocks": [{"state": "jsc:scanner[facing=south]", "x": 0, "y": 0, "z": 0}], "caption": "Um scanner. Arraste para girar.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.4}}
```

A {{table}} mostra os scanners:

```table
{"caption": "Os scanners", "heads": ["Scanner", "Era", "Tempo por página"], "rows": [[{"words": "Pakard ScanJot"}, {"words": "Vintage"}, {"amount": 8, "unit": "s"}], [{"words": "Epsilon Perfecta 1240U"}, {"words": "Legacy"}, {"amount": 4, "unit": "s"}], [{"words": "Pakard ScanJot G4050"}, {"words": "Transition"}, {"amount": 2, "unit": "s"}], [{"words": "Epsilon Perfecta V600"}, {"words": "Standard"}, {"amount": 1, "unit": "s"}], [{"words": "Epsilon Perfecta V39"}, {"words": "Advanced"}, {"words": "0,5 s"}], [{"words": "Epsilon Perfecta V39 II"}, {"words": "Exa"}, {"words": "0,25 s"}]]}
```

O tipo de arquivo, e o programa que abre ele, dependem do que você colocou no vidro:

Table: O que ele lê

| No vidro | Arquivo | Abre no |
| --- | --- | --- |
| Livro escrito | `.book` | Editor |
| Livro e pena | .book, sem assinatura | Editor |
| Livro encantado | `.ench` | Editor |
| Mapa | `.map` | Paint |
| Papel Impresso | .txt, ou .pix se for uma imagem | Editor, ou Paint |

1. Clique com o botão direito no scanner, com o item na mão, para colocar ele no vidro.
2. Abra o scanner e aperte ESCANEAR. A tampa abre e ele lê uma página de cada vez.
3. Pronto, o arquivo está na pasta de scans do sistema do computador.

Quando você coloca o scanner, a frente dele vira para você e o cabo encaixa no meio da parte de trás, ou você encosta ele no computador. Cabo de energia ele não usa. Para abrir a janela, clique com a mão vazia, ou com qualquer coisa que ele não leia. Nela você vê o vidro, os botões ESCANEAR e PARAR e, em SALVA EM, a pasta para onde o arquivo vai. Para pegar o item de volta, dê um shift-clique nele e ele vai do vidro para o seu inventário.

> [!DEFINE] Pasta de scans
> Onde o scanner guarda os arquivos: uma pasta chamada Scans, junto com os documentos do sistema, criada na primeira vez que precisa.

A {{table}} mostra onde ela fica em cada sistema.

Table: A pasta de scans em cada sistema

| Sistema | Pasta |
| --- | --- |
| Frames 95 | `My Documents\Scans` |
| Frames XP | `Documents and Settings\player\My Documents\Scans` |
| Frames 7 a 12, e MC-DOS | `Users\Public\Documents\Scans` |
| Linux, FreeBSD e UNIX System V | `Documents/Scans`, na pasta pessoal |

Um .book começa com o título e o autor, e depois vem cada página com o cabeçalho dela. Você pode editar à vontade e mandar imprimir na Impressora de Grande Escala ([](jsc:large_scale_printer)). Se o livro escrito sair do jeito que foi escaneado, ele continua com o autor original, mas se você mudar alguma coisa, ele sai assinado por quem imprimiu. Um sem assinatura volta como livro e pena. Já um mapa sai em qualquer impressora, em cima de um mapa vazio ([](jsc:printers)). Os arquivos .ench e .map são lacrados para o mundo em que foram escaneados: se forem alterados, ou levados para outro mundo, não imprimem mais. No Paint dá para abrir um .map só para olhar, e salvar ele como .pix.

## Como fazer

A bancada de cada era monta o scanner dela ([](jsc:electronics_workbench)). Aqui está a receita de cada era, da mais antiga à mais nova.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_scanner
```

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_scanner
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_scanner
```

```recipes
type: jsc:standard_electronics
making: jsc:scanner
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_scanner
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_scanner
```

## Se algo der errado

> [!PROBLEM] O scanner diz VIDRO VAZIO.
> Coloque um livro, um mapa ou uma folha impressa no vidro.

> [!PROBLEM] O jogo diz "Já há algo sobre o vidro".
> Só cabe um item de cada vez. Tire pela janela do scanner o que já está lá.

> [!PROBLEM] O scanner diz SEM COMPUTADOR.
> Ligue ele a um computador com um cabo periférico ([](jsc:peripheral_cables)).

> [!PROBLEM] O scanner diz SEM SISTEMA.
> O computador não tem um sistema com pastas para guardar o arquivo, então instale um ([](jsc:installing)). O MC-NET não tem pastas, por isso não recebe scans.

> [!PROBLEM] O scanner diz DISCO CHEIO.
> Libere espaço no disco do computador.

> [!PROBLEM] O scanner diz NÃO SALVO.
> O sistema não conseguiu gravar o arquivo: ou tem um sistema sendo instalado naquele disco, ou o scan ficou maior do que cabe num arquivo. Espere a instalação acabar e escaneie de novo.

> [!PROBLEM] O scanner diz DESATIVADO.
> O computador desativou ele. Ative de novo ([](jsc:disable_device)).

> [!SEE] jsc:printers, jsc:large_scale_printer
