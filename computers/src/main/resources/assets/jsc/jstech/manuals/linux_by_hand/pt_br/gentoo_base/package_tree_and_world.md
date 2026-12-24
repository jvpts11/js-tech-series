---
section: gentoo_base
order: 322
---
# A árvore de pacotes, o perfil e o @world

O Portage instala programas seguindo receitas, e a árvore de pacotes é a coleção delas, uma para cada programa. Sem a árvore ele não conhece programa nenhum, então ela é a primeira coisa que o sistema novo precisa.

> [!DEFINE] Ebuild
> A receita de compilação de um programa: de onde vem o código-fonte e como compilar.

Ela vem de um snapshot, que é uma cópia do repositório em uma certa data. O Portage confere o snapshot pela soma de verificação e pela assinatura GPG (GNU Privacy Guard). São dois jeitos de conseguir a árvore: o emerge-webrsync usa o snapshot que veio no CD, e o emerge --sync copia o mais novo de um [Mirror](jsc:mirror), por rsync. Os dois funcionam em um sistema que ainda não tem árvore, mas só o segundo precisa de rede.

1. Dentro do sistema novo, digite emerge-webrsync e aperte [[Enter]].
2. Digite eselect profile list e aperte [[Enter]], para ver os perfis.
3. Digite eselect profile set e o número que você quer, e aperte [[Enter]].
4. Digite emerge --ask --verbose --update --deep --newuse @world e aperte [[Enter]].

Para o sistema iniciar, só o primeiro passo é necessário. O perfil e o @world o reboot só cobra quando o servidor pede todos os passos ([](jsc:reboot_checklist)).

No fim do emerge-webrsync aparece um aviso de que 14 itens de notícias precisam ser lidos. É só um aviso, pode seguir em frente: se você digitar eselect news, ele responde que nenhuma notícia é uma boa notícia.

> [!DEFINE] Perfil
> Um conjunto de opções padrão de compilação, com um nome. Ele diz como os programas são compilados, e não instala nada.

O perfil define o padrão que toda compilação segue. Escolha um da tabela. Se você não sabe qual, fique com o primeiro, que é o básico.

A {{table}} mostra os perfis.

Table: Os perfis

| Número | Perfil |
| --- | --- |
| 1 | `default/linux/vel64/23.0` |
| 2 | `default/linux/vel64/23.0/systemd` |
| 3 | `default/linux/vel64/23.0/desktop` |
| 4 | `default/linux/vel64/23.0/desktop/gnome` |
| 5 | `default/linux/vel64/23.0/desktop/plasma` |
| 6 | `default/linux/vel64/23.0/no-multilib` |
| 7 | `default/linux/vel64/23.0/hardened` |

Escolha com eselect profile set mesmo que o 1 sirva para você, porque a conferência procura uma escolha sua. O asterisco na lista marca o que está valendo. No lugar do número, você também pode digitar o nome inteiro.

> [!DEFINE] @world
> O conjunto dos pacotes que o sistema quer ter. Atualizar o @world é atualizar todos eles.

O comando de atualização compila todos os pacotes do @world que o Mirror tem em uma versão mais nova que a do CD. Se não há um Mirror, a base já está tão nova quanto a árvore dela, e o Portage diz "Nada para instalar; saindo.", o que também conta como feito. Cada pacote tem as suas USE flags, que ligam ou desligam os recursos opcionais dele.

> [!DEFINE] USE flag
> Uma chave que liga ou desliga um recurso opcional de um programa na hora de compilar.

A {{table}} mostra os pacotes do @world.

Table: Os pacotes do @world

| Pacote e versão | Arquivo e tamanho | USE flags |
| --- | --- | --- |
| `sys-libs/ncurses 6.5_p20250125` | ncurses-6.5.tar.gz, 3,6 MB; substitui a 6.4_p20240414 | Ligadas: cxx, tinfo. Desligadas: debug, doc. |
| `app-shells/bash 5.2_p37` | bash-5.2.tar.gz, 10,7 MB; substitui a 5.2_p26 | Ligadas: net, nls, readline. Desligadas: afs, plugins. |
| `app-editors/vim 9.1.0794` | vim-9.1.0794.tar.gz, 16,8 MB; não substitui nada | Ligadas: acl, crypt, nls. Desligadas: X, lua, perl. |

Com o --ask, o Portage para e pergunta: "Quer instalar estes pacotes? [Yes/No]". Se a resposta começar com n, ele desiste e escreve Saindo. Com qualquer outra, ou só com [[Enter]], ele segue.

Cada pacote passa pelas mesmas fases: o arquivo é baixado do Mirror, descompactado, preparado, configurado e compilado, e no fim o resultado é instalado e colocado no sistema.

## Se algo der errado

> [!PROBLEM] O emerge diz "A árvore do portage está vazia".
> Rode o emerge-webrsync, ou o emerge --sync, antes de instalar qualquer coisa.

> [!PROBLEM] O emerge diz "Não foi possível resolver mirror://network".
> Esse pacote não está no CD, e a rede não tem um Mirror. Termine a instalação sem ele, e instale quando o computador estiver em uma rede com um.

> [!PROBLEM] O emerge diz "comando não encontrado" fora do sistema novo, porque o gerenciador de pacotes é do sistema novo.
> Entre antes no sistema novo: chroot /mnt/gentoo /bin/bash.

> [!PROBLEM] O emerge diz "Nenhum pacote informado."
> Digite o nome de pelo menos um pacote depois do emerge.

> [!PROBLEM] O emerge diz que não há ebuilds para satisfazer o nome que você digitou.
> Confira se o nome está certo. Ele tem que ser o de um programa que o Mirror tem ([](jsc:building_from_source)).

> [!PROBLEM] O eselect diz que o alvo não parece ser válido.
> Digite um número da lista que o eselect profile list mostra.

> [!SEE] jsc:make_conf, jsc:kernel_gentoo, jsc:building_from_source
