---
section: network_remote
order: 112
icon: jsc:personal_computer
---
# TeamPeeker: espiando o computador de um parceiro

O TeamPeeker entra no computador de um parceiro só com o nome dele e um código, na sua rede ou em qualquer rede federada com ela, sem encaminhar porta nenhuma. Serve para ajudar alguém direto no computador da pessoa, ou para passar arquivos de uma rede para outra. Os dois computadores precisam ter o programa instalado. Ele roda no Frames, no Linux e no Quince, da era Legacy em diante, e ocupa 40 MB de disco.

> [!DEFINE] TeamPeeker
> O programa que entra no computador de um parceiro pelo nome e por um código de uso único, para usar a tela dele ou mover arquivos.

O disco de instalação aparece nas construções abandonadas ([](jsc:abandoned_buildings)), e um Programador também vende ([](jsc:computer_villagers)). Se a sua rede tem um Mirror, dá para instalar pelo nome, teampeeker ([](jsc:programs)).

## Deixando alguém espiar

Abra o TeamPeeker. Do lado esquerdo da janela ficam o nome do seu computador, do jeito que os parceiros procuram ele, e um código de uso único. Passe os dois para o seu parceiro. O código muda toda vez que o TeamPeeker abre, então quem anotou um código antigo não entra mais com ele. Enquanto o parceiro espia, vocês dois veem a mesma tela, e nada fica travado.

## Espiando um parceiro

1. Digite o nome do parceiro do lado direito.
2. Escolha Controle remoto, para usar a tela dele, ou Transferência de arquivos, para mover arquivos.
3. Aperte Espiar o parceiro e digite o código que o TeamPeeker dele está mostrando agora.

O Controle remoto abre a área de trabalho dele em uma janela com o nome dele no título. A Transferência de arquivos abre dois painéis, o seu computador e o dele: escolha um arquivo, aperte Enviar ou Receber, e a lista Transferências mostra o que já foi.

O TeamPeeker só acha computadores que têm o próprio gabinete no mundo. Para um servidor de rack, use uma [área de trabalho remota](jsc:remote_desktop) ou o Controle Remoto.

## A licença gratuita

O TeamPeeker é gratuito para uso pessoal. Só que, depois de uns três minutos espiando, ele começa a suspeitar de uso comercial: aparece um aviso, e dez segundos depois a sessão acaba. Você pode começar outra na hora. Se o parceiro for um Mainframe, ou qualquer coisa que não seja um Computador Pessoal ou um notebook, o aviso ainda reclama que você está espiando uma fazenda de servidores. Para acabar com isso de vez, carregue uma licença comercial no seu computador.

A licença é um arquivo .lic. Ela aparece em pendrives Vaultis Pocket, em datacenters, bancos, escritórios da Midsoft, softwarehouses e startups abandonados, da era Standard em diante. Copie o arquivo para o computador, abra Licença, Carregar licença..., aperte Procurar... e escolha ele. A linha de status passa a mostrar para quem a licença foi feita. O mesmo arquivo serve em quantos computadores você quiser. Só não adianta editar: uma licença alterada à mão fica com o selo errado, e o TeamPeeker recusa.

## Se algo der errado

> [!PROBLEM] O TeamPeeker não encontra nenhum parceiro com esse nome.
> Confira o nome que o TeamPeeker do parceiro mostra. Ele precisa estar na sua rede ou em uma federada, e não pode ser um servidor de rack.

> [!PROBLEM] Diz que esse não é o código do parceiro.
> O código muda toda vez que o TeamPeeker dele abre, então peça o que está na tela agora. Se ele nunca abriu o TeamPeeker, ainda não existe código: peça para abrir.

> [!PROBLEM] Diz que foram códigos errados demais.
> Depois de três códigos errados, cada novo erro faz você esperar: 5 segundos no primeiro, e o dobro a cada vez, até 10 minutos. Confirme o código com o parceiro antes de tentar de novo.

> [!PROBLEM] A sessão terminou depois de um aviso.
> A licença gratuita suspeitou de uso comercial. Carregue um arquivo de licença para ela parar com isso.

> [!SEE] jsc:remote_desktop, jsc:remote_access, jsc:shared_folders
