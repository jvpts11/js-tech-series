---
section: quantum_computing
order: 30
icon: jsc:qpu_peregrine
---
# O Quizkit, e as carteiras que ele abre

O Quizkit é o kit da IMB para computadores quânticos, uma ferramenta de prompt que todo sistema da era Exa instala dos Mirrors. Ele mostra os computadores quânticos da sua rede, em que eles trabalham, e roda o único programa por que as pessoas compram os grandes: o algoritmo de Shor, que encontra a chave de uma carteira.

Table: O Quizkit no prompt

| Comando | O que ele faz |
| --- | --- |
| quizkit backends | Lista os computadores quânticos da rede: os nomes, os qubits e as portas, como está cada um, e quantos problemas ele tem. |
| quizkit jobs | Lista os problemas em que eles trabalham, e quanto falta de cada um. |
| quizkit shor ENDEREÇO | Procura a chave da carteira daquele endereço. |

```command
id: jsc:command/linux/quizkit
```

> [!DEFINE] Chave pública
> A metade da chave de uma carteira que qualquer um pode ver. Um endereço é feito a partir dela, mas não a mostra. Na primeira vez que a carteira gasta, a cadeia tem de mostrá-la, para conferir a assinatura.

## O algoritmo de Shor

A partir de uma chave pública, nenhum processador acha a privada em qualquer tempo que importe. Um computador quântico com qubits lógicos suficientes acha. Para uma carteira de Teracoin ou de Ethera são 2.330 deles e 2,5 bilhões de portas, então um IMB Blue Jay fica logo abaixo e um IMB Peregrine ou um IMB Albatross consegue.

Digite `quizkit shor` e o endereço. A rede registra um **CRACK**, e o processador fica nele por dez minutos num Peregrine e três num Albatross; as buscas dos planejadores passam na frente, e ele continua depois delas. Deixe ligado o computador em que você digitou: quando a chave é achada, o Quizkit a guarda ali como o arquivo de uma carteira, e a Carteira Cripto o abre como qualquer outro ([](jsc:teracoin)).

Ele não começa do nada. Uma carteira que nunca gastou não tem chave pública na cadeia, e a de uma carteira que assina com ML-DSA não serve para nada.

## Como proteger a sua

- **Uma carteira que só recebeu está segura.** Guarde as suas economias numa que nunca gasta.
- **Depois que ela gastou, mude o resto de lugar.** A aba Carteiras da Carteira Cripto diz Exposta ao lado de uma carteira cuja chave pública está na cadeia.
- **A partir da era Exa, faça carteiras que assinam com ML-DSA.** Num computador da era Exa, Nova carteira oferece isso, já marcado. O endereço começa com `trc1z`, não custa nada a mais, e ela pode gastar quantas vezes você quiser.

> [!NOTE]
> Um servidor pode desligar essas buscas nas suas configurações, em Teracoin. O Quizkit então avisa.

## Se algo der errado

> [!PROBLEM] O Quizkit diz que são precisos 2.330 qubits lógicos.
> Nenhum computador quântico da sua rede tem um processador desse tamanho. Pendure um IMB Peregrine ou um IMB Albatross no candelabro.

> [!PROBLEM] A busca sumiu da lista e nenhum arquivo de carteira apareceu.
> O computador que pediu foi desligado, ou a busca foi cancelada no registro. Peça de novo.

> [!SEE] jsc:quantum_computer, jsc:teracoin, jsc:ethera
