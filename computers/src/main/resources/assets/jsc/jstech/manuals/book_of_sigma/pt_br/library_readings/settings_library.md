---
section: library_readings
order: 459
---
# Settings: as configurações do próprio programa

Com o Settings, um programa guarda as configurações dele e lê tudo de volta na próxima vez que rodar. Cada configuração é um nome e uma linha de texto. Elas ficam em um arquivo, no lugar em que o sistema de verdade guardaria, então dá para abrir esse arquivo com as ferramentas do próprio sistema. O Settings já vem na biblioteca, em System.Machine: escreva using System.Machine.\*; no topo do arquivo. Ele existe desde o Sigma# 3 ([](jsc:sigma_version_three)).

Table: Membros do Settings

| Membro | O que faz |
| --- | --- |
| `Settings.Get(name, fallback)` | Devolve a configuração com esse nome, ou o valor reserva quando o programa não tem nenhuma com ele. |
| `Settings.Set(name, value)` | Guarda a configuração, no lugar do valor antigo. Devolve false quando o disco recusa o arquivo. |
| `Settings.Remove(name)` | Apaga a configuração. Devolve false quando o programa não tinha nenhuma com esse nome. |
| `Settings.Names()` | Uma List com os nomes de todas as configurações que o programa guarda. |
| `Settings.Path` | O lugar em que elas ficam, escrito do jeito que o sistema escreve um caminho. |

Uma configuração é sempre texto. Para guardar um número, transforme ele em texto com "" + number, e na volta use o Convert.ToInt ([](jsc:numbers_and_time)).

O programa guarda tudo com o nome da classe em que ele começa, sem o namespace ({{table}}). Por isso, dê um nome só dela a essa classe: dois programas com uma classe chamada Main dividiriam as mesmas configurações.

Table: Onde cada sistema guarda

| Sistema | Onde |
| --- | --- |
| Frames | No registro, que é o arquivo C:\\Frames\\System32\\config\\SOFTWARE, em HKEY_LOCAL_MACHINE\\SOFTWARE e o nome do programa. |
| MC-DOS | Em um arquivo INI só dele, na raiz do C:. Um nome com mais de oito letras é cortado para cinco, mais um ~ e dois caracteres só dele. |
| MC-NET | Em um arquivo só dele, na raiz do C:, com o nome em minúsculas e terminado em .cfg. |
| Linux, os BSDs e UNIX | Em ~/.config, em uma pasta com o nome do programa e um arquivo chamado settings dentro. Já um programa que fica rodando como serviço usa o /etc, em um arquivo com o nome dele terminado em .conf. |
| Quince OS X e quinceOS | Em ~/Library/Preferences, em uma lista de propriedades com o nome do programa. |
| Os sistemas clássicos da Quince | Na pasta Preferences do System Folder. |

O nome de uma configuração só leva letras, dígitos, pontos, hifens e sublinhados, até 64 deles. O valor é uma linha só, de até 1024 caracteres. E o arquivo ocupa espaço no disco como qualquer outro.

> [!DEFINE] Registro
> O arquivo único em que o Frames guarda as configurações de todos os programas, cada um na sua própria chave.

Estas linhas contam quantas vezes o programa já rodou nesta máquina:

```sgs Settings.sgs
int runs = Convert.ToInt(Settings.Get("runs", "0")) + 1;
Settings.Set("runs", "" + runs);
Console.PrintLine("Run " + runs + ", kept in " + Settings.Path);
```

## Se algo der errado

> [!PROBLEM] O programa para e diz que o que você passou não é um nome de configuração.
> Use só letras, dígitos, pontos, hifens e sublinhados, até 64 deles.

> [!PROBLEM] O programa para e diz que uma configuração guarda uma linha de até 1024 caracteres.
> Tire as quebras de linha do valor, e não passe dos 1024 caracteres.

> [!PROBLEM] Settings.Set devolve false.
> O disco do sistema está cheio, ou não aceita gravação. Libere um espaço nele.

> [!PROBLEM] As configurações sumiram.
> A classe em que o programa começa mudou de nome, ou ele está rodando em outra máquina ou em outro sistema. Cada um tem as suas.

> [!SEE] jsc:file_tree, jsc:computer_info
