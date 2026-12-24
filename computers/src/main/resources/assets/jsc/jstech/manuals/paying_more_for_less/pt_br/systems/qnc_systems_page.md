---
section: qnc_systems_parts
order: 620
---
# O que um Quince roda

As máquinas da Quince só rodam os sistemas da Quince, e os sistemas da Quince só rodam nas máquinas da Quince. É um relacionamento bem fechado. A {{table}} mostra qual é o seu.

Table: Os sistemas da Quince

| Sistema | Desde | O que esperar |
| --- | --- | --- |
| Quince System | Vintage | Um bit só, preto e branco, sem prompt nenhum. |
| Quince OS 9 | Legacy | O visual Platinum, todo em cinza, também sem prompt. |
| Quince OS X | Legacy | Botões de gel por cima do Wallace, um kernel POSIX preemptivo, com o zsh no Terminal. |
| Quince OS X Server | Transition | O Quince OS X do Mainframe, com os serviços dele no Server Admin. |
| quinceOS | Advanced | Para os chips Quince Q. |
| quinceOS 30 | Exa | Mais vidro. |

Os dois primeiros dividem o processador na base da educação: se um programa não larga o osso, ele segura a máquina inteira. Já os mais novos, da era Standard em diante, instalam programas pelo nome, com o keg, ou pela Quince Store ([](jsc:quince_keg)).

O Quince System vem em três disquetes e se instala pela Instalação Fácil. O Quince OS 9 vem num CD, e os mais novos têm um assistente que leva você pela mão ([](jsc:quince_installing)). Para escolher como a máquina parte, ligue ela agachado: aparece o Open Firmware na era Legacy (quince-boot segue em frente), o Startup Manager nas eras Transition e Standard, e as Startup Options na Advanced, com a recuperação.

Cada um dá bom-dia do seu jeito. O Quince System diz "Bem-vindo ao Russet.", o Quince OS 9 enfileira as extensões no pé da tela, e o Quince OS X mostra um painel dizendo o que está carregando. Da era Standard em diante, a barra debaixo da fruta enche e a janela de login deixa você entrar. E quando o Quince System termina de fechar, ele avisa que agora você pode desligar a máquina.

No Terminal do Quince OS X e dos sistemas depois dele, o [[Tab]] completa a palavra que você está digitando: um comando, uma pasta depois do cd, um arquivo, um pacote depois de keg install. Se vários nomes servem, ele vai passando por eles, com a lista embaixo da linha e o escolhido marcado, e o [[Esc]] devolve o que você tinha digitado ([](jsc:shell_prompt)). Um disco da Quince não liga para maiúscula e minúscula, então cd doc acha Documents, coisa que o Linux não perdoaria.

Os sistemas clássicos dão a cada programa um pedaço fixo de memória, que você ajusta em Obter Informações, e quando falta, eles avisam. No Quince OS X, memória cheia abre o Forçar Encerrar ([](jsc:quince_memory)). Quando trava, os clássicos mostram uma bomba, e os outros uma página cinza: nos dois casos, reinicie. Os discos são HFS, HFS+ e APFS, que só os sistemas da Quince leem. E o Champollion roda programas de outro chip, um pouco mais devagar.

> [!SEE] jsc:quince_systems, jsc:quince_desktop, jsc:quince_installing
