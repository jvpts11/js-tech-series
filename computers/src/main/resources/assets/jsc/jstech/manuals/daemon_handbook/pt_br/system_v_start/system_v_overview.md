---
section: system_v_start
order: 349
---
# O que é o UNIX System V

O UNIX System V é o mais antigo dos sistemas UNIX, e o que um computador da primeira era consegue rodar. Nele você trabalha num prompt: digita um comando, o sistema responde, e os seus arquivos ficam em pastas. A versão dele é a 3.2.

Ele foi feito para máquinas pequenas. Ocupa 10 megabytes (MB) de disco e 2 MB de memória enquanto roda, e mesmo assim roda vários programas ao mesmo tempo. O preço disso é que os programas só vêm de mídias: ele não tem gerenciador de pacotes, então não dá para instalar nada do Mirror ([](jsc:programs)).

```table
{"caption": "O UNIX System V em resumo", "rows": [[{"words": "Versão"}, {"words": "3.2"}], [{"words": "Era de hardware"}, {"words": "Vintage, a primeira era, ou mais nova"}], [{"words": "Espaço no disco"}, {"amount": 10, "unit": "MB"}], [{"words": "Memória que o sistema usa enquanto roda"}, {"amount": 2, "unit": "MB"}], [{"words": "Mídia de instalação"}, {"words": "Disquete, lido por uma Unidade de Disquete"}], [{"words": "Shell"}, {"words": "sh"}], [{"words": "Gerenciador de pacotes"}, {"words": "Nenhum: os programas vêm de mídias"}], [{"words": "Casa de software"}, {"words": "Bellwether Labs"}], [{"words": "Área de trabalho"}, {"words": "CDE (Common Desktop Environment), instalado como programa, da era Legacy em diante"}]]}
```

> [!DEFINE] Mídia de instalação
> Um item que carrega os arquivos de um sistema ou de um programa. Você coloca ela numa unidade ligada ao computador, e o sistema lê dali.

Para ter o System V, você precisa do disquete dele, de uma Unidade de Disquete e de um disco com espaço, e o instalador faz o resto em alguns minutos ([](jsc:system_v_installer)). Depois disso o computador inicia nele sozinho.

## Ligando

Quando liga, o sistema mostra algumas linhas, sempre na mesma ordem, e a última diz que ele está pronto.

```table
{"caption": "As linhas da inicialização", "heads": ["Linha", "O que ela diz"], "rows": [[{"literal": "UNIX System V Release 3.2"}, {"words": "O nome e a versão do sistema."}], [{"literal": "Copyright (c) 1984, 1986, 1987 Bellwether Labs"}, {"words": "O aviso da casa de software."}], [{"literal": "All Rights Reserved"}, {"words": "O fim do aviso."}], [{"literal": "Total real memory     = <n>"}, {"words": "A memória que o computador tem, em bytes."}], [{"literal": "Available memory      = <n>"}, {"words": "A memória que sobra depois que o kernel separa a parte dele, em bytes."}], [{"literal": "The system is coming up.  Please wait."}, {"words": "O sistema está ligando."}], [{"literal": "/dev/root: clean"}, {"words": "O disco do sistema passou na verificação."}], [{"literal": "The system is ready."}, {"words": "O prompt já vai aparecer."}]]}
```

Depois delas o terminal cumprimenta você, já com a sessão do player aberta, e o prompt fica esperando o primeiro comando. Digite help para ver o que dá para digitar.

Quando você desliga, ele primeiro mostra um aviso em inglês, como nos UNIX de verdade: "THE SYSTEM IS BEING SHUT DOWN NOW ! ! !", e depois "Log off now or risk your files being damaged."

A última linha diz "The system is down." quando ele desliga, ou "The system is being restarted." quando ele volta logo em seguida.

## As pastas

A sua pasta pessoal é a /usr/player, porque neste sistema as pessoas ficam dentro de /usr. Dentro dela estão Desktop e Documents.

Os programas que você instala vão para /usr/bin, e os arquivos do próprio sistema ficam em bin, boot, etc, lib e sbin, na raiz. Não mexa nesses: sem alguns deles, como o /sbin/init, o computador não liga mais. Quando tem uma mídia numa unidade, os arquivos dela aparecem em /mnt com a letra da unidade, como /mnt/d.

## Os comandos

Quase todos os comandos do shell do UNIX funcionam aqui, e [o shell](jsc:shell_prompt) explica cada um. Dois só existem neste sistema: o installpkg, que instala um programa de uma mídia, e o pace, o sistema de menus. Os dois têm página própria ([](jsc:installpkg), [](jsc:pace)). Ele também vem com dois jogos: [](jsc:snake) e [](jsc:kubiki).

O [[Tab]] termina a palavra que você está digitando, seja um comando, uma pasta ou um arquivo. Quando vários nomes servem, ele passa de um para o outro e mostra todos embaixo da sua linha. Depois de installpkg, ele oferece os programas das mídias que estão nas unidades.

> [!DEFINE] PACE
> O sistema de menus do UNIX System V, com os menus em quadros uns por cima dos outros.

Table: Comandos que este sistema não tem

| Comando | De qual sistema é | O que usar aqui |
| --- | --- | --- |
| `ee` | FreeBSD | `vi` |
| `info` | Linux | `man` |
| `lspci, lsusb` | Linux | `devices`, para o que está ligado ao computador |
| `pciconf, usbconfig` | FreeBSD | `devices`, para o que está ligado ao computador |

## Se algo der errado

> [!PROBLEM] O prompt diz "comando não encontrado: NOME", ou "NOME: não encontrado".
> O primeiro aparece quando o comando é de outro sistema, como os da {{table:-1}}, e o segundo quando ele não conhece a palavra. Digite help para ver os comandos que este sistema tem.

> [!PROBLEM] O sistema abre num prompt, e você esperava uma área de trabalho.
> A área de trabalho é um programa que você instala. Num computador Legacy ou mais novo, instale o CDE ([](jsc:cde_on_system_v)) e reinicie o computador. No prompt, o pace já dá menus para você usar.

> [!PROBLEM] O computador inicia outro sistema que está no mesmo disco.
> Quem decide é a partição ativa. Escolha o System V no Menu de Inicialização do firmware, ou deixe a partição dele ativa com o fdisk ([](jsc:two_systems_on_a_disk)).

> [!SEE] jsc:installing, jsc:the_systems, jsc:shell_prompt
