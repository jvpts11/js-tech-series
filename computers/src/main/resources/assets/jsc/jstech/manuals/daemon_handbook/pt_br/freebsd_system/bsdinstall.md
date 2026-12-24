---
section: freebsd_system
order: 333
---
# Instalando o FreeBSD, página por página

O bsdinstall é o instalador do FreeBSD. Ele faz as perguntas em páginas, sempre na mesma ordem, e depois copia o sistema para o disco que você escolheu. Aqui você vê cada página antes de responder.

> [!DEFINE] bsdinstall
> O instalador do FreeBSD, que faz as perguntas em páginas, sempre na mesma ordem.

Você precisa de um computador da era Legacy ou mais novo, com um disco que tenha 2.048 MB livres, e do CD do FreeBSD numa Unidade de CD ligada a ele. Aperte [[F12]] enquanto o computador liga e escolha o CD ([](jsc:boot_menu)). Ter um Mirror na rede é opcional, mas com ele o instalador também oferece áreas de trabalho e já deixa a árvore de ports pronta.

> [!DEFINE] Coleção de Ports
> A árvore de ports, a pasta de receitas que compila programas a partir do código.

## As páginas, em ordem

Table: As páginas do bsdinstall

| Página | O que você faz |
| --- | --- |
| Bem-vindo | Aperte Instalar para começar. |
| Definir Hostname | Fique com o nome que já está no campo, ou digite outro. |
| Seleção de Distribuição | Marque ports para instalar a Coleção de Ports. Ela já vem marcada. |
| Particionamento | Escolha o disco e como ele vai ser usado. |
| Configuração do ZFS | Só depois de Auto (ZFS): escolha como o pool usa os discos. |
| Seleção de Mirror | Escolha o Mirror de onde baixar, ou nenhum, para instalar só pelo CD. |
| Extração de Arquivos | Espere o sistema ser copiado. |
| Configuração do Sistema | Marque os serviços que iniciam no boot. O cron já vem marcado, e o sshd não. |
| Área de Trabalho | Só quando um Mirror responde: escolha uma, ou Nenhum. |
| Concluído | Tire o CD e reinicie. |

CIMA e BAIXO andam pelas opções, [[Space]] marca uma caixa e [[Enter]] aperta o botão da página. Esse botão é Instalar na primeira, Selecionar na Configuração do ZFS, Reiniciar na última e OK em todas as outras. Não existe botão de voltar: para mudar uma resposta, aperte Cancelar e abra o instalador de novo. Nada é gravado antes da Extração de Arquivos.

```drawing jsc:installer 97 A página Seleção de Distribuição, com os conjuntos marcados.
{"system":"jsc:freebsd","page":"components","zoom":1.5,"zoom_x":50,"zoom_y":50}
```

## Escolhendo o disco

A página Particionamento lista os jeitos de instalar, cada um com o disco que vai usar, e embaixo todos os discos. Eles se chamam ada0, ada1 e assim por diante, na ordem das unidades. O Automático (UFS) coloca o sistema de arquivos do UNIX, o UFS, no disco inteiro.

A {{table}} mostra os jeitos de instalar.

Table: Os jeitos de instalar

| Opção | Quando aparece |
| --- | --- |
| Automático (UFS): usar todo o disco | O disco está vazio. |
| Automático (UFS): usar todo o disco, apagando o que tem nele | O disco tem um sistema ou arquivos, e eles são apagados. |
| Ao lado: compartilhar o disco com o sistema dele | O disco tem um sistema e ainda sobra espaço ao lado. |
| Auto (ZFS): Root-on-ZFS guiado | Num computador Transition ou mais novo, junto com as opções de UFS. |

> [!DEFINE] UFS
> O sistema de arquivos que o bsdinstall usa no disco.

## Auto (ZFS) e a página Configuração do ZFS

O Auto (ZFS) coloca o sistema num pool ZFS, chamado zroot, no lugar do UFS. O ZFS tira snapshots dos seus arquivos e consegue guardar tudo em dobro ([](jsc:snapshots), [](jsc:zfs_mirrors)). A página abre antes de qualquer gravação. As primeiras linhas são Instalar, que segue em frente, e Tipo de pool/discos, que diz como o pool usa os discos: stripe usa 1 disco, e mirror guarda os mesmos arquivos em 2 discos. A tecla [[T]] também troca. Para um mirror, você precisa de um segundo disco no computador, com pelo menos o tamanho do sistema. A página ainda mostra o nome do pool, o esquema de partição e o tamanho do swap.

> [!DEFINE] Pool ZFS
> Os discos onde o ZFS guarda o sistema, tratados como um lugar só. Um pool em mirror guarda cada arquivo duas vezes, em dois discos.

Antes de apagar um disco, o instalador pergunta "Apagar ada0?" e diz o que vai embora. Ele também avisa que "Isso não pode ser desfeito." Aperte Y para apagar, ou N para cancelar.

> [!WARNING] Apagar um disco leva embora todos os arquivos dele, e não tem como desfazer.

## Os serviços e o Mirror

A Seleção de Mirror pergunta de onde o pkg e o ports vão baixar. A linha "o Mirror da rede" só aparece quando um responde ([](jsc:mirror)). Se não, você instala pelo CD mesmo.

Quando a cópia termina, as suas respostas viram configurações. Marcar cron liga o cron, e marcar sshd liga o remote, e as duas você pode mudar depois ([](jsc:rc_services)). Com a caixa ports marcada e um Mirror em uso, a árvore de ports inteira já vai para o disco. Sem Mirror, o instalador deixa a pasta /usr/ports vazia, para o portsnap encher.

No fim, tire o CD, e o computador reinicia no sistema novo.

> [!DEFINE] Conjunto de distribuição
> Um pacote compactado com arquivos do sistema, como o base.txz ou o kernel.txz.

## Se algo der errado

> [!PROBLEM] A página Área de Trabalho não apareceu, ou a lista dela está vazia.
> Nenhum Mirror respondeu, você escolheu nenhum, ou ele não tem área de trabalho para o FreeBSD. Dá para colocar uma depois ([](jsc:install_a_desktop)).

> [!PROBLEM] A página Seleção de Mirror só oferece "nenhum".
> Esta rede não tem um Mirror. Coloque um Mirror Server num dos computadores dela ([](jsc:mirror)).

> [!PROBLEM] Você quer mudar uma resposta, e não tem botão de voltar.
> Aperte Cancelar e abra o instalador de novo.

> [!SEE] jsc:disks, jsc:installing, jsc:rc_services, jsc:mirror
