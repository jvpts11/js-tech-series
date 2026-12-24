---
section: desktop_settings
order: 216
icon: jsc:monitor
---
# Os sons do sistema

O Frames toca sons curtos quando algo acontece no computador: ao ligar, ao desligar, num erro, num aviso, num bipe, e quando você liga ou tira um aparelho. Cada edição tem o seu toque, então o Frames 95 ligando não soa como o Frames 11. Todo som tem uma legenda, que aparece na tela quando as legendas do jogo estão ligadas, como "Frames 95 toca".

Para ouvir, o computador precisa de algo que toque som: uma placa de som, ou uma placa-mãe com som próprio ([](jsc:sound_cards)). E também de um monitor ou de alto-falantes por onde o som saia ([](jsc:speakers)). Sem placa de som e sem som na placa-mãe, sobra só o alto-falante do gabinete, que dá bipes.

A {{table}} mostra o toque de início e o som de erro de cada edição.

Table: O toque de início e o som de erro

| Edição | Ao ligar e desligar | Erro |
| --- | --- | --- |
| Frames 95 | Frames 95 toca | Erro do Frames 95 |
| Frames XP | Frames XP toca | Erro do Frames XP |
| Frames 7 | Frames 7 toca | Erro do Frames XP, emprestado |
| Frames 10 | Frames 10 toca | Erro do Frames 11, emprestado |
| Frames 11 | Frames 11 toca | Erro do Frames 11 |

O Frames 7 não tem som de erro próprio, por isso usa o do Frames XP, e o Frames 10 usa o do Frames 11. Ao desligar, toca de novo o toque de início da mesma edição. Já o Frames 12 e as edições para servidores não têm sons, então ligam em silêncio.

## Sons que as edições dividem

A {{table}} mostra os que são iguais do Frames 95 ao Frames 11.

Table: Sons que as edições dividem

| Som | Quando você ouve |
| --- | --- |
| Aviso | "Frames toca um aviso", quando um balão aparece, a não ser que as Horas de silêncio estejam ligadas. |
| Bipe | "Frames apita", quando você clica fora de uma caixa de diálogo que espera resposta. |
| Dispositivo conectado | Quando você liga um aparelho. O Frames 95 não tem esse som. |
| Dispositivo desconectado | Quando você tira um aparelho. O Frames 95 não tem esse som. |

## Por onde o som sai

O som sai pelo monitor, pelos alto-falantes, ou pelos dois. Quem decide é a Saída, na página Som das [Configurações](jsc:frames_settings): Monitor, Alto-falantes ou Ambos. Se você escolher alto-falantes e não houver nenhum ligado, o monitor toca, e o contrário também vale.

Na mesma página ficam o Volume, que muda de 10 em 10 por cento, de 0 a 100 por cento, e o Mudo, que pode estar Ligado ou Desligado. O botão Testar toca um som, para você ouvir na hora como ficou. No Frames 10, as Horas de silêncio também calam o som de aviso, como explica a página dos [avisos](jsc:notices).

## Se algo der errado

> [!PROBLEM] Não sai som nenhum.
> Abra a página Som das Configurações. O Mudo precisa estar Desligado, o Volume acima de 0 por cento, e um monitor ou um alto-falante ligado ao computador. No Frames 12 não há sons do sistema.

> [!PROBLEM] A página Som diz "Nenhum alto-falante ligado".
> Ligue alto-falantes ao computador ([](jsc:speakers)). Sem eles, quem toca o som é o monitor.

> [!PROBLEM] A página Som diz "PC speaker: só bipes", e o botão Testar está cinza.
> O computador não tem placa de som, e a placa-mãe dele não tem som próprio, então só saem bipes. Coloque uma placa de som ([](jsc:sound_cards)).

> [!DEFINE] toque de início
> A musiquinha curta que o computador toca ao ligar e ao desligar.

> [!DEFINE] legenda
> O texto que aparece na tela com o nome de um som, como o do toque de início.

> [!SEE] jsc:frames_settings, jsc:speakers, jsc:sound_cards
