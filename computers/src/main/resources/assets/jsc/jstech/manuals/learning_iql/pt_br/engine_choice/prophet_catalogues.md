---
section: engine_choice
order: 402
icon: jsc:mainframe
---
# O Prophet Database: catálogos plugáveis

A partir do 12c, um Mainframe que roda o Prophet Database guarda vários catálogos plugáveis, um por equipe, por exemplo. Cada um tem as suas próprias visões, procedimentos e estados, e a sua própria equipe, que só ela pode trabalhar nele.

> [!DEFINE] catálogo plugável
> Uma parte do Prophet Database com visões, procedimentos e estados próprios, aberta, fechada, e levada para outra rede como um arquivo.

```iql catalogues.iql
CREATE PLUGGABLE DATABASE team_red FOR TEAM 'Red';
ALTER PLUGGABLE DATABASE team_red OPEN;
ALTER SESSION SET CONTAINER = team_red;
KEEP torch >= 256;
SHOW PDBS;
```

1. Digite CREATE PLUGGABLE DATABASE e um nome, com FOR TEAM e o nome da equipe para guardá-lo para essa equipe.
2. Abra-o com ALTER PLUGGABLE DATABASE, o nome e OPEN; OPEN READ ONLY deixa ler as coisas dele e nada ser declarado.
3. Ponha a sua sessão nele com ALTER SESSION SET CONTAINER e o nome dele. Uma visão, um procedimento ou um estado que você fizer a partir daí é do catálogo.
4. ALTER SESSION SET CONTAINER = CDB$ROOT leva a sua sessão de volta à raiz.

SHOW PDBS lista cada catálogo com a sua equipe, como está aberto, e quantas visões, estados e procedimentos são dele.

## Fechando, desplugando e plugando

CLOSE guarda as visões e os procedimentos de um catálogo longe do Mainframe e deixa os estados dele dormirem; OPEN acorda tudo de novo. Um catálogo fechado pode ser desplugado: ALTER PLUGGABLE DATABASE team_red UNPLUG INTO 'team_red.pdb' o escreve nesse arquivo na pasta do motor no disco do Mainframe, e o solta daqui.

Copie o arquivo para outra rede da federação, e plugue-o lá com CREATE PLUGGABLE DATABASE team_red USING 'team_red.pdb'. Ele leva as suas definições, nunca os itens: os itens ficam na rede em que estavam.

DROP PLUGGABLE DATABASE descarta um catálogo fechado com o que é dele.

## Direitos

Um catálogo feito FOR TEAM 'Red' deixa só jogadores da equipe Red porem a sua sessão nele; qualquer outro recebe ORA-01031. Um job pode trabalhar em qualquer catálogo.

> [!PROBLEM] A resposta é "ORA-65025: O banco de dados plugável não está fechado".
> Faça CLOSE do catálogo antes de desplugá-lo ou descartá-lo.

> [!PROBLEM] OPEN responde ORA-65122 e nomeia uma visão ou um procedimento.
> Um dos objetos próprios do Mainframe tem o mesmo nome. Descarte-o ou mude o nome dele, e faça OPEN de novo.

> [!SEE] jsc:prophet_features, jsc:prophet_developer
