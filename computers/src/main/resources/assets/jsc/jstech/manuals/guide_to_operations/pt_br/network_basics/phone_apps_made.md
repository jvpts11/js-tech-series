---
section: network_basics
order: 105
icon: jsc:hightide_wave
---
# Apps feitos por jogadores

Dá para criar os seus próprios apps de portátil ([](jsc:portables)): você escreve em Sigma#, testa no seu aparelho e publica para todo mundo da rede. E, claro, também pode instalar os que os outros jogadores publicaram.

> [!DEFINE] Pacote
> O arquivo de onde um app é instalado: .apk no Droidix, .qpa no qOS e .cab no Frames Pocket.

## Instalando um app

Na loja do portátil, em Feitos por jogadores, ficam os apps que os jogadores publicaram no Mirror da rede. Os jogos ficam separados, e os mais instalados vêm primeiro. É tudo de graça: toque em um para ler o que ele faz, e em Instalar para ficar com ele.

O Droidix também instala um .apk direto dos arquivos. Para isso, ligue Apps desconhecidos nas Opções do desenvolvedor ([](jsc:portable_settings)), abra o app Arquivos e escolha um pacote, do próprio portátil ou de um computador da rede. Já o qOS só instala pela loja dele ou pelo Virtual Studio.

Quando um app precisa da câmera, da sua localização ou de mandar notificações, ele pergunta na primeira vez e explica o motivo. Se mudar de ideia, vá em Privacidade, nos Ajustes. Um app roda enquanto está aberto, e até três podem ficar abertos ao mesmo tempo. Depois de fechado, ele só faz alguma coisa de vez em quando.

## Criando um app

Você escreve o app em um computador com o Virtual Studio, a oficina de Sigma# da Midsoft, que roda no Frames XP e nos mais novos ([](jsc:virtual_studio)). Nem precisa ter um portátil para testar, porque o Virtual Studio tem um emulador.

1. No Virtual Studio, criar um projeto novo com o modelo App de Telefone. A primeira página do app é o `MainPage.sgs`, e o `app.manifest` guarda o nome, a versão, quem fez e o desenho do ícone.
2. Escolher na barra de ferramentas para qual família o app vai ser feito: Droidix, qOS ou Frames Pocket.
3. Apertar Iniciar com o emulador escolhido. O app roda no painel Emulador, dentro do desenho de um portátil daquela família.
4. Ligar as Opções do desenvolvedor no seu portátil, escolher ele no lugar do emulador e apertar Iniciar de novo: o pacote vai pelo Wi-Fi e abre no aparelho.
5. Compilar e, no menu Compilar, escolher a opção de publicar no Mirror: o app já aparece na loja da família dele. Para isso, a rede precisa de um Mirror com um repositório de jogadores em que você possa publicar ([](jsc:mirror)).

Se preferir o prompt, `sigma build --app <pasta>` gera o pacote na pasta `bin` do projeto, e `--target qos` ou `--target frames_pocket` no fim troca a família. A resposta já traz o comando que publica o pacote, `sgpack publish` com o arquivo dele. Tudo o que um app pode ter, com páginas, botões e chamadas, está em [Apps de telefone](jsc:sigma_phone_apps), n'O Livro do Sigma.

## Se algo der errado

> [!PROBLEM] O Virtual Studio não lista o seu portátil.
> Ele só lista portáteis que são seus, estão ligados, na mesma rede do computador e com Do Virtual Studio ligado nas Opções do desenvolvedor.

> [!PROBLEM] A loja não tem nada feito por jogadores.
> Ninguém publicou um app para essa família na rede ainda, ou a rede não tem Mirror.

> [!PROBLEM] Um app não instala e diz que é feito para outro sistema.
> Cada pacote serve para uma família só: .apk é do Droidix, .qpa é do qOS e .cab é do Frames Pocket. Peça para quem fez compilar uma versão para a sua.

> [!PROBLEM] Um app parou.
> Ou a memória dele acabou, ou aconteceu um erro que ele não tratou. A última mensagem fica na tela. Rode ele pelo Virtual Studio para ver o erro completo.

> [!SEE] jsc:portables, jsc:portable_settings, jsc:mirror
