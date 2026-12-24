---
section: desktop_environments
order: 265
icon: jsc:monitor
---
# GNOME

O GNOME tem uma barra em cima e nenhum menu iniciar: os programas ficam numa visão de tela cheia, que você abre pela barra. Ele roda no Linux e nos BSDs, em hardware Legacy ou mais novo, e já vem com o NixOS e com o Solarix 10 em diante. O pacote se chama gnome, e quem faz é o GNOME Trust.

A cara dele também muda com a era. Num computador Legacy é o GNOME 1, com moldura grossa em relevo, título no meio em roxo apagado, cinzas quentes e botões salientes. Num Transition é o GNOME 2, e da Standard em diante é o GNOME de hoje.

> [!DEFINE] Visão geral de Atividades
> A visão de tela cheia do GNOME, com um campo de busca, os espaços de trabalho e uma grade com todos os programas.

Para abrir um programa, clique em Atividades, na esquerda da barra. A visão geral cobre a tela com o campo de busca, a faixa de espaços de trabalho e a grade de programas. Digite um nome ou clique no programa que quer. Clicar no vazio fecha ela.

No GNOME 2, dos computadores Transition, o menu é outro, com as seções Locais, Sistema, Preferências, Acessórios, Jogos, Internet e Ferramentas de sistema.

O GNOME chama os programas do jeito dele. Este Computador, por exemplo, vira Sobre.

```drawing jsc:desktop 97 O GNOME no Fedora.
{"system":"jsc:fedora","desktop":"jsc:gnome"}
```

A {{table}} mostra os nomes dele.

Table: Os nomes do GNOME

| Programa | Nome no GNOME |
| --- | --- |
| Arquivos | Arquivos |
| Editor | Editor de Texto |
| Prompt de Comando | Terminal |
| Calculadora | Calculadora |
| Monitor do Sistema | Monitor do Sistema |
| Configurações | Configurações |
| Este Computador | Sobre |
| Ajuda | Ajuda |
| Reprodutor de Mídia | Vídeos |
| Discos | Discos |

Em hardware Standard ou mais novo ele também traz as Conexões, que mostram a tela de outro computador ([](jsc:remote_desktop)).

Para instalar, use o comando do seu sistema, em [](jsc:install_a_desktop). No Fedora é dnf install gnome. Nas linhas de boot ele aparece como "Starting gnome Display Manager...".

## Arquivos, o gerenciador de arquivos

O caminho da pasta é uma fila de botões, e clicar num deles volta para aquela pasta. Na lateral ficam Recentes, a sua pasta pessoal com as pastas dela e o lixo; depois as unidades, com um botão de ejetar nas que saem; e por fim Outros locais. O que você selecionou aparece num aviso flutuante no canto, no lugar da barra de status.

Outros locais mostra o que tem Neste computador, com o espaço livre de cada unidade, e as Redes. Embaixo, Conectar ao servidor recebe o endereço de um servidor, e o botão Conectar abre ele.


## Se algo der errado

> [!PROBLEM] O gerenciador de pacotes diz "gnome precisa de hardware Legacy ou posterior".
> O computador é Vintage. Use um Legacy ou mais novo.

> [!PROBLEM] O gerenciador de pacotes diz "gnome já é a versão mais recente".
> Ele já está instalado. Como a área de trabalho só abre na próxima inicialização, reinicie o computador.

> [!SEE] jsc:install_a_desktop, jsc:desktop_program_names, jsc:eras
