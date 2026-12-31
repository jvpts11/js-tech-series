---
section: the_internet
order: 152
icon: jsc:personal_computer
---
# Navegando na web

É com um navegador que você abre os sites da rede: os que um programa em Sigma# serve ([](jsc:web_and_certificates)), os prontos e os feitos com Blazar que rodam em um servidor ([](jsc:websites)), e os sites de qualquer rede federada com a sua. Ele não chega à internet de fora do jogo. Toda página vem de um computador do mundo, então alguém precisa colocar um site no ar antes de ter o que navegar.

Quase toda área de trabalho já vem com o navegador da época dela, que abre na sua página inicial. Só o Chromo é instalado, pelo disco dele ou pelo nome `chrome` ([](jsc:programs)). A página inicial lista os sites que respondem na sua rede e nas federadas, então ela fica vazia até alguém colocar o primeiro no ar.

Table: Os navegadores

| Navegador | Vem com | HTTPS |
| --- | --- | --- |
| Mosaik | Quince System | Não |
| Netscope Navigator | Frames 95, Quince OS 9, CDE | Sim |
| Internet Expedition | Frames XP | Sim |
| Fireferret | Frames 7, e KDE Plasma, GNOME e Cinnamon | Sim |
| Chromo | ChromoOS e Droidix; instala no Frames, no Linux e no Quince da era Standard em diante | Sim |
| Safaro | Quince OS X e quinceOS | Sim |
| Ledge | Frames 10 a 12 | Sim |

Um celular e um tablet também têm navegador ([](jsc:portable_apps)).

A mesma página não fica igual em todos. O Mosaik mostra textos, imagens e links, sem cor nenhuma. O Netscope e o Internet Expedition já conhecem páginas e tabelas coloridas. Do Fireferret em diante, o navegador mostra o site com o estilo todo ([](jsc:styling_a_site)).

> [!DEFINE] Mosaik
> O primeiro navegador com imagens: páginas cinza de texto e links, sem HTTPS.

> [!DEFINE] Netscope Navigator
> O navegador dos anos 1990, com a barra Local e a página inicial Netcenter.

> [!DEFINE] Internet Expedition
> O navegador da Midsoft no Frames XP, que abre na Midsoft Network.

> [!DEFINE] Fireferret
> O navegador com guias do Frames 7, do Linux, dos BSDs e do Solarix.

> [!DEFINE] Chromo
> Um navegador rápido, com uma guia para cada site, instalado da era Standard em diante.

> [!DEFINE] Safaro
> O navegador da Quince, com o endereço no meio da barra de ferramentas.

> [!DEFINE] Ledge
> O navegador da Midsoft no Frames 10 a 12.

## Como abrir uma página

1. Digite na barra de endereços o hostname de um computador, o nome completo com o domínio da rede, um nome criado no DNS da rede, ou o endereço em número. Depois de uma barra vai o caminho, como em `portal.iron-works.com/news`.
2. Aperte [[Enter]], ou o botão Ir do navegador.
3. Clique em um link sublinhado para seguir ele. Voltar e Avançar passam pelas páginas que você já viu, Recarregar pede a página de novo, e Página inicial volta para o começo.

Se você não escreve o começo do endereço, vale `http://`. Para uma página segura, digite `https://`. Uma página com formulário envia o que você escreveu quando você aperta o botão dela. E um site que lembra de você, ou conta as suas visitas, faz isso com um cookie, que o navegador guarda para aquele site.

Quem busca a página é o computador em que o navegador está, então ele precisa estar em uma rede. Do outro lado, o servidor precisa deixar a página passar pelo firewall dele e, entre redes federadas, também pelo encaminhamento de portas ([](jsc:ports_and_forwarding)).

## Páginas seguras e certificados

Em uma página HTTPS, o navegador confere o certificado do site. Se ele é confiável, aparece o cadeado do lado do endereço. Se ele é de uma autoridade em que você não confia, é para outro nome, venceu ou foi revogado, em vez da página aparece um aviso, cada navegador do seu jeito: Sua conexão não é particular, Esta conexão não é confiável, um Alerta de segurança ou um Problema no certificado. Um botão no aviso (Avançado e Continuar, Eu entendo os riscos, Sim) deixa você seguir assim mesmo, e aí a barra de endereços mostra Não seguro. O Mosaik não conhece HTTPS, e avisa.

Se a rede tem uma autoridade de certificação, os computadores dela confiam nos sites dela ([](jsc:web_and_certificates)).

## Páginas que não abrem

Quando um site não abre, cada navegador mostra uma página de erro própria, sempre com o motivo:

Table: Por que uma página não abre

| O que aparece | O que quer dizer |
| --- | --- |
| O nome não foi encontrado (erro de DNS, servidor não encontrado, não foi possível localizar o host) | Nenhum computador da sua rede nem das federadas responde por esse nome. |
| O servidor recusou a conexão | O computador existe, mas não tem nada servindo aquela porta, ou o firewall dele recusa. |
| A conexão expirou | O computador não respondeu a tempo: um firewall joga fora o que você envia, ou o caminho é longo demais. |
| 404 Not Found | O servidor respondeu, mas não tem nenhuma página naquele caminho. |
| 503 Service Unavailable | O servidor está cheio: todas as sessões do site Blazar estão ocupadas. |

## A controladora de um servidor

Um servidor de rack responde também na porta de gerenciamento, pelo nome dele com -mgmt no fim, como `web01-mgmt`. Digite esse endereço, e o navegador abre a controladora de acesso remoto dele, mesmo com o servidor desligado ([](jsc:server_controller)).

## Se algo der errado

> [!PROBLEM] Toda página diz que o nome não foi encontrado.
> Veja se este computador está em uma rede, e depois confira o nome: os hostnames estão na aba Dispositivos do Gerenciador de Rede, e os nomes do DNS, na aba Endereçamento.

> [!PROBLEM] O navegador abre, mas não tem nenhum site para ver.
> A sua rede ainda não serve nenhum. Coloque no ar um site pronto ([](jsc:websites)), ou escreva o seu ([](jsc:blazar_sites)).

> [!PROBLEM] Uma página de outra rede expira.
> O gateway daquela rede precisa encaminhar a porta para o servidor. Peça ao dono para fazer isso no Gerenciador de Rede.

> [!PROBLEM] O Mosaik não abre um endereço https.
> Ele não tem HTTPS. Use o endereço http, ou um navegador mais novo.

> [!SEE] jsc:web_and_certificates, jsc:websites, jsc:blazar_sites, jsc:ports_and_forwarding
