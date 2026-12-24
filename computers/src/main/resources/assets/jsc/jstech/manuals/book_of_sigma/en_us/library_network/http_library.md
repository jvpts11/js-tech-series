---
section: library_network
order: 451
---
# Http: web servers and calls

HTTP is how a browser asks a computer for a page: it sends a request with a method, such as GET, and a path, such as /price/iron, and gets an answer. A program can answer such requests on a port of its computer, with a route for each method and path, and it can call any URL in any method, as curl does ([](jsc:web_and_certificates)). So you can make a page that any browser of your network opens, or let programs on different computers ask each other questions.

Http, HttpServer, HttpRequest and HttpResponse are in System.Network, and came with version 3 of Sigma#. To write a whole site with pages, there is an easier way ([](jsc:blazar_sites)).

A server has to stay up, so write its lines in the OnInit of a resident program ([](jsc:sigma_entry_points)). These lines answer on port 80, where browsers knock:

```sgs Shop.sgs
HttpServer server = Http.Serve(80);
server.Get("/price/{item}", request =>
        request.Respond(200, "price of " + request.Param("item") + ": 12"));
```

A call waits for its answer where it stands, so it works in any program, even in a Main. These lines ask the shop above, on the computer srv-shop:

```sgs Ask.sgs
HttpResponse answer = Http.Get("http://srv-shop/price/iron");
Console.PrintLine(answer.Ok ? answer.Body : "no answer: " + answer.Error);
```

{{table}} shows the members of Http.

Table: Http members

| Member | What it does |
| --- | --- |
| `Http.Serve(port)` | Serves HTTP on that port of this computer, and gives the HttpServer to set its routes on. |
| `Http.ServeSecure(port)` | Serves HTTPS, with the certificate the network's authority issued for this computer. |
| `Http.Get(url)` | Calls the URL with GET, and gives the HttpResponse. |
| `Http.Post(url, body)` | Calls it with POST, sending the body. |
| `Http.Put(url, body)` | Calls it with PUT. |
| `Http.Patch(url, body)` | Calls it with PATCH. |
| `Http.Delete(url)` | Calls it with DELETE. |
| `Http.Head(url)` | Asks for the status and the headers alone. |
| `Http.Options(url)` | Asks which methods the path takes. |
| `Http.Send(method, url, body, headers, verify)` | Calls it with any method, with a list of headers written "Name: value"; with verify false, an HTTPS server's certificate is taken without checking it. |

A call waits for its answer in its own thread, never holding the machine's tick, and costs 200 instructions. It waits 30 seconds at most, and then gives up. Serving a port and setting routes cost nothing.

Table: HttpServer members

| Member | What it does |
| --- | --- |
| `HttpServer.Get(path, handler)` | Answers GET on that path with the handler, which is called with each HttpRequest. |
| `HttpServer.Post(path, handler)` | Answers POST on that path. |
| `HttpServer.Put(path, handler)` | Answers PUT. |
| `HttpServer.Patch(path, handler)` | Answers PATCH. |
| `HttpServer.Delete(path, handler)` | Answers DELETE. |
| `HttpServer.Head(path, handler)` | Answers HEAD. |
| `HttpServer.Options(path, handler)` | Answers OPTIONS. |
| `HttpServer.Route(method, path, handler)` | Answers the method named on that path. |
| `HttpServer.Stop()` | Stops serving the port. |
| `HttpServer.Port` | The port it serves. |
| `HttpServer.Secure` | Yes when it serves HTTPS. |

A path starts with /, and is matched segment by segment: a segment written {name} takes whatever one segment of the request holds, which Param reads. A path no route takes is answered 404 Not Found, and a method a path does not take 405 Method Not Allowed. The routes and the port come back with the program after a save.

Table: HttpRequest members

| Member | What it gives |
| --- | --- |
| `HttpRequest.Method` | The method, as GET. |
| `HttpRequest.Path` | The path, without its query. |
| `HttpRequest.Query` | What follows the ? of the URL. |
| `HttpRequest.Body` | What the caller sent. |
| `HttpRequest.Remote` | The computer that called. |
| `HttpRequest.Headers` | The headers, each "Name: value". |
| `HttpRequest.Param(name)` | What the {name} segment of the route took. |
| `HttpRequest.QueryValue(name)` | The value of name in the query, or empty. |
| `HttpRequest.HeaderValue(name)` | The value of that header, or empty. |
| `HttpRequest.SetHeader(name, value)` | Sets a header of the answer. Call it before Respond. |
| `HttpRequest.Respond(status, body)` | Answers with that status and body. It costs 200 instructions. |

Every handler has to call Respond, whatever it finds, or the caller waits until its time runs out. The status is a number every browser knows: 200 when all went well, 404 when there is no such thing.

A call you make gives you an HttpResponse, which holds what the server answered:

Table: HttpResponse members

| Member | What it gives |
| --- | --- |
| `HttpResponse.Status` | The status the server answered, as 200. |
| `HttpResponse.Body` | What it answered. |
| `HttpResponse.Headers` | The headers of the answer. |
| `HttpResponse.Ok` | Yes when there was an answer with a status from 200 to 299. |
| `HttpResponse.Error` | Why there was no answer, in English; empty when there was one. |
| `HttpResponse.HeaderValue(name)` | The value of that header, or empty. |

A call never stops the program for having no answer: Ok is no, and Error says why. When the answer is data in JSON, read it with Json.Parse ([](jsc:data_library)).

## If something goes wrong

> [!PROBLEM] The program stops and says the port is already open on this machine for another program.
> Another program of the computer serves that port or listens on it. Use another port, or end that program.

> [!PROBLEM] Every call gets 404 Not Found.
> No route takes that path. Check that the route starts with / and has as many segments as the URL.

> [!PROBLEM] The Error says "Could not resolve host".
> The network knows no computer of that name. Check the hostname, and that both computers are on the network ([](jsc:addresses)).

> [!PROBLEM] The Error says "Connection refused".
> No program serves that port on that computer. Start the server program there, or write the port in the URL, as http://srv-shop:8080/.

> [!PROBLEM] The Error says "Operation timed out".
> The server took the request and did not answer in 30 seconds. Its handler ends without calling Respond, or its program has too much to do.

> [!PROBLEM] An HTTPS call says there is a problem with the certificate.
> The server's certificate comes from another network's authority. Trust it on the calling computer ([](jsc:web_and_certificates)), or call with Send and verify false.

> [!SEE] jsc:ports_library, jsc:web_and_certificates, jsc:data_library
