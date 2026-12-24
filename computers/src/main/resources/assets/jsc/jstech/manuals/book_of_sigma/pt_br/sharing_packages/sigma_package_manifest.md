---
section: sharing_packages
order: 493
---
# O que um pacote diz sobre si mesmo

Um pacote é um programa embrulhado para outra pessoa usar: com ele, qualquer computador da rede instala o seu programa pelo nome, como instala qualquer outro. Dentro dele vão os arquivos do programa e uma descrição curta, que se chama manifesto. Esta página é sobre o manifesto. Depois dele, você monta o pacote ([](jsc:sigma_build_package)) e publica no [Mirror](jsc:mirror), o serviço de pacotes da rede ([](jsc:sigma_publish_mirror)).

Quem empacota é o comando sgpack, no prompt, que vem junto com o Sigma Runtime ([](jsc:sigma_installing)). Ou então deixe por conta do Virtual Studio: Empacotar, no menu Compilar, compila o projeto de inicialização e empacota o resultado ([](jsc:virtual_studio)).

O manifesto é um arquivo de texto chamado package.cpk, na pasta do seu projeto. Cada linha tem uma coisa só: uma chave, dois-pontos e o valor, como name: shop. Você também pode escrever ele na mão, que o jogo lê do mesmo jeito. Tanto faz escrever as chaves em maiúsculas ou minúsculas. Uma linha sem dois-pontos é ignorada, e uma que começa com cerquilha (#) também.

Um manifesto inteiro fica assim:

```conf package.cpk
name: shop
version: 1.0.0
house: Alex
entry: shop.asm
icon: box
ram: 1
about: Lists what the network sells
file: shop.asm
file: prices.csv
```

Se o jogo não conhece uma chave, ele passa por ela sem reclamar. Por isso, um manifesto escrito para uma versão mais nova continua sendo lido aqui, só que sem as novidades. A linha ram serve só de informação: o jogo não recusa um pacote em um computador pequeno.

A {{table}} mostra as chaves de um manifesto.

Table: As chaves de um manifesto

| Chave | O que guarda |
| --- | --- |
| `name` | O nome do pacote: letras minúsculas, dígitos e traços, no máximo 32 caracteres. |
| `version` | Três números separados por pontos, como 1.0.0. Cada um tem de 1 a 4 dígitos. |
| `house` | Quem fez: o seu nome, ou o da sua empresa de software. Ele aparece ao lado do pacote no Mirror, e é por ele que um repositório de jogadores sabe se você pode publicar. |
| `entry` | O programa que o pacote roda: uma listagem que termina em .asm, ou o que a compilação de um projeto gerou, como bin/Release/shop.exe. Ele também precisa estar em uma linha file. |
| `icon` | Um dos oito ícones abaixo. Sem esta linha, é o gear. |
| `ram` | A memória que o pacote pede, em megabytes: um número inteiro, de 1 para cima. |
| `about` | Uma linha sobre o pacote, se você quiser. O Mirror mostra ela no lugar do nome e da versão. |
| `kind` | O que o pacote é: program, se você não escrever a linha. Nos pacotes de sistema, de desktop e de app de telefone, a própria compilação escreve system, desktop ou app para você. |
| `file` | Uma linha para cada arquivo que vai no pacote, com o caminho dele lá dentro. |

O ícone é um dos oito desenhos que o jogo já tem: gear (engrenagem), chart (gráfico), box (caixa), bell (sino), wrench (chave), flask (frasco), eye (olho) e clock (relógio). Um pacote não pode trazer um desenho próprio.

## Começando com o sgpack init

Na pasta em que você está trabalhando, digite sgpack init e um nome. O jogo passa o nome para minúsculas. Se você não digitar nenhum, o pacote se chama program. O comando grava o package.cpk nessa pasta.

1. Digite sgpack init shop e aperte [[Enter]].
2. Abra o package.cpk e mude o que for preciso: o seu nome na linha house, e uma linha file para cada arquivo que o programa lê.

Table: O que o sgpack init escreve

| Chave | O valor que ele escreve |
| --- | --- |
| `name` | O nome que você digitou, em minúsculas, ou program. |
| `version` | `1.0.0` |
| `house` | O nome do computador, ou unsigned se ele não tiver um. |
| `entry` | O programa que você digitou depois do nome. Sem ele, o próprio nome com .asm no fim, como shop.asm. |
| `icon` | `gear` |
| `ram` | `1` |
| `file` | Só o arquivo da entrada. |

Depois do nome, você pode dizer qual programa ele vai rodar, como em sgpack init shop bin\\Release\\shop.exe. Um programa compilado para .exe ou .app é a melhor escolha, porque roda até em um computador sem o Sigma Runtime. Já uma listagem nem instala sem ele.

O comando não passa por cima de um manifesto que já existe. Ele responde "package.cpk já está aqui; edite-o, ou apague-o para recomeçar". Mas, se você disser um programa, ele mantém o manifesto e só troca o programa que estava lá pelo novo.

> [!DEFINE] Pacote
> Um programa guardado em um arquivo de texto só, com o manifesto e todos os arquivos dele.

> [!DEFINE] Manifesto
> O arquivo de texto package.cpk, que descreve um pacote: o nome, a versão, a entrada e os arquivos.

> [!DEFINE] Listagem
> O arquivo .asm que o compilador gera a partir do código-fonte.

## Se algo der errado

> [!PROBLEM] O prompt não conhece o sgpack.
> Este computador não tem o Sigma Runtime. Instale ele primeiro ([](jsc:sigma_installing)).

> [!PROBLEM] Aparece package.cpk: name: precisa ser letras minúsculas, dígitos ou traços; recebido "My Shop".
> Escreva o nome em minúsculas, só com letras, dígitos e traços, como my-shop.

> [!PROBLEM] Aparece package.cpk: version: precisa parecer com 1.0.0; recebido "1.0".
> Escreva três números separados por pontos, como 1.0.0.

> [!PROBLEM] Aparece package.cpk: entry: nomeie a listagem que o pacote executa.
> Escreva o nome do arquivo da listagem na linha entry, como shop.asm.

> [!PROBLEM] Aparece package.cpk: entry: precisa ser uma listagem compilada; recebido "shop.sgs".
> Compile o código primeiro ([](jsc:sigma_compile)) e use o nome do .asm que saiu. Ou compile o projeto e use o programa que ficou na pasta bin dele.

> [!PROBLEM] Aparece package.cpk: files: precisa incluir a entrada, "shop.asm".
> Acrescente uma linha file com o mesmo nome da entrada.

> [!PROBLEM] Aparece package.cpk: icon: precisa ser um de gear, chart, box, bell, wrench, flask, eye, clock; recebido "star".
> Escolha um dos oito ícones: gear, chart, box, bell, wrench, flask, eye ou clock.

> [!PROBLEM] Aparece package.cpk: ram: um pacote precisa de pelo menos um megabyte para rodar.
> Escreva 1, ou um número inteiro maior, na linha ram.

> [!PROBLEM] Aparece package.cpk: files: um pacote sem nenhum arquivo dentro não é um pacote.
> Acrescente uma linha file para cada arquivo que vai no pacote.

> [!SEE] jsc:sigma_build_package, jsc:sigma_sharing_errors
