---
section: desktop_settings
order: 217
icon: jsc:monitor
---
# Encerrando a sessão, desligando e reiniciando

Quando terminar de usar o computador, você pode encerrar a sessão, desligar ou reiniciar. Fechar o monitor com [[Esc]] não faz nada disso: o computador continua ligado. Cada edição tem o seu botão para isso no menu Iniciar ([](jsc:start_menus)).

A {{table}} mostra onde fica em cada edição.

Table: Onde desligar em cada edição

| Edição | Onde fica |
| --- | --- |
| Frames 95 | A linha Desligar, embaixo dos programas no menu Iniciar. Ela abre uma caixa própria, Desligar o Frames. |
| Frames XP | Fazer Logoff e Desligar o Computador, no rodapé do menu Iniciar. Cada um abre uma janela própria. |
| Frames 7 | O botão Desligar, no pé do menu Iniciar, com uma seta do lado. |
| Frames 10 | O botão de energia, no pé da barra lateral do menu Iniciar. |
| Frames 11 e 12 | O botão de energia, no rodapé do menu Iniciar. |

## O menu de energia

No Frames 7, o botão Desligar desliga mesmo: você aperta, e a máquina desliga sem perguntar nada. O resto fica na seta do lado, que abre um menu pequeno com Encerrar sessão, Reiniciar e Suspender.

Do Frames 10 em diante, e no Frames Server, o próprio botão de energia abre o menu, com Suspender, Desligar e Reiniciar. Para encerrar a sessão, clique com o botão direito no Iniciar e aponte para "Desligar ou sair", quase no fim do menu.

A {{table}} mostra o que cada linha faz.

Table: As linhas do menu de energia

| Linha | O que faz |
| --- | --- |
| Desligar | A máquina desliga. |
| Reiniciar | A máquina desliga e liga de novo. Se o sistema não tiver uma mensagem de despedida para mostrar, a tela do autoteste (POST) abre na hora. |
| Suspender | A tela apaga, a máquina sai da rede e gasta pouca energia, mas guarda tudo o que estava aberto. Só o Computador Pessoal consegue, então as outras máquinas nem mostram essa linha. |
| Encerrar sessão | Os programas abertos fecham, a tela fecha, e a máquina continua ligada. |

Clicar fora do menu fecha ele sem fazer nada, e o [[Esc]] também.

## As duas janelas do Frames XP

O Frames XP deixa a área de trabalho cinza e mostra as opções em botões grandes, no meio da tela. "Desligar o computador" tem três, e "Fazer Logoff", que traz o seu nome no título, tem dois.

A {{table}} mostra os botões.

Table: Os botões das duas janelas do Frames XP

| Janela | Botão | O que faz |
| --- | --- | --- |
| Desligar o computador | Em Espera | O que o Suspender faz nas edições mais novas. Se a máquina não consegue, o botão não responde. |
| Desligar o computador | Desativar | A máquina desliga. |
| Desligar o computador | Reiniciar | A máquina desliga e liga de novo. |
| Fazer Logoff | Trocar Usuário | A tela fecha e tudo o que estava aberto continua rodando, para quem vier depois. |
| Fazer Logoff | Fazer Logoff | Os programas abertos fecham, a tela fecha, e a máquina continua ligada. |

Cancelar e [[Esc]] fecham as duas sem fazer nada.

## Desligar o Frames, no Frames 95

O Frames 95 pergunta "Tem certeza de que deseja:" e mostra quatro opções, com uma marcada. Marque a que você quer com um clique ou com as setas para cima e para baixo, e aperte Sim, ou [[Enter]]. Não e [[Esc]] fecham a caixa, e Ajuda abre a ajuda.

Table: As opções de Desligar o Frames

| Opção | O que faz |
| --- | --- |
| Desligar o computador? | A máquina desliga. |
| Reiniciar o computador? | A máquina desliga e liga de novo. |
| Reiniciar o computador no modo MC-DOS? | A máquina liga de novo num prompt, sem área de trabalho. Para voltar ao Frames, digite win nesse prompt. |
| Fechar todos os programas e fazer logon como outro usuário? | Os programas abertos fecham, a tela fecha, e a máquina continua ligada. |

## Desligando pela área de trabalho

1. Abrir o menu Iniciar.
2. Clicar no botão de desligar da sua edição, que está na {{table:-4}}.
3. Escolher o que você quer no menu ou na janela que abriu. No Frames 7 não sobra nada para escolher.

## O que o computador faz

Primeiro a área de trabalho fecha. Depois a máquina faz o que você escolheu: desliga, liga de novo, ou continua ligada se você só encerrou a sessão. Já para abrir a configuração do firmware, use o botão Reiniciar para o firmware, na página Sistema das [Configurações](jsc:frames_settings).

## Se algo der errado

> [!PROBLEM] Você escolheu Desligar sem querer.
> Do Frames 7 em diante nada é perguntado de novo, então a escolha vale na hora. Para ligar o computador outra vez, aperte o botão de energia dele.

> [!PROBLEM] O computador reiniciou e mostrou o autoteste (POST) de novo.
> Isso é normal: o autoteste roda toda vez que ele liga.

> [!PROBLEM] O computador continua ligado depois de Encerrar sessão.
> Isso também é normal, porque Encerrar sessão só fecha a tela. Para desligar a máquina, abra a área de trabalho de novo e escolha Desligar.

> [!PROBLEM] O Frames 95 ligou num prompt, sem área de trabalho.
> Ele foi reiniciado no modo MC-DOS. Digite win e aperte [[Enter]].

> [!DEFINE] Menu de energia
> O menu pequeno em cima do botão de energia dos Frames mais novos, com Desligar, Reiniciar e Suspender.

> [!SEE] jsc:firmware, jsc:frames_settings
