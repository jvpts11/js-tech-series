---
section: iql_verbs
order: 381
---
# TELL

O TELL faz a rede dizer alguma coisa no Messenger dela, para todo mundo que lê ver. Ponha um num job e a rede avisa quando o ferro está acabando ou quando o backup terminou, no seu computador ou no seu celular.

```iql low.iql
TELL 'O ferro está acabando'
TELL 'Backup pronto' IN 'Oficina'
CREATE JOB iron_low AS TELL 'O ferro está acabando' WHEN qty(iron_ingot) < 64
```

As palavras vão entre aspas. Sem dizer a sala, elas vão para a primeira sala aberta do serviço, que num serviço novo se chama Todos. O IN escolhe outra sala, pelo nome.

Ele precisa do Serviço de Mensagens rodando num dos servidores da rede ([](jsc:messenger)). As palavras são da própria rede, então ninguém responde a elas, e não gastam nenhuma Operação.

## Se algo der errado

> [!PROBLEM] A resposta diz que a rede não tem o Serviço de Mensagens rodando.
> Instale o Serviço de Mensagens num servidor e inicie.

> [!PROBLEM] A resposta diz que não há sala com esse nome.
> Escreva o nome da sala como o Messenger mostra, entre aspas.

> [!SEE] jsc:iql_jobs, jsc:messenger, jsc:automation_diagrams
