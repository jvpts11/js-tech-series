---
section: library_network
order: 451
---
# Http: servidores web e chamadas

HTTP é o jeito de um navegador pedir uma página a um computador: ele manda um pedido, com um método, como GET, e um caminho, como /price/iron, e recebe uma resposta. Um programa pode responder a esses pedidos em uma porta do computador dele, com uma rota para cada método e caminho. E também pode chamar qualquer URL, com qualquer método, como o curl faz ([](jsc:web_and_certificates)). Com isso você faz uma página que qualquer navegador da sua rede abre, ou programas que fazem perguntas uns aos outros de computadores diferentes.

Http, HttpServer, HttpRequest e HttpResponse ficam em System.Network, e chegaram com a versão 3 do Sigma#. Se a ideia é um site inteiro, com várias páginas, há um jeito mais fácil ([](jsc:blazar_sites)).

Um servidor precisa ficar no ar, então escreva as linhas dele no OnInit de um programa residente ([](jsc:sigma_entry_points)). Estas aqui respondem na porta 80, que é onde os navegadores batem:

```sgs Shop.sgs
HttpServer server = Http.Serve(80);
server.Get("/price/{item}", request =>
        request.Respond(200, "price of " + request.Param("item") + ": 12"));
```

Já uma chamada espera a resposta ali mesmo onde está, então funciona em qualquer programa, até em um Main. Estas linhas perguntam à loja de cima, no computador srv-shop:

```sgs Ask.sgs
HttpResponse answer = Http.Get("http://srv-shop/price/iron");
Console.PrintLine(answer.Ok ? answer.Body : "no answer: " + answer.Error);
```

A {{table}} mostra os membros do Http.

Table: Os membros do Http

| Membro | O que faz |
| --- | --- |
| `Http.Serve(port)` | Serve HTTP nessa porta deste computador, e devolve o HttpServer em que você coloca as rotas. |
| `Http.ServeSecure(port)` | Serve HTTPS, com o certificado que a autoridade da rede emitiu para este computador. |
| `Http.Get(url)` | Chama a URL com GET, e devolve o HttpResponse. |
| `Http.Post(url, body)` | Chama com POST, e manda o corpo. |
| `Http.Put(url, body)` | Chama com PUT. |
| `Http.Patch(url, body)` | Chama com PATCH. |
| `Http.Delete(url)` | Chama com DELETE. |
| `Http.Head(url)` | Pede só o status e os cabeçalhos. |
| `Http.Options(url)` | Pergunta quais métodos o caminho aceita. |
| `Http.Send(method, url, body, headers, verify)` | Chama com qualquer método, e com uma lista de cabeçalhos escritos "Nome: valor". Com verify falso, aceita o certificado de um servidor HTTPS sem conferir. |

Uma chamada espera a resposta na thread dela, sem nunca segurar o tick da máquina, e custa 200 instruções. Ela espera no máximo 30 segundos, e depois desiste. Servir uma porta e criar rotas não custa nada.

Table: Os membros do HttpServer

| Membro | O que faz |
| --- | --- |
| `HttpServer.Get(path, handler)` | Responde ao GET nesse caminho com o manipulador, que é chamado com cada HttpRequest. |
| `HttpServer.Post(path, handler)` | Responde ao POST nesse caminho. |
| `HttpServer.Put(path, handler)` | Responde ao PUT. |
| `HttpServer.Patch(path, handler)` | Responde ao PATCH. |
| `HttpServer.Delete(path, handler)` | Responde ao DELETE. |
| `HttpServer.Head(path, handler)` | Responde ao HEAD. |
| `HttpServer.Options(path, handler)` | Responde ao OPTIONS. |
| `HttpServer.Route(method, path, handler)` | Responde ao método que você indicar, nesse caminho. |
| `HttpServer.Stop()` | Para de servir a porta. |
| `HttpServer.Port` | A porta que ele serve. |
| `HttpServer.Secure` | Diz se ele serve HTTPS. |

Um caminho começa com /, e é comparado pedaço por pedaço: um pedaço escrito {name} aceita qualquer coisa que venha naquele lugar, e o Param lê o que veio. Se nenhuma rota serve para o caminho, a resposta é 404 Not Found. Se o caminho existe, mas não aceita aquele método, é 405 Method Not Allowed. E as rotas e a porta voltam junto com o programa depois de um save.

Table: Os membros do HttpRequest

| Membro | O que devolve |
| --- | --- |
| `HttpRequest.Method` | O método, como GET. |
| `HttpRequest.Path` | O caminho, sem a consulta. |
| `HttpRequest.Query` | O que vem depois do ? na URL. |
| `HttpRequest.Body` | O que quem chamou mandou. |
| `HttpRequest.Remote` | O computador que chamou. |
| `HttpRequest.Headers` | Os cabeçalhos, cada um escrito "Nome: valor". |
| `HttpRequest.Param(name)` | O que veio no pedaço {name} da rota. |
| `HttpRequest.QueryValue(name)` | O valor de name na consulta, ou vazio. |
| `HttpRequest.HeaderValue(name)` | O valor desse cabeçalho, ou vazio. |
| `HttpRequest.SetHeader(name, value)` | Coloca um cabeçalho na resposta. Chame antes do Respond. |
| `HttpRequest.Respond(status, body)` | Responde com esse status e esse corpo. Custa 200 instruções. |

Todo manipulador precisa chamar o Respond, não importa o que ele encontre, senão quem chamou fica esperando até o tempo acabar. O status é um número que todo navegador conhece: 200 quando deu tudo certo, 404 quando aquilo não existe.

Já uma chamada sua devolve um HttpResponse, com o que o servidor respondeu:

Table: Os membros do HttpResponse

| Membro | O que devolve |
| --- | --- |
| `HttpResponse.Status` | O status da resposta, como 200. |
| `HttpResponse.Body` | O que o servidor respondeu. |
| `HttpResponse.Headers` | Os cabeçalhos da resposta. |
| `HttpResponse.Ok` | Diz se veio uma resposta com status de 200 a 299. |
| `HttpResponse.Error` | Por que não veio resposta, em inglês. Vazio se veio. |
| `HttpResponse.HeaderValue(name)` | O valor desse cabeçalho, ou vazio. |

Uma chamada nunca para o programa por ficar sem resposta: o Ok vem falso, e o Error diz por quê. E, quando a resposta são dados em JSON, leia com o Json.Parse ([](jsc:data_library)).

## Se algo der errado

> [!PROBLEM] O programa para e diz que a porta já está aberta nesta máquina para outro programa.
> Outro programa do computador já está usando essa porta. Use outra, ou pare aquele programa.

> [!PROBLEM] Toda chamada recebe 404 Not Found.
> Nenhuma rota serve para esse caminho. Confira se a rota começa com / e tem a mesma quantidade de pedaços que a URL.

> [!PROBLEM] O Error diz "Could not resolve host".
> A rede não conhece nenhum computador com esse nome. Confira o hostname, e se os dois computadores estão na rede ([](jsc:addresses)).

> [!PROBLEM] O Error diz "Connection refused".
> Nenhum programa está servindo essa porta naquele computador. Inicie o programa servidor lá, ou escreva a porta na URL, como em http://srv-shop:8080/.

> [!PROBLEM] O Error diz "Operation timed out".
> O servidor recebeu o pedido e não respondeu em 30 segundos. O manipulador dele acaba sem chamar o Respond, ou o programa está com trabalho demais.

> [!PROBLEM] Uma chamada HTTPS diz que há um problema com o certificado.
> O certificado do servidor é da autoridade de outra rede. Confie nela no computador que chama ([](jsc:web_and_certificates)), ou chame com o Send e verify falso.

> [!SEE] jsc:ports_library, jsc:web_and_certificates, jsc:data_library
