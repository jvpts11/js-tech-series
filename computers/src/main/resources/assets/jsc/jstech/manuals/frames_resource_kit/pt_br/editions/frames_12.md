---
section: editions
order: 233
---
# Frames 12

O Frames 12 é a edição mais nova, a sexta, para um computador Exa. Ele roda os programas do Frames 11 com uma cara só dele, e traz o Autopilot: um assistente na barra de tarefas. Você escreve com as suas palavras, e ele abre um programa, muda o visual da área de trabalho, arruma as suas capturas de tela, diz o que tem dentro de um arquivo ou conta como é o computador.

É também a edição que mais ocupa: 32.768 MB do disco, que são 128 itens de um disco Exa, e 16.384 MB de memória só para ela. Ela se instala de um pen drive, que vai na [Dock Station](jsc:dock_station) ou numa porta USB da frente do gabinete ([](jsc:case_front)).

O pen drive aparece num baú dos datacenters abandonados da Exa ([](jsc:abandoned_buildings)), e um Programador Mestre também vende ([](jsc:computer_villagers)).

> [!DEFINE] Autopilot
> O assistente do Frames 12 na barra de tarefas, que faz o que você pede numa frase.

```table
{"caption": "O Frames 12 em resumo", "rows": [[{"words": "Era mínima"}, {"words": "Exa"}], [{"words": "Mídia de instalação"}, {"words": "Pen drive, na Dock Station"}], [{"words": "Ocupação"}, {"amount": 32768, "unit": "MB"}], [{"words": "RAM própria"}, {"amount": 16384, "unit": "MB"}], [{"words": "Versão que ele informa"}, {"words": "Frames NT 10.0"}]]}
```

## Instalando o Frames 12

1. Espetar o pen drive do Frames 12 na Dock Station e iniciar o computador por ele. Se ele não iniciar, abrir o Menu de Inicialização ([](jsc:boot_menu)).
2. Clicar em Avançar na página "Olá". Ela já diz se o Autopilot vai funcionar neste computador.
3. Escolher onde o Frames vai ficar e clicar em Instalar.
4. Esperar a cópia. Dá para sair do monitor enquanto ela anda.
5. Dar um nome ao computador, tirar o pen drive e clicar em "Reiniciar agora".

Cada página está explicada em [](jsc:frames_setup_7_10_11).

A tela de abertura é azul-escura: os quatro vidros acendem um depois do outro, círculos saem deles, e aí o computador entra, como no Frames 10. Num computador novo, aparece "Oi." no lugar disso. O Frames 12 não tem sons próprios, então ele inicia em silêncio.

## Pedindo ao Autopilot

O Autopilot roda no processador neural (NPU), que fica dentro do processador do computador, e precisa de um que faça 40 trilhões de operações por segundo (TOPS) ou mais. Todo processador Exa de computador de mesa chega lá. A maioria dos de servidor não chega, e nesses a barra de tarefas é a do Frames 11, sem a caixa.

1. Clicar na caixa "Pergunte ao Autopilot", ao lado do Iniciar. Um painel abre na direita da tela.
2. Digitar o que você quer, em inglês, e apertar [[Enter]].
3. Ler a resposta no painel. Quando é para mexer em arquivos, o Autopilot mostra antes para onde vai levar: aperte "Mover" para aceitar, ou "Ver antes" para abrir a janela de arquivos e conferir.

A {{table}} mostra o que ele sabe fazer. Dá para pedir mais de uma coisa na mesma frase.

Table: O que pedir ao Autopilot

| Peça | O que ele faz |
| --- | --- |
| `turn on dark mode` | Liga o modo escuro das Configurações. Com off no lugar de on, desliga. |
| `open calculator` | Abre um programa deste computador, pelo nome em inglês ou pelo comando dele. |
| `move my screenshots to Documents/Shots` | Leva os arquivos com nome começando em "screenshot", de Downloads e da área de trabalho, para a pasta que vem depois do to. Sem pasta no pedido, eles vão para Screenshots, nas suas imagens. |
| `make a folder called Rails on the desktop` | Cria a pasta na hora, na área de trabalho ou na pasta que você disser. Sem nome no pedido, ela se chama New folder. |
| `what is notes.txt?` | Acha esse arquivo no computador, lê e diz o que tem nele. |
| `how much space is left` | Diz quanto está livre no disco do sistema. |
| `what processor does this PC have` | Diz qual é o processador, quantos núcleos ele tem, quanta memória há e quantos TOPS o processador neural faz. |
| `help` | Diz o que ele sabe fazer. |

Ele só faz essas coisas, e quando não entende o pedido responde com a lista do que sabe. O [[Esc]] fecha o painel, mas a conversa continua lá até você sair do mundo.

## Os arquivos se explicam

Aqui o Explorador de Arquivos abre em ícones, e cada imagem aparece como ela mesma. Na direita da janela fica um painel sobre o arquivo escolhido. Num computador com o Autopilot, esse painel diz numa frase o que é o arquivo: quantas linhas tem uma tabela e quais são as colunas, o que um script pede, o tamanho e a cor principal de uma imagem, como começa um texto.

Para perguntar de um arquivo em qualquer lugar, clique nele com o botão direito e escolha "Perguntar sobre este arquivo". Numa pasta é "Perguntar sobre esta pasta". O botão "Perguntar" do painel faz a mesma coisa.

O Autopilot lê o arquivo na hora e nunca escreve nele. Fotos gravadas e arquivos compridos demais ele não lê, e avisa.

## O Iniciar e a cópia de arquivos

O Iniciar abre no meio da tela, em cima da barra. A caixa do alto aceita o nome de um programa ou uma pergunta: conforme você digita, aparecem os programas que combinam e, embaixo, "Perguntar ao Autopilot" com o que você escreveu. Depois dos programas fixados vêm "O Autopilot sugere", com uma coisa que talvez você queira fazer agora, e "Recomendados", com os últimos arquivos que você abriu. O resto está em "Todos os programas".

Enquanto arquivos são copiados, uma janelinha mostra a velocidade, o que falta e quanto tempo leva. "Pausar" segura a cópia, e "Continuar" solta.

## Se algo der errado

> [!PROBLEM] A caixa "Pergunte ao Autopilot" não aparece ao lado do Iniciar.
> O processador neural deste computador faz menos de 40 TOPS. Coloque um processador Exa de computador de mesa ([](jsc:processors)). Se ele já for um desses, alguém desligou o Autopilot nas Configurações.

> [!PROBLEM] O Autopilot diz "Não encontro nenhum programa chamado", e o nome.
> Escreva open e só o nome, sem mais nenhuma palavra: open calculator, e não open the calculator. Ele conhece cada programa pelo nome em inglês ou pelo comando, então o Explorador de Arquivos, para ele, é files ([](jsc:programs_by_name)).

> [!PROBLEM] O Autopilot diz "Não consigo ler esse tipo de arquivo."
> Ele lê textos, tabelas, programas, scripts IQL, páginas da web, configurações e desenhos. Uma foto gravada ou um programa já compilado ele não abre.

> [!PROBLEM] O Autopilot só responde com a lista do que sabe fazer.
> Ele não entendeu o pedido. Escreva em inglês, com as palavras da tabela.

> [!PROBLEM] O instalador diz "O Frames 12 precisa de hardware da era Exa ou mais recente; esta máquina é da era Advanced."
> Um computador Advanced não roda o Frames 12. O Frames 11 roda ([](jsc:frames_11)).

> [!SEE] jsc:frames_11, jsc:editions_compared, jsc:processors, jsc:notices
