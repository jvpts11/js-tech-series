---
section: the_internet
order: 170
icon: jsc:modem_hayzes_accura_56k
shows: [jsc:modem_hayzes_smartmodem_2400b, jsc:modem_hayzes_accura_56k, jsc:modem_hayzes_accura_v92]
covers_family: jsc:dial_up
---
# Internet discada

Antes dos Gateways WAN, uma rede falava com a outra pelo telefone. Um Computador Pessoal com um modem liga para o modem de outra rede e, enquanto a ligação dura, as duas ficam federadas, do mesmo jeito que a linha de um gateway faz, só que mais devagar. Você não precisa passar cabo nenhum: a rede telefônica já é do mundo, e um modem chega em qualquer outro da mesma dimensão pelo número dele.

> [!DEFINE] Modem
> Uma placa de expansão que liga para o modem de outro computador pelo telefone, e leva por ali o tráfego da rede.

Table: Os modems

| Modem | Slot | Velocidade | Tempo para conectar | Atraso por chamada |
| --- | --- | --- | --- | --- |
| Hayzes Smartmodem 2400B | ISA | 2.400 bps, mais ou menos um item por segundo | 6 segundos | 260 ms |
| Hayzes Accura 56K | ISA | 53.333 bps, mais ou menos três itens por segundo | 15 segundos | 180 ms |
| Hayzes Accura V.92 | PCI | 56.000 bps, mais ou menos quatro itens por segundo | 7 segundos | 140 ms |

A ligação anda na velocidade do modem mais lento dos dois. Todo modem ganha um número de telefone, como 555-0142, na primeira vez que é colocado em um computador, e fica com ele para sempre. O número aparece na dica do item.

## O que você precisa ter

- Duas redes na mesma dimensão, cada uma com o seu próprio Mainframe ([](jsc:first_network)).
- Em cada uma, um Computador Pessoal com um modem em um slot do tipo dele. Nenhum outro computador aceita modem ([](jsc:personal_computers)).
- Um sistema que saiba discar: Frames 95 ou XP, Linux ou um BSD.
- O número do outro modem, e a senha que o dono dele criou. Peça os dois para ele.

## Como ligar

> [!DEFINE] Acesso à Rede Dial-Up
> O programa do Frames que liga para o modem de outras redes e atende as ligações delas.

No Frames 95 e no XP, quem liga é o Acesso à Rede Dial-Up.

1. Abra o Acesso à Rede Dial-Up e clique duas vezes em Fazer nova conexão. A janela Conectar a se abre.
2. Digite o nome de usuário, a senha e o número de telefone.
3. Aperte Conectar. Os modems levam alguns segundos para se entender, e a janela mostra Conectando a e o número.
4. Quando ela mostra Conectado a, as redes estão ligadas. A janela diz a velocidade da ligação, há quanto tempo ela dura e o atraso de cada chamada.
5. Aperte Desconectar para desligar.

A conexão nova fica com o nome da rede que ela alcançou.

No Linux, o `wvdial` liga para o que está escrito em `/etc/wvdial.conf` (uma seção `[Dialer Defaults]` com as linhas `Phone = `, `Username = ` e `Password = `), e o `poff` desliga. Nos BSDs, `ppp -background nome` liga para o nome que você deu em `/etc/ppp/ppp.conf` (com `set phone`, `set authname` e `set authkey`), e `pppctl /var/run/ppp quit` desliga.

Durante a ligação, as luzes do modem aparecem no canto da barra de tarefas. No Frames 95 são duas luzinhas no lugar da rede, que piscam quando passa alguma coisa. No Frames XP são duas telinhas, e parar o mouse em cima delas mostra a velocidade e há quanto tempo dura a ligação. No Linux com GNOME 2, o applet Modem Lights do painel diz que a linha está no ar, a velocidade e o tempo conectado.

## Como atender

Um modem só atende se o computador dele deixar. No Frames:

1. No Acesso à Rede Dial-Up, abra o menu Conexões e escolha Servidor Dial-Up...
2. Escolha Permitir acesso de quem liga, e crie uma senha em Alterar senha...
3. Marque o que a rede de quem liga pode fazer aqui: Ver os nossos itens, Pegar itens, Enviar itens, Craftar aqui, Chamar os nossos servidores e Retransmitir para outras redes.
4. Aperte Aplicar. A linha de status passa a mostrar quem ligou e a velocidade, e Desconectar usuário encerra a ligação.

No Linux, `pppd passive password senha` atende, e `poff -a` para de atender.

Quem atende não pode fazer nada na rede de quem ligou: a ligação só vale em um sentido. Os dois computadores precisam estar ligados, em redes com um Mainframe próprio, e dois computadores da mesma rede não conseguem ligar um para o outro.

## Como fazer

O Smartmodem 2400B é feito na bancada Vintage, e os dois Accura na bancada Legacy ([](jsc:electronics_workbench)).

```recipes
type: jsc:vintage_electronics
making: jsc:modem_hayzes_smartmodem_2400b
```

```recipes
type: jsc:legacy_electronics
making: jsc:modem_hayzes_accura_56k
```

```recipes
type: jsc:legacy_electronics
making: jsc:modem_hayzes_accura_v92
```

## Se algo der errado

> [!PROBLEM] A ligação diz NO ANSWER.
> Ninguém atende nesse número nesta dimensão: o computador está desligado, o chunk dele não está carregado, tiraram o modem, ou o Servidor Dial-Up dele não aceita ligações.

> [!PROBLEM] A ligação diz BUSY.
> Aquele modem está em outra ligação. Cada modem só faz uma por vez, então tente mais tarde.

> [!PROBLEM] A ligação cai com NO CARRIER.
> Um dos computadores desligou, perdeu o modem ou a rede, ou o chunk dele foi descarregado. Ligue de novo quando ele voltar.

> [!PROBLEM] O computador não aceitou o nome de usuário e a senha.
> O Servidor Dial-Up do outro lado tem uma senha. Digite a que o dono dele criou.

> [!PROBLEM] Ele diz que este computador não está em nenhuma rede para federar.
> A ligação junta duas redes, então este computador precisa estar em uma, com um Mainframe próprio. Ligue antes o cabo de rede dele a um roteador ([](jsc:first_network)).

> [!SEE] jsc:wan_gateways, jsc:interdimensional_links
