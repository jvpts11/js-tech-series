---
section: gentoo_system
order: 327
---
# Como compilar programas do código-fonte

No Gentoo, você instala programas com o emerge, o mesmo que você já usou na instalação. O Portage compila cada um do código-fonte na sua máquina, então todo programa demora um pouco. O código vem de um Mirror, e por isso o computador precisa estar em uma rede que tenha um ([](jsc:mirror)).

Um processador com clock maior compila mais rápido. E quantas compilações rodam ao mesmo tempo é o menor de dois números: o do MAKEOPTS ([](jsc:make_conf)) e a quantidade de núcleos da máquina. Pelo menos 1 sempre roda.

Para pedir um programa, digite a categoria e o nome, como em kde-plasma/plasma-meta, ou só o nome, com letras maiúsculas ou minúsculas. A categoria depende do tipo: os aplicativos ficam em app-misc, e os serviços em net-misc.

Você pode pedir programas durante a instalação ou depois, com o sistema rodando. Durante a instalação, o emerge só aceita um programa que roda em Linux, que não é um serviço em segundo plano e que serve para a máquina e a era dela. O que você pedir nessa hora já está no sistema novo quando ele iniciar.

Para instalar uma área de trabalho, digite emerge --ask kde-plasma/plasma-meta. Estes são os pacotes que ele compila, na ordem:

Table: O que o KDE Plasma traz

| Pacote | Versão | Tamanho do arquivo |
| --- | --- | --- |
| `dev-qt/qtbase` | 6.7.3 | 48,0 MB |
| `kde-frameworks/kconfig` | 6.6.0 | 2,1 MB |
| `kde-frameworks/kcoreaddons` | 6.6.0 | 2,4 MB |
| `kde-plasma/kwin` | 6.1.5 | 8,6 MB |
| `kde-plasma/plasma-workspace` | 6.1.5 | 19,0 MB |
| `kde-plasma/plasma-meta` | só listado | nenhum |

As outras áreas de trabalho têm as suas próprias listas de pacotes: peça gnome-base/gnome para o GNOME, gnome-extra/cinnamon para o Cinnamon e x11-wm/cde para o CDE (Common Desktop Environment). Um pacote que só é listado, como o meta-pacote da área de trabalho, não leva tempo nenhum. A área de trabalho aparece na próxima vez que o computador iniciar.

## O emerge no sistema instalado

Depois que o Gentoo inicia pelo seu disco, o emerge continua sendo o gerenciador de pacotes dele, e continua compilando tudo o que instala. Todas as formas dele precisam do Mirror pela rede, menos a que remove um pacote.

Table: O que o emerge faz no sistema instalado

| O que digitar | O que faz |
| --- | --- |
| `emerge <pacote>` | Compila e instala o pacote. |
| `emerge --ask <pacote>` | Mostra o que vai compilar, e pergunta antes de começar. |
| `emerge --search [termo]` | Procura no Mirror os pacotes que têm esse termo no nome. |
| `emerge --sync` | Lê de novo as listas do Mirror. |
| `emerge --update @world` | Atualiza todos os pacotes instalados para a versão que o Mirror tem. |
| `emerge --unmerge <pacote>` | Remove o pacote. |
| `emerge -pvuD @world` | Mostra o que o emerge --update @world atualizaria, com a versão que você tem de cada pacote, sem instalar nada. |

```command
id: jsc:command/linux/emerge
```

## Se algo der errado

> [!PROBLEM] O emerge diz que não há ebuilds para satisfazer o nome que você digitou.
> Confira se o nome está certo, ou use a categoria junto, como em kde-plasma/plasma-meta. Se está certo, o Mirror ainda não tem esse programa, ou esta máquina não consegue rodar ele.

> [!PROBLEM] O emerge diz "A árvore do portage está vazia".
> Rode o emerge-webrsync antes ([](jsc:package_tree_and_world)).

> [!PROBLEM] O emerge diz "Não foi possível resolver mirror://network".
> A rede não tem um Mirror. Ligue o computador a uma que tenha ([](jsc:mirror)), e tente de novo.

> [!SEE] jsc:make_conf, jsc:package_tree_and_world, jsc:gentoo_reboot
