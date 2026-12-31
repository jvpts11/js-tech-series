---
section: mint_system
order: 297
---
# Fazendo as partições você mesmo

Dá para pôr uma pasta do Linux numa partição só dela. A que mais vale a pena é a /home, onde ficam os seus arquivos: se você instalar o sistema de novo por cima da partição dele, a /home continua como estava. Além disso, uma pasta na própria partição não enche o disco das outras.

> [!DEFINE] Ponto de montagem
> A pasta em que uma partição aparece. A que fica em / guarda o sistema e tudo que não estiver em outra partição.

No instalador do Linux Mint, escolha Outra opção na primeira página e aperte Continuar. Aparece uma tabela com todos os discos, as partições deles e o espaço livre.

A {{table}} mostra as pastas que podem ficar separadas.

Table: As pastas que podem ter partição própria

| Ponto de montagem | O que tem nela |
| --- | --- |
| `/` | O sistema. Sem ela nada é instalado. |
| `/home` | Os seus arquivos. |
| `/boot` | O que inicia o sistema. |
| `/var` | Registros, correio e bancos de dados. |
| `/srv` | O que o computador serve para a rede. |

1. Clique numa linha que diz espaço livre e aperte +.
2. Digite o tamanho em megabytes, ou deixe como está para usar todo o espaço.
3. Abra Usar como e escolha o sistema de arquivos. O ext4 é uma boa escolha.
4. Abra Ponto de montagem e escolha / para a primeira partição. A lista avisa quais pastas já têm lugar, e em qual partição.
5. Aperte OK e faça o mesmo para a /home.
6. Aperte Instalar agora.

Deu certo se, depois que o computador ligar pelo próprio disco, o df mostrar uma linha terminando em /home.

As partições são criadas e apagadas na hora em que você aperta OK ou -, como nos outros instaladores. O Reverter só esquece os pontos de montagem.

Todas as pastas ficam no disco do sistema. A partição de outro disco vira uma unidade separada, dentro de /media.

> [!NOTE]
> Para instalar de novo sem perder os seus arquivos, escolha a mesma partição para a /home, aperte Alterar... e deixe Formatar a partição desmarcado.

## Se algo der errado

> [!PROBLEM] O Instalar agora não faz nada, e aparece uma linha vermelha embaixo da tabela.
> Nenhuma partição está montada em /. Escolha uma, aperte Alterar... e dê a ela o ponto de montagem /.

> [!PROBLEM] O Ponto de montagem está cinza.
> A partição está como swap, FAT32 ou partição EFI, que não guardam pastas do Linux. Escolha ext4 em Usar como.

> [!PROBLEM] Os arquivos da /home sumiram depois de instalar de novo.
> O Formatar a partição estava marcado nela.

> [!SEE] jsc:mint_install, jsc:nixos_by_hand
