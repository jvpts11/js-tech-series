---
section: the_internet
order: 152
icon: jsc:personal_computer
---
# Navegando na web

Um navegador mostra as páginas dos sites da rede: os que um programa Sigma# serve ([](jsc:web_and_certificates)), os sites prontos e os sites Blazar que um servidor roda ([](jsc:websites)), e os sites de toda rede federada com a sua. Cada sistema vem com o navegador da sua época, e abri-lo mostra a página inicial dele.

Table: Os navegadores

| Navegador | Vem com | HTTPS |
| --- | --- | --- |
| Mosaik | o Frames da era Vintage, o Quince System | Não |
| Netscope Navigator | o Frames 95, o Quince OS 9, o CDE | Sim |
| Internet Expedition | o Frames 98 ao XP, e o Frames 8 | Sim |
| Fireferret | o Frames 7, o Linux, os BSDs, o Solarix 10 e mais novos | Sim |
| Chromo | instala da era Standard em diante, em qualquer desktop | Sim |
| Safaro | o Quince OS X e o quinceOS | Sim |
| Ledge | o Frames 10 ao 12 | Sim |

> [!DEFINE] Mosaik
> O primeiro navegador gráfico: páginas cinza de palavras e links, sem HTTPS.

> [!DEFINE] Netscope Navigator
> O navegador dos anos 1990, com a barra Local e a página inicial Netcenter.

> [!DEFINE] Internet Expedition
> O navegador da Midsoft do Frames 98 ao XP, que começa na Midsoft Network.

> [!DEFINE] Fireferret
> O navegador em guias do Frames 7, do Linux, dos BSDs e do Solarix.

> [!DEFINE] Chromo
> Um navegador rápido com uma guia para cada site, instalado da era Standard em diante.

> [!DEFINE] Safaro
> O navegador da Quince, com o endereço no meio da barra de ferramentas.

> [!DEFINE] Ledge
> O navegador da Midsoft do Frames 10 ao 12.

## Indo a uma página

1. Digite o endereço na barra de endereços: o hostname de um computador, o nome completo com o domínio da rede, um nome que o DNS da rede dá, ou um endereço. Acrescente um caminho depois de uma barra, como em `portal.ores.net/news`.
2. Aperte Enter, ou o botão Ir do navegador.
3. Clique num link sublinhado para segui-lo. Voltar e Avançar percorrem as páginas que você viu, Recarregar pede a página de novo, e Página inicial vai para a página inicial.

`http://` é usado quando você não digita esquema. Digite `https://` para uma página segura. Uma página com formulário envia o que você digita nele quando você aperta o botão dele, e um site que mantém você conectado ou conta a sua visita faz isso com um cookie que o navegador guarda para aquele site.

O navegador busca a página pelo computador em que roda, então o computador precisa estar numa rede, e o servidor precisa deixar a página passar pelo firewall dele e, entre redes federadas, pelo encaminhamento de portas ([](jsc:ports_and_forwarding)).

## Páginas seguras e certificados

Numa página HTTPS o navegador verifica o certificado do site. Uma página cujo certificado é confiável mostra o cadeado ao lado do endereço. Uma página cujo certificado é de uma autoridade em que você não confia, é para outro nome, expirou ou foi revogado mostra antes uma página de aviso, como fazia o navegador da época: Sua conexão não é particular, Esta conexão não é confiável, um Alerta de segurança, ou um Problema no certificado. Um botão nela (Avançado e Continuar, Eu entendo os riscos, Sim) deixa você seguir para a página mesmo assim, e a barra de endereços passa a dizer Não seguro. O Mosaik não conhece HTTPS e diz isso.

A autoridade certificadora da própria rede torna os sites dela confiáveis para os computadores daquela rede ([](jsc:web_and_certificates)).

## Páginas que não abrem

Cada navegador tem a sua página para um site que não consegue alcançar, e cada uma diz por quê:

Table: Por que uma página não abre

| O que diz | O que significa |
| --- | --- |
| O nome não foi encontrado (erro de DNS, servidor não encontrado, host não localizado) | Nenhum computador da sua rede ou das federadas responde por esse nome. |
| O servidor recusou a conexão | O computador existe, mas nada serve aquela porta, ou o firewall dele recusa a conexão. |
| A conexão expirou | O computador não respondeu a tempo: um firewall derruba o que você envia, ou o caminho é longo demais. |
| 404 Not Found | O servidor respondeu, mas não tem página naquele caminho. |
| 503 Service Unavailable | O servidor está ocupado: as sessões de um site Blazar estão cheias. |

## A controladora de um servidor

Um servidor num rack responde na porta de gerenciamento, pelo nome dele com -mgmt depois, como `web01-mgmt`. Digite esse endereço, e o navegador abre a controladora de acesso remoto do servidor mesmo com o servidor desligado ([](jsc:server_controller)).

## Se algo der errado

> [!PROBLEM] Toda página diz que o nome não foi encontrado.
> Verifique se este computador está numa rede, e então verifique o nome: o hostname está na aba Dispositivos do Network Manager, e os nomes que o DNS dá estão na aba Endereçamento.

> [!PROBLEM] Uma página de outra rede expira.
> O gateway daquela rede precisa encaminhar a porta para o servidor. Peça ao dono que a encaminhe no Network Manager.

> [!PROBLEM] O Mosaik não abre um endereço https.
> O Mosaik não tem HTTPS. Use o endereço http, ou um navegador mais novo.

> [!SEE] jsc:web_and_certificates, jsc:websites, jsc:blazar_sites, jsc:ports_and_forwarding
