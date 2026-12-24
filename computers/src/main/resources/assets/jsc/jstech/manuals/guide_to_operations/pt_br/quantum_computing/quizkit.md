---
section: quantum_computing
order: 30
icon: jsc:qpu_peregrine
---
# O Quizkit, e as carteiras que ele abre

O Quizkit é o kit de ferramentas da IMB para computadores quânticos, e funciona no prompt. Ele mostra os computadores quânticos da sua rede e no que eles estão trabalhando, e também roda o único programa que faz alguém comprar um dos grandes: o algoritmo de Shor, que descobre a chave de uma carteira. Todo sistema instala ele dos Mirrors, pelo nome quizkit, em um computador da era Exa ([](jsc:programs)). Para olhar o seu computador quântico, só isso basta. Já para abrir uma carteira, você precisa de um dos dois maiores processadores ([](jsc:quantum_computer)).

Table: O Quizkit no prompt

| Comando | O que faz |
| --- | --- |
| quizkit backends | Lista os computadores quânticos da rede: o nome, os qubits, as portas, como cada um está e quantos problemas ele tem. |
| quizkit jobs | Lista os problemas em que eles estão, e quanto cada um já andou. |
| quizkit shor ENDEREÇO | Procura a chave da carteira daquele endereço. |

```command
id: jsc:command/linux/quizkit
```

> [!DEFINE] Chave pública
> A metade da chave de uma carteira que qualquer um pode ver. O endereço é feito a partir dela, mas não mostra ela. Só quando a carteira gasta pela primeira vez é que a cadeia precisa mostrar a chave, para conferir a assinatura.

## O algoritmo de Shor

Um processador comum não tem como descobrir a chave privada a partir da pública em um tempo que sirva para alguma coisa. Um computador quântico com qubits lógicos suficientes consegue. Para uma carteira de Teracoin ou de Ethera, são 2.330 deles e 2,5 bilhões de portas. O IMB Blue Jay chega perto, mas não dá. O IMB Peregrine e o IMB Albatross dão.

Digite `quizkit shor` e o endereço. Aparece um **CRACK** no log da rede, e o processador fica nele por dez minutos em um Peregrine, ou três minutos em um Albatross. As buscas dos planejadores passam na frente, e depois ele continua de onde estava. Só não desligue o computador em que você digitou o comando: quando a chave aparece, o Quizkit salva ela ali, como o arquivo de uma carteira, e a Carteira Cripto abre esse arquivo como qualquer outro ([](jsc:teracoin)).

Ele precisa de um ponto de partida. Uma carteira que nunca gastou não tem a chave pública na cadeia, e a de uma carteira que assina com ML-DSA não serve para nada.

## Protegendo a sua

- **Uma carteira que só recebeu está segura.** Guarde as suas economias em uma que nunca gasta.
- **Se ela já gastou, tire o resto de lá.** Na aba Carteiras da Carteira Cripto, aparece Exposta do lado de toda carteira que já tem a chave pública na cadeia.
- **Na era Exa, crie carteiras que assinam com ML-DSA.** Em um computador da era Exa, Nova carteira já vem com essa opção marcada. O endereço começa com `trc1z`, não custa nada a mais, e ela pode gastar quantas vezes você quiser.

> [!NOTE]
> Um servidor pode desligar essas buscas nas configurações dele, na parte do Teracoin. Nesse caso, o Quizkit avisa.

## Se algo der errado

> [!PROBLEM] O Quizkit diz que são precisos 2.330 qubits lógicos.
> Nenhum computador quântico da sua rede tem um processador desse tamanho. Pendure um IMB Peregrine ou um IMB Albatross no candelabro.

> [!PROBLEM] O Quizkit diz que a carteira nunca gastou nada.
> A chave pública dela não está na cadeia, então não há por onde começar. Ela só aparece quando a carteira gastar pela primeira vez.

> [!PROBLEM] A busca sumiu da lista, e não apareceu nenhum arquivo de carteira.
> O computador que pediu foi desligado, ou alguém cancelou a busca. Peça de novo.

> [!SEE] jsc:quantum_computer, jsc:teracoin, jsc:ethera
