---
section: cryptocurrency
order: 118
icon: jsc:asic_forge_s1
---
# Teracoin num portátil e num programa

Além da Carteira Cripto de um computador ([](jsc:teracoin)), o Teracoin chega em mais dois lugares: no celular do seu bolso e nos programas que você escreve.

## Num portátil

Um PDA, um celular ou um tablet da era Transition em diante também roda a Carteira Cripto, que você instala pela loja do aparelho ([](jsc:portable_apps)). Ela guarda uma carteira só, criada no próprio aparelho, e não num arquivo. Nela você vê o saldo e o endereço, envia TRC e acompanha os últimos movimentos. É com ela que você paga numa loja, só encostando o celular no terminal ([](jsc:crypto_shop_terminal)).

O aparelho chega na cadeia pela rede em que ele está, então, fora de qualquer rede, a carteira fica esperando. E cuidado: a chave dela não tem cópia. Se você perder o aparelho, perde as moedas junto. Por isso, deixe nele só o que você pretende gastar, e o resto numa carteira do computador ou num Coldkey.

## Num programa

Os seus programas chegam no Teracoin pelo System.Teracoin, que faz parte da biblioteca do Sigma# 3 ([](jsc:teracoin_library)). Com ele, um programa lê o endereço e o saldo do arquivo de uma carteira e envia TRC dela, consulta a cadeia, ajusta o minerador da máquina em que está, como o comando miner faz, e lista os Pools de Mineração da rede. Só não esqueça que um programa que lê o arquivo de uma carteira pode gastar dela, do mesmo jeito que você. Então guarde esse arquivo num lugar em que só os seus próprios programas rodam.

## Se algo der errado

> [!PROBLEM] A carteira do portátil não mostra nada de novo.
> O aparelho não está em nenhuma rede, e a carteira dele está esperando por uma. Conecte ele numa rede ([](jsc:portables)).

> [!PROBLEM] O envio de um programa devolve não.
> A carteira não tem tudo isso. Faça o programa ler o Wallet.Balance antes de enviar ([](jsc:teracoin_library)).

> [!SEE] jsc:teracoin, jsc:portables, jsc:teracoin_library
