---
section: desktop_settings
order: 213
icon: jsc:monitor
---
# As Configurações e o Painel de Controle

É nas Configurações que você ajusta o Frames do seu jeito: a aparência, o som, a rede e os discos. À esquerda fica a lista de páginas, e a que você escolhe abre à direita. O programa se chama Configurações em todas as edições menos no Frames 7, onde o nome dele é Painel de Controle. Ele já vem com o sistema, e cada computador guarda os próprios ajustes.

O Frames 7 e o Frames 10 abrem numa página inicial: no 7 ela é uma lista de categorias, e no 10 é uma grade de blocos. As outras edições já abrem na primeira página da lista, Personalizar.

```drawing jsc:desktop 97 O Painel de Controle, a página inicial das Configurações no Frames 7.
{"system":"jsc:frames_7","windows":[{"program":"jsc:settings","x":6,"y":6,"w":330,"h":210,"example":"machine"}],"zoom":1.5,"zoom_x":0,"zoom_y":0}
```

```drawing jsc:desktop 97 As Configurações no Frames 11, abertas em Personalizar.
{"system":"jsc:frames_11","windows":[{"program":"jsc:settings","x":6,"y":6,"w":330,"h":210,"example":"machine"}],"zoom":1.5,"zoom_x":0,"zoom_y":0}
```

A {{table}} mostra as páginas das Configurações.

Table: As páginas das Configurações

| Página | O que você faz nela |
| --- | --- |
| Personalizar | Escolhe o papel de parede e o relógio e, em algumas edições, a cor de destaque, o tema e a aparência clara ou escura. |
| Sistema | Dá nome ao computador, vê o hardware dele e reinicia no firmware. |
| Rede | Define o compartilhamento público, que é quanto dos itens do disco do sistema a rede pode usar ([](jsc:local_storage)). Também compartilha pastas, permite ou recusa programas remotos e, do Frames XP em diante, abre a Área de Trabalho Remota. |
| Armazenamento | Vê cada disco, o tamanho dele e quanto já está cheio. O disco do sistema tem a marca [sis]. |
| Tela | Ajusta o brilho, de 10 em 10 por cento, e a escala da área de trabalho, de 100 até 50 por cento: quanto menor, mais coisa cabe. |
| Programas | Vê os programas instalados, desinstala e atualiza os que têm versão nova no Mirror ([](jsc:programs)). |
| Som | Ajusta o volume, silencia, escolhe por onde o som sai e testa. |
| Endereço | Mostra o nome e o endereço que o computador tem na rede, e é onde você dá um fixo para ele ([](jsc:addresses)). |
| Usuários | Mostra quem está usando, as contas do computador, e quem pode usar a tela dele a partir de outro computador ou está usando agora. |

[Personalizar](jsc:personalize) tem uma página só para ela neste livro, e a [página de efeitos](jsc:effects), que cada edição guarda dentro de outra, também. O som tem a [dele](jsc:system_sounds), e o [compartilhamento de pastas](jsc:shared_folders) também.

## As páginas em cada edição

O Frames 95 mostra as nove páginas à esquerda, sem página inicial. A página de efeitos dele fica dentro de Tela.

O Frames XP mostra as mesmas nove páginas. A de efeitos se chama Opções de desempenho, e fica dentro de Sistema.

O Frames 10 abre na página inicial, com o título "Configurações do Frames" e oito blocos em duas fileiras de quatro: Sistema, Tela, Som, Rede, Personalizar, Armazenamento, Programas e Usuários. A página Endereço fica na lista à esquerda, quando uma página está aberta.

O Frames 11 e o Frames 12 mostram as mesmas nove páginas, sem página inicial. A de efeitos se chama Efeitos visuais, e fica dentro de Personalizar.

## As categorias do Frames 7

O Painel de Controle do Frames 7 tem sete categorias, embaixo do título "Ajuste as configurações do computador". O nome de cada uma é um link, e a linha de texto embaixo dele também.

Table: As categorias do Painel de Controle

| Categoria | A linha de texto dela | O que abre |
| --- | --- | --- |
| Sistema e Segurança | Cuidar dos discos | Pelo nome, Sistema; pela linha de texto, Armazenamento |
| Contas de Usuário | As contas neste computador | Usuários |
| Rede e Internet | Compartilhar pastas, permitir programas remotos | Rede |
| Aparência e Personalização | Alterar o tema | Personalizar |
| Hardware e Sons | Ajustar a tela | Pelo nome, Som; pela linha de texto, Tela |
| Programas | Desinstalar um programa | Programas |
| Facilidade de Acesso | Otimizar a exibição visual | A página de efeitos, Opções de desempenho |

## Abrindo uma página

1. Abrir as Configurações pelo menu Iniciar. No Frames 7, abrir o Painel de Controle.
2. Clicar numa página da lista à esquerda, ou numa categoria ou bloco da página inicial.
3. Mudar o que você quer. Vale na hora, menos nas páginas de efeitos do Frames 95, do XP e do 7, que esperam o OK ou o Aplicar.

## A página Sistema

A página Sistema tem uma caixa com o nome do computador. Enquanto ele não tem nome, aparece "(sem nome)": digite um e aperte [[Enter]]. Se o computador está numa rede, a página também mostra o nome completo pelo qual os outros chegam nele, e o botão "Renomear este PC" muda os dois. Num notebook, a página também tem o [modo de energia](jsc:notebooks), que diz como a bateria é gasta.

Embaixo vêm os dados do hardware, em Especificações do dispositivo: a placa-mãe, o processador e a velocidade dele em megahertz (MHz), o tipo de sistema, a memória instalada em megabytes (MB), os gráficos, a fonte e os periféricos. Depois vêm as especificações do sistema, com a edição.

No Frames 7 a página também traz a [classificação do computador](jsc:effects), com uma nota para cada parte. Já o botão "Reiniciar para o firmware" reinicia o computador direto na configuração do [firmware](jsc:firmware).

## Se algo der errado

> [!PROBLEM] A página Endereço diz "Fora de qualquer rede: sem endereço."
> O computador não está em rede nenhuma. Ligue ele a uma, por cabo ou por Wi-Fi, primeiro ([](jsc:first_network)).

> [!PROBLEM] O botão "Reiniciar para o firmware" não aparece.
> Ele só aparece quando há um monitor ligado ao computador. Ligue um e abra a página Sistema de novo.

> [!PROBLEM] A página Som diz "Nenhum alto-falante ligado".
> Ligue alto-falantes ao computador ([](jsc:speakers)) e olhe a página de novo. Sem eles, o som sai pelo monitor.

> [!PROBLEM] A página Som diz "PC speaker: só bipes", ou "Sem hardware de som".
> O computador não tem placa de som, e a placa-mãe dele não tem som próprio. Veja [Placas de som](jsc:sound_cards).

> [!PROBLEM] O botão Testar da página Som está cinza.
> O computador não tem nada que toque uma gravação, só o alto-falante do gabinete. Coloque uma placa de som ([](jsc:sound_cards)).

> [!DEFINE] página inicial
> A primeira página das Configurações no Frames 7 e no Frames 10, com as categorias ou os blocos.

> [!DEFINE] classificação do computador
> Cinco notas para o processador, a memória, os gráficos, os jogos e o disco de um computador.

> [!DEFINE] cor de destaque
> A cor que a área de trabalho usa nas seleções e nos botões.

> [!DEFINE] tema
> Um conjunto pronto, com nome, que muda a cor de destaque e o papel de parede de uma vez.

> [!SEE] jsc:personalize, jsc:effects, jsc:system_sounds, jsc:shared_folders
