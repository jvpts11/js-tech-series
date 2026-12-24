---
section: prompt_programs_and_network
order: 245
---
# Comandos de internet: ipconfig, ping e os outros

Estes comandos servem para descobrir por que um computador não chega em outro, ou por que um site não abre. Todo computador de uma rede tem um endereço e um hostname, e o DNS da rede troca um pelo outro ([](jsc:addresses)). Com eles você vê os endereços deste computador, pergunta se outro responde, segue nomes e olha portas.

O computador precisa estar numa rede, e não tem nada para instalar. O MC-DOS só tem o ping e o nslookup.

Quando alguma coisa não responde, vá nesta ordem:

1. Digite ipconfig. Se aparece um IPv4 Address na lista, este computador está na rede dele.
2. Digite ping e o nome do outro computador. Se vierem respostas, o caminho está aberto e ele está ligado.
3. Se o ping não acha o nome, digite nslookup e o nome, para ver o que o DNS sabe dele.
4. Se o computador responde, mas o programa dele não, digite netstat -a naquele computador e veja se o programa está escutando na porta dele.
5. Se ele está escutando e mesmo assim nada chega, olhe o firewall do caminho ([](jsc:firewalls)).

Table: Os comandos, e as edições que têm cada um

| Comando | O que faz | A partir de |
| --- | --- | --- |
| `ipconfig` | Mostra o endereço deste computador e o gateway; com /all, também o nome e o DNS. | Frames 95 |
| `ping` | Pergunta quatro vezes a um computador se ele responde. | Frames 95, MC-DOS |
| `nslookup` | Pergunta ao DNS o que é um nome. | Frames 95, MC-DOS |
| `tracert` | Mostra as redes no caminho até um computador de outra rede. | Frames 95 |
| `netstat` | Lista as conexões abertas aqui; com -a, também as portas em que os programas escutam. | Frames 95 |
| `sc` | Instala um programa como serviço, inicia, para e configura ele. | Frames 95 |
| `certutil` | Adiciona um certificado raiz ao repositório confiável. | Frames 95 |
| `services.msc` | Abre o Serviços, que faz numa janela o que o sc faz. | Frames XP |
| `wf.msc` | Abre o Frames Firewall com Segurança Avançada. | Frames 7 |
| `curl` | Chama uma URL e mostra a resposta. | Frames 10 |

## Endereços e nomes

```command
id: jsc:command/frames/ipconfig
```

```command
id: jsc:command/frames/ping
```

```command
id: jsc:command/frames/nslookup
```

```command
id: jsc:command/frames/tracert
```

## Portas e serviços

O netstat trabalha com as portas, que são as entradas numeradas em que os programas de um computador ficam escutando ([](jsc:ports_and_forwarding)).

```command
id: jsc:command/frames/netstat
```

Um serviço é um programa que roda em segundo plano, sem janela e sem ninguém na frente do computador ([](jsc:services)).

```command
id: jsc:command/frames/sc
```

```command
id: jsc:command/frames/services.msc
```

As regras do firewall dizem o que pode entrar ([](jsc:firewalls)). Do Frames XP em diante, o netsh advfirewall mexe nelas pelo prompt ([](jsc:wifi_verbs)).

```command
id: jsc:command/frames/wf.msc
```

## A web

O certutil -addstore Root, com um arquivo de certificado, coloca o certificado raiz de outra rede no repositório confiável, e aí o HTTPS dos servidores dela passa a ser confiável ([](jsc:web_and_certificates)).

```command
id: jsc:command/frames/certutil
```

```command
id: jsc:command/frames/curl
```

## Se algo der errado

> [!PROBLEM] O ping diz "Ping request could not find host NOME. Please check the name and try again."
> Nenhum computador da rede tem esse nome. Confira o nome do outro computador, ou use o endereço dele, que aparece se você digitar ipconfig lá.

> [!PROBLEM] O ping diz "Request timed out."
> O nome está certo, mas o computador não responde. Ele está desligado, ou a linha até ele foi cortada.

> [!PROBLEM] O prompt não conhece o ipconfig nem o ping.
> O computador não está em rede nenhuma. Ligue ele a uma ([](jsc:data_cables)).

> [!SEE] jsc:addresses, jsc:names_and_domains, jsc:network_verbs
