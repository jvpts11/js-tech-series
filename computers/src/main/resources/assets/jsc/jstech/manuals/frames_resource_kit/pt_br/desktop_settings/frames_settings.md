---
section: desktop_settings
order: 213
icon: jsc:monitor
---
# Configurações e o Painel de Controle

Configurações é onde você muda o funcionamento do seu Frames: sua aparência, seu som, sua rede e seus discos. Ele tem uma coluna à esquerda que lista suas páginas, e a página que você escolher aparece à direita. No Frames 95, no Frames XP, no Frames 10 e no Frames 11 o programa se chama Configurações. No Frames 7 o mesmo programa se chama Painel de Controle.

O Frames 7 e o Frames 10 abrem as Configurações em uma página inicial. No Frames 7 a página inicial é uma lista de categorias, e no Frames 10 é uma grade de blocos. As outras edições abrem na primeira página.

```drawing jsc:desktop 97 O Painel de Controle, a página inicial das Configurações no Frames 7.
{"system":"jsc:frames_7","windows":[{"program":"jsc:settings","x":6,"y":6,"w":330,"h":210,"example":"machine"}],"zoom":1.5,"zoom_x":0,"zoom_y":0}
```

```drawing jsc:desktop 97 As Configurações no Frames 11, abertas na página Personalizar.
{"system":"jsc:frames_11","windows":[{"program":"jsc:settings","x":6,"y":6,"w":330,"h":210,"example":"machine"}],"zoom":1.5,"zoom_x":0,"zoom_y":0}
```

A {{table}} mostra as páginas das Configurações.

Table: As páginas das Configurações

| Página | O que você faz ali |
| --- | --- |
| Personalizar | Escolha o papel de parede e o relógio, e em algumas edições a cor de destaque, o tema e o visual claro ou escuro. |
| Sistema | Dê um nome ao computador, leia o seu hardware e reinicie para o firmware. |
| Rede | Veja a conexão do computador, compartilhe pastas e permita ou recuse programas remotos. |
| Armazenamento | Veja cada disco e o seu tamanho. O disco do sistema fica marcado. |
| Tela | Ajuste o brilho e a escala da tela em porcentagem. |
| Programas | Veja os programas instalados e desinstale-os. |
| Som | Ajuste o volume, silencie o som, escolha a saída e teste o som. |
| Usuários | Ainda não feito. A página diz "Chegando em uma atualização futura". |

A página [Personalizar](jsc:personalize) é explicada em uma página própria, e o mesmo vale para a página Efeitos, que se chega a partir de várias destas páginas.

## As páginas de cada edição

O Frames 95 lista suas oito páginas à esquerda, sem página inicial. Sua [página de efeitos](jsc:effects) é aberta a partir de Tela.

O Frames XP lista as mesmas oito páginas. Sua página Efeitos, chamada Opções de desempenho, é aberta a partir de Sistema.

O Frames 10 abre em uma página inicial: o título "Configurações do Frames" e oito blocos em duas linhas de quatro. Os blocos são Sistema, Tela, Som, Rede, Personalizar, Armazenamento, Programas e Usuários.

O Frames 11 lista as mesmas oito páginas, sem página inicial. Sua página Efeitos, chamada Efeitos visuais, é aberta a partir de Personalizar.

## As categorias do Frames 7

O Painel de Controle do Frames 7 tem sete categorias. Cada uma é um link, com uma linha de texto abaixo do nome.

Table: As categorias do Painel de Controle

| Categoria | Sua linha de texto | O que abre |
| --- | --- | --- |
| Sistema e Segurança | Cuidar dos discos | Sistema |
| Contas de Usuário | As contas deste computador | Usuários, que ainda não foi feito |
| Rede e Internet | Compartilhar pastas, permitir programas remotos | Rede |
| Aparência e Personalização | Mudar o tema | Personalizar |
| Hardware e Sons | Ajustar a tela | Som, pelo seu título; Tela, pela sua linha de texto |
| Programas | Desinstalar um programa | Programas |
| Facilidade de Acesso | Otimizar a exibição visual | A página Efeitos, Opções de desempenho |

## Abrindo uma página

1. Abra as Configurações pelo menu Iniciar. No Frames 7, abra o Painel de Controle.
2. Clique em uma página na lista à esquerda, ou em uma categoria ou bloco na página inicial.
3. Altere a configuração que você quer nessa página.

## A página Sistema

A página Sistema tem uma caixa para o nome do computador. Ela mostra "(sem nome)" enquanto o nome estiver vazio. Abaixo estão os dados do hardware: o processador e sua velocidade em megahertz (MHz), a arquitetura, a memória em megabytes (MB), a memória gráfica, o sistema e a plataforma.

No Frames 7, a página também mostra o [índice de desempenho](jsc:effects), que é um conjunto de notas para as partes. O botão "Reiniciar para o firmware" reinicia o computador para a configuração do seu [firmware](jsc:firmware).

## Se algo der errado

> [!PROBLEM] Uma página diz "Chegando em uma atualização futura".
> A página Usuários ainda não foi feita, então o jogo mostra essa nota.

> [!PROBLEM] O botão "Reiniciar para o firmware" não aparece.
> O botão só aparece quando um monitor está conectado ao computador. Conecte um monitor e depois abra a página Sistema de novo.

> [!PROBLEM] A página Som diz "Nenhum alto-falante ligado".
> Conecte alto-falantes à saída de som do computador e depois veja a página de novo.

> [!PROBLEM] A página Som diz "Sem hardware de som".
> O computador não tem placa de som nem som na placa-mãe. Veja [Placas de som](jsc:sound_cards).

> [!PROBLEM] O botão Testar da página Som está cinza.
> O computador não consegue tocar um som no momento, então Testar está desativado.

> [!DEFINE] página inicial
> A primeira página das Configurações no Frames 7 e no Frames 10, que lista as categorias ou os blocos.

> [!DEFINE] índice de desempenho
> Cinco pontuações que avaliam o processador, a memória, os gráficos, os jogos e o disco do computador.

> [!DEFINE] cor de destaque
> A cor de realce da área de trabalho, usada nas seleções e nos botões.

> [!DEFINE] tema
> Uma predefinição com nome que define ao mesmo tempo a cor de destaque e o papel de parede.

> [!SEE] jsc:personalize, jsc:effects, jsc:system_sounds, jsc:shared_folders
