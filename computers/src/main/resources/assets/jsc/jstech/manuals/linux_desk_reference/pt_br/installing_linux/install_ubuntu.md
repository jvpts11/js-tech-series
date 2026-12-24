---
section: installing_linux
order: 286
---
# Instalando o Ubuntu

O Ubuntu tem um instalador próprio, que pergunta três coisas: onde o sistema vai, como o computador se chama e se ele leva uma área de trabalho. Quem abre o instalador é a mídia de instalação do Ubuntu, o disco ou pen drive de onde um sistema é instalado ([](jsc:installing)). Coloque ela numa unidade ligada ao computador, aperte [[F12]] enquanto ele liga e escolha a mídia ([](jsc:boot_menu)).

Você precisa de um computador Legacy ou mais novo, e de um disco com 8.192 MB livres. Se quiser uma área de trabalho, o computador também precisa estar numa rede com um Mirror ([](jsc:mirror_and_packages)).

> [!DEFINE] Mídia de instalação
> O disco ou pen drive de onde um sistema é instalado. O instalador é o programa que está nela.

O instalador é todo em texto. A faixa de cima traz o título da página e as palavras "[ Ajuda ]", que são só um rótulo. As páginas vêm em ordem, e ENTER passa de uma para a outra. A {{table}} mostra quais são.

Table: As páginas do instalador do Ubuntu

| Página | Título na tela | O que você faz |
| --- | --- | --- |
| Disco | Configuração de armazenamento guiada | Escolha onde o sistema vai com CIMA e BAIXO, e aperte ENTER para marcar. Aperte ENTER de novo para continuar. |
| Nome | Configuração de perfil | Digite o nome do computador e aperte ENTER. |
| Área de trabalho | Ambiente de área de trabalho | Escolha uma área de trabalho, ou nenhuma, e aperte ENTER. |
| Cópia | Instalando o sistema | Espere o sistema ser copiado. A página mostra cada etapa. |
| Fim | Instalação concluída | Tire a mídia de instalação e aperte ENTER para reiniciar. |

```drawing jsc:installer 97 A primeira página do instalador do Ubuntu.
{"system":"jsc:ubuntu","page":"welcome","zoom":1.6}
```

```text
{"text": "Embaixo da tela aparece \"[ Concluir ]\" e \"[ Voltar ]\" nas páginas antes da cópia, e \"[ Reiniciar Agora ]\" durante e depois dela. São só palavras escritas ali, e não botões. Como nenhuma tecla volta uma página, confira cada uma antes de apertar ENTER."}
```

## Onde o sistema vai

A primeira página lista os jeitos de instalar:

- "Instalar ao lado do", com o nome do sistema que já está no disco. O instalador encolhe a partição dele e coloca o Ubuntu no espaço que sobra. ESQUERDA e DIREITA mudam quanto fica para cada um, 1 GB por vez, e o outro sistema não perde nada.
- "Usar um disco inteiro", uma linha para cada disco. Ele pergunta antes de apagar o que está lá.
- "Layout de armazenamento personalizado", que coloca o Ubuntu no maior espaço livre do disco e não mexe nas partições que já existem.

Com dois sistemas no disco, toda vez que o computador liga um menu pergunta qual abrir ([](jsc:two_systems_on_a_disk)).

## Passo a passo

1. Inicie o computador pela mídia de instalação.
2. Escolha onde o sistema vai, e aperte ENTER uma vez para marcar e outra para continuar.
3. Na página do nome, digite como o computador se chama e aperte ENTER.
4. Na página da área de trabalho, escolha uma, ou nenhuma, e aperte ENTER.
5. Espere a cópia terminar.
6. Tire a mídia de instalação e aperte ENTER para reiniciar.

Deu certo quando o computador liga pelo próprio disco e para num prompt, ou na área de trabalho que você escolheu ([](jsc:first_boot)).

## Se algo der errado

> [!PROBLEM] A página da área de trabalho diz "Nenhum Mirror responde, então ele inicia no seu terminal."
> Não tem área de trabalho para escolher, então o sistema abre no prompt. Ligue o computador a uma rede com um Mirror e coloque uma depois ([](jsc:install_a_desktop)).

> [!PROBLEM] A primeira página diz "Não há espaço para o Ubuntu aqui."
> A opção marcada não tem espaço para ele. Escolha outro disco, ou um disco inteiro.

> [!SEE] jsc:installing_linux_keys, jsc:first_boot
