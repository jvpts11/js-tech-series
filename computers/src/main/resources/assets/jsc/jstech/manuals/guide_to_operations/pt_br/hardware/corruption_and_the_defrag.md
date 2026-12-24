---
section: hardware
order: 23
icon: jsc:disk_vaultis_trench_20m
---
# Corrupção e o Defrag

Corrupção é um dano no que está guardado num disco: alguns itens dele não podem mais ser lidos. O Defrag é o programa que tenta recuperar esses itens, e todo sistema tem o seu.

Jogando normalmente, nada se corrompe. Só duas coisas causam isso:

- **Um conflito de rede**, que é ter dois Mainframes na mesma rede ([](jsc:network_identity)), corrompe um décimo do que as duas redes guardam.
- **Um desligamento térmico**, que é um computador apagar ao chegar a 100 °C ([](jsc:cooling)), pode atingir os discos dele: cada um tem uma chance em quatro de ficar com um vigésimo do conteúdo corrompido.

> [!DEFINE] Item corrompido
> Um item que continua no disco, mas que ninguém consegue ler. Ele some do índice da rede até o Defrag recuperar ou perder ele de vez.

> [!DEFINE] Setores defeituosos
> A parte de um disco que uma corrupção pesada estragou. O disco passa a ter esse tanto a menos de espaço.

Os itens corrompidos continuam ocupando espaço, e tanto o Este Computador quanto a Análise de Armazenamento mostram em vermelho quanto de cada disco está assim. A corrupção também pode atingir os arquivos do sistema, e, se for justo o arquivo que inicia ele, o sistema não liga mais. Só uma coisa nunca é tocada: o que um Computador Pessoal guarda para si, sem compartilhar com a rede.

A {{table}} mostra o que acontece conforme o tamanho do estrago:

Table: O tamanho do estrago num disco

| Corrompido | O que acontece |
| --- | --- |
| Até a metade | Só os itens são atingidos, e esperam pelo Defrag |
| Mais da metade | O que passar da metade vira setor defeituoso: com 70%, o disco perde um quinto do espaço |
| Mais de nove décimos | O disco morre, com tudo o que tinha |

## Rodando o Defrag

Rode o Defrag no computador em que o disco está, e o quanto antes: num SSD ou num NVMe, quanto menor o estrago, mais coisa volta. O nome dele e o jeito de abrir mudam de sistema para sistema:

Table: O Defrag de cada sistema

| Sistema | Programa | Como abrir |
| --- | --- | --- |
| MC-DOS e MC-NET | `DEFRAG` | Digite defrag no prompt e aperte Enter |
| Frames 95, XP e 7 | Desfragmentador de Disco | Abra pelo menu Iniciar |
| Frames 10, 11 e 12 | Otimizar Unidades | Abra pelo menu Iniciar |
| Linux, os BSDs e os UNIX | `fsck` | Digite fsck -y e o dispositivo do disco, como /dev/sdb1 no Linux |
| Desktops da Quince | Utilitário de Disco | Abra pelos aplicativos |

> [!DEFINE] Desfragmentador de Disco
> O nome do Defrag no Frames 95, no XP e no 7. Do Frames 10 em diante, ele se chama Otimizar Unidades.

Cada passagem do Defrag tenta recuperar todos os itens corrompidos, uma vez cada. O que der certo volta para o disco, e o que não der se perde para sempre. Ela também conserta um quarto dos setores defeituosos que ainda existirem, e no fim diz o que recuperou e o que perdeu. O computador continua funcionando enquanto isso, mas aquele disco responde à rede na metade da velocidade.

A {{table}} mostra como é uma passagem em cada tipo de disco.

Table: Uma passagem em cada tipo de disco

| Disco | Chance de um item voltar | Tempo de uma passagem |
| --- | --- | --- |
| Disco rígido | 95% | 3 minutos |
| SSD | 70%, menos 10 a cada décimo corrompido; nenhuma a partir de 70% | 1 minuto |
| NVMe | 60%, menos 15 a cada décimo corrompido; nenhuma a partir de 50% | 30 segundos |

Do Frames 7 em diante, o Defrag roda sozinho a cada sete dias de jogo nos discos que precisarem. O botão Configurar agendamento, ou Alterar configurações, liga e desliga isso. E se o sistema nem inicia mais, há duas saídas: colocar o disco numa Dock Station de outro computador e rodar o Defrag por lá, ou instalar o sistema de novo.

## O que um servidor de Minecraft pode mudar

Quem cuida do servidor decide quanto custa uma falha na rede, no arquivo jscomputers-server.toml, em [item_loss]. O corruption desliga toda a corrupção. O network_conflict decide se um conflito custa alguma coisa. E o network_split, se uma Operation perde o que estava carregando quando a rede se parte no meio do trabalho, como quando alguém tira um cabo entre o Mainframe e um servidor. Todos vêm ligados.

## Se algo der errado

> [!PROBLEM] Sumiram itens da rede depois que dois Mainframes ficaram nela.
> O conflito corrompeu esses itens. Separe os Mainframes e rode o Defrag em cada disco.

> [!PROBLEM] O Defrag não recuperou nada num NVMe.
> Metade dele ou mais estava corrompida, e daí em diante um NVMe não devolve nada. Um disco rígido ainda devolveria.

> [!PROBLEM] O Defrag diz que já está rodando.
> Um computador conserta um disco por vez. Espere a passagem terminar e comece a próxima.

> [!PROBLEM] O Este Computador diz que um disco falhou.
> Mais de nove décimos dele estavam corrompidos, e ele morreu com tudo o que tinha. Troque o disco.

> [!SEE] jsc:disks, jsc:network_identity, jsc:cooling, jsc:storage_insights
