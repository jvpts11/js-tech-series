---
section: larper_rigs_machines
order: 2
icon: jsc:asic_forge_s1
---
# Os ASICs

Um ASIC (a sigla em inglês para circuito integrado de aplicação específica) é um bloco da Blockwright que nasceu para minerar e não sabe fazer mais nada da vida. Ele não tem sistema nem prompt: é na janela dele que você define o endereço que ele paga e o pool para o qual ele minera, e ele minera sempre que recebe os watts que pede. O Forge S1, da era Standard, faz 1.000.000 H/s com 1.400 W, e o Forge A2, da era Advanced, faz 10.000.000 H/s com 3.200 W. Os dois são feitos na Bancada Eletrônica da era deles ([](jsc:electronics_workbench)).

1. Coloque o ASIC no chão e leve energia a qualquer face dele.
2. Se quiser minerar para um pool, leve também o cabo de acesso da era dele, ou de uma era mais antiga, a qualquer face. Para minerar sozinho, ele não precisa de rede.
3. Clique nele para abrir a janela.
4. Digite o endereço da sua carteira no campo abaixo de PAGA PARA e aperte DEFINIR.
5. Aperte o botão abaixo de POOL para passar ao próximo pool da rede, ou aperte Sozinho se você não gosta de dividir ([](jsc:larper_mining_pool)).

No topo da janela o ASIC diz o que está fazendo. A {{table}} mostra cada aviso e o que você faz com ele.

Table: O que aparece no topo da janela

| Aviso | O que quer dizer |
| --- | --- |
| MINERANDO | Está minerando. As ventoinhas giram e cada hashboard mostra a temperatura dela. |
| SEM ENERGIA | A energia não chega nele, ou chega de menos. |
| SEM ENDEREÇO | Ele não sabe quem pagar. Digite um endereço e aperte DEFINIR. |
| SEM POOL | O pool que você escolheu não está na rede dele. |
| AGUARDANDO | O dono do pool ainda não aceitou esse minerador. |

Um ASIC só minera Teracoin: o Ethera é assunto de placa de vídeo ([](jsc:ethera)).

> [!SEE] jsc:larper_mining_computer, jsc:larper_when_it_fails
