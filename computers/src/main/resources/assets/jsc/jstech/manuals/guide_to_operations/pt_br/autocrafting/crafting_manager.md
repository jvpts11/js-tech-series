---
section: autocrafting
order: 147
---
# O Gerenciador de Fabricação

O Gerenciador de Fabricação é o programa que carrega receitas nas placas e nas interfaces de um Computador de Fabricação, e que mostra o que as peças de fabricação dele estão fazendo. Ele só roda em um Computador de Fabricação e não vem com nenhum sistema. Instale-o pelo CD dele, ou, numa área de trabalho Linux, pelo Mirror, em um sistema com janelas: o Frames XP ou mais novo, ou uma área de trabalho Linux, FreeBSD ou UNIX ([](jsc:programs)).

Você precisa de uma Placa de Fabricação para gerenciar receitas, e só um Computador de Fabricação carrega receitas ([](jsc:crafting_computers)).

O Gerenciador de Fabricação tem duas abas, "Receitas" e "Interfaces".

## A aba Receitas

O painel da esquerda lista as pastas e os arquivos .craft de um disco. Pressione o botão ao lado de De para escolher esse disco: o disco do próprio computador, ou uma mídia gravável em uma unidade vinculada ([](jsc:drives)). Um padrão que você salvou com Salvar no disco no Pattern Studio fica no disco do próprio computador, na pasta crafts quando o disco tem pastas ([](jsc:pattern_studio)). Clique duas vezes em uma pasta para abri-la, e clique duas vezes em ".." para voltar. Sem disco para ler, o botão mostra "nenhum disco" e o painel mostra "Insira um disco em uma unidade conectada". Uma pasta sem arquivos de padrão mostra "Nenhum arquivo .craft".

Clique em um arquivo para escolhê-lo. Shift+clique escolhe uma sequência de arquivos, Ctrl+clique põe ou tira um, e Ctrl+A escolhe todos.

O painel da direita lista os lugares onde o computador guarda receitas: a ROM de cada placa, e cada interface com as receitas da sua máquina. As receitas de bancada vão para a ROM de uma placa, e as receitas de máquina e de pipeline vão para uma interface. Digite na caixa Buscar receitas para reduzir essa lista às receitas cujo nome, ou o nome de cujo lugar, contém o que você digitou.

Table: Os botões da aba Receitas

| Botão | O que faz |
| --- | --- |
| Carregar | Coloca a receita selecionada no lugar escolhido em "em", ou no primeiro lugar com espaço. |
| Carregar tudo | Carrega todas as receitas da mídia. |
| Baixar | Grava as receitas de volta na mídia. |
| Remover | Remove a receita selecionada. |
| Mover para | Move a receita selecionada para outro lugar. |

## Carregando uma receita de um disco

1. Insira o disco com os arquivos .craft em uma unidade vinculada.
2. Pressione o botão ao lado de De, e escolha esse disco.
3. Selecione a receita no painel da esquerda.
4. Escolha o lugar em "em", ou deixe no primeiro lugar com espaço.
5. Pressione Carregar.

## A aba Interfaces

A aba Interfaces tem uma linha para cada Interface de Fabricação no cabo. A linha de resumo acima das linhas informa quantas das interfaces do cabo as placas comandam, e o número de Placas de Fabricação.

Table: As colunas da aba Interfaces

| Coluna | O que mostra |
| --- | --- |
| INTERFACE | O nome que você deu à interface, ou então o nome da máquina que ela alimenta. |
| PADRÕES | As receitas que ela guarda, como dois números: as receitas guardadas e a capacidade. |
| MODO | "Exclusiva" ou "Não exclusiva", como são os seus modos ([](jsc:crafting_interfaces)). |
| ESTADO | "Ociosa", "Pausado", "Não encosta em nenhuma máquina" quando não há nada que ela possa alimentar na frente dela, ou o que ela está fazendo enquanto trabalha. |
| JOBS | "Auto" quando o limite é 0, senão o próprio limite. |

Clique no modo para trocá-lo, e clique nas tarefas para aumentá-las em uma. As tarefas sobem até 16 tarefas, depois voltam para Auto, e um clique com o botão direito as diminui. A tela da própria interface permite até 64 tarefas. Os botões Pausar e Retomar pausam e reiniciam uma interface.

Cada placa aparece listada com as interfaces que comanda e com o quanto a ROM dela está cheia. Aparece a linha "N a mais no Cabo de Fabricação aguardam, sem comando de nenhuma, até que outra placa seja colocada" quando algumas interfaces não têm uma placa para comandá-las.

## Se algo der errado

> [!PROBLEM] A tela diz "É necessária uma Placa de Fabricação para gerenciar receitas."
> Coloque uma Placa de Fabricação no Computador de Fabricação.

> [!PROBLEM] A tela diz "Nenhuma Interface de Fabricação no cabo de fabricação deste computador."
> Coloque uma Interface de Fabricação no cabo de fabricação deste computador.

> [!PROBLEM] A tela diz "Nenhuma placa e nenhuma interface".
> Dê ao computador uma Placa de Fabricação, e coloque interfaces no cabo dele.

> [!PROBLEM] O painel diz "Insira um disco em uma unidade conectada".
> O Gerenciador de Fabricação não tem disco para ler. Insira um disco gravável em uma unidade ligada ao computador, ou salve o seu padrão no disco do próprio computador pelo Pattern Studio.

> [!PROBLEM] A tela diz que o cabo passa de um número de blocos, e que "as máquinas depois dele ficam fora de alcance".
> O seu cabo de fabricação continua além do que o computador segue. Encurte o trecho: aproxime as máquinas do Computador de Fabricação ([](jsc:how_autocrafting_works)).

> [!PROBLEM] A tela diz "Nenhum arquivo .craft".
> A mídia não tem nenhum padrão. Grave o padrão de novo, ou insira a mídia certa.

> [!SEE] jsc:crafting_computers, jsc:crafting_interfaces, jsc:crafting_cards, jsc:drives, jsc:pattern_encoders, jsc:input_routers_and_receiving_buses
