---
section: clusters
order: 68
icon: jsc:server_rack
---
# Contêineres e Helmsman

Um contêiner é um programa empacotado com tudo de que ele precisa, que roda separado do resto da máquina mas usa o mesmo sistema dela. Então você não paga por um segundo sistema, como pagaria numa máquina virtual ([](jsc:virtual_machines)). O Harborer roda contêineres numa máquina, e o Helmsman mantém cópias deles rodando em várias.

> [!DEFINE] Harborer
> O programa que roda contêineres no Linux, e também o comando dele.

> [!DEFINE] Imagem
> Um programa pronto para rodar num contêiner, com todos os arquivos dele, chamado pelo nome e pela versão. Ela vem do registro da rede, ou você mesmo monta.

## Os contêineres do Harborer

Você precisa de um computador ou servidor da Transition ou mais novo, com um sistema Linux. Instale o Harborer nele, pelo disco ou pelo Mirror da rede ([](jsc:programs)), e aí, no prompt:

- `harborer run -d -m 1g -p 8080:80 --name shop webshop:2.1` baixa a imagem do registro da rede e inicia um contêiner dela, com limite de 1 GB e com a porta 80 dele publicada na porta 8080 da máquina.
- `harborer ps -a` lista os contêineres, `harborer stats --no-stream` mostra o processador, a memória e a rede de cada um, `harborer images` as imagens baixadas, e `harborer logs shop` o log de um contêiner.
- `harborer stop`, `start` e `rm`, com o nome de um contêiner, param, iniciam e apagam ele. Para apagar, pare ele antes.

Deu certo quando a resposta começa com "shop iniciado", e o `harborer ps` mostra ele.

O registro tem cinco imagens ({{table}}). Cada uma ocupa um pouco do processador e da memória, escreve o próprio log e responde no navegador, na porta que você publicar: a webshop mostra o que a rede tem em estoque, a beacon mostra quais máquinas estão ligadas, e a mirror, os pacotes que existem para instalar. Nenhuma delas mexe nos seus itens. Para rodar um programa seu num contêiner, monte a sua própria imagem.

Table: As imagens do registro

| Imagem | Porta dela | Memória que ela pede |
| --- | --- | --- |
| `webshop:2.1` | 80 | 180 MB |
| `itemindex:5` | nenhuma | 1.200 MB |
| `beacon:3.0` | 9090 | 240 MB |
| `mirror:1.4` | 8000 | 300 MB |
| `helmsman-agent:1.30` | 10250 | 120 MB |

Um contêiner rodando ocupa a memória que o programa dele usa, até o limite. Se o programa pede mais do que o limite, ele para na hora, com o código 137. Sem o -m, ele recebe o que a imagem pede. A máquina guarda 512 MB para ela, o Harborer usa 64 MB, e os contêineres dividem o que sobra.

Dois contêineres rodando não podem publicar a mesma porta, e uma máquina guarda no máximo 32 contêineres. Eles param quando a máquina reinicia, então inicie de novo com `harborer start`.

> [!DEFINE] Harborer Desktop
> O Harborer numa janela: os contêineres e o que cada um usa, as imagens que você tem, as que você montou, e um botão Rodar ao lado de cada imagem que existe. Por ali, a porta da imagem é publicada sozinha, com o mesmo número se ele estiver livre.

## Uma imagem sua

Qualquer programa ou site que você fez em Sigma pode rodar num contêiner ([](jsc:blazar_sites)). O que vai na imagem, você escreve num arquivo chamado Harborfile, na mesma pasta do programa:

```text Harborfile
FROM sigma
COPY Shop .
EXPOSE 80
CMD Shop
```

Table: O que cada linha do Harborfile diz

| Linha | O que ela faz |
| --- | --- |
| `FROM sigma` | Começa de um contêiner vazio que roda programas em Sigma. É sempre a primeira linha. Se você colocar o nome de outra imagem sua, começa com os arquivos dela. |
| `COPY Shop .` | Leva um arquivo da pasta para dentro do contêiner. O ponto é a pasta em que o programa roda. Uma pasta vai com todos os arquivos dela. |
| `WORKDIR /srv/shop` | Muda a pasta em que o programa roda, que é /app se você não disser nada. |
| `EXPOSE 80` | Diz em que porta o programa atende. |
| `CMD Shop` | O programa que vai rodar, com os argumentos dele depois. |

1. Compile o seu programa com sigma build, e coloque ele numa pasta junto com o Harborfile.
2. Digite `harborer build -t shop:1.0 <pasta>`. A imagem fica com o nome e a versão que você colocou depois do -t.
3. Digite `harborer run -d -p 9090:80 --name shop shop:1.0` para iniciar um contêiner dela.
4. Abra `http://<hostname>:9090` num navegador da rede.

Deu certo quando a página do seu programa abre. Se o seu programa pede mais memória num arquivo .config, copie esse arquivo para a imagem também.

Um programa num contêiner tem um disco só dele. Os arquivos que ele lê e escreve são os do contêiner, e somem quando você apaga o contêiner com `harborer rm`. As portas também são só dele: dez contêineres podem atender na porta 80 ao mesmo tempo, cada um publicado numa porta diferente da máquina.

Para rodar a imagem em outra máquina, `harborer push shop:1.0` coloca ela num repositório de jogador do Mirror Server da rede ([](jsc:mirror_servers)). Na outra máquina, o `harborer run` já busca ela lá sozinho, e o `harborer pull shop:1.0` só baixa. Para tirar a imagem de uma máquina, use `harborer rmi shop:1.0`.

## Os clusters do Helmsman

O Helmsman mantém deployments rodando num cluster feito com as máquinas da rede. Um deployment é uma imagem e o número de cópias que você quer dela. O Helmsman decide onde cada cópia, que se chama pod, vai rodar, e muda ela de lugar quando uma máquina para.

> [!DEFINE] Plano de controle
> A máquina que cuida de um cluster do Helmsman: os nós, os deployments e os eventos dele.

1. Instale o Helmsman numa máquina com Linux, da Transition ou mais nova. Só essa precisa dele.
2. Nela, digite `helmsman init`. A máquina vira o plano de controle, e também o primeiro nó.
3. Digite `helmsman join <hostname>` para cada outra máquina da rede que você quer como nó, até 16 no total.
4. Digite `helmsman create deployment shop --image=webshop:2.1 --replicas=3` para pedir três cópias. O Helmsman espalha os pods pelos nós, um de cada vez.
5. Digite `helmsman get pods -o wide`: cada pod aparece como Running, com o nó onde está.

`get nodes` e `top nodes` mostram os nós e a carga de cada um, e `get deployments` os deployments. `scale deployment shop --replicas=5` muda o número de cópias, e `delete deployment shop` encerra tudo. `delete node <hostname>` tira uma máquina do cluster, mas o plano de controle não sai.

Um nó está pronto enquanto a máquina dele responde. Quando um para, os pods dele passam para o próximo nó que responde, e voltam quando ele fica pronto de novo. Se nenhum nó responde, os pods esperam.

> [!DEFINE] Helmsman Dashboard
> A janela do Helmsman: os deployments, os nós com a carga de cada um, e os eventos na ordem em que aconteceram.

## Se algo der errado

> [!PROBLEM] Um contêiner para na hora com o código 137.
> O programa dele pede mais memória do que o limite. Rode de novo com um `-m` maior.

> [!PROBLEM] A resposta diz "Memória insuficiente".
> Os outros contêineres estão usando a memória da máquina. Pare um deles, ou coloque mais memória nela ([](jsc:memory)).

> [!PROBLEM] A resposta diz que a porta já está atribuída.
> Outro contêiner que está rodando, ou um programa da máquina, já usa essa porta. Use outra neste, como em `-p 8081:80`.

> [!PROBLEM] O build diz que o CMD chama um programa que nenhum COPY trouxe para a imagem.
> O programa não está na imagem. Coloque uma linha COPY com o nome dele, antes do CMD.

> [!PROBLEM] O navegador diz que a conexão foi recusada.
> O contêiner está rodando sem nenhuma porta publicada, ou o programa dele já terminou. Olhe o `harborer ps -a`, e depois o `harborer logs` com o nome dele.

> [!PROBLEM] O push diz que nenhum Mirror Server tem um repositório de jogador.
> Crie um no Mirror Server, em Novo repositório ([](jsc:mirror_servers)).

> [!PROBLEM] O helmsman diz que a conexão foi recusada.
> Esta máquina ainda não é um plano de controle: rode `helmsman init` nela primeiro.

> [!PROBLEM] O helmsman join não encontra a máquina.
> Digite o hostname exatamente como ele está na rede, e veja se a máquina está nesta rede e tem um sistema ([](jsc:addresses)).

> [!SEE] jsc:virtual_machines, jsc:courier_and_beacon, jsc:websites
