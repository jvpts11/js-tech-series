---
section: the_internet
order: 159
icon: jsc:advanced_server
---
# Um site Blazar no servidor

Instalar um site leva um minuto ([](jsc:blazar_sites)). Esta página fala do que vem depois: as escolhas daquela janela, quantos visitantes o site aguenta, e onde olhar quando ele se comporta mal.

## A janela, escolha por escolha

Table: Instalar como serviço

| Escolha | O que colocar |
| --- | --- |
| Servidor | Um computador que fique ligado, com Linux ou Frames. |
| Nome do serviço | Curto, com letras e números: é ele que você digita para ligar e parar o site. |
| Porta | A 80 com http, a 443 com https, ou a 8080 quando as outras estão ocupadas. |
| Limite de memória | Quanto da memória do servidor ele pode usar. A janela diz quantos visitantes isso dá. |
| Iniciar com o servidor | Marcado, o site volta quando o servidor reinicia. |
| Reiniciar quando cair | Marcado, um site que parou por um erro liga de novo sozinho. |

O site é copiado para `/srv` e o nome dele no Linux, ou `C:\Services` e o nome dele no Frames. Com https, o navegador mostra o cadeado, pelo certificado da própria rede ([](jsc:web_and_certificates)).

## Quantos visitantes cabem

Cada navegador que está no site tem uma sessão, que ocupa memória no servidor enquanto o visitante está lá e por mais um minuto depois. Um site pequeno gasta uns 64 MB com ele mesmo e uns 4 MB com cada sessão:

Table: Visitantes ao mesmo tempo, em um site pequeno

| Limite de memória | Visitantes |
| --- | --- |
| 128 MB | 15 |
| 256 MB | 47 |
| 512 MB | 111 |
| 1024 MB | 239 |

Quando todas estão ocupadas, o próximo navegador recebe um 503 Service Unavailable até alguém sair. Para aumentar o limite, instale o site de novo com um maior, ou coloque ele em um servidor com mais memória.

## Vendo ele trabalhar

- A página do próprio site: em um computador da rede do servidor, abra o endereço do site com `/_blazar` no fim. Ela mostra as sessões, as páginas guardadas prontas, os pedidos por segundo e quantos levaram um 503 hoje.
- O Gerenciador de Tarefas mostra ele como (site Blazar), com as sessões. Clique nele para ver a memória parte por parte.
- No Linux, `systemctl status` e o nome do serviço dizem se ele está rodando e o que ele escreveu por último. No Frames, olhe em Serviços ([](jsc:services)).

O que uma página escreve com `Console.PrintLine` vai para o log do serviço, junto com cada pedido que ela respondeu e o que deu errado. É o melhor jeito de ver o que uma página está fazendo.

## Se algo der errado

> [!PROBLEM] A porta está ocupada.
> Outro programa daquele servidor escuta nela, muitas vezes um site mais antigo. Pare ele, ou escolha outra porta e coloque ela no endereço, como em `rack-07:8080`.

> [!PROBLEM] O site abre no servidor e em mais lugar nenhum.
> O firewall do servidor está com a porta fechada. Libere ela ([](jsc:firewalls)).

> [!PROBLEM] Os navegadores recebem 503 Service Unavailable.
> Todas as sessões que cabem na memória estão ocupadas. Dê um limite maior, ou espere um minuto.

> [!PROBLEM] Uma rede federada não consegue abrir.
> O seu gateway precisa encaminhar a porta para o servidor ([](jsc:ports_and_forwarding)).

> [!PROBLEM] O serviço cai toda hora.
> Procure no log dele a linha que parou o site. Um site que funcionava no Virtual Studio pode estar sem um arquivo, ou sem uma pasta, no servidor.

> [!SEE] jsc:blazar_sites, jsc:services, jsc:firewalls, jsc:postie, jsc:web_and_certificates
