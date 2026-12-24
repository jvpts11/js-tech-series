---
section: cde_desktop
order: 272
icon: jsc:monitor
---
# Informações da Estação de Trabalho

Esse programa conta tudo sobre a estação em que você está: quem está usando, qual sistema ela roda e as peças que tem. É o Este Computador do CDE, e só ele traz. Para abrir, use o subpainel Aplicativos do Front Panel ([](jsc:cde_front_panel)).

A {{table}} mostra o que aparece na janela.

Table: O que ela mostra

| Grupo | Linhas |
| --- | --- |
| Estação de Trabalho | Nome de Usuário, Nome do Host e Rede, que diz "Não está em uma rede" quando não tem nenhuma |
| Sistema | Sistema Operacional, Arquitetura e Sistema de Janelas |
| Hardware | Processador, com o clock, Memória Física, Memória em Uso com um medidor, Memória de Vídeo e Disco do Sistema |

Os valores são lidos quando a janela abre, e de novo a cada poucos segundos. Por isso você vê a Memória em Uso subir e descer enquanto a estação trabalha.

O botão Dispositivos... abre outra janela, com uma linha para cada porta da estação: Vídeo, Áudio e depois as outras, pelo nome. Cada linha mostra o que está ligado ali, ou "livre". Selecione um dispositivo para usar Desativar ou Ativar. O que está desativado aparece riscado e mais apagado.

## Se algo der errado

> [!PROBLEM] A Rede diz "Não está em uma rede".
> Esta estação não está em rede nenhuma. Veja como colocar em [](jsc:first_network).

> [!SEE] jsc:desktop_program_names, jsc:cde
