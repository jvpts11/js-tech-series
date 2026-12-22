---
section: network_basics
order: 105
icon: jsc:hightide_wave
---
# Apps feitos por jogadores

Você pode escrever um app para um portátil em Sigma#, rodá-lo no seu e publicá-lo para todos na rede.

> [!DEFINE] Pacote
> O arquivo único de que um app é instalado: .apk no Droidix, .qpa no qOS e .cab no Frames Pocket.

## Instalar um

A loja de um portátil lista em Feitos por jogadores os apps que os jogadores publicaram no Mirror da rede, os jogos à parte, os mais instalados primeiro. Tudo é grátis. Aperte um para ler o que ele faz e Instalar para tê-lo.

O Droidix também instala um .apk dos arquivos dele: ligue Apps desconhecidos nas Opções do desenvolvedor ([](jsc:portable_settings)), abra Arquivos e escolha um pacote do portátil ou de um computador da rede. O qOS só instala pela loja dele, ou pelo Virtual Studio.

Na primeira vez que um app quer a câmera, a sua localização ou mandar notificações, ele pergunta e diz por quê. O que você respondeu pode ser mudado em Privacidade, nos ajustes. Um app roda enquanto está aberto, e três podem ficar abertos ao mesmo tempo; fechado, ele só faz alguma coisa de vez em quando.

## Fazer um

1. No Virtual Studio, crie um projeto novo pelo modelo App de Telefone. A primeira página dele é `MainPage.sgs`, e `app.manifest` guarda o nome do app, a versão, quem fez e o desenho do ícone.
2. Escolha na barra de ferramentas para qual família construir: Droidix, qOS ou Frames Pocket.
3. Aperte Iniciar com o emulador escolhido. O app roda no painel Emulador, no rosto de um portátil dessa família.
4. Ligue as Opções do desenvolvedor no seu próprio portátil, escolha-o no lugar do emulador e aperte Iniciar: o pacote vai pelo Wi-Fi e abre nele.
5. Compilar e depois Publicar o põe na loja do Mirror. A rede precisa de um Mirror ([](jsc:mirror)).

Num prompt, `sigma build --app <pasta>` escreve o pacote na pasta `bin` do projeto; acrescente `--target qos` ou `--target frames_pocket` para outra família. As páginas, os botões e as chamadas que um app tem estão em [Apps de telefone](jsc:sigma_phone_apps), n'O Livro do Sigma.

## Se algo der errado

> [!PROBLEM] O Virtual Studio não lista o seu portátil.
> Ele só lista portáteis que são seus, ligados, na mesma rede, com Do Virtual Studio ligado nas Opções do desenvolvedor.

> [!PROBLEM] A loja não lista nada feito por jogadores.
> Ninguém publicou um app para esta família na rede, ou a rede não tem Mirror.

> [!PROBLEM] Um app parou.
> Ele ficou sem memória, ou um erro não foi tratado. As últimas palavras dele estão na tela. Rode-o pelo Virtual Studio para ver o erro inteiro.

> [!SEE] jsc:portables, jsc:portable_settings, jsc:mirror
