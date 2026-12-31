---
section: one_file
order: 300
---
# O configuration.nix, a máquina por escrito

No NixOS você não vai arrumando o computador aos poucos. Você escreve num arquivo como ele deve ser, e o sistema deixa ele assim. Se levar o mesmo arquivo para outro computador, ele fica igual.

> [!DEFINE] configuration.nix
> O arquivo que diz o que uma máquina NixOS é: o nome, os programas, os serviços e as portas abertas. Ele fica em /etc/nixos.

> [!DEFINE] hardware-configuration.nix
> O arquivo que fica do lado, escrito pelas ferramentas com o que elas acham no gabinete. Você não precisa mexer nele.

## Como mudar alguma coisa

1. Digite sudo nano /etc/nixos/configuration.nix e aperte [[Enter]].
2. Mude uma linha. Se apertar [[Tab]] no meio de um nome, o nano completa até onde tem certeza.
3. Aperte [[Ctrl+O]] e [[Enter]] para salvar, e [[Ctrl+X]] para sair.
4. Digite sudo nixos-rebuild switch e aperte [[Enter]].

O NixOS lê o arquivo, busca no Mirror os programas que faltam e deixa a máquina como está escrito. Se você tirou um programa do arquivo, ele sai da máquina, e se desligou um serviço, ele para.

Deu certo quando a última linha mostra o número da geração nova ([](jsc:nixos_generations)).

## Como é o arquivo

```session
{"look": "jsc:guide/terminal/bash", "title": "NixOS", "lines": [{"text": "{ config, pkgs, ... }:"}, {"text": "{"}, {"text": "  imports = [ ./hardware-configuration.nix ];"}, {"text": "  networking.hostName = \"oficina\";"}, {"text": "  networking.firewall.allowedTCPPorts = [ 80 ];"}, {"text": "  services.desktopManager.gnome.enable = true;"}, {"text": "  services.openssh.enable = true;"}, {"text": "  environment.systemPackages = with pkgs; [ vim knot ];"}, {"text": "}"}]}
```

Cada linha tem um nome, um sinal de igual, um valor e um ponto e vírgula. Listas vão entre colchetes, com espaços entre as coisas e sem vírgula. Palavras vão entre aspas, mas true, false e números não. Tudo que vem depois de um # é anotação sua, e o sistema pula.

A {{table}} mostra os nomes que você mais vai usar.

Table: O que o arquivo pode dizer

| Nome | O que ele define |
| --- | --- |
| `networking.hostName` | Como o computador se chama na rede. |
| `environment.systemPackages` | Os programas que ele tem, pelos nomes que o Mirror usa. |
| `services.desktopManager.gnome.enable` | A área de trabalho. Para usar outra, troque o gnome pelo nome dela. |
| `services.openssh.enable` | Se outros computadores podem entrar por ssh. A porta 22 abre sozinha. |
| `services.cron.enable` | Se as tarefas agendadas rodam. |
| `networking.firewall.allowedTCPPorts` | As portas abertas. As que você não puser na lista ficam fechadas. |
| `users.users.player.extraGroups` | Os grupos em que você está. Sem o "wheel", o sudo não aceita você. |

Qualquer serviço que a sua rede conhece liga do mesmo jeito: services, ponto, o nome dele, ponto e enable. Os motores de banco de dados aceitam também o ensureDatabases, uma lista dos bancos que devem existir. O NixOS cria os que faltam e nunca apaga nenhum.

Se você copiar o arquivo de um NixOS de verdade, ele pode ter coisas que não fazem nada aqui, como o fuso horário e o teclado. O sistema aceita, e avisa quais são.

## Testando antes de mudar

Table: Os jeitos de refazer a máquina

| Comando | O que faz |
| --- | --- |
| `nixos-rebuild switch` | Deixa a máquina como o arquivo diz, agora e sempre que ligar. |
| `nixos-rebuild test` | Muda agora, e esquece quando reiniciar. |
| `nixos-rebuild boot` | Não muda nada agora, só na próxima vez que ligar. |
| `nixos-rebuild build` | Só diz se dá para fazer. |
| `nixos-rebuild dry-activate` | Diz o que mudaria, sem mudar nada. |

Para usar um programa uma vez só, sem escrever no arquivo, digite nix-shell -p e o nome dele. Ele fica lá até você digitar exit.

```command
id: jsc:command/linux/nixos-rebuild
```

```command
id: jsc:command/linux/nix-shell
```

## Quando você troca uma peça, ou esquece um nome

O nixos-generate-config escreve de novo o hardware-configuration.nix com o que está no gabinete, e é isso que você faz depois de colocar uma peça nova. Ele não mexe no seu configuration.nix, e só escreve um quando não existe nenhum.

```command
id: jsc:command/linux/nixos-generate-config
```

O nixos-help abre esta página no terminal, para você procurar um nome ao lado do arquivo.

```command
id: jsc:command/linux/nixos-help
```

## Se algo der errado

> [!PROBLEM] A resposta diz que um nome não existe.
> Ela mostra a linha e o nome que você provavelmente queria. Nada mudou na máquina: corrija a linha e tente de novo.

> [!PROBLEM] A resposta diz que falta um ponto e vírgula.
> Quem está sem ele é a linha de cima da que aparece.

> [!PROBLEM] A resposta diz que um programa não está no Mirror.
> O Mirror da sua rede não tem ele. Tire da lista, ou ponha o programa no Mirror ([](jsc:mirror)).

> [!PROBLEM] O computador não tem configuration.nix.
> Digite sudo nixos-generate-config, que ele escreve um com o que o computador é hoje.

> [!SEE] jsc:nixos_generations, jsc:nixos_by_hand, jsc:nixos_and_cachyos
