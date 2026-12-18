---
section: the_internet
order: 150
icon: jsc:mainframe
---
# A web e os certificados

Um programa Σ# que você escreve pode ser um servidor web. `Http.Serve(8080)` abre um numa porta e `Http.ServeSecure(443)` um que fala HTTPS; as rotas dele respondem às requisições por método e caminho, `server.Get("/items/{name}", request => ...)`, e cada rota responde com `request.Respond(200, corpo)`. Uma requisição para a qual ele não tem rota recebe o código de status 404 (Not Found), e um caminho servido só para outros métodos, o código de status 405 (Method Not Allowed). `Http.Get`, `Http.Post` e os outros métodos chamam uma URL a partir de um programa, e `Json.Stringify` escreve qualquer valor como JSON para um corpo. O Book of Sigma conta cada chamada.

> [!DEFINE] Rota
> A resposta que um servidor web dá a um método e caminho, como GET /items.

Num shell, `curl` chama uma URL e imprime a resposta: `-X` diz o método, `-d` envia um corpo, `-H` acrescenta um cabeçalho, `-i` imprime antes o status e os cabeçalhos, e `-o` salva o corpo num arquivo. `wget` salva num arquivo o que uma URL responde. Os dois são programas à parte e seguram o terminal até a resposta chegar. O curl vem com o Linux, os BSDs, o Frames 10 em diante e o Prophet Solarix 11 em diante; o wget com o Linux, o FreeBSD e o NetBSD.

## Certificados

O HTTPS precisa de um certificado: um servidor prova que é quem o nome dele diz, e um computador só confia nele quando foi emitido por uma autoridade em que ele confia. Cada rede pode ter a sua autoridade de certificação.

> [!DEFINE] Autoridade de certificação
> A parte de uma rede que emite certificados para os nomes a que os servidores dela respondem, e em que os outros computadores confiam.

Na página Certificates da aba Addressing, Set up a certificate authority... monta uma num servidor da rede; ela recebe o nome da rede, como Ores Network Root CA. Issue... cria um certificado: o nome para o qual ele é, um segundo nome que ele também cobre, e quanto tempo dura, 90 dias, 365 dias ou sem limite. A página lista cada certificado com os dias em que foi emitido e em que expira, e se está válido, expirado ou revogado. Renew emite de novo o escolhido a partir de hoje; Revoke o encerra para sempre.

Todo computador da rede confia na autoridade dela. Os computadores de outra rede passam a confiar quando têm o certificado raiz dela: Export root certificate o salva no disco do Mainframe (como `/root/ores-network-root-ca.crt`, ou em `C:\` no Frames). Copie-o para o outro computador e confie nele lá:

Table: Confiando na autoridade de outra rede

| Sistema | Como |
| --- | --- |
| Linux | ponha o `.crt` em `/usr/local/share/ca-certificates` e rode `update-ca-certificates` |
| Frames | `certutil -addstore Root arquivo.crt` |
| FreeBSD | `certctl trust arquivo.crt` |

Uma conexão com um servidor cujo certificado não é confiável, expirou, foi revogado ou é de outro nome é recusada; o curl diz por quê, nas palavras dele. `curl -k` e `wget --no-check-certificate` aceitam o certificado seja quem for que o emitiu.

## Se algo der errado

> [!PROBLEM] O curl diz "unable to get local issuer certificate".
> O computador não confia na autoridade que emitiu o certificado do servidor. Confie no certificado raiz dela como diz a tabela.

> [!PROBLEM] O curl diz que o certificado expirou.
> Renove-o na página Certificates da rede que o emitiu.
