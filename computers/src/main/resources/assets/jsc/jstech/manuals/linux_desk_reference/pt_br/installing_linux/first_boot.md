---
section: installing_linux
order: 290
---
# A primeira vez que ele liga

Quando a instalação acaba e o computador reinicia, o sistema novo abre pelo próprio disco. Você vê passar uma lista de linhas, enquanto o kernel e os serviços iniciam, e no fim uma linha de login no console de texto, que é a primeira tela da máquina.

```text
{"text": "O boot começa com \"Carregando Linux 6.8-jsc ...\" e \"Carregando ramdisk inicial ...\". Cada linha que começa com \"[  OK  ]\" avisa que um serviço iniciou. Quem cuida deles é o systemd."}
```

```drawing jsc:boot 97 As linhas de boot do Ubuntu, com os serviços iniciando.
{"system":"jsc:ubuntu","zoom":2}
```

> [!DEFINE] Systemd
> O gerenciador de serviços desses sistemas. Ele inicia os serviços em ordem quando o computador liga.

```table
{"caption": "As linhas do boot", "heads": ["Linha", "Quando aparece"], "rows": [[{"literal": "Carregando Linux 6.8-jsc ..."}, {"words": "Sempre, e é a primeira."}], [{"literal": "Linux version 6.8-jsc (x86_64)"}, {"words": "Sempre. Numa máquina de 32 bits aparece i686."}], [{"literal": "CPU: <modelo do processador>"}, {"words": "Sempre: o processador (CPU) da máquina."}], [{"literal": "Memory: <MB> MB available"}, {"words": "Sempre: a memória da máquina."}], [{"literal": "sda: <nome do disco>"}, {"words": "Uma linha por disco, com as letras sda, sdb e assim por diante."}], [{"literal": "[  OK  ] Started Journal Service."}, {"words": "Sempre."}], [{"literal": "[  OK  ] Reached target Local File Systems."}, {"words": "Sempre."}], [{"literal": "[  OK  ] Reached target Network is Online."}, {"words": "Só quando o computador está ligado a uma rede."}], [{"literal": "[  OK  ] Found package mirror on <nome do computador>."}, {"words": "Só quando a rede tem um Mirror Server. O nome é o do computador dele."}], [{"literal": "Starting kde plasma Display Manager..."}, {"words": "Só quando tem uma área de trabalho instalada, com o nome em minúsculas: kde plasma, gnome, cinnamon ou cde."}]]}
```

Sem área de trabalho, a última linha não aparece. O boot termina no console de texto, com uma saudação, um login e o shell, e mais nada.

> [!DEFINE] Gerenciador de exibição
> O programa que mostra o login gráfico e abre a área de trabalho. Aqui ele só entra em ação quando tem uma instalada.

O console escreve uma saudação antes do prompt. Esta é a do Ubuntu, e o Debian e o Fedora escrevem o mesmo com o nome deles. Com o jogo em português, algumas dessas linhas aparecem traduzidas, como "Senha:".

```session
{"lines": [{"text": "Ubuntu <hostname> tty1"}, {"text": ""}, {"text": "<hostname> login: player"}, {"text": "Password:"}, {"text": "Welcome to Ubuntu (Linux 6.8-jsc x86_64)"}, {"text": ""}], "look": "jsc:guide/terminal/bash", "title": "Ubuntu"}
```

O login já vem preenchido, e ninguém confere a senha, porque nada neste mundo pede senha para entrar ainda. Você é sempre o usuário player.

> [!DEFINE] Login
> O momento em que o sistema pergunta quem está usando o computador, antes de abrir uma sessão para essa pessoa.

## O que fazer primeiro

1. Digite help para ver os comandos que este computador tem ([](jsc:finding_help_overview)).
2. Digite apt update no Ubuntu e no Debian, ou dnf check-update no Fedora, para saber se um Mirror responde ([](jsc:mirror_and_packages)).
3. Se você quer janelas, coloque uma área de trabalho ([](jsc:install_a_desktop)).

## Se algo der errado

> [!PROBLEM] O sistema abre num prompt, sem área de trabalho.
> É assim mesmo que ele vem. Coloque uma com apt install gnome no Ubuntu ou no Debian, ou dnf install gnome no Fedora, e reinicie. O Cinnamon precisa de hardware Standard.

> [!PROBLEM] A linha "Found package mirror" não aparece no boot.
> O computador não está numa rede com um Mirror. Ligue ele a uma que tenha, com um cabo de dados ou por wi-fi ([](jsc:data_cables)).

> [!PROBLEM] O computador voltou para o instalador, ou para o sistema antigo.
> Ele não está ligando pelo disco novo. Tire a mídia de instalação, e confira a ordem de boot no Setup ([](jsc:setup_utility)).

> [!SEE] jsc:apt, jsc:dnf, jsc:mirror_and_packages
