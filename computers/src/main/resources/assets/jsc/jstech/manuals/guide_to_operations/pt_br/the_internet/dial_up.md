---
section: the_internet
order: 170
icon: jsc:modem_hayzes_accura_56k
shows: [jsc:modem_hayzes_smartmodem_2400b, jsc:modem_hayzes_accura_56k, jsc:modem_hayzes_accura_v92]
covers_family: jsc:dial_up
---
# Discagem

Antes dos WAN Gateways, uma rede alcançava outra pelo telefone. Um Personal Computer com modem disca para o modem de outra rede; enquanto a ligação dura, as duas redes ficam federadas, como a linha de um gateway as federa, só que mais devagar. Você não tem cabo para passar: a rede telefônica é do mundo, e um modem alcança qualquer outro modem da mesma dimensão pelo número dele.

> [!DEFINE] Modem
> Uma placa de expansão que disca para o modem de outro computador pelo telefone e leva o tráfego da rede dele.

Table: Os modems

| Modem | Slot | Velocidade | Aperto de mão | Atraso por chamada |
| --- | --- | --- | --- | --- |
| Hayzes Smartmodem 2400B | ISA | 2.400 bps, cerca de um item por segundo | 6 segundos | 260 ms |
| Hayzes Accura 56K | ISA | 53.333 bps, cerca de três itens por segundo | 15 segundos | 180 ms |
| Hayzes Accura V.92 | PCI | 56.000 bps, cerca de quatro itens por segundo | 7 segundos | 140 ms |

Uma ligação corre na velocidade do modem mais lento. Todo modem recebe um número de telefone, como 555-0142, na primeira vez que é posto num computador, e fica com ele aonde for; a dica do item o mostra.

## Discando

> [!DEFINE] Dial-Up Networking
> O programa do Frames que disca para os modems de outras redes e atende as ligações delas.

No Frames 95 e no XP, quem disca é o Dial-Up Networking. Make New Connection acrescenta uma conexão e abre o diálogo Connect To dela: digite o nome de usuário, a senha e o número de telefone, e Connect. Os modems fazem o aperto de mão por alguns segundos, Connecting to diz isso, e depois Connected to mostra a velocidade da ligação, quanto tempo ela já dura e o atraso de uma chamada por ela. Uma conexão nova recebe o nome da rede que alcançou. Disconnect desliga.

No Linux, `wvdial` disca o que `/etc/wvdial.conf` diz (uma seção `[Dialer Defaults]` com as linhas `Phone = `, `Username = ` e `Password = `), e `poff` desliga. Nos BSDs, `ppp -background rótulo` disca um rótulo de `/etc/ppp/ppp.conf` (`set phone`, `set authname`, `set authkey`), e `pppctl /var/run/ppp quit` desliga.

Enquanto uma chamada está de pé, as luzes do modem ficam no canto da barra de tarefas. O Frames 95 mostra duas luzinhas no lugar da rede, que piscam conforme a chamada trafega; o Frames XP mostra duas telinhas, e segurar o ponteiro sobre elas diz a velocidade e há quanto tempo dura a chamada. Num desktop Linux com o GNOME 2, o applet Modem Lights no painel diz que a linha está ativa, a velocidade e o tempo conectado.

## Atendendo

Um modem só atende quando o computador deixa. No Frames, o menu Connections do Dial-Up Networking abre o Dial-Up Server: escolha Allow caller access, defina uma senha com Change Password..., e marque o que a rede de quem liga pode fazer aqui: ver os nossos itens, pegar e enviar itens, fabricar aqui, chamar os nossos servidores e retransmitir para outras redes. A linha de status mostra quem ligou e a velocidade da ligação, e Disconnect User a encerra. No Linux, `pppd passive password palavra` atende, e `poff -a` para.

A rede que atende não pode fazer nada na de quem ligou: quem liga só estende a mão. Os dois computadores precisam estar rodando em redes com um Mainframe próprio, e dois computadores da mesma rede não podem ligar um para o outro.

## Se algo der errado

> [!PROBLEM] A discagem diz NO ANSWER.
> Nada atende naquele número nesta dimensão: o computador está desligado, o chunk dele não está carregado, o modem foi tirado, ou o Dial-Up Server dele não atende ligações.

> [!PROBLEM] A ligação cai com NO CARRIER.
> Um dos computadores desligou, perdeu o modem ou a rede, ou o chunk dele foi descarregado. Disque de novo quando ele voltar.

> [!PROBLEM] O computador não aceitou o nome de usuário e a senha.
> O Dial-Up Server do computador que atende tem senha; digite a que foi definida.
