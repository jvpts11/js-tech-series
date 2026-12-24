---
section: frames_machine_tools
order: 249
---
# Propriedades do sistema

As Propriedades do sistema são a janela em que o Frames guarda os dados da máquina: que sistema roda nela, que peças ela tem e com que nome ela aparece na rede. Do Frames XP em diante, é também ali, na aba Remoto, que você deixa outros computadores abrirem a tela deste.

O lugar de abrir muda com a edição, como mostra a {{table}}.

Table: Onde as Propriedades do sistema se abrem

| Edição | Onde |
| --- | --- |
| Frames 95 | No menu Ajuda da janela de arquivos, em Sobre este computador ([](jsc:file_explorer)). |
| Frames XP | No mesmo menu Ajuda, ou em Exibir informações do sistema, no painel de tarefas de Meu computador. |
| Frames 7 em diante | Nas Configurações, na página Rede, pelo botão Área de Trabalho Remota.... Abre já na aba Remoto. |

Do Frames 7 em diante, o botão Propriedades do sistema da janela de arquivos abre outra coisa, a página Sistema das Configurações, que conta os mesmos dados ([](jsc:frames_settings)).

## As abas

O Frames 95 tem quatro abas: Geral, Gerenciador de dispositivos, Perfis de hardware e Desempenho. O Frames XP tem sete, em duas fileiras: Restauração do sistema, Atualizações automáticas e Remoto atrás, e Geral, Nome do computador, Hardware e Avançado na frente. As edições seguintes ficaram com quatro: Nome do computador, Hardware, Avançado e Remoto.

Table: O que tem em cada aba

| Aba | Edição | O que tem |
| --- | --- | --- |
| Geral | Frames 95 e XP | O sistema e o ano dele, em nome de quem a máquina está registrada, e depois o processador, a memória, a placa, a fonte e os periféricos ligados. A última linha, Compilação, diz se a máquina liga ou se a montagem não é válida. |
| Nome do computador | Frames XP em diante | O campo com o nome do computador. Digite o nome e aperte [[Enter]] para guardar. Cabem 24 caracteres. |
| Hardware | Frames XP em diante | As peças do computador: placa, processador, memória, gráficos e fonte. |
| Gerenciador de dispositivos | Frames 95 | A mesma lista de peças. |
| Perfis de hardware | Frames 95 | O perfil "Configuração original (atual)". O computador liga com as peças que tem, então trocar uma peça é trocar de perfil. |
| Avançado | Frames XP em diante | O botão Configurações..., porque os efeitos visuais e a tela se ajustam lá. Se a máquina tem um monitor, aparece também o botão Reiniciar..., que reinicia direto na configuração do firmware. |
| Desempenho | Frames 95 | O botão Configurações..., para os efeitos visuais e a tela. |
| Restauração do sistema | Frames XP | O botão Backup Console...: as imagens de sistema e os backups ficam nas fitas do Backup Console ([](jsc:backups)). |
| Atualizações automáticas | Frames XP | O botão Programas...: o que o Mirror tem de mais novo para este computador aparece na lista de programas. |
| Remoto | Frames XP em diante | Se outros computadores podem se conectar à tela deste, e quem pode. |

## A aba Remoto

Com a Área de Trabalho Remota você usa este computador pelo monitor de outro ([](jsc:remote_desktop)). Num Computador Pessoal e num notebook ninguém entra até você permitir aqui. Já os servidores e os outros computadores deixam entrar desde o começo.

1. Marcar "Permitir conexões remotas a este computador".
2. Em "Quem pode se conectar:", deixar qualquer um da rede, ou escrever os nomes dos jogadores que podem, separados por vírgulas.
3. Apertar OK.

Mais embaixo, "Compartilhar esta tela" mostra a mesma tela para quem usa um visualizador de VNC: os dois veem e usam ela ao mesmo tempo. A última linha diz quem está conectado agora.

## Se algo der errado

> [!PROBLEM] O nome do computador não muda.
> Digite o nome na aba Nome do computador e aperte [[Enter]]. O campo para nos 24 caracteres, então use um nome mais curto.

> [!PROBLEM] Uma das linhas diz nenhum.
> A máquina não tem aquela peça. Coloque a peça no computador e abra a janela de novo.

> [!PROBLEM] A aba Remoto diz "Digite ao menos um nome, ou escolha Qualquer um."
> Você escolheu deixar só alguns jogadores entrarem, mas não escreveu quem. Escreva os nomes, ou deixe qualquer um da rede se conectar.

> [!SEE] jsc:file_explorer, jsc:this_pc, jsc:device_manager, jsc:backups
