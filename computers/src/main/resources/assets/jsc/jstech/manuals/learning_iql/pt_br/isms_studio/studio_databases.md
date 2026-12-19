---
section: isms_studio
order: 407
---
# Bancos de dados no estúdio

O estúdio mostra os bancos de dados da rede no seu Object Explorer e deixa você fazer um, ver o que ele pesa, e desenhar uma tabela, cada um numa janela própria. O banco de dados que uma aba de consulta usa fica no seletor da barra de ferramentas, e o título da janela nomeia a rede e esse banco de dados.

## Novo Banco de Dados

Clique com o botão direito em Bancos de Dados no Object Explorer e escolha Novo Banco de Dados..., ou use o menu do nó do servidor.

1. Digite o nome do banco de dados na página Geral.
2. Marque os servidores onde guardar os dados dele; cada um mostra quanto do seu disco está usado. Marque Dedicar para dá-los só ao banco de dados, para que o master pare de escrever ali.
3. Escolha o servidor onde vai o log dele.
4. Leia os arquivos que o banco de dados vai ter, os seus caminhos em cada servidor e os seus tamanhos, e pressione OK.

Script mostra a instrução que a janela vai rodar, como CREATE DATABASE a escreve ([](jsc:databases_master)), para você copiá-la para uma aba de consulta em vez disso.

## Propriedades do Banco de Dados

Clique com o botão direito num banco de dados e escolha Propriedades. A página Geral diz o seu estado, o seu tamanho, as suas linhas e quantas delas o Mainframe mantém na memória. A página Arquivos lista cada arquivo com o seu servidor, caminho, tamanho e crescimento, e uma barra mostra o que os enche: linhas de tabelas, linhas de itens e arquivos guardados. Um banco de dados Recovery Pending nomeia o servidor que está ausente.

## Desenhando uma tabela

Clique com o botão direito numa tabela e escolha Design. Abre uma aba com as suas colunas: o nome de cada uma, o seu tipo e se permite nulos, com a sua chave marcada. Debaixo delas, as propriedades da tabela dizem se ela guarda itens e de onde vem ([](jsc:databases_tables)).

## Mensagens

Uma instrução que o motor recusa aparece na aba Mensagens em vermelho, numerada como o motor em execução a numera: Msg no Midsoft IQL Server, ERROR no NextgreIQL e no Prophet YourIQL, ORA no Prophet Database.

> [!SEE] jsc:studio_explorer, jsc:databases_master
