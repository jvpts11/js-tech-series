---
section: library_network
order: 451
---
# Http: servidores web e chamadas

Um programa pode servir HTTP numa porta do seu computador, com uma rota para cada método e caminho, e pode chamar qualquer URL em qualquer método, como o curl faz ([](jsc:web_and_certificates)). Http, HttpServer, HttpRequest e HttpResponse são tipos embutidos de System.Network e chegaram com o Sigma# 3.

{{table}} mostra os membros de Http.

Table: Membros de Http

| Membro | O que faz |
| --- | --- |
| `Http.Serve(port)` | Serve HTTP naquela porta deste computador, e dá o HttpServer onde você define as rotas. |
| `Http.ServeSecure(port)` | Serve HTTPS, com o certificado que a autoridade da rede emitiu para este computador. |
| `Http.Get(url)` | Chama a URL com GET, e dá a HttpResponse. |
| `Http.Post(url, body)` | Chama com POST, mandando o corpo. |
| `Http.Put(url, body)` | Chama com PUT. |
| `Http.Patch(url, body)` | Chama com PATCH. |
| `Http.Delete(url)` | Chama com DELETE. |
| `Http.Head(url)` | Pede só o status e os cabeçalhos. |
| `Http.Options(url)` | Pergunta quais métodos o caminho aceita. |
| `Http.Send(method, url, body, headers, verify)` | Chama com qualquer método, com cabeçalhos escritos "Nome: valor"; com verify falso, o certificado de um servidor HTTPS é aceito sem ser conferido. |

Uma chamada espera a resposta numa thread própria, sem nunca segurar o tick da máquina, e custa 200 créditos.

Table: Membros de HttpServer

| Membro | O que faz |
| --- | --- |
| `HttpServer.Get(path, handler)` | Responde GET naquele caminho com o handler, que é chamado com cada HttpRequest. |
| `HttpServer.Post(path, handler)` | Responde POST naquele caminho. |
| `HttpServer.Put(path, handler)` | Responde PUT. |
| `HttpServer.Patch(path, handler)` | Responde PATCH. |
| `HttpServer.Delete(path, handler)` | Responde DELETE. |
| `HttpServer.Head(path, handler)` | Responde HEAD. |
| `HttpServer.Options(path, handler)` | Responde OPTIONS. |
| `HttpServer.Route(method, path, handler)` | Responde o método indicado naquele caminho. |
| `HttpServer.Stop()` | Para de servir a porta. |
| `HttpServer.Port` | A porta que ele serve. |
| `HttpServer.Secure` | Sim quando ele serve HTTPS. |

Um caminho começa com / e é comparado segmento a segmento: um segmento escrito {name} pega o que um segmento do pedido tiver, e Param o lê. Um caminho que nenhuma rota aceita é respondido com 404 Not Found, e um método que o caminho não aceita, com 405 Method Not Allowed.

Table: Membros de HttpRequest

| Membro | O que dá |
| --- | --- |
| `HttpRequest.Method` | O método, como GET. |
| `HttpRequest.Path` | O caminho, sem a query. |
| `HttpRequest.Query` | O que vem depois do ? da URL. |
| `HttpRequest.Body` | O que quem chamou mandou. |
| `HttpRequest.Remote` | O computador que chamou. |
| `HttpRequest.Headers` | Os cabeçalhos, cada um "Nome: valor". |
| `HttpRequest.Param(name)` | O que o segmento {name} da rota pegou. |
| `HttpRequest.QueryValue(name)` | O valor de name na query, ou vazio. |
| `HttpRequest.HeaderValue(name)` | O valor daquele cabeçalho, ou vazio. |
| `HttpRequest.SetHeader(name, value)` | Define um cabeçalho da resposta. |
| `HttpRequest.Respond(status, body)` | Responde com aquele status e corpo. Custa 200 créditos. |

Uma chamada que você faz lhe dá uma HttpResponse, que guarda o que o servidor respondeu:

Table: Membros de HttpResponse

| Membro | O que dá |
| --- | --- |
| `HttpResponse.Status` | O status que o servidor respondeu, como 200. |
| `HttpResponse.Body` | O que ele respondeu. |
| `HttpResponse.Headers` | Os cabeçalhos da resposta. |
| `HttpResponse.Ok` | Sim quando houve resposta com status de 200 a 299. |
| `HttpResponse.Error` | Por que não houve resposta; vazio quando houve. |
| `HttpResponse.HeaderValue(name)` | O valor daquele cabeçalho, ou vazio. |

```sgs Shop.sgs
HttpServer server = Http.Serve(80);
server.Get("/price/{item}", request =>
        request.Respond(200, "price of " + request.Param("item") + ": 12"));
```

```sgs Ask.sgs
HttpResponse answer = Http.Get("http://srv-shop/price/iron");
Console.PrintLine(answer.Ok ? answer.Body : "no answer: " + answer.Error);
```

## Se algo der errado

> [!PROBLEM] Toda chamada recebe 404 Not Found.
> Nenhuma rota aceita aquele caminho. Confira se a rota começa com / e tem tantos segmentos quanto a URL.

> [!PROBLEM] Uma chamada HTTPS diz que o certificado não é confiável.
> O certificado do servidor vem da autoridade de outra rede. Confie nela no computador que chama, ou chame com Send e verify falso.

> [!SEE] jsc:ports_library, jsc:data_library
