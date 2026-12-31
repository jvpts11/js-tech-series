---
section: operations
order: 139
icon: jsc:mainframe
---
# Motores

O motor é o programa que lê o IQL e planeja o trabalho da rede. Da Vintage à Advanced, todo Mainframe novo já vem com um, o Midsoft IQL Server, instalado e rodando, então você não precisa escolher nada para usar uma rede. Esta página é para o dia em que você quiser algo que outro motor oferece. Cada um fala o IQL do seu jeito, com os seus próprios extras, e só um de cada vez planeja o trabalho.

Table: Os motores

| Motor | O que oferece | Versões por era |
| --- | --- | --- |
| Midsoft IQL Server | IQL, com views e procedimentos. | Vintage 4.2, Legacy 2000, Transition 2008, Standard 2012, Advanced 2022, Exa 2025 |
| NextgreIQL | Mostra o plano que fez e como ele rodou, aceita dicas que mudam o plano, aceita extras de outros mods e guarda views e procedimentos. | Legacy 7.0, Transition 8.3, Standard 9.0, Advanced 16, Exa 18 |
| Prophet YourIQL | IQL puro, rápido e leve na memória, com views e procedimentos a partir da versão 5.0. | Legacy 3.23, Transition 5.1, Standard 5.6, Advanced 9.0, Exa 11.0 |
| Prophet Database | Você diz como a rede deve ficar, e ele descobre quais Operações fazem isso. Também atende assinaturas, e mantém catálogos plugáveis e um standby. | Vintage 7, Legacy 9i, Transition 11g, Standard 12c, Advanced 23ai, Exa 26ai |

Um motor só pode ser instalado num Mainframe de uma era que esteja na linha dele, e na versão daquela era. Todo Mainframe novo já vem com o Midsoft IQL Server da era dele, e você troca por outro quando quiser o que esse outro faz. Cada motor responde do jeito dele: onde o Midsoft IQL Server diz "Comandos concluídos com êxito", o NextgreIQL diz CREATE TABLE. Os jobs funcionam com qualquer motor, porque quem cuida deles é o Motor de Automação ([](jsc:automation_engine)).

O Prophet Database trabalha de um jeito diferente dos outros. Em vez de dizer o que fazer, você diz como a rede tem que estar, e ele se encarrega de manter assim. O livro Aprendendo IQL explica cada motor a fundo ([](jsc:iql_engines_overview)).

Alguns programas só funcionam com um certo motor. O IQL Server Management Studio precisa do Midsoft IQL Server, da versão 2000 em diante. O Nextgre Planner Studio precisa do NextgreIQL, e o Prophet Reactive Console e o Prophet IQL Developer precisam do Prophet Database.

## Trocando de motor

1. Consiga o disco do motor. Os discos aparecem em construções abandonadas ([](jsc:abandoned_buildings)), e o Programador vende ([](jsc:computer_villagers)).
2. Coloque o disco em uma unidade ligada ao Mainframe e instale o motor ali, como qualquer programa ([](jsc:programs)).
3. No Gerenciador de Rede, abra a aba Serviços, clique em Trocar... e escolha o motor novo ([](jsc:engine_services)).

Deu certo quando o cartão da aba Serviços mostra o nome do motor novo e diz que ele está rodando.

A troca leva de 2 segundos a 2 minutos, e demora mais quanto mais tipos de item a rede tiver. Enquanto isso, o que já estava rodando continua, mas nenhum plano novo é aceito.

Sem nenhum motor rodando, a rede só faz transferências: SELECT, INSERT, MOVE e DELETE continuam levando itens de um lado para o outro. CRAFT, QUERY e UPDATE são recusados.

## Se algo der errado

> [!PROBLEM] Um programa diz que não achou nenhum motor compatível nesta rede.
> O motor de que ele precisa não está neste Mainframe, ou está parado. Instale ou inicie esse motor ([](jsc:engine_services)).

> [!PROBLEM] A resposta diz "Network Operations Service indisponível".
> Nenhum motor está rodando, ou um está sendo trocado. Se for uma troca, espere ela acabar, que o trabalho em andamento continua. Se o motor estiver parado, inicie ele na aba Serviços ([](jsc:engine_services)).

> [!PROBLEM] Um programa pede um motor com um recurso que a rede não tem.
> O motor deste Mainframe não tem esse extra. Use um que tenha ([](jsc:engine_problems)).

> [!SEE] jsc:iql, jsc:automation_engine
