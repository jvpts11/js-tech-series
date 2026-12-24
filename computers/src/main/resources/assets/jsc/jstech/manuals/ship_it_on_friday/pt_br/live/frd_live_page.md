---
section: frd_live_parts
order: 779
---
# O botão

Projeto, Instalar como serviço... Você já apertou uma vez. Estas são as perguntas que você pulou.

Table: O que a janela pergunta

| Pergunta | O que responder |
| --- | --- |
| Servidor | Uma máquina que fique ligada. Pode ser uma máquina virtual: veja o livro Na Minha Máquina Funciona. |
| Nome do serviço | Curto, com letras e números. Você vai digitar ele na segunda. |
| Escutar em | Porta 80 com http, porta 443 com https, ou porta 8080 se a 80 estiver ocupada. |
| Limite de memória | Quantas visitas ao mesmo tempo. A janela faz a conta para você. |
| Iniciar com o servidor | Sim. |
| Reiniciar quando cair | Sim. Ele vai cair. |

O site é copiado para o servidor, em `/srv/ores` no Linux ou `C:\Services\ores` no Frames, e vira um serviço lá. A última linha da saída diz em que endereço ele responde. Para subir uma versão nova, compile e instale de novo com o mesmo nome.

## A conta

Um site pequeno gasta uns 64 MB com ele mesmo, e uns 4 MB com cada navegador que está nele. Com um limite de 512 MB, cabem umas cem pessoas na sua loja. A próxima recebe uma página com um 503 e conta para todo mundo.

## Um nome melhor

`http://rack-07` não é um nome, é uma confissão. Na página de DNS da aba Endereçamento do Gerenciador de Rede, crie um domínio como `ores.shop` e, nele, um nome `www` que aponte para o seu servidor ([](jsc:names_and_domains)). É de graça, o que já deixa este mundo melhor que o outro.

> [!PROBLEM] A porta está ocupada.
> Alguma coisa já escuta nela nesse servidor, provavelmente o último site que você subiu. Use outra porta, ou outro servidor.

> [!PROBLEM] Ele responde no servidor e em mais lugar nenhum.
> É o firewall do servidor. Libere a porta ([](jsc:firewalls)).

> [!SEE] jsc:services, jsc:names_and_domains, jsc:firewalls
