---
section: peripherals
order: 74
icon: jsc:scanner
shows: [jsc:scanner]
covers_family: jsc:scanners
---
# Scanners

Um scanner lê o que está sobre o seu vidro para um arquivo, no computador na outra ponta do seu cabo de periférico. Há um scanner de mesa em cada era. O item fica como estava: escanear só o lê.

```scene
{"blocks": [{"state": "jsc:scanner[facing=south]", "x": 0, "y": 0, "z": 0}], "caption": "Um scanner. Arraste para girá-lo.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.4}}
```

A {{table}} mostra os scanners:

```table
{"caption": "Os scanners", "heads": ["Scanner", "Era", "Uma página leva"], "rows": [[{"words": "Pakard ScanJot"}, {"words": "Vintage"}, {"amount": 8, "unit": "s"}], [{"words": "Epsilon Perfecta 1240U"}, {"words": "Legacy"}, {"amount": 4, "unit": "s"}], [{"words": "Pakard ScanJot G4050"}, {"words": "Transition"}, {"amount": 2, "unit": "s"}], [{"words": "Epsilon Perfecta V600"}, {"words": "Standard"}, {"amount": 1, "unit": "s"}], [{"words": "Epsilon Perfecta V39"}, {"words": "Advanced"}, {"words": "0,5 s"}], [{"words": "Epsilon Perfecta V39 II"}, {"words": "Exa"}, {"words": "0,25 s"}]]}
```

O que você põe no vidro decide o arquivo que você recebe e o programa que o abre:

Table: O que ele lê

| Sobre o vidro | Arquivo | Abre no |
| --- | --- | --- |
| Livro escrito | `.book` | Editor |
| Livro e pena | .book, sem assinatura | Editor |
| Livro encantado | `.ench` | Editor |
| Mapa | `.map` | Paint |
| Papel Impresso | .txt, ou .pix para uma imagem | Editor, ou Paint |

1. Clique com o botão direito no scanner segurando o item para pô-lo sobre o vidro.
2. Abra o scanner e aperte ESCANEAR. A tampa se abre e ele lê página por página.
3. O arquivo fica na pasta de escaneados do sistema do computador.

Um scanner vira a frente para você quando você o coloca, e o cabo dele se conecta no meio da parte de trás; ou você o encosta no computador. Ele não recebe cabo de energia próprio. Para abri-lo, clique nele com a mão vazia, ou com qualquer coisa que ele não lê. A janela dele mostra o vidro, os botões ESCANEAR e PARAR, e em SALVA EM a pasta para onde o arquivo vai. Para pegar o item de volta, shift-clique nele no vidro para movê-lo para o seu inventário.

> [!DEFINE] Pasta de escaneados
> Onde um scanner põe os seus arquivos: Users/Public/Documents/Scans no Frames e no MC-DOS, e Documents/Scans na pasta pessoal no Linux, no FreeBSD e no UNIX System V.

Um .book começa com o seu título e o seu autor, e cada página sob o seu cabeçalho. Edite-o como quiser, e a Impressora de Grande Escala o imprime ([](jsc:large_scale_printer)); um sem assinatura volta impresso como livro e pena. Um .ench e um .map ficam selados ao mundo que os escaneou: alterados, ou levados para outro mundo, eles não imprimem mais. O Paint abre um .map para ver, e o salva como .pix.

## Como fazer

A bancada de cada era monta a sua própria versão ([](jsc:electronics_workbench)). Aqui está a receita de cada era, da mais antiga à mais nova.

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
> Coloque um livro, um mapa ou uma folha impressa sobre o vidro.

> [!PROBLEM] O jogo diz "Já há algo sobre o vidro".
> O vidro guarda um item por vez. Tire primeiro o item que está ali, pela janela do scanner.

> [!PROBLEM] O scanner diz SEM COMPUTADOR.
> Ligue-o a um computador com um cabo de periférico ([](jsc:peripheral_cables)).

> [!PROBLEM] O scanner diz SEM SISTEMA.
> O computador não tem sistema para guardar o arquivo: instale um.

> [!PROBLEM] O scanner diz DISCO CHEIO.
> Libere espaço no disco do computador.

> [!SEE] jsc:printers, jsc:large_scale_printer
