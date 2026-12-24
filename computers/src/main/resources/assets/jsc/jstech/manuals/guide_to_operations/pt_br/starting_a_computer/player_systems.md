---
section: starting_a_computer
order: 8
icon: jsc:floppy_disk
---
# Sistemas feitos por jogadores

Um jogador pode escrever o próprio sistema operacional em Sigma#, e até uma área de trabalho para ir junto. Depois de pronto, ele roda num computador como o Frames ou o Linux rodam. A linguagem e todas as chamadas estão n'[O Livro do Sigma](jsc:system_os_library). Aqui você vê como instalar e compartilhar um.

## Como compartilhar o seu

Você precisa de um computador com o Sigma instalado ([](jsc:sigma_installing)) e de uma mídia virgem.

1. Escreva o sistema numa pasta, com a área de trabalho e os serviços dele do lado.
2. Com a mídia virgem numa unidade, digite sigma build --os e o nome da pasta. O instalador é gravado nela.
3. Digite sigma build --desktop e o nome da área de trabalho para fazer o pacote dela.
4. Digite sgpack --publish e o nome da pasta para colocar os dois no Mirror da rede.

## Como instalar um

O sistema de um jogador é instalado como qualquer outro: pela mídia dele, no firmware ([](jsc:installing)), ou pela rede ([](jsc:network_boot)). No gerenciador de inicialização ele aparece com o nome dele. Roda em qualquer computador, até num servidor de rack, e os discos do servidor continuam guardando os itens da rede, seja qual for o sistema. A área de trabalho vem junto na primeira vez que o sistema inicia ela, e os gerenciadores de pacotes dos sistemas do mod também instalam essa área de trabalho pelo Mirror, é só pedir pelo nome.

Cada sistema tem uma página própria para quando está iniciando e outra para quando cai: a mensagem no alto, o erro com as linhas do código, o sistema, o autor, o processo e a memória, e embaixo, em quanto tempo ele reinicia.

## De quem é um sistema

O sistema é do jogador que compilou ele primeiro. O jogo reconhece um sistema pelo autor, pelo nome e pela versão, e uma área de trabalho só pelo nome. O dono pode compilar de novo quantas vezes quiser. Já os outros jogadores não podem compilar um com o mesmo autor, nome e versão, porque toda máquina em que o sistema está instalado roda o que foi compilado.

O que os outros podem fazer é instalar o sistema, pela mídia ou pelo Mirror, e compilar um próprio, com outro autor, nome ou versão. E uma área de trabalho não pode ter o nome de uma que já vem no mod, como a KDE Plasma.

## Se algo der errado

> [!PROBLEM] A máquina cai na página do próprio sistema.
> Leia o erro e a linha dele na página, corrija o sistema, compile e instale de novo. Quando a página pedir, reinicie a máquina pelo botão de energia.

> [!PROBLEM] A compilação diz que não há mídia virgem para gravar.
> Coloque numa unidade um disquete, um CD ou um pen drive virgem da era do sistema. O sistema fica guardado mesmo assim, e o sgpack --publish ainda consegue colocar ele no Mirror.

> [!PROBLEM] A compilação diz "<system> é o sistema de outro jogador: compile o seu com outro autor, nome ou versão".
> Mude o Author, o Name ou o Version que o seu sistema declara e compile de novo.

> [!SEE] jsc:network_boot, jsc:system_os_library, jsc:the_systems
