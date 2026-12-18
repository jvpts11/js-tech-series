---
section: network_operation
order: 102
icon: jsc:mainframe
---
# Identidade de rede, conflitos e o fim de uma rede

Toda rede tem uma identidade, que a distingue de todas as outras redes. Você nunca digita essa identidade; a rede mostra uma forma curta dela, acima das abas do Gerenciador de Rede no seu Mainframe ([](jsc:network_manager)).

Um Mainframe sem rede ainda cria uma rede nova própria. Um Mainframe ligado a um segmento que já pertence a uma rede assume essa rede. Um segmento são os cabos unidos por um Mainframe, ligados em um só.

Table: Palavras na tela do Mainframe

| Palavra | O que significa |
| --- | --- |
| `ONLINE` | O Mainframe está em execução. |
| `OFFLINE` | A compilação não é válida, por isso não pode rodar. |
| `READY` | A compilação é válida, mas ainda não está rodando. |
| `STANDBY` | É um membro de failover, aguardando ([](jsc:failover)). |
| `CONFLICT` | A rede está em conflito, mostrado em vermelho. |
| `LINKED` | O Mainframe está vinculado a uma rede. |
| `--` | O Mainframe não tem rede. |

Dois Mainframes em execução no mesmo segmento são um conflito. A rede entra em colapso até que eles sejam separados: ambos deixam de ser donos da rede, e nada é apagado. Só um Mainframe em execução conta como rival; um desligado não.

Quando um conflito começa, o chat mostra "[J's Computers] NETWORK_CONFLICT: dois Mainframes compartilham uma rede perto de", seguido da posição do Mainframe. Quando o conflito termina, o chat mostra "[J's Computers] Conflito de rede resolvido perto de" e a posição.

Quando o segundo Mainframe sai do segmento, o que restou volta a executar a rede, e o conflito some.

Quando o último Mainframe de uma rede é quebrado, a rede termina: a identidade, o nome, os endereços e os domínios dela ficam livres. O armazenamento continua onde está, e os servidores mantêm os seus arquivos, então quando você conecta um Mainframe novo, ele cria uma rede nova que os encontra. A rede nova tem nome e endereços próprios; renomeie-a para recuperar o nome antigo. Desligar um Mainframe não termina a rede dele: os dados deixam de passar por ele.

O nome de uma rede é só dela no servidor inteiro: duas redes nunca têm o mesmo. Quando você renomeia uma rede para um nome que outra rede já tem, a caixa Rename network avisa, e diz qual rede o tem.

> [!DEFINE] Failover
> Um Mainframe que faz backup do dono da sua rede e assume quando esse dono some.

> [!DEFINE] Reserva
> Um Mainframe de failover que espera, energizado e pronto, sem executar a rede.

## Se algo der errado

> [!PROBLEM] A tela diz CONFLICT, e os dois Mainframes param.
> Dois Mainframes compartilham um mesmo segmento. Remova o cabo que une os segmentos deles, para que cada rede tenha um Mainframe.

> [!PROBLEM] A rede sumiu depois que você quebrou um Mainframe.
> Esse Mainframe era o último da sua rede, então a rede terminou. Conecte um Mainframe novo: ele cria uma rede nova, que encontra o armazenamento e os arquivos dos servidores. Renomeie-a para recuperar o nome antigo.

> [!PROBLEM] Renomear a rede diz que o nome já está em uso.
> Outra rede do servidor tem esse nome. Escolha outro, ou renomeie aquela rede primeiro.
