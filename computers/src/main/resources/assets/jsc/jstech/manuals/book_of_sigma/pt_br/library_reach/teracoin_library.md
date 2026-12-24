---
section: library_reach
order: 469
---
# Teracoin: carteiras, a cadeia, o minerador e os pools

O Teracoin, ou TRC, é a criptomoeda do mundo ([](jsc:teracoin)). O seu programa alcança tudo dele: o saldo de qualquer endereço, as carteiras que estão nos arquivos do seu computador, a cadeia, o minerador do próprio computador e os pools de mineração da rede. Então dá para um programa pagar um aluguel toda semana, por exemplo, ou parar o minerador enquanto as suas baterias estão baixas. Quem faz isso são o Wallet, o Chain, o Miner e o Pool, que ficam em System.Teracoin e chegaram com a versão 3 do Sigma#.

Para pagar com um programa, você precisa de uma carteira: um arquivo que a Carteira Cripto cria, com o nome terminado em .wallet. Ele fica na pasta Wallets, dentro dos documentos do computador, e é o caminho dele que você passa para o programa.

As quantias são sempre em centésimos de milionésimo de TRC, em números inteiros, como a cadeia guarda: um TRC são 100000000 deles, e assim o seu programa nunca perde uma moeda por arredondamento.

```sgs Rent.sgs
string wallet = "Wallets/main.wallet";
if (Wallet.Balance(Wallet.Address(wallet)) > 500000000) {
    Wallet.Send(wallet, "trc1qexampleexampleexampleexample", 100000000, "Rent");
}
```

Estas linhas mandam 1 TRC quando a carteira tem mais de 5. Coloque na primeira linha o caminho completo da sua carteira, e na terceira o endereço de quem vai receber: o que aparece na aba Receber do outro jogador.

A {{table}} mostra os membros do Wallet e do Chain:

Table: Os membros do Wallet e do Chain

| Membro | O que faz |
| --- | --- |
| `Wallet.Balance(address)` | Quanto esse endereço tem. |
| `Wallet.Address(path)` | O endereço da carteira que está nesse arquivo, ou um texto vazio se não há nenhuma nele. |
| `Wallet.Send(path, to, amount, label)` | Manda essa quantia da carteira que está no arquivo para o endereço, com essa etiqueta, e devolve verdadeiro. Devolve falso se a carteira não tem tudo isso. |
| `Chain.Height` | Quantos blocos a cadeia tem. |
| `Chain.Difficulty` | O quanto é difícil achar o próximo bloco. |
| `Chain.Reward` | Quanto ganha quem achar o próximo bloco. |

O minerador da própria máquina tem estes membros:

Table: Os membros do Miner

| Membro | O que faz |
| --- | --- |
| `Miner.Installed` | Diz se o minerador está instalado. |
| `Miner.Status` | O que ele está fazendo: off, alone, pool, no_address, no_pool, waiting_for_owner ou nothing_hashes. Quando minera Ethera, também pode ser merged ou dag_too_big. |
| `Miner.Hashrate` | Quantos hashes por segundo ele faz. |
| `Miner.Pool, Miner.Address` | O pool para o qual ele minera, vazio quando minera sozinho, e o endereço que recebe. |
| `Miner.Background` | Diz se ele está rodando em segundo plano. |
| `Miner.SetAddress(address), Miner.UsePool(name), Miner.MineAlone()` | Escolhe o endereço que recebe, o pool para o qual ele minera (com um nome vazio, o primeiro da rede), ou minerar sozinho. |
| `Miner.Start(), Miner.Stop()` | Coloca ele para rodar em segundo plano, e para ele. O Start devolve falso se ele não tem um endereço para pagar. |

E os pools de mineração da rede têm estes:

Table: Os membros do Pool

| Membro | O que faz |
| --- | --- |
| `Pool.Names()` | Os nomes dos pools de mineração da rede. |
| `Pool.Of(name)` | O pool com esse nome, o primeiro da rede se o texto for vazio, ou null se não há nenhum. |
| `Pool.Name, Pool.Host, Pool.FeePermille, Pool.Hashrate, Pool.Members, Pool.Found` | O nome dele, o servidor em que ele roda, a taxa em milésimos, quantos hashes por segundo os mineradores dele fazem, quantos mineradores ele tem, e quantos blocos já achou. |

A carteira é o próprio arquivo: quem consegue ler o arquivo consegue gastar dela, igual na Carteira Cripto. O seu programa para com uma ArgumentException se o arquivo não tiver uma carteira, se o endereço estiver escrito errado, se a quantia for zero, ou se a etiqueta passar de uma linha de 128 caracteres. O que você manda sai da carteira na hora, e chega ao outro com o próximo bloco.

O Miner lê e ajusta o minerador do seu computador do mesmo jeito que o comando miner ([](jsc:mining)), e o que você ajusta fica guardado no computador. Só que o minerador é um programa, que você precisa instalar: sem ele, nada é minerado, não importa o que o seu programa ajuste.

Mandar moedas custa 200 instruções, ler o endereço de uma carteira custa 50, e cada ajuste do minerador custa 100. O saldo, a cadeia e um pool custam 10, a lista de pools custa 30, e cada leitura do minerador custa 5.

> [!WARNING] O que um programa manda não volta. Teste antes com uma quantia pequena, e nunca rode um programa de outra pessoa que mexa na sua carteira sem ler ele inteiro.

> [!DEFINE] Centésimo de milionésimo
> A menor quantia de Teracoin: um TRC dividido em 100000000 partes. É assim que a cadeia conta tudo o que você tem.

## Se algo der errado

> [!PROBLEM] O programa para e diz que '' não é um endereço de Teracoin.
> O Wallet.Address devolveu um texto vazio, porque não há carteira nesse arquivo. Confira o caminho, e escreva ele inteiro. E teste se o endereço é "" antes de usar.

> [!PROBLEM] O programa para e diz que o arquivo não guarda carteira nenhuma.
> O caminho que você passou para o Wallet.Send está errado. A aba Carteiras da Carteira Cripto lista as carteiras deste computador.

> [!PROBLEM] O Miner.Start devolve falso.
> O seu minerador não tem um endereço para pagar. Chame o Miner.SetAddress antes.

> [!PROBLEM] O Miner.Start devolve verdadeiro, mas nada é minerado.
> Confira o Miner.Installed, e um segundo depois o Miner.Status, que diz o que está segurando ele.

> [!PROBLEM] O Wallet.Send devolve falso.
> A carteira não tem tudo isso. Confira o Wallet.Balance antes.

> [!SEE] jsc:teracoin, jsc:mining, jsc:mining_pools
