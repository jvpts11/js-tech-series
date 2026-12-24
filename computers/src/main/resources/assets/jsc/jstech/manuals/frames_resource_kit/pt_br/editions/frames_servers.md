---
section: editions
order: 234
---
# As edições para o Itanic

Além das edições de mesa, a Midsoft fez três Frames só para o processador Itanic. Você precisa de uma delas quando o computador é montado com um Itanic, como a estação de trabalho Pakard zx6000 ([](jsc:workstation_computers)), porque as edições de mesa não se instalam nele. Cada uma tem a cara da edição de mesa de onde veio, e roda os programas dela.

A {{table}} coloca as três lado a lado.

Table: As edições para o Itanic

| Edição | Era mínima | Mídia de instalação | Área de trabalho | No disco | RAM própria |
| --- | --- | --- | --- | --- | --- |
| Frames XP Edição de 64 Bits | Legacy | CD | A do Frames XP | 2.048 MB | 256 MB |
| Frames Server 2003 | Legacy | CD | A do Frames XP | 4.096 MB | 256 MB |
| Frames Server 2008 | Transition | DVD | A do Frames 7 | 16.384 MB | 1.024 MB |

Numa estação de trabalho com pouco disco, use a Edição de 64 Bits. Num rack, use um dos servidores. Os programas que pedem o Frames XP ou mais novo rodam nas três.

## Conseguindo e instalando

1. Comprar a mídia de um Programador: o Aprendiz vende as duas primeiras, e o Qualificado, a terceira ([](jsc:computer_villagers)). Nas construções abandonadas elas não aparecem.
2. Colocar a mídia na unidade dela e iniciar o computador por ali ([](jsc:boot_menu)).
3. Seguir o instalador. As duas primeiras têm as páginas do Frames XP ([](jsc:frames_setup_95_xp)), e o Server 2008 tem as do Frames 7 ([](jsc:frames_setup_7_10_11)).
4. Quando aparecer "O Setup terminou.", tirar a mídia e reiniciar.

O Itanic fala uma língua própria, a IA-64, e os programas do Frames são feitos para x86. Ele roda todos assim mesmo, só que mais devagar: a 15 por cento da velocidade nos primeiros Itanic, e à metade dela a partir dos Itanic 2 mais novos ([](jsc:processors)). Essas edições não têm sons do sistema, então iniciam em silêncio.

> [!DEFINE] Frames XP Edição de 64 Bits
> O Frames XP para o Itanic, da era Legacy: 2.048 MB no disco e 256 MB de memória.

> [!DEFINE] Frames Server 2003
> O Frames para servidores com Itanic, da era Legacy, com a área de trabalho do Frames XP: 4.096 MB no disco e 256 MB de memória.

> [!DEFINE] Frames Server 2008
> O Frames para servidores com Itanic, da era Transition, com a área de trabalho do Frames 7: 16.384 MB no disco e 1.024 MB de memória.

## Se algo der errado

> [!PROBLEM] O instalador diz "O Frames Server 2003 é feito para processadores IA-64; o processador desta máquina é x86."
> Este computador não tem um Itanic. Instale nele uma edição de mesa ([](jsc:editions_compared)).

> [!PROBLEM] O instalador do Frames XP diz que ele é feito para processadores x86, e que o desta máquina é IA-64.
> O computador tem um Itanic. Use uma das três edições desta página.

> [!SEE] jsc:editions_compared, jsc:workstation_computers, jsc:processors
