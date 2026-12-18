---
section: starting_a_computer
order: 10
icon: jsc:usb_flash_drive
---
# O Rescue Stick

O Rescue Stick é um pendrive USB com um sisteminha próprio, que inicia um computador cujo sistema não inicia e conserta o que puder, sem instalar nada. Você o acha em lojas de computador, covis de hackers, escritórios da Midsoft e startups abandonados; nenhuma receita o faz. Ele inicia qualquer computador da era Standard em diante.

> [!DEFINE] Rescue Stick
> Um pendrive USB inicializável cujo sisteminha próprio verifica, conserta e apaga os discos de um computador sem instalar nada.

## Iniciando por ele

1. Conecte o pendrive no computador e ligue-o.
2. Escolha o pendrive no menu de boot ([](jsc:boot_menu)).
3. O menu dele faz uma contagem até a primeira escolha. Cima e baixo escolhem, e Enter inicia.

Table: O menu do pendrive

| Escolha | O que faz |
| --- | --- |
| Iniciar o sistema de resgate | A escolha de sempre. |
| Iniciar e copiar para a memória | Depois o pendrive pode sair enquanto você trabalha. |
| Iniciar com gráficos seguros | Para uma tela que fica preta. |
| Verificar a memória | Testa a memória passada após passada, até uma tecla ser apertada. |
| Iniciar o primeiro disco em vez disso | Pula o resgate. |
| Desligar o computador | Desliga-o. |

## As ferramentas

O sistema de resgate lista os discos do computador em Encontrado, cada partição marcada ok ou precisa de verificação, e se a inicialização dela está inteira. Escolha uma ferramenta, e depois um disco.

Table: As ferramentas de resgate

| Ferramenta | O que faz |
| --- | --- |
| Reparar um sistema de arquivos | Verifica os sistemas de arquivos do disco que ficaram sujos e os marca como limpos. |
| Recuperar arquivos apagados | Repõe os arquivos dos programas apagados do disco. |
| Consertar a inicialização | Repõe os arquivos de que a inicialização precisa e inicia a máquina por este disco. |
| Verificar a saúde de um disco | Lê os setores ruins e os danos do disco. |
| Apagar um disco | Apaga todas as partições e arquivos do disco. Não dá para desfazer. |

Redefinir uma senha, Copiar um disco para outro, Copiar arquivos para a rede e Um shell ficam em cinza: este sistema de resgate não tem essas ferramentas. Enter escolhe, Tab alterna entre as ferramentas e os discos, Esc sai da tela enquanto o resgate continua, e F10 desliga o computador. Desligar o computador encerra o resgate.

## Se algo der errado

> [!PROBLEM] O pendrive não está no menu de boot.
> O computador é anterior à era Standard, ou o pendrive não está conectado.

> [!PROBLEM] Consertar a inicialização diz que não encontrou sistema para iniciar.
> O disco não tem sistema. Instale um ([](jsc:installing)).

> [!PROBLEM] Verificar a saúde de um disco diz que o disco está morto.
> Nada nele pode ser lido. Ponha um disco novo e instale de novo.

> [!SEE] jsc:boot_menu, jsc:no_bootable_device, jsc:installing
