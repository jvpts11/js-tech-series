---
section: installing_linux
order: 287
---
# Instalando o Debian

O instalador do Debian é uma janela cinza com uma aba em cima, que traz o título da página. Você abre ele pela mídia de instalação, do mesmo jeito que o do Ubuntu ([](jsc:install_ubuntu)). É preciso ter um computador Legacy ou mais novo, e um disco com 4.096 MB livres. O Debian também tem uma versão para o processador Itanic.

A linha de baixo mostra as teclas. Só não confie muito nela: algumas das que ela cita não fazem nada aqui.

As páginas vêm em ordem, e ENTER passa de uma para a outra. A {{table}} mostra quais são.

Table: As páginas do instalador do Debian

| Página | Título na tela | O que você faz |
| --- | --- | --- |
| Disco | Particionar discos | Escolha o disco e aperte ENTER. |
| Nome | Configurar a rede | Digite o nome do computador e aperte ENTER. |
| Área de trabalho | Seleção de programas | Escolha uma área de trabalho, ou nenhuma, e aperte ENTER. |
| Cópia | Instalando o sistema base | Espere as etapas: descompactar o sistema, gravar a entrada de boot e definir o nome. |
| Fim | Concluir a instalação | Tire a mídia de instalação e aperte ENTER para reiniciar. |

A página dos discos lista cada disco com as partições dele embaixo, e logo depois diz o que vai fazer. Um disco vazio ele usa inteiro. Num disco que já tem alguma coisa, ele usa só o espaço livre e deixa o resto como está. Se você quer esse disco todo para o Debian, aperte E, que apaga o que tem nele ([](jsc:installing_linux_keys)).

A página do nome se chama "Configurar a rede", porque é assim que o instalador escreve. O que ela pede é o nome do computador, que também vira o nome dele na rede.

A página de programas lista as áreas de trabalho que vêm no disco, então não precisa de rede. "Nenhuma, somente o terminal" também está lá.

A linha de baixo diz "<Tab> move; <Espaço> seleciona; <Enter> ativa os botões". Aqui, Tab e Espaço não fazem nada. Use CIMA e BAIXO para andar, e ENTER para escolher.

```drawing jsc:installer 97 A página de partições do instalador do Debian.
{"system":"jsc:debian","page":"disk","zoom":1.2,"zoom_x":50,"zoom_y":30}
```

1. Inicie o computador pela mídia de instalação.
2. Escolha o disco e aperte ENTER.
3. Digite o nome do computador e aperte ENTER.
4. Escolha uma área de trabalho, ou nenhuma, e aperte ENTER.
5. Espere a cópia terminar.
6. Tire a mídia de instalação e aperte ENTER para reiniciar.

Deu certo quando o computador liga pelo próprio disco ([](jsc:first_boot)).

## Se algo der errado

> [!PROBLEM] A página de programas não mostra nenhuma área de trabalho.
> O computador é mais antigo do que todas elas, ou o instalador veio pela rede, de um Mirror que não tem nenhuma. Instale pelo disco, ou coloque uma depois da primeira inicialização com apt install gnome ([](jsc:apt)).

> [!PROBLEM] A página dos discos diz "Não há espaço para o Debian aqui."
> O disco não tem 4.096 MB livres. Escolha outro, ou aperte E para apagar este.

> [!PROBLEM] A linha de baixo diz "<Tab> move", mas o Tab não faz nada.
> Use CIMA e BAIXO para andar pelas opções, e ENTER para escolher.

> [!SEE] jsc:installing_linux_keys, jsc:first_boot
