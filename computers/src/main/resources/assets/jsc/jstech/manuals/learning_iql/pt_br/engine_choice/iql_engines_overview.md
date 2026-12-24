---
section: engine_choice
order: 393
icon: jsc:mainframe
---
# O que é um motor

Quando você digita uma instrução em IQL, alguma coisa precisa ler aquilo e decidir como a rede vai fazer o trabalho. Essa coisa é o motor. Ele é um programa que roda no Mainframe ([](jsc:mainframes)): lê a instrução, planeja os passos e entrega o plano para a parte da rede que bota a mão na massa.

> [!DEFINE] Motor
> Um programa do Mainframe que lê o IQL, planeja como a rede faz o trabalho e passa o plano adiante. Só um deles planeja de cada vez.

> [!DEFINE] Mainframe
> O computador único de uma rede em que rodam os programas da própria rede, como o motor que planeja o trabalho dela.

Um Mainframe novo já vem com o Midsoft IQL Server instalado e rodando, na versão da era dele, então você não precisa escolher nada para começar. Existem mais três: o NextgreIQL, o Prophet YourIQL e o Prophet Database. Cada um fala o próprio dialeto da linguagem e traz alguma coisa além do básico.

> [!DEFINE] Dialeto
> O jeito como cada motor fala IQL. Todos os dialetos aceitam o núcleo da linguagem, então as mesmas instruções básicas funcionam em qualquer motor.

A {{table}} mostra os motores.

Table: Os motores

| Motor | Dialeto | Eras | O que ele traz a mais |
| --- | --- | --- | --- |
| Midsoft IQL Server | IQL | Vintage a Exa | procedimentos e views |
| NextgreIQL | NextgreIQL | Legacy a Exa | explain, dicas ao planejador, extensões |
| Prophet YourIQL | YourIQL | Legacy a Exa | procedimentos e views, a partir da versão 5.0 |
| Prophet Database | Prophet | Vintage a Exa | procedimentos e views, estados declarados, assinaturas, explain, processamento perto dos dados |

## Qual escolher

- Fique com o Midsoft IQL Server enquanto você aprende. Ele já está lá, e o Management Studio só funciona com ele ([](jsc:midsoft_iql_server)).
- Escolha o NextgreIQL quando os seus crafts estiverem lentos ou dando errado, e você quiser ver o plano de cada um e mudar o que não gostou. Ele não guarda views nem procedimentos ([](jsc:nextgre_iql)).
- Escolha o Prophet YourIQL se você só quer a linguagem básica, e mais nada ([](jsc:prophet_youriql)).
- Escolha o Prophet Database quando você quiser que a rede cuide do estoque sozinha: você diz quanto tem que ter de um item, e ela crafta o que faltar ([](jsc:prophet_database)).

O Midsoft IQL Server e o Prophet YourIQL ocupam 24 MB da memória do Mainframe cada um. O NextgreIQL ocupa 48 MB, e o Prophet Database, 96 MB.

O que você já fez continua lá quando você troca de motor: os itens, os bancos de dados e os jobs funcionam com qualquer um. As views e os procedimentos também ficam salvos, esperando um motor que saiba usar eles.

## O que muda e o que não muda

O lugar de mexer no motor é a aba Serviços do Gerenciador de Rede ([](jsc:network_manager)), e um programa que precisa de um motor específico avisa quando você abre ele. Todos os motores respondem ao mesmo básico: transferências, crafts e as instruções do núcleo da linguagem.

Só um motor planeja de cada vez, que é o motor ativo. Quando você para ou troca ele, as Operações que já estavam andando continuam com os planos com que começaram. E dá para olhar, guardar e pegar itens sem motor nenhum, no programa Rede ou com o interac no prompt ([](jsc:network_interactor)).

Já os crafts, e tudo o que você digita em IQL, são recusados enquanto não tiver um motor rodando, até um SELECT simples. Para voltar ao normal, inicie um ([](jsc:engine_services)).

## Se algo der errado

> [!PROBLEM] Um craft ou uma consulta diz que o Network Operations Service está indisponível.
> Nenhum motor está rodando. Inicie um na aba Serviços ([](jsc:engine_services)).

> [!SEE] jsc:engines, jsc:engine_services
