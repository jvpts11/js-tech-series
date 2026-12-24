---
section: system_v_start
order: 350
---
# O instalador

Você instala o UNIX System V pelo disquete dele, com o instalador do System V. Ele pergunta duas coisas, o disco e o nome do computador, e aí copia o sistema para o disco. O instalador ocupa o terminal inteiro, sempre com uma faixa em vídeo invertido no alto.

Você precisa de um computador da era Vintage ou mais novo, de uma Unidade de Disquete nele ou ligada a ele, e de um disco com pelo menos 10 MB livres. O disquete não tem receita: procure nos baús das construções abandonadas, ou compre do Programador ([](jsc:installing)). No fim, o UNIX System V está no disco, e o computador inicia nele depois de reiniciar.

1. Coloque o disquete do System V na Unidade de Disquete, ligue o computador e escolha o disquete no Setup do firmware ou no Menu de Inicialização ([](jsc:firmware)).
2. Na página de configurações, escolha o disco com [[Up]] e [[Down]].
3. Digite o nome do computador. Ele aparece depois de "Nome do computador:".
4. Se o disco já tem um sistema, aperte [[1]] para apagar ele ou [[2]] para ficar com os dois. Quando tem espaço para os dois, o antigo só sai se você pedir.
5. Aperte [[Enter]] para continuar e espere a cópia. Pode fechar o monitor, que ela não para.
6. Na última página, tire o disquete e aperte [[Enter]] para reiniciar. O computador inicia no UNIX System V.

```drawing jsc:installer 97 O instalador pergunta qual é o disco, no terminal.
{"system":"jsc:unix","page":"welcome","zoom":2}
```

A {{table}} mostra as três páginas. A linha de baixo de cada uma diz quais teclas funcionam ali.

Table: As três páginas

| Página | O que mostra |
| --- | --- |
| Configurações | A pergunta sobre o disco, a lista dos discos e o nome do computador. |
| Cópia | Quatro etapas, cada uma com concluído, copiando ou aguardando ao lado: Sistema base, Utilitários, Ajuda on-line e Páginas de manual. |
| Conclusão | O nome, o espaço usado e, se você instalou ao lado de outro sistema, a ordem de boot. |

A página de configurações diz "Escolha o disco para instalar o UNIX System V:" e mostra um disco por linha. A linha começa com o número do slot do disco e o rótulo dele, e termina com o que ele tem, ou "Nada", e o espaço livre.

> [!DEFINE] Slot de disco
> O lugar do computador onde fica um disco. O instalador mostra esse lugar como um número.

Nessa página, o [[F3]] sai da instalação, e nada foi gravado ainda.

## Ao lado de outro sistema

Se o disco já tem um sistema, o instalador pergunta antes: "<rótulo do disco> contém <o que ele tem>. O que deve acontecer com ele?" A seta marca a opção que vai valer.

A {{table}} mostra as duas opções.

Table: O que fazer com um disco que já tem um sistema

| Opção | O que acontece |
| --- | --- |
| `1  Apagar <disco> e instalar o UNIX System V` | O disco é apagado, e o sistema novo fica sozinho nele. |
| `2  Instalar o UNIX System V ao lado de <o que ele tem>` | O sistema novo vai para o mesmo disco, ao lado do antigo. Essa opção fica apagada quando não tem espaço para os dois. |

> [!WARNING] A primeira opção apaga tudo que está no disco, e não só o sistema antigo.

O UNIX não tem um menu que pergunta qual sistema iniciar: o computador inicia a partição ativa, ou a que você escolher no Menu de Inicialização do firmware ([](jsc:two_systems_on_a_disk)).

## Se algo der errado

> [!PROBLEM] A página de configurações diz "Sem espaço aqui. Apague este disco, ou escolha outro."
> Esse disco não tem espaço para o sistema. Escolha outro da lista, com pelo menos 10 MB livres.

> [!PROBLEM] A página de configurações diz "Nenhum disco desta máquina tem espaço para ele."
> Coloque um disco com pelo menos 10 MB livres e inicie pelo disquete de novo.

> [!PROBLEM] O computador inicia no sistema antigo, e não no disquete.
> O disco vem antes do disquete na ordem de boot. Reinicie e escolha o disquete no Menu de Inicialização ([](jsc:firmware)).

> [!SEE] jsc:installpkg, jsc:firmware, jsc:two_systems_on_a_disk
