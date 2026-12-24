---
section: by_hand_basics
order: 299
icon: jsc:cd_rom
---
# Instalando manualmente

Quase todo sistema se instala sozinho: você coloca a mídia dele em uma unidade, inicia o computador por ela, responde a algumas perguntas, e o instalador faz o resto. O Arch Linux e o Gentoo não têm instalador. Neles é você quem digita cada passo, na ordem, e o sistema responde como a ferramenta de verdade responderia.

Demora mais, só que você vê o que um instalador esconde: como um disco é dividido, o que faz o sistema iniciar e onde ficam as configurações dele. No fim, você tem um Linux enxuto, só com o que você mesmo colocou.

A mídia de instalação é o disquete, CD, DVD ou pen drive de onde um sistema é instalado, e a desses dois é um CD. Quando o computador inicia por ele, o CD abre um shell próprio, que é uma linha onde você digita comandos. Esse CD rodando é a mídia ao vivo.

> [!DEFINE] Mídia de instalação
> O disquete, CD (disco compacto), DVD (disco digital versátil) ou pen drive de onde um sistema é instalado.

> [!DEFINE] Mídia ao vivo
> Uma mídia de instalação que está rodando, com um shell só dela. Esse shell vem da mídia, e não do seu disco, e nada é instalado enquanto você não digitar os passos. O jogo também chama ela de mídia live.

O shell fala como as ferramentas de verdade, e recusa o que uma máquina de verdade recusaria naquela hora. Um erro aqui é igual ao erro de um computador real, então o que você aprende vale para os dois.

Table: Os dois sistemas que se instalam à mão

| Sistema | Shell da mídia | Como ele é montado |
| --- | --- | --- |
| Arch Linux | `zsh` | Os pacotes já vêm prontos no CD, e são copiados para o disco. |
| Gentoo | `bash` | Uma base pronta é descompactada do CD. Depois o kernel e o bootloader são compilados do código-fonte, e isso demora. |

> [!DEFINE] Arch Linux
> Um Linux que você instala à mão pela mídia ao vivo, colocando pacotes prontos no disco.

> [!DEFINE] Gentoo
> Um Linux que você instala à mão pela mídia ao vivo, e que compila o kernel e os programas do código-fonte.

Se você está em dúvida, comece pelo Arch Linux: ele tem menos passos, ocupa menos disco e não compila nada. Já o Gentoo continua compilando todo programa que você colocar nele depois, então ele pede um processador forte.

A instalação acaba quando você digita reboot. O shell recusa esse reboot enquanto faltar alguma coisa para o sistema novo iniciar, e lista o que falta. O tempo que tudo leva depende da sua máquina: uma mais lenta demora mais para compilar, no Gentoo, e para descompactar, no Arch Linux.

Antes de iniciar pela mídia, confira se você tem tudo ([](jsc:what_you_need)).

## Se você parar no meio

Você pode fechar o monitor, ou até desligar o computador, e quando voltar está tudo onde você deixou, inclusive os arquivos. Um passo que está rodando continua com o monitor fechado, só que desligar o computador interrompe ele, e aí é preciso digitar de novo.

Três coisas jogam a instalação inteira fora:

- Tirar o CD da unidade. O computador reinicia e não tem mais como continuar.
- Escolher o CD de novo na lista do firmware, porque aí começa outra instalação, do primeiro passo.
- Sair do mundo, ou ir para tão longe que o lugar do computador deixe de ser carregado, enquanto nenhum disco dele tem um sistema. Então termine a primeira instalação de um computador novo antes de sair.

## Se algo der errado

> [!PROBLEM] Você esperava um instalador, e abriu um shell.
> Esse shell é a mídia ao vivo. Nada foi instalado ainda: leia o passo a passo e vá digitando, a começar por help ([](jsc:the_walkthrough)).

> [!PROBLEM] O computador reiniciou no meio da instalação.
> O CD saiu da unidade, ou a unidade ficou sem o cabo. Coloque o CD de volta, inicie por ele e comece de novo do primeiro passo.

> [!SEE] jsc:installing, jsc:the_systems
