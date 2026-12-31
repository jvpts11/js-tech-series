---
section: editions
order: 234
---
# As edições para o Itanic

Além das edições de mesa, a Midsoft fez três Frames só para o processador Itanic. Você precisa de uma delas quando o computador é montado com um Itanic, como a estação de trabalho Pakard zx6000 ([](jsc:workstation_computers)), porque as edições de mesa não se instalam nele. Cada uma roda os programas da edição de mesa de onde veio. A Edição de 64 Bits também tem a cara do Frames XP, e os dois servidores têm uma roupa só deles.

A {{table}} coloca as três lado a lado.

Table: As edições para o Itanic

| Edição | Era mínima | Mídia de instalação | Área de trabalho | No disco | RAM própria |
| --- | --- | --- | --- | --- | --- |
| Frames XP Edição de 64 Bits | Legacy | CD | A do Frames XP | 2.048 MB | 256 MB |
| Frames Server 2003 | Legacy | CD | Cinza, com as janelas e o menu Iniciar clássicos | 4.096 MB | 256 MB |
| Frames Server 2008 | Transition | DVD | Escura, com o vidro do Frames 7 | 16.384 MB | 1.024 MB |

Numa estação de trabalho com pouco disco, use a Edição de 64 Bits. Num rack, use um dos servidores. Os programas que pedem o Frames XP ou mais novo rodam nas três.

## Conseguindo e instalando

1. Comprar a mídia de um Programador: o Aprendiz vende as duas primeiras, e o Qualificado, a terceira ([](jsc:computer_villagers)). Nas construções abandonadas elas não aparecem.
2. Colocar a mídia na unidade dela e iniciar o computador por ali ([](jsc:boot_menu)).
3. Seguir o instalador. As duas primeiras têm as páginas do Frames XP ([](jsc:frames_setup_95_xp)), e o Server 2008 tem as do Frames 7 ([](jsc:frames_setup_7_10_11)).
4. Quando aparecer "O Setup terminou.", tirar a mídia e reiniciar.

O Itanic fala uma língua própria, a IA-64, e os programas do Frames são feitos para x86. Ele roda todos assim mesmo, só que mais devagar: a 15 por cento da velocidade nos primeiros Itanic, e à metade dela a partir dos Itanic 2 mais novos ([](jsc:processors)). Essas edições não têm sons do sistema, então iniciam em silêncio.

> [!DEFINE] Frames XP Edição de 64 Bits
> O Frames XP para o Itanic, da era Legacy: 2.048 MB no disco e 256 MB de memória.

> [!DEFINE] Frames Server 2003
> O Frames para servidores com Itanic, da era Legacy: 4.096 MB no disco e 256 MB de memória.

> [!DEFINE] Frames Server 2008
> O Frames para servidores com Itanic, da era Transition: 16.384 MB no disco e 1.024 MB de memória.

## As funções de um servidor

Uma função é uma coisa que o computador faz para os outros da rede. Ninguém liga uma função: o computador passa a ter ela quando o programa que faz o serviço está nele. A {{table}} mostra de onde vem cada uma.

Table: O que dá uma função ao computador

| O que está nele | A função |
| --- | --- |
| Um banco de dados, como o IQL Server | Servidor de Banco de Dados |
| Um Mirror Server | Servidor de Mirror |
| Uma pasta compartilhada com a rede | Servidor de Arquivos |
| O Messenger Service | Servidor do Messenger |
| Um programa seu posto como serviço com o `sc` | Servidor Web, se ele responde numa porta, ou Servidor de Aplicativos, se não |
| Outro programa que atende a rede, como uma loja ou um pool | Uma função própria |

> [!DEFINE] Função
> O que um servidor faz para os outros computadores da rede, como guardar um banco de dados ou compartilhar arquivos.

## Gerenciar o Servidor, no Server 2003

O Server 2003 abre uma janela toda vez que inicia: "Gerenciar o Servidor". Ela lista as funções deste computador. Cada uma tem uma linha que diz como está, por exemplo quantos bancos de dados ela guarda, e um link que abre o programa por trás dela.

1. Para dar outra função ao servidor, clicar em "Adicionar ou remover uma função". O Prompt de Comando abre com a busca pelos programas de servidor do Mirror já escrita ([](jsc:software_verbs)).
2. Instalar um deles, ou compartilhar uma pasta ([](jsc:file_explorer)).
3. Abrir a janela de novo: a função nova está na lista.

Na direita ficam links para os Serviços, as Configurações, o nome do computador, o firewall, a Ajuda e o Gerenciador de Tarefas. Se não quiser ver a janela em todo início, marque "Não mostrar esta página quando eu fizer logon". Ela continua no menu Iniciar, com o nome dela.

> [!DEFINE] Gerenciar o Servidor
> A janela que o Frames Server 2003 abre ao iniciar, com as funções do servidor e os programas que cuidam delas.

## Tarefas de Configuração Inicial, no Server 2008

O Server 2008 abre em outra janela: "Tarefas de Configuração Inicial". É a lista do que um servidor novo ainda precisa, e cada linha já diz como está agora. Clicar numa linha abre o lugar onde se muda aquilo.

Table: As três partes da lista

| Parte | O que tem |
| --- | --- |
| Diga o que é este computador | O dia e a hora, a rede e o endereço nela, e o nome do computador. |
| Mantenha em dia | Se as atualizações estão ligadas, e de qual Mirror elas vêm. |
| Faça ele trabalhar | As funções dele, a Área de Trabalho Remota e o firewall. |

"Não mostrar esta janela no logon" faz ela não voltar, e "Fechar" guarda.

> [!DEFINE] Tarefas de Configuração Inicial
> A janela que o Frames Server 2008 abre ao iniciar: o que um servidor novo ainda precisa, com o jeito como cada coisa está agora.

## Se algo der errado

> [!PROBLEM] O instalador diz "O Frames Server 2003 é feito para processadores IA-64; o processador desta máquina é x86."
> Este computador não tem um Itanic. Instale nele uma edição de mesa ([](jsc:editions_compared)).

> [!PROBLEM] O instalador do Frames XP diz que ele é feito para processadores x86, e que o desta máquina é IA-64.
> O computador tem um Itanic. Use uma das três edições desta página.

> [!PROBLEM] O Gerenciar o Servidor diz "Este servidor ainda não tem nenhuma função."
> Nada neste computador atende a rede. Instale um programa que atenda, ou compartilhe uma pasta.

> [!SEE] jsc:editions_compared, jsc:workstation_computers, jsc:processors
