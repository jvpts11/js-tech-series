---
section: dos_programs
order: 210
---
# O Neural Manager no MC-DOS

O Neural Manager é o programa que mostra a IA da sua rede, os modelos que aprendem com o que você guarda, e é por ele que você dá trabalho para ela ([](jsc:neural_manager)). Digite `neuralmgr` no prompt e ele toma a tela inteira. No Frames ele abre como janela.

Ele não vem com o sistema. Vem em disquete, que aparece nas construções abandonadas da era Vintage ([](jsc:abandoned_buildings)) ou se compra de um Programador ([](jsc:computer_villagers)), e se instala com `install neuralmgr`. O computador também precisa estar numa rede ([](jsc:first_network)), e alguma máquina dessa rede tem que ter um framework de IA para fazer o trabalho ([](jsc:ai_frameworks)).

Os modelos da rede ficam numa caixa, cada um com aquilo em que foi construído, o que sabe, o tamanho e onde está carregado. Embaixo vêm os treinos, as máquinas e o registro. A {{table}} mostra as teclas.

Table: As teclas do Neural Manager

| Tecla | O que faz |
| --- | --- |
| `Cima e Baixo` | Andam pelos modelos. |
| `F4` | Começa uma linha de TRAIN. |
| `F5` | Começa uma linha de SAMPLE. |
| `F6` | Começa uma linha de INFER. |
| `Enter` | Manda a linha para a rede. |
| `Esc` | Descarta a linha. Sem linha nenhuma, sai do programa. |
| `F10` | Sai do programa. |

O F4, o F5 e o F6 só escrevem a primeira palavra da linha. O resto é com você: é um comando de IQL, como SAMPLE seguido do item que o modelo vai aprender, e a resposta da rede aparece no registro ([](jsc:ai_statements)).

```command
id: jsc:command/mc_dos/neuralmgr
```

## Se algo der errado

> [!PROBLEM] O prompt responde "Comando ou nome de arquivo inválido" ao neuralmgr.
> O programa não está instalado neste computador. Instale pelo disquete dele ([](jsc:programs)).

> [!PROBLEM] A caixa de modelos está vazia.
> A rede ainda não tem nenhum modelo. Colete amostras de um item e treine um modelo com elas, como mostra a página do programa ([](jsc:hal_manager_page)).

> [!SEE] jsc:neural_manager, jsc:ai_statements
