---
section: engine_choice
order: 402
icon: jsc:mainframe
---
# Prophet Database: catálogos plugáveis

Um catálogo plugável separa o trabalho de um grupo do resto. Ele tem as próprias views, procedimentos e estados, e você pode dar ele para uma equipe, e aí só ela trabalha lá dentro. Crie um para cada equipe que divide a sua rede, ou para um conjunto de definições que você quer levar para outra rede num arquivo.

> [!DEFINE] catálogo plugável
> Uma parte do Prophet Database com views, procedimentos e estados só dela, que você abre, fecha e leva para outra rede num arquivo.

Você precisa da versão 12c ou mais nova, ou seja, de um Mainframe da era Standard em diante. Digite as instruções na planilha do Prophet IQL Developer, com um ponto e vírgula depois de cada uma ([](jsc:prophet_developer)).

```iql catalogues.iql
CREATE PLUGGABLE DATABASE team_red FOR TEAM 'Red';
ALTER PLUGGABLE DATABASE team_red OPEN;
ALTER SESSION SET CONTAINER = team_red;
KEEP torch >= 256;
SHOW PDBS;
```

1. Digite CREATE PLUGGABLE DATABASE e um nome. Se o catálogo for de uma equipe só, coloque também FOR TEAM e o nome dela. Um catálogo novo nasce fechado.
2. Abra ele com ALTER PLUGGABLE DATABASE, o nome e OPEN. Com OPEN READ ONLY, dá para ler o que tem dentro, mas não para criar nada novo.
3. Entre nele com ALTER SESSION SET CONTAINER e o nome. A partir daí, toda view, procedimento ou estado que você criar é do catálogo.
4. Digite ALTER SESSION SET CONTAINER = CDB$ROOT para voltar à raiz, que é o motor fora de qualquer catálogo.

Para ver se deu certo, use SHOW PDBS. Ele lista cada catálogo com a equipe, o jeito como está aberto, e quantas views, estados e procedimentos são dele. Um catálogo fechado aparece como MONTADO. Cabem no máximo 16 catálogos num motor.

## Fechando, desplugando e plugando

CLOSE tira do Mainframe as views e os procedimentos do catálogo e coloca os estados dele para dormir. OPEN acorda tudo de novo.

Para levar um catálogo para outra rede, feche ele primeiro e digite ALTER PLUGGABLE DATABASE team_red UNPLUG INTO 'team_red.pdb'. Isso grava o catálogo num arquivo, na pasta do motor no disco do Mainframe, e tira ele desta rede. A resposta diz qual é o arquivo e em que pasta ele ficou. Um catálogo grande demais para um arquivo só continua em outros, do lado, com nomes como team_red.pdb.2. Leve todos, ou ele não pluga do outro lado.

Copie o arquivo para a pasta do motor no Mainframe da outra rede. Lá, digite CREATE PLUGGABLE DATABASE team_red USING 'team_red.pdb' e abra o catálogo. Ele leva as definições, mas nunca os itens, que ficam na rede em que estavam.

DROP PLUGGABLE DATABASE apaga um catálogo fechado, com tudo o que é dele.

Na página de catálogos do Prophet IQL Developer, os botões Abrir, Fechar, Plugar... e Desplugar... fazem isso por você.

## Quem pode entrar

Num catálogo criado com FOR TEAM 'Red', só entram jogadores da equipe Red. Qualquer outro recebe a resposta ORA-01031. Vale a equipe em que o jogo, ou o seu mod de equipes, colocou o jogador. Um job pode trabalhar em qualquer catálogo.

## Se algo der errado

> [!PROBLEM] A resposta é "ORA-65025: O catálogo plugável TEAM_RED não está fechado."
> Feche o catálogo antes de desplugar ou apagar.

> [!PROBLEM] OPEN responde ORA-65122 e o nome de uma view ou de um procedimento.
> O Mainframe já tem um objeto com esse nome. Apague esse objeto, ou salve com outro nome, e use OPEN de novo.

> [!PROBLEM] Uma instrução recebe a resposta ORA-16000.
> O catálogo está aberto só para leitura. Feche e abra de novo, sem READ ONLY.

> [!PROBLEM] A resposta começa com "sintaxe: CREATE cria um DATABASE, uma TABLE, uma VIEW".
> Você digitou depois de iql num prompt, e o prompt não conhece as instruções próprias do Prophet Database. Digite no Prophet IQL Developer.

> [!SEE] jsc:prophet_features, jsc:prophet_developer
