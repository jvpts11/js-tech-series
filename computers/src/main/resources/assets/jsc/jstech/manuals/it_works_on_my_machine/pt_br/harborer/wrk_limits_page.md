---
section: wrk_harborer_parts
order: 758
---
# 137, e outras coisas para dizer

Quando um contêiner pede mais memória do que o limite dele, ele para na hora, com o código 137. Sem aviso e sem conversa. O `harborer ps -a` continua mostrando ele, com o número do lado, como um casaco esquecido na cadeira.

A solução é um `-m` maior. A outra solução é descobrir por que ele queria tanto, mas ninguém nunca fez isso no primeiro dia.

```text
harborer logs shop
harborer stats --no-stream
harborer stop shop
harborer rm shop
```

O `logs` mostra o que ele escreveu antes de morrer. O `stats` mostra quanto cada contêiner rodando está usando do processador, da memória e da rede. O `stop` para um, o `start` liga de novo com o que ele tinha, e o `rm` apaga um que esteja parado. Um que está rodando você não consegue apagar, e tem um bom motivo para isso: alguém já apagou.

Quando a máquina reinicia, todos os contêineres voltam parados. Ela também guarda no máximo 32 contêineres, rodando ou não, então apague os que eram só para testar.

> [!NOTE] O que um contêiner faz dentro dos limites dele não chega no vizinho. É para isso que serve a caixa, e é por isso que este capítulo é tão curto.

> [!PROBLEM] A resposta diz "Memória insuficiente".
> As caixas que já estão rodando ocuparam tudo. Pare uma, ou coloque mais memória na máquina.

> [!PROBLEM] Ele diz que esse contêiner não existe.
> O nome é outro. O harborer ps -a mostra todos, até os parados.

> [!SEE] jsc:containers_and_helmsman, jsc:memory
