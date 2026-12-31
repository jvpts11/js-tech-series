---
section: wrk_shelf_parts
order: 759
---
# Cinco imagens na prateleira

O registro da rede tem cinco imagens. A sexta é a que você monta ([](jsc:wrk_build_page)), então daqui para a frente sempre vai ter alguém pedindo.

Table: O que tem na prateleira

| Imagem | O que ela faz o dia inteiro | Porta | Para baixar | Memória que ocupa |
| --- | --- | --- | --- | --- |
| `webshop:2.1` | Mostra o que tem no estoque, e não vende nada | 80 | 84 MB | 180 MB |
| `itemindex:5` | Lê, indexa e lê de novo | nenhuma | 210 MB | 1.200 MB |
| `beacon:3.0` | Vigia as outras | 9090 | 96 MB | 240 MB |
| `mirror:1.4` | Lê em voz alta o nome dos pacotes | 8000 | 130 MB | 300 MB |
| `helmsman-agent:1.30` | Presta contas ao Helmsman | 10250 | 58 MB | 120 MB |

> [!NOTE] Uma imagem ocupa o processador e a memória, escreve um log muito convincente e responde no navegador, na porta que você publicar. Mas ela não move item, não aceita pedido e não instala pacote nenhum. Se você quer uma loja com clientes dentro, faça um site ([](jsc:blazar_sites)). Se quer um Mirror com pacotes dentro, instale um Mirror Server ([](jsc:mirror_servers)).

Então para que serve? Para descobrir quanto uma máquina aguenta antes de colocar nela alguma coisa que importa. Encha um servidor de contêineres, olhe a carga dele, e você já sabe.

## A conta

A máquina guarda 512 MB para ela, e o Harborer usa 64 MB. O resto é das caixas. Em um computador com 4.096 MB sobram 3.520 MB. Cabem duas itemindex, que juntas ocupam 2.400 MB, mais a beacon e a mirror, com outros 540 MB, e três webshop no que restou, com 40 MB de troco. A próxima é recusada, e dessa vez você já sabia.

> [!PROBLEM] Na conta os contêineres cabem, e na máquina não.
> A conta esqueceu os programas que a máquina já estava rodando. O Gerenciador de Tarefas dela não esqueceu.

> [!SEE] jsc:containers_and_helmsman, jsc:mirror_servers, jsc:blazar_sites
