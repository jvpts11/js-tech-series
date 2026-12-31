---
section: choosing_a_distribution
order: 289
---
# O Droidix num computador

O Droidix é o sistema de telefone da Doodle, mas ele também roda em computadores da era Exa. Os apps têm os mesmos nomes e os mesmos ícones redondos e lisos dos telefones, e ele trabalha junto com o telefone que você carrega ([](jsc:your_phone)).

A {{table}} resume o Droidix.

```table
{"caption": "O Droidix em resumo", "rows": [[{"words": "Era mínima do hardware"}, {"words": "Exa"}], [{"words": "Espaço em disco do sistema instalado"}, {"amount": 16384, "unit": "MB"}], [{"words": "Memória enquanto roda"}, {"amount": 4096, "unit": "MB"}], [{"words": "Kernel"}, {"words": "linux"}], [{"words": "Área de trabalho"}, {"words": "Droidix"}], [{"words": "De onde vêm os apps"}, {"words": "da Droidix Store"}]]}
```

```drawing jsc:desktop 97 O Droidix num computador Exa.
{"system":"jsc:droidix","era":"exa"}
```

## Como instalar

A mídia dele abre o instalador, que só pergunta duas coisas ([](jsc:installing)).

1. Digite o nome do computador e aperte Avançar.
2. Escolha o disco. Cada um diz o que tem dentro, e o que não tem espaço diz quanto falta.
3. Aperte Instalar.

```drawing jsc:installer 97 O instalador do Droidix, na hora de escolher o disco.
{"system":"jsc:droidix","page":"disk","era":"exa"}
```

Se o disco tiver alguma coisa, a página avisa antes o que vai se perder, e o botão vira Apagar e instalar. Só aperte de novo se for isso mesmo. Para não perder o sistema que já está lá, ligue Manter o sistema que está lá, e o Droidix fica do lado dele, se couber.

Quando o anel enche, o computador inicia o Droidix sozinho.

## Entrar

Toda vez que liga, o Droidix pergunta quem está chegando, como um telefone. Aperte Entrar, ou a tecla Enter, e a mesa abre.

## A mesa

> [!DEFINE] Widget
> Um pedacinho da mesa que conta uma coisa só e se atualiza sozinho: a hora, o tempo, a rede, um crafting, o computador mais quente.

Uma mesa nova vem com a hora em letras grandes e três cartões: o tempo, a rede e o crafting. O da rede diz quantas máquinas estão no ar e o nome de uma que caiu. O do crafting diz quanto de um item já saiu e a que horas deve acabar. Para mudar um widget de lugar, arraste. Para tirar, clique nele com o botão direito. Para pôr de volta, clique com o botão direito na mesa vazia e vá em Widgets, que é também onde você põe o da máquina mais quente.

Os seus arquivos ficam à direita. Os apps não ficam na mesa: os que você fixou ficam na barra de baixo, e todos eles estão na gaveta.

> [!DEFINE] Gaveta
> A lista de todos os apps, com uma busca em cima. Quem abre é o primeiro botão da barra, o de nove pontos.

A barra também tem uma busca. Digite em qualquer uma das duas para procurar de uma vez só nos apps, nas páginas das Configurações, nos arquivos da mesa, na Loja e na web. O Enter abre o primeiro resultado.

No pé da gaveta ficam Bloquear, Reiniciar e Desligar. O Bloquear guarda a mesa até alguém entrar, e tudo continua rodando por trás.

## As janelas

Clique no ícone ou no nome de uma janela para abrir o menu dela. Ali você põe a janela em metade da tela, deixa ela em tela cheia, mantém ela por cima das outras ou abre mais uma igual.

O último botão da barra espalha todas as janelas, com as suas mesas em cima. Clique numa mesa para ir para ela, ou na última para criar uma nova. Para mudar uma janela de mesa, arraste a janela até ela.

## Os avisos e as configurações rápidas

Os dois ficam no mesmo painel. Para abrir, clique na hora, à esquerda da linha de cima, ou nos símbolos da direita. Primeiro vêm as configurações rápidas, depois o volume e o brilho, o que está tocando e os avisos. Um ponto vermelho do lado do sino quer dizer que chegou alguma coisa e você ainda não abriu o painel.

Uma mensagem já vem com um campo para responder, então dá para conversar sem abrir o Messenger ([](jsc:messenger)). E um crafting em andamento mostra até onde chegou.

Table: O que as configurações rápidas ligam

| Botão | O que faz |
| --- | --- |
| Tema escuro | Deixa o sistema inteiro escuro. Desligado, que é como ele vem, fica tudo claro. |
| Não perturbe | Os avisos param de aparecer e ficam esperando na lista. |
| Transmitir | Deixa outro computador da rede ver esta tela. |
| Luz noturna | Esquenta as cores da tela: nunca, do anoitecer ao amanhecer, ou sempre. |

## A rede

> [!DEFINE] Rede Droidix
> O app que se chama Rede: cada máquina da rede numa linha, com o que ela roda e o quanto o processador dela está ocupado.

Uma máquina com problema ganha uma marca vermelha, e uma que caiu diz desde que dia. Clique numa máquina para ver o endereço, a memória e há quanto tempo ela está no ar. Clique no nome da rede para abrir o Itens, onde você pega e pede o que a rede guarda ([](jsc:network_interactor)).

## A Loja dele

> [!DEFINE] Droidix Store
> O app que se chama Loja: os apps que o Mirror da rede tem para o Droidix.

Os apps vêm da Loja, que lista o que o Mirror da rede serve ([](jsc:mirror_servers)). O Droidix não tem prompt para digitar comandos, e o que é feito para os outros Linux não roda nele.

## Se algo der errado

> [!PROBLEM] A Loja diz que nenhum Mirror responde.
> Nenhum servidor da rede tem um, ou ele está desligado. Monte um, ou ligue o que existe ([](jsc:mirror_servers)).

> [!PROBLEM] Não tem câmera, mapa nem relógio entre os apps.
> Eles precisam de um telefone. Abra pelo Seu telefone, na tela do que você carrega ([](jsc:your_phone)).

> [!SEE] jsc:your_phone, jsc:portable_apps, jsc:chromo_os
