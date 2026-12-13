---
section: midsoft_installs
order: 199
icon: jsc:dvd_rom
---
# Instalação do Frames 7, 10 e 11

O Frames 7 vem em um DVD, que você lê em uma Unidade de DVD. O Frames 10 e o Frames 11 vêm em um pen drive USB, que você conecta em uma Estação de Dock ligada ao computador ([](jsc:dock_station)).

Cada um dos três tem sua própria janela de instalação, no visual da sua era. Eles pedem as mesmas coisas, um disco, um nome e uma cópia, mas em outra ordem e com outras palavras.

## Frames 7

No Frames 7, o Setup é uma janela de vidro com o título "Instalar o Frames". A sua página de boas-vindas tem um botão grande "Instalar agora".

1. Coloque o DVD do Frames 7 em uma Unidade de DVD conectada ao computador.
2. Ligue o computador e escolha "Frames 7 installer" no firmware.
3. Siga as páginas da {{table}}, na ordem em que ela as apresenta.

Table: As páginas do Frames 7

| Página | O que mostra |
| --- | --- |
| Boas-vindas | Um botão grande "Instalar agora". |
| Disco | "Onde você quer instalar o Frames?" |
| Cópia | "Instalando o Frames...", com as etapas Copiando arquivos do Frames, Expandindo arquivos do Frames, Instalando recursos, Instalando atualizações e Concluindo a instalação. |
| Nome | "Escolha um nome para o computador para distingui-lo na rede." |
| Concluído | "O Setup terminou." |

## Frames 10

O Frames 10 tem visual próprio, com o título "Frames Setup". Sua página de nome ocupa a tela inteira.

Table: As páginas do Frames 10

| Página | O que mostra |
| --- | --- |
| Boas-vindas | Um botão grande "Instalar agora". |
| Disco | "Onde você quer instalar o Frames?" |
| Cópia | "Instalando o Frames", com as etapas Copiando arquivos do Frames, Preparando arquivos para a instalação, Instalando recursos, Instalando atualizações e Finalizando. |
| Nome | "Dê um nome ao seu PC": o nome pelo qual o computador é conhecido na rede. |
| Concluído | "O Setup terminou." |

## Frames 11

O Frames 11 usa cartões, em uma janela com o título "Frames 11 Setup". Cada cartão tem seus próprios botões: Próximo e Voltar, e Apagar disco na página de disco. O cartão de boas-vindas não pergunta nada: tem um único botão, Instalar agora.

A {{table}} mostra as páginas do Frames 11.

Table: As páginas do Frames 11

| Página | O que mostra |
| --- | --- |
| Boas-vindas | Um botão grande "Instalar agora", que não pergunta nada. |
| Disco | "Onde você quer instalar o Frames 11?" |
| Nome | "Nomeie este PC". |
| Cópia | "Instalando o Frames 11", com as etapas Copiando arquivos, Criando as pastas do sistema, Adicionando os programas integrados e Configurando a entrada de inicialização. |
| Concluído | "O Setup terminou." O botão deste cartão é Reiniciar. |

```drawing jsc:installer 97 O Frames 11 instalando, os seus passos marcados conforme terminam.
{"system":"jsc:frames_11","page":"copy","at":50}
```

## A página do disco

Na página do disco das três edições, o Setup lista os discos e as partições de cada um numa tabela com as colunas Disco, Tamanho, Livre e Contém. Embaixo da lista ficam os links Atualizar, Excluir, Formatar, Novo e Estender, e embaixo deles uma linha que diz o que o Avançar fará com a linha que você escolheu.

A {{table}} mostra os links embaixo da lista de partições.

Table: Os links embaixo da lista de partições

| Link | Quando funciona |
| --- | --- |
| Atualizar | Sempre. Ele lê os discos de novo. |
| Excluir | Numa partição. Ele pergunta antes, porque todo arquivo dela se perde. |
| Formatar | Numa partição. Ele pergunta antes, pelo mesmo motivo. |
| Novo | No espaço livre, enquanto o disco aceita mais uma partição. Ele abre uma caixa de tamanho. |
| Estender | Numa partição com espaço livre depois dela, quando o sistema de arquivos dela pode crescer. |

O Novo abre uma linha com uma caixa de tamanho, a unidade MB e os botões Aplicar e Cancelar. Digite quanto do espaço livre a nova partição ocupa. O resto fica não alocado, para outra partição mais tarde. Enquanto a caixa de tamanho está aberta, só o Atualizar e esse Novo ficam acesos.

```drawing jsc:installer 97 A página de disco do Frames 10, com os links sob a lista.
{"system":"jsc:frames_10","page":"disk"}
```

## O pen drive USB

O pen drive USB guarda o sistema do Frames 10 e do 11. Ele não entra no computador: entra na porta USB de uma Estação de Dock, e a Estação de Dock precisa estar conectada ao computador. A dica do pen drive diz "Conecte em um Dock Station conectado", e uma dica manda executar o programa de instalação ou instalar a partir de Este Computador.

1. Conecte o pen drive na porta USB de uma Estação de Dock conectada ao computador.
2. Ligue o computador e escolha "Frames 10 installer" ou "Frames 11 installer" no firmware.
3. Siga as páginas da sua edição, como mostram a {{table:-4}}, a {{table:-3}} e a {{table:-2}}.

## Se algo der errado

> [!PROBLEM] O firmware não oferece o instalador e diz: "Nenhuma mídia de instalação está em uma unidade conectada a esta máquina."
> O pen drive não está em uma Estação de Dock, ou a Estação de Dock não está conectada ao computador. Conecte o pen drive e conecte a Estação de Dock ([](jsc:peripheral_cables)).

> [!PROBLEM] A página de disco diz: "Sem espaço aqui. Apague este disco, ou escolha outro."
> Escolha outro disco com espaço, ou apague este disco como descrito na seção do Frames 95 ([](jsc:frames_setup_95_xp)).

> [!PROBLEM] A cópia para e diz: "A mídia foi retirada antes que o sistema fosse gravado."
> Coloque o pen drive de volta na Estação de Dock, inicie a instalação de novo e deixe o pen drive conectado até a cópia terminar.

> [!SEE] jsc:frames_setup_95_xp, jsc:dock_station, jsc:drives
