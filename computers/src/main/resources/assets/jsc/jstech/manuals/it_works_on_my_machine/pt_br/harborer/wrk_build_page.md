---
section: wrk_harborer_parts
order: 759
---
# Uma caixa sua

Mais cedo ou mais tarde você escreve alguma coisa boa. No seu computador ela roda. No seu computador ela roda que é uma beleza. Aí alguém pede para colocar no servidor do porão, e você se ouve dizendo o título deste livro.

Então mande a caixa. Coloque o seu programa numa pasta e, do lado dele, um arquivo chamado Harborfile, com H maiúsculo e sem sobrenome:

```text Harborfile
FROM sigma
COPY Shop .
EXPOSE 80
CMD Shop
```

Leia em voz alta e é uma receita para uma pessoa: comece com uma caixa vazia que entende Sigma, coloque a loja dentro, ela atende na porta 80, agora rode. Depois, nessa mesma pasta:

```text
harborer build -t shop:1.0 .
harborer run -d -p 9090:80 --name till shop:1.0
```

Deu certo se um navegador da rede abre a porta 9090 desta máquina e encontra a sua loja. Teste antes de contar para alguém.

> [!NOTE] Lá dentro, o seu programa vê um disco que só tem o que você copiou. Ele não consegue ler as suas coisas, e também não consegue perder nenhuma. O que ele escreve fica na caixa, e vai para o lixo junto com ela.

## Mandando a caixa

`harborer push shop:1.0` coloca a imagem no Mirror da rede, se o Mirror tiver uma prateleira para as coisas dos jogadores ([](jsc:mirror_servers)). Lá no porão, alguém digita o mesmo `harborer run`, ela desce sozinha, e roda lá exatamente como rodava aqui. Pode aposentar aquela frase.

> [!PROBLEM] O build diz que um COPY falhou.
> O arquivo não está na pasta, ou tem outro nome. O build nunca olha fora da pasta dele, nem pedindo com jeito.

> [!PROBLEM] O build diz que o FROM vem primeiro.
> Toda caixa tem um fundo. Coloque FROM sigma na primeira linha.

> [!PROBLEM] Montou, rodou, e o navegador diz que a conexão foi recusada.
> Você esqueceu o `-p`. A loja está aberta, dentro de uma caixa sem porta.

> [!SEE] jsc:containers_and_helmsman, jsc:blazar_sites, jsc:mirror_servers
