---
section: mint_system
order: 296
---
# Testando e instalando o Linux Mint

A mídia do Linux Mint abre uma sessão ao vivo, que é o sistema inteiro rodando num disco feito na memória do computador. Você pode testar todos os programas à vontade, e nada do que fizer fica gravado quando o computador reiniciar.

A mídia é um pen drive, que você consegue como a de qualquer outro sistema ([](jsc:installing)). Coloque numa Dock Station ou na porta USB do gabinete, aperte [[F12]] enquanto o computador liga e escolha ela ([](jsc:boot_menu)).

> [!DEFINE] Sessão ao vivo
> O sistema rodando a partir da mídia e de um disco na memória, sem gravar nada nos discos do computador.

Quando quiser instalar, abra Instalar o Linux Mint na área de trabalho. O instalador tem cinco telas, e não pergunta idioma, teclado nem fuso horário, porque o jogo já sabe.

> [!DEFINE] Instalar o Linux Mint
> O ícone da sessão ao vivo que abre o instalador por cima dela.

```drawing jsc:installer 97 O instalador do Linux Mint, na hora de escolher o disco.
{"system":"jsc:linux_mint","page":"disk"}
```

A {{table}} mostra as telas do instalador.

Table: As telas do instalador

| Tela | O que ela pergunta |
| --- | --- |
| Tipo de instalação | Se ele vai ao lado do sistema que já está no disco, se apaga o disco e fica sozinho, ou Outra opção, em que você mesmo faz as partições ([](jsc:own_partitions)). |
| Ao lado de outro sistema | Só aparece quando tem um: como dividir o disco entre os dois. |
| Quem é você? | O nome do computador. A senha fica para quando existirem contas. |
| A cópia | Nada: ela mostra o que o Linux Mint tem enquanto copia. |
| Instalação concluída | Continuar testando, ou Reiniciar agora. |

O Linux Mint usa ext4, e cria do lado um swap do tamanho da memória do computador.

1. Abra Instalar o Linux Mint na área de trabalho da sessão ao vivo.
2. Escolha o disco e o que fazer com ele, e aperte Instalar agora. O instalador mostra o que vai gravar, e pergunta antes de gravar.
3. Digite o nome do computador enquanto os arquivos são copiados, e aperte Continuar.
4. Em Instalação concluída, aperte Reiniciar agora e tire a mídia.

Deu certo quando o computador abre no Cinnamon pelo próprio disco.

## Se algo der errado

> [!PROBLEM] O instalador diz que o computador não aceita o sistema.
> O computador é mais antigo que a era Standard, ou nenhum disco tem 12.288 MB livres.

> [!PROBLEM] O que você instalou ou salvou na sessão ao vivo sumiu.
> A sessão ao vivo não guarda nada. Instale o Linux Mint primeiro, e depois arrume ele do seu jeito.

> [!PROBLEM] A mídia foi retirada antes que o sistema fosse gravado.
> Deixe a mídia no lugar até aparecer Instalação concluída, e comece de novo.

> [!SEE] jsc:installing, jsc:mint_overview, jsc:own_partitions
