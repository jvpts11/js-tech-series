---
section: the_internet
order: 140
icon: jsc:mainframe
---
# Serviços

Um serviço é um programa que o sistema inicia sozinho quando sobe, e inicia de novo quando ele cai. O site de um servidor ou um programa que escuta numa porta costuma ser um, para estar lá sem que você o inicie. Cada sistema tem o seu jeito de criar um.

> [!DEFINE] Serviço
> Um programa que o sistema inicia junto com ele e mantém rodando.

Table: Criando um serviço

| Sistema | Como |
| --- | --- |
| Linux | um arquivo de unidade em `/etc/systemd/system`, depois `systemctl daemon-reload` e `systemctl enable --now nome` |
| FreeBSD, NetBSD | um script em `/usr/local/etc/rc.d` (no NetBSD, `/etc/rc.d`), depois `service nome enable` e `service nome start` |
| OpenBSD | `rcctl enable nome` e `rcctl start nome` |
| Frames | `sc create nome binPath= C:\caminho\programa.asm start= auto`, ou a janela Serviços |

Um arquivo de unidade diz o programa e quando iniciá-lo de novo:

```listing
[Unit]
Description=The shop's site

[Service]
ExecStart=/root/shop.asm
Restart=on-failure
RestartSec=2

[Install]
WantedBy=multi-user.target
```

`Restart=on-failure` o inicia de novo só quando ele cai, `Restart=always` sempre que termina. Um programa cai quando para por um erro, termina com um código de saída (qualquer um que não seja 0), é morto de uma vez ou fica sem memória; pará-lo com `systemctl stop` ou `kill` não é queda. Um serviço que cai cinco vezes em dez segundos fica parado, e `systemctl status nome` o mostra como failed, com as últimas linhas dele.

## A janela Serviços

No Frames, Serviços lista os serviços do próprio sistema (o firewall, o agendador de tarefas, o controle remoto e o spooler de impressão) e os instalados com `sc`. Escolha um para Iniciar, Parar ou Reiniciar; Propriedades define o tipo de inicialização, Automático, Manual ou Desabilitado, e se ele inicia de novo quando falha.

## Se algo der errado

> [!PROBLEM] O systemctl diz que um serviço falhou.
> O programa dele caiu vezes demais seguidas. Leia `systemctl status nome` para ver as últimas linhas, conserte o programa e inicie-o de novo.

> [!PROBLEM] Um serviço não inicia com o sistema.
> Ele não está habilitado. Rode `systemctl enable nome`, `service nome enable`, `rcctl enable nome`, ou defina o tipo de inicialização como Automático.
