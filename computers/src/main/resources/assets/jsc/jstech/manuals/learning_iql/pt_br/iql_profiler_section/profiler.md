---
section: iql_profiler_section
order: 407
---
# O IQL Server Profiler

O IQL Server Profiler grava o trabalho da rede enquanto ele acontece, uma linha para cada coisa. Quando um craft ou uma consulta faz algo que você não esperava, ele mostra passo a passo o que a rede fez, e quem pediu.

Ele faz parte do IQL Server Management Studio, então não precisa instalar mais nada ([](jsc:studio_overview)). Abra pelo menu Ferramentas do estúdio, em IQL Server Profiler. Ele tem uma janela só dele, em vez de uma aba, e pode ficar gravando enquanto você faz outra coisa.

A gravação se chama rastreamento. É uma sessão que você inicia, pausa, para e salva em um arquivo, e cada nova recebe um número.

> [!DEFINE] Rastreamento
> Uma gravação do Profiler. Ela começa, pausa e para, e as linhas dela podem ser salvas em um arquivo.

1. Clique em Eventos e marque os grupos que interessam. Com todos ligados, a janela enche rápido numa rede movimentada.
2. Aperte Iniciar.
3. Faça o que você quer acompanhar: peça o craft, ou rode a consulta.
4. Aperte Parar, clique em uma linha e leia os detalhes dela, embaixo da grade.

## O que ele grava

A {{table}} mostra os eventos, e o grupo de cada um.

Table: Os eventos que o Profiler grava

| Evento | Grupo | O que ele registra |
| --- | --- | --- |
| `StatementStarting` | Comandos | uma instrução chegou à rede |
| `StatementCompleted` | Comandos | uma instrução respondeu, com as linhas que leu |
| `OperationCreated` | Operações | o Mainframe pegou uma Operação para fazer |
| `OperationSettled` | Operações | uma Operação terminou: o que ela levou, quanto tempo demorou e, se falhou, por quê |
| `LockAcquired` | Travas | uma Operação travou um item, ou alguém reservou um à mão |
| `PlanChosen` | Planos | o motor escolheu como fazer um craft |
| `BusMoved` | Barramentos | um Barramento de Importação ou de Exportação levou itens |

Cada linha tem as colunas EventClass, TextData, Requester, Computer, Items, Duration e StartTime. A Duration é contada em ticks, e o StartTime é a hora no relógio do mundo.

## Iniciando, pausando e parando

A {{table}} mostra o que cada botão faz.

Table: Os botões do Profiler

| Botão | O que faz |
| --- | --- |
| Novo Rastreamento | Encerra o atual, esvazia as linhas e já começa outro, com o próximo número. [[Ctrl]]+[[N]] faz o mesmo. |
| Abrir | Abre um arquivo de rastreamento na janela. |
| Salvar | Grava as linhas em um arquivo. |
| Iniciar | Começa o rastreamento, ou continua, com os grupos que você escolheu. |
| Pausar | Para de gravar, e as linhas ficam. O servidor deixa de mandar novas. |
| Parar | Encerra o rastreamento. As linhas ficam até você escolher Novo Rastreamento ou Limpar. |
| Limpar | Esvazia as linhas. |
| Localizar | Procura um texto nas linhas. |
| Eventos | Escolhe os grupos que ele grava: Comandos, Operações, Travas, Planos e Barramentos. |

Se você mudar os grupos no meio de um rastreamento, ele recomeça com os novos, e as linhas ficam. Um grupo desmarcado não grava nada.

A linha de estado diz "O rastreamento está em execução.", "O rastreamento está pausado." ou "O rastreamento está parado." Sem nenhuma linha, a janela diz "Nenhum evento ainda. Inicie o rastreamento para registrar o que a rede faz."

## Lendo as linhas

Os detalhes da linha escolhida aparecem embaixo da grade: quem pediu, como "pedido por: <quem> em <computador>", e quanto demorou, como "levou <n> ticks (<n> s)". São vinte ticks por segundo. Quando não foi um jogador que pediu, e sim um job ou um barramento, quem aparece é o próprio motor, como Midsoft IQL Server.

O Profiler guarda no máximo 2.000 linhas. Quando enche, as mais antigas vão saindo. A barra de baixo mostra "Ln <n>, Col 1", com o número da linha escolhida, e "Linhas: <n>", com o total.

## Procurando, e rodando de novo

O Localizar procura um texto nas linhas. Localizar Próximo, ou [[Enter]], passa para a próxima vez que ele aparece, e Esc fecha a faixa. Quando não tem mais nenhuma, ele diz "Nada mais contém <texto>."

Reproduzir Comando, no menu Reproduzir, roda de novo uma instrução gravada. Ele só fica disponível com uma linha StatementStarting ou StatementCompleted escolhida. Ele abre o estúdio e roda a instrução em uma consulta nova. E roda de verdade: um SELECT traz os itens outra vez.

## Salvando e abrindo

O Salvar Como... grava as linhas em um arquivo. O nome dele é o do rastreamento, com sublinhados no lugar dos espaços, e termina em .log. A primeira linha tem o nome das sete colunas, e depois vem uma linha para cada evento, com os valores separados por tabulações.

Os detalhes de uma linha são juntados com " | ", e uma quebra de linha dentro deles vira um espaço.

## Se algo der errado

> [!PROBLEM] A janela diz "Nenhum evento ainda. Inicie o rastreamento para registrar o que a rede faz."
> Aperte Iniciar. O Profiler só grava o que acontece depois disso, e só dos grupos que você marcou.

> [!PROBLEM] O rastreamento parou sozinho.
> Ele termina quando o jogador que começou sai do jogo, e quando o servidor do jogo para. Use Novo Rastreamento para começar outro.

> [!PROBLEM] Ao salvar, aparece "O rastreamento foi salvo em <arquivo>, mas era longo demais: foi cortado em <n> linhas e <n> linhas ficaram de fora."
> Grave por menos tempo, ou marque menos grupos, para sobrarem menos linhas.

> [!PROBLEM] Reproduzir Comando está desligado no menu Reproduzir.
> Escolha antes uma linha StatementStarting ou StatementCompleted.

> [!PROBLEM] O botão Salvar está desligado.
> Ele só liga quando o rastreamento tem linhas. Inicie, e espere algum evento aparecer.

> [!SEE] jsc:operations_catalogue, jsc:buses
