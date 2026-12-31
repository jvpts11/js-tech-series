---
section: choosing_a_distribution
order: 287
---
# ChromoOS

O ChromoOS é o sistema da Doodle para notebooks pequenos. Com o nome de ChromoOS Flex, ele também vai em qualquer computador da era Standard ou mais novo que tenha um processador x86-64 ou ARM64. Ele é leve, já abre com janelas, e o navegador dele é o Chromo.

A {{table}} resume o ChromoOS.

```table
{"caption": "O ChromoOS em resumo", "rows": [[{"words": "Era mínima do hardware"}, {"words": "Standard"}], [{"words": "Espaço em disco do sistema instalado"}, {"amount": 6144, "unit": "MB"}], [{"words": "Memória enquanto roda"}, {"amount": 768, "unit": "MB"}], [{"words": "Kernel"}, {"words": "linux"}], [{"words": "Área de trabalho"}, {"words": "ChromoOS"}], [{"words": "Gerenciador de pacotes"}, {"words": "apt"}]]}
```

```drawing jsc:desktop 97 O ChromoOS num computador Standard.
{"system":"jsc:chromo_os"}
```

> [!DEFINE] Estante
> A barra de baixo do ChromoOS, com o inicializador na esquerda, os apps fixados e os abertos no meio, e o status na direita.

O botão na esquerda da estante abre o inicializador. Digite para achar um app e aperte Enter para abrir o primeiro da lista. Para virar as páginas, use a roda do mouse ou as setas.

> [!DEFINE] Configurações rápidas
> O painel que sobe quando você clica no status: a rede, o Não perturbe, o volume, o brilho da tela, a memória em uso e, num notebook, a bateria.

O visual acompanha a era do computador. Num Standard a estante é escura e translúcida, num Advanced ela é clara, com os apps no meio, e num Exa ela volta a ser escura, com a hora bem grande em cima do papel de parede.

Alguns programas mudam de nome aqui: o Editor se chama Notas, o Monitor do Sistema é o Diagnóstico, o Reprodutor de Mídia é a Galeria e a ajuda é o Explorar.

## O Linux que vem dentro dele

O Terminal do ChromoOS é o de um Debian, então por ele você instala os programas do Mirror com o apt ([](jsc:apt)). Só não dá para trocar a área de trabalho: ele sempre abre a própria, e o apt nem oferece outra.

## O instalador

O ChromoOS vem num pen drive, que você consegue como a mídia de qualquer outro sistema ([](jsc:installing)). Inicie o computador por ele. O instalador tem uma página só, que pergunta tudo de uma vez: o que fazer, em qual disco e o nome do computador.

```drawing jsc:installer 97 A página única do ChromoOS Flex.
{"system":"jsc:chromo_os","page":"settings"}
```

Table: O que a primeira página oferece

| Escolha | O que faz |
| --- | --- |
| Instalar o ChromoOS Flex | Coloca o sistema no disco. Se o disco tem alguma coisa, ele pergunta antes de apagar. |
| Experimentar primeiro | Roda o sistema direto da mídia, como o Linux Mint faz ([](jsc:mint_install)). Nada muda no computador. |
| Recuperar o ChromoOS | Aparece quando o disco já tem o ChromoOS: grava o sistema de novo e mantém os arquivos. |

A página diz qual disco vai usar, e "Outro disco" troca. O ChromoOS não divide disco com outro sistema: ele ocupa tudo, e o que estava lá é apagado.

Dá para fazer tudo pelo teclado também: [[Cima]] e [[Baixo]] andam pelas escolhas, [[Page Up]] e [[Page Down]] trocam de disco, e [[Enter]] confirma.

Deu certo quando a página diz "O ChromoOS Flex está instalado". Tire o pen drive e aperte Reiniciar.

> [!DEFINE] Instalar o ChromoOS Flex
> O programa que aparece na área de trabalho quando você está experimentando o ChromoOS pela mídia. Ele abre o instalador ali mesmo.

## Se algo der errado

> [!PROBLEM] A página diz "Este PC não tem disco para ele."
> Nenhum disco do computador tem 6.144 MB para ele. Coloque um maior.

> [!PROBLEM] Um programa feito para os Frames ou para telefone não instala.
> O ChromoOS roda o que é feito para Linux. Veja o que o Mirror tem para ele com apt search.

> [!SEE] jsc:chromo_os_care, jsc:distributions, jsc:installing
