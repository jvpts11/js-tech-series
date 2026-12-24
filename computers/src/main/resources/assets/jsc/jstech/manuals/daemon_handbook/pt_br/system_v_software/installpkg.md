---
section: system_v_software
order: 351
---
# Instalando um programa pela mídia

O installpkg instala um programa no UNIX System V pela mídia em que ele vem: um disquete, um disco ou um pen drive. Este sistema não tem gerenciador de pacotes e não alcança o Mirror, então todo programa que você quiser nele chega por aqui.

Você precisa da mídia do programa e de uma unidade que leia ela, no gabinete ou ligada ao computador ([](jsc:drives)). As mídias não têm receita: você acha nas construções abandonadas ou compra do Programador ([](jsc:programs)). A dica de uma mídia lista os comandos que instalam o programa dela: se o installpkg está ali, o programa roda no UNIX System V.

1. Coloque a mídia do programa na unidade.
2. Digite installpkg e aperte [[Enter]]. Com uma mídia só, não precisa dizer mais nada: ele instala o que está nela.
3. Se ele listar vários pacotes, é porque tem mais de uma mídia. Digite installpkg e o nome do que você quer, como em installpkg cde.
4. Espere a instalação. A linha que começa com "Configurando" diz o nome do programa e a mídia.
5. Digite o nome do programa para rodar.

Deu certo quando o arquivo dele está em /usr/bin. Ele também aparece nos menus do PACE, em Programas ([](jsc:pace)). Depois disso você pode tirar a mídia e usar em outro computador.

Enquanto a mídia está na unidade, os arquivos dela aparecem em /mnt com a letra da unidade. Você não precisa mexer neles para instalar nada.

```command
id: jsc:command/unix/installpkg
```

## O que ele diz

A {{table}} explica as linhas que o installpkg mostra.

Table: O que a tela diz

| O que você vê | O que quer dizer |
| --- | --- |
| `Instalando o pacote <nome>.` | A instalação começou. |
| `Configurando <nome> (mídia: o disquete) ...` | O programa está sendo instalado, da mídia que ele diz. |
| `Os pacotes a seguir estão na mídia das unidades:` | Tem mais de uma mídia. Digite installpkg e o nome que você quer. |
| `Este computador ainda está configurando <nome>.` | Outra instalação ainda não acabou. Espere ela terminar. |
| `<nome> já está instalado.` | Este computador já tem o programa. |
| `<nome> precisa de hardware <era> ou mais novo. Este computador é <era>.` | O computador é mais antigo que o programa. Use um mais novo. |
| `<nome> roda em <lista>, não em <sistema>.` | O programa foi feito para outros sistemas. |
| `<nome> precisa de <n> MB livres no disco. Há <m> MB.` | Libere espaço, ou use um disco maior. |
| `<nome> não pode ser instalado no sistema ou hardware deste computador.` | O programa não serve para este sistema ou para este hardware. |

## Se algo der errado

> [!PROBLEM] A tela diz "installpkg: nenhuma mídia de pacote em uma unidade".
> Coloque a mídia do programa numa unidade que leia ela, ligada a este computador, e tente de novo. A mídia de um sistema não conta: o installpkg só instala programas.

> [!PROBLEM] A tela diz "installpkg: <nome>: nenhum pacote assim na mídia das unidades".
> Digite só installpkg para ver o que as mídias têm, e depois digite o nome do jeito que a lista mostra.

> [!PROBLEM] A tela diz "<nome> precisa de hardware <era> ou mais novo."
> Use um computador dessa era ou de uma mais nova. Os programas da era Vintage, que vêm em disquete, rodam em todos.

> [!SEE] jsc:programs, jsc:drives, jsc:installing
