---
section: starting_a_computer
order: 10
icon: jsc:usb_flash_drive
---
# O Rescue Stick

O Rescue Stick é um pen drive com um sisteminha próprio dentro dele. Ele inicia um computador cujo sistema não quer ligar e conserta o que der, sem instalar nada. Vale tentar com ele antes de reinstalar um sistema quebrado: os seus programas, os seus arquivos e os itens do disco ficam onde estão.

Você acha ele em lojas de computador, covis de hacker, escritórios da Midsoft e startups abandonados, da era Standard em diante ([](jsc:abandoned_buildings)). Não existe receita para fazer um. Ele inicia qualquer computador da era Standard ou mais novo.

> [!DEFINE] Rescue Stick
> Um pen drive que inicia o computador com um sisteminha próprio, para verificar, consertar e apagar discos sem instalar nada.

## Como iniciar por ele

1. Conecte o pen drive numa porta USB da frente do gabinete, ou numa Dock Station ligada ao computador, e ligue o computador.
2. Aperte [[F12]] durante o autoteste e escolha o pen drive no Menu de Inicialização ([](jsc:boot_menu)).
3. O menu dele faz uma contagem e inicia a primeira linha sozinho. Cima e Baixo escolhem, e Enter inicia.

Table: O menu do pen drive

| Escolha | O que faz |
| --- | --- |
| Iniciar o sistema de resgate | É a escolha de sempre. |
| Iniciar e copiar para a memória | Aí dá para tirar o pen drive enquanto você trabalha. |
| Iniciar com gráficos seguros | Para quando a tela fica preta. |
| Verificar a memória | Testa a memória sem parar, até você apertar uma tecla. |
| Iniciar o primeiro disco em vez disso | Pula o resgate. |
| Desligar o computador | Desliga o computador. |

## As ferramentas

O sistema de resgate mostra os discos do computador em Encontrado. Cada partição vem marcada como ok ou precisa de verificação, e ele também diz se a inicialização do disco está inteira. Escolha uma ferramenta e depois um disco. Se o sistema não inicia, comece por Consertar a inicialização.

Table: As ferramentas de resgate

| Ferramenta | O que faz |
| --- | --- |
| Reparar um sistema de arquivos | Verifica os sistemas de arquivos do disco que ficaram sujos e marca eles como limpos. |
| Recuperar arquivos apagados | Traz de volta os arquivos de programas que foram apagados do disco. |
| Consertar a inicialização | Repõe os arquivos que faltam para o sistema iniciar e inicia a máquina por esse disco. |
| Verificar a saúde de um disco | Mostra os setores ruins e os danos do disco. |
| Apagar um disco | Apaga todas as partições e todos os arquivos do disco. Não dá para desfazer. |

Redefinir uma senha, Copiar um disco para outro, Copiar arquivos para a rede e Um shell aparecem em cinza: este sistema de resgate não tem essas ferramentas. O Enter escolhe, o Tab alterna entre as ferramentas e os discos, o Esc sai da tela sem parar o resgate, e o F10 desliga o computador. Se você desligar o computador, o resgate acaba.

## Se algo der errado

> [!PROBLEM] O pen drive não aparece no Menu de Inicialização.
> Ou o computador é de uma era anterior à Standard, ou o pen drive não está conectado.

> [!PROBLEM] Consertar a inicialização diz que não encontrou nenhum sistema para iniciar.
> O disco não tem sistema. Instale um ([](jsc:installing)).

> [!PROBLEM] Verificar a saúde de um disco diz que o disco está morto.
> Não dá para ler mais nada dele. Coloque um disco novo e instale tudo de novo.

> [!SEE] jsc:boot_menu, jsc:no_bootable_device, jsc:installing
