---
section: dos_basics
order: 203
---
# O prompt, as unidades e os caminhos

No MC-DOS não tem janela nem ícone: tudo se faz digitando. O prompt é a linha em que ele espera você, e nela você escreve um comando e aperta [[Enter]]. O prompt também diz onde você está: mostra a pasta atual e um sinal de maior que. Na raiz do disco do sistema aparece C:\\>, e dentro de uma pasta chamada SYSTEM aparece C:\\SYSTEM>. O comando vale para a pasta que o prompt mostra, a não ser que você diga outro lugar.

Para começar bastam duas palavras: dir, que mostra o que tem na pasta, e help, que explica todos os comandos.

Cada disco e cada unidade tem uma letra seguida de dois-pontos, como C:. Para ir de uma unidade para outra, digite só a letra e os dois-pontos, por exemplo D:, e você cai na raiz dela. O MC-DOS não guarda em que pasta você estava em cada unidade, então toda troca começa da raiz.

A {{table}} mostra quem fica com cada letra.

Table: As letras de unidade

| Letra | Qual unidade é |
| --- | --- |
| `C:` | O disco, ou a partição de um disco, por onde o MC-DOS ligou. |
| `A: e B:` | As duas primeiras unidades de disquete. Uma terceira pega uma letra de D: em diante. |
| D: em diante | Os outros discos dos slots e as partições deles, e depois as outras unidades: os leitores, as baias da Dock Station e as da frente do gabinete. |

Cada unidade pega a menor letra livre do tipo dela quando entra no computador pela primeira vez, e fica com ela. Uma unidade de disquete que já tinha outra letra num mundo mais antigo continua com a que tinha.

As unidades removíveis são as que você liga ao computador ([](jsc:drives)), e os discos de dados são os que ficam nos slots dele ([](jsc:disks)). Uma partição num sistema de arquivos que o MC-DOS não lê, como as que o Linux faz, fica sem letra.

A {{table}} mostra o que dá para digitar no lugar de um caminho.

Table: O que digitar no prompt

| Digitado | O que significa |
| --- | --- |
| `D:` | Vai para a unidade D:, na raiz dela. |
| `D:DIR` | A pasta DIR na raiz da unidade D:. |
| `\` | A raiz da unidade atual. |
| `\DIR` | A pasta DIR na raiz da unidade atual. |
| `..` | A pasta de cima. Na raiz ele não sai do lugar, e não dá erro. |

O caminho é o endereço completo de um arquivo ou de uma pasta: a unidade, as pastas e o nome. As pastas podem ser separadas por barra invertida ou por barra normal, então C:\\DOS\\README.TXT e C:/DOS/README.TXT são o mesmo arquivo.

Quando você digita só uma palavra, o MC-DOS procura primeiro um comando com esse nome, dele mesmo ou de um programa instalado. Se não acha, procura um arquivo em lote na pasta em que você está, que é um arquivo terminado em .BAT com um comando por linha. Por último ele procura um programa que você compilou, primeiro na pasta atual e depois nas pastas do caminho de pesquisa, a lista guardada em PATH.

Já para rodar um programa que está em outra pasta, digite o caminho inteiro, como C:\\TOOLS\\HELLO.

Para mexer com pastas existem quatro comandos: dir lista o que tem na pasta, cd mostra a pasta atual ou entra em outra, mkdir cria uma pasta e rmdir apaga uma pasta vazia. Todos estão explicados em [Trabalhando com arquivos e pastas](jsc:working_with_files).

Aperte [[Tab]] e o prompt completa a palavra que você está digitando: um comando no começo da linha, uma pasta depois de cd, um arquivo ou uma pasta depois de type. Se mais de um nome serve, cada toque mostra o próximo, e [[Shift]]+[[Tab]] volta ao anterior. Ele mostra um nome por vez, nunca uma lista. O [[Esc]] traz de volta o que você tinha digitado.

Para ler a página de um comando ali mesmo no prompt, digite o nome dele, um espaço e /?. Já help dir abre a página do dir na ajuda em tela cheia ([](jsc:dos_help)).

```drawing jsc:console 97 O prompt mostra a pasta em que você está.
{"system":"jsc:mc_dos","lines":["C:\\>CD DOS",""],"prompt":"C:\\DOS>","zoom":2}
```

> [!DEFINE] Prompt
> A linha em que o MC-DOS espera um comando. Ela mostra a pasta atual e um sinal de maior que.

> [!DEFINE] Letra da unidade
> O nome de um disco ou de uma unidade no MC-DOS: uma letra e dois-pontos, como C:.

> [!DEFINE] Caminho
> O endereço completo de um arquivo ou de uma pasta: a unidade, as pastas e o nome.

> [!DEFINE] Caminho de pesquisa
> A lista de pastas em que o MC-DOS procura um programa quando você digita só o nome dele.

## Se algo der errado

> [!PROBLEM] O prompt diz "Comando ou nome de arquivo inválido".
> Não existe comando nem programa com esse nome na pasta em que você está, nem no caminho de pesquisa. Confira se escreveu certo, ou digite o caminho inteiro, como C:\\TOOLS\\HELLO. O resto está em [Encontrando um comando](jsc:finding_a_command).

> [!PROBLEM] O prompt diz "E:\\ O sistema não pode encontrar a unidade especificada."
> A máquina não tem unidade com essa letra. Digite uma das letras da {{table:-2}}.

> [!PROBLEM] O prompt diz "D:\\ O dispositivo não está pronto."
> A unidade está vazia. Coloque um disco ou uma mídia nela ([](jsc:drives)).

> [!PROBLEM] O prompt diz "nenhum disco de sistema ou SO instalado".
> O disco do sistema foi tirado do computador. Coloque ele de volta no slot, ou instale o MC-DOS em outro disco ([](jsc:dos_install)).

> [!PROBLEM] O prompt diz "O sistema não pode encontrar o caminho especificado."
> Essa pasta não existe. Liste a pasta com dir e digite o nome de novo.

> [!PROBLEM] O prompt diz "O diretório não está vazio."
> Apague primeiro os arquivos que estão na pasta, e só depois a pasta, com rmdir.

> [!SEE] jsc:working_with_files, jsc:paths_and_drives
