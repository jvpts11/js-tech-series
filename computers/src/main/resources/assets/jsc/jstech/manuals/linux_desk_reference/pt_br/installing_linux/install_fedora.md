---
section: installing_linux
order: 288
---
# Instalando o Fedora

O instalador do Fedora, o "instalador do Fedora", não vai página por página. Ele mostra um hub: uma lista com todas as perguntas, cada uma já com a resposta que tem até agora. As marcadas com [x] estão respondidas, e as com [!] ainda faltam. Você abre as que quer mudar e volta para o hub depois de cada uma.

Ele abre pela mídia de instalação, do mesmo jeito que o do Ubuntu ([](jsc:install_ubuntu)). É preciso ter um computador Legacy ou mais novo, e um disco com 8.192 MB livres. O Fedora também tem uma versão para o processador Itanic.

Para abrir uma pergunta, aperte o número dela, ou ande com CIMA e BAIXO e aperte ENTER. Quando não faltar nada, aperte B para começar. O próprio hub lembra disso embaixo: "B inicia a instalação quando não falta mais nada."

Table: As perguntas do instalador do Fedora

| Página | Título na tela | O que você faz |
| --- | --- | --- |
| Hub | Instalação | Lista todas as perguntas. Abra uma, responda e volte. |
| Disco | Destino da Instalação | Escolha o disco e aperte ENTER. |
| Área de trabalho | Seleção de programas | Escolha uma área de trabalho, ou nenhuma, e aperte ENTER. |
| Nome | Nome do host | Digite o nome do computador e aperte ENTER. |
| Cópia | Progresso | Espere as etapas, do ambiente de instalação até o nome do host. |
| Fim | Concluído! | Tire a mídia de instalação e aperte ENTER para reiniciar. |

O instalador já preenche o que consegue: o primeiro disco com espaço para o sistema, e o nome que o computador já tem. Por isso o hub pode não ter nada pendente, e aí só vale conferir a área de trabalho. Elas vêm no disco, então dá para ter uma mesmo sem rede.

A dica embaixo do hub diz "Faça uma escolha entre as opções acima ['b' para começar a instalação, 'q' para sair, 'r' para atualizar]:". O Q sai, como o F3, enquanto nada foi gravado no disco. O R não muda nada, porque a página já está sempre atualizada. Nas páginas do disco e da área de trabalho, o C volta para o hub, como o ENTER.

```drawing jsc:installer 97 O Destino da Instalação do Fedora, no terminal.
{"system":"jsc:fedora","page":"disk","zoom":2}
```

1. Inicie o computador pela mídia de instalação do Fedora.
2. Aperte 1 para abrir a primeira pergunta, escolha o disco e aperte ENTER.
3. Aperte 2 para a área de trabalho e 3 para o nome, e responda do mesmo jeito.
4. Aperte B para começar a instalação.
5. Quando aparecer Concluído!, tire a mídia de instalação e aperte ENTER.

Deu certo quando o computador liga pelo próprio disco ([](jsc:first_boot)).

## Se algo der errado

> [!PROBLEM] O B não faz nada.
> Alguma pergunta ainda está com [!]. Abra ela pelo número, responda e aperte B de novo.

> [!PROBLEM] A página Seleção de programas não mostra nenhuma área de trabalho.
> O computador é mais antigo do que todas elas, ou o instalador veio pela rede, de um Mirror que não tem nenhuma. Instale pelo disco, ou coloque uma depois da primeira inicialização com dnf install gnome ([](jsc:dnf)).

> [!PROBLEM] O Q não sai.
> A cópia já começou, e não dá para largar no meio. Espere ela terminar.

> [!SEE] jsc:installing_linux_keys, jsc:dnf
