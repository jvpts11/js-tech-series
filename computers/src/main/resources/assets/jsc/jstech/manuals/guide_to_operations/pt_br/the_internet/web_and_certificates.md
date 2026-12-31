---
section: the_internet
order: 150
icon: jsc:mainframe
---
# A web e os certificados

Um servidor web é um programa que responde quando alguém pede uma página. Você pode colocar um pronto no ar ([](jsc:websites)), escrever um site com o Blazar ([](jsc:blazar_sites)), ou escrever o servidor inteiro em Sigma#, que é o assunto desta página. Na segunda metade ela fala dos certificados, que deixam qualquer um deles seguro de visitar.

`Http.Serve(8080)` abre um servidor em uma porta, e `Http.ServeSecure(443)` abre um que fala HTTPS. As rotas dele respondem cada pedido pelo método e pelo caminho, como em `server.Get("/items/{name}", request => ...)`, e cada uma responde com `request.Respond(200, body)`. Se não existe rota para o pedido, a resposta é o código 404 (Not Found); se o caminho só existe para outros métodos, é o 405 (Method Not Allowed).

Do outro lado, `Http.Get`, `Http.Post` e os outros métodos chamam uma URL a partir de um programa, e `Json.Stringify` transforma qualquer valor em JSON para o corpo. A referência da biblioteca explica todas as chamadas ([](jsc:sigma_reference_system_network)). Para o servidor continuar rodando depois que você sai, transforme ele em um serviço ([](jsc:services)).

> [!DEFINE] Rota
> A resposta que um servidor web dá para um método e um caminho, como GET /items.

No prompt, o `curl` chama uma URL e mostra a resposta: `-X` escolhe o método, `-d` manda um corpo, `-H` acrescenta um cabeçalho, `-i` mostra antes o status e os cabeçalhos, e `-o` salva o corpo em um arquivo. O `wget` já salva em um arquivo o que a URL responde. Os dois são programas à parte e seguram o terminal até a resposta chegar. O curl vem com o Linux, os BSDs, o Frames 10 em diante e o Prophet Solarix 11 em diante; o wget, com o Linux, o FreeBSD e o NetBSD.

## Certificados

O HTTPS precisa de um certificado. É com ele que um servidor prova que é mesmo quem o nome diz, e um computador só acredita se o certificado veio de uma autoridade em que ele confia. Sem isso, o navegador mostra um aviso no lugar da página ([](jsc:browsers)). Cada rede pode ter a sua própria autoridade de certificação.

> [!DEFINE] Autoridade de certificação
> A parte de uma rede que emite certificados para os nomes dos servidores dela, e em que os outros computadores confiam.

Você só monta uma vez, na página Certificados da aba Endereçamento do Gerenciador de Rede:

1. Aperte Montar uma autoridade de certificação... e escolha o servidor da rede que vai rodar ela. Ela ganha o nome da rede, como Iron Works Root CA.
2. Aperte Emitir... para criar um certificado.
3. Digite para qual nome ele é, o mesmo que as pessoas escrevem no navegador, e, se o site tiver outros nomes, coloque todos em Também para, com vírgula entre eles.
4. Escolha por quanto tempo ele vale: 90 dias, 365 dias ou sem limite. Depois aperte Emitir.
5. Abra o site com `https://` antes do nome. Deu certo se o navegador mostra o cadeado.

A página lista todos os certificados, com o dia em que cada um foi emitido e o dia em que vence, e diz se ele está válido, expirado ou revogado. Renovar emite de novo o que estiver selecionado, a partir de hoje, e Revogar acaba com ele de vez.

Todo computador da rede já confia na autoridade dela. Os de outra rede só passam a confiar quando têm o certificado raiz. Exportar certificado raiz salva ele no disco do Mainframe (na sua pasta, como `/home/player/iron-works-root-ca.crt`, ou em `C:\` no Frames). Copie para o outro computador, e lá diga que confia nele:

Table: Como confiar na autoridade de outra rede

| Sistema | Como |
| --- | --- |
| Linux | coloque o `.crt` em `/usr/local/share/ca-certificates` e rode `update-ca-certificates` |
| Frames | `certutil -addstore Root arquivo.crt` |
| FreeBSD | `certctl trust arquivo.crt` |

Se o certificado não é confiável, venceu, foi revogado ou é de outro nome, a conexão é recusada, e o curl explica o motivo com as palavras dele. `curl -k` e `wget --no-check-certificate` aceitam o certificado de qualquer jeito.

## Se algo der errado

> [!PROBLEM] O curl diz "unable to get local issuer certificate".
> O computador não confia na autoridade que emitiu o certificado do servidor. Diga que confia no certificado raiz dela, como mostra a tabela.

> [!PROBLEM] O curl diz que o certificado venceu.
> Renove ele na página Certificados da rede que emitiu.

> [!PROBLEM] O navegador diz que o certificado é de outro nome.
> Você abriu o site por um nome que o certificado não cobre, como o endereço em números. Use o nome do certificado, ou emita um para o nome que você quer.

> [!PROBLEM] Exportar certificado raiz diz que esta rede não roda nenhuma autoridade de certificação.
> Monte uma antes, em Montar uma autoridade de certificação...

> [!SEE] jsc:browsers, jsc:services, jsc:websites
