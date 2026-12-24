---
section: library_toolkit
order: 464
---
# Path, Directory e como vigiar um arquivo

Com estes tipos, o seu programa se vira sozinho nos discos: separa as partes de um caminho, cria e lista pastas, vê o tamanho de um arquivo e quando ele mudou, e é avisado quando ele muda de novo. Path e Directory ficam em System.IO, junto com o File: escreva using System.IO.\*; no topo do arquivo. Tudo isso existe desde o Sigma# 3 ([](jsc:sigma_version_three)).

A {{table}} mostra os membros do Path. Eles só mexem no texto do caminho, então o arquivo ou a pasta nem precisa existir.

Table: Os membros do Path

| Membro | O que devolve |
| --- | --- |
| `Path.Combine(folder, name)` | O nome dentro da pasta, com o mesmo separador que a pasta usa. |
| `Path.FileName(path)` | O nome que está no fim do caminho. |
| `Path.Extension(path)` | A extensão do nome, com o ponto, como .log, ou um texto vazio. |
| `Path.Folder(path)` | A pasta em que o caminho está. |

Para as pastas e para as informações de um arquivo, use estes membros:

Table: Os membros do Directory e do File

| Membro | O que faz |
| --- | --- |
| `Directory.Exists(path)` | True quando a pasta existe. |
| `Directory.Make(path)` | Cria a pasta. Devolve false quando não consegue. |
| `Directory.Delete(path)` | Apaga a pasta, se ela estiver vazia. Devolve false quando não consegue. |
| `Directory.Files(path)` | Uma List com os nomes dos arquivos dela. |
| `Directory.Folders(path)` | Uma List com os nomes das pastas dentro dela. |
| `File.Size(path)` | O tamanho do arquivo em bytes, ou -1 quando ele não existe. |
| `File.Changed(path)` | O tick do mundo em que o arquivo mudou pela última vez, para comparar com Time.Tick, ou -1 quando ele não existe. |
| `File.Watch(path, handler)` | Chama a função handler com um FileEvent cada vez que o arquivo muda, aparece ou some. Devolve um Subscription: para parar, use dispose nele ([](jsc:sigma_dispose)). |
| `FileEvent.Path, FileEvent.Changed, FileEvent.Previous` | O caminho vigiado, o tick da mudança de agora e o da anterior. É -1 para um arquivo que não existe. |

Size, Changed e Watch só leem arquivos nas unidades desta máquina. Vigiar um arquivo não custa nada, porque é a máquina que olha uma vez por tick, como faz quando você vigia um item da rede. Um programa vigia no máximo 64 coisas ao mesmo tempo, somando arquivos e itens.

Este programa lê a lista de novo toda vez que você salva o arquivo. Ele é um script justamente para ficar rodando e receber o aviso:

```sgs Reload.sgs
using System.*;
using System.IO.*;

namespace Watching;

class Reload : IScript {
    string list = "";

    public void OnInit() {
        File.Watch("list.txt", Changed);
        list = File.Exists("list.txt") ? File.Read("list.txt") : "";
    }

    void Changed(FileEvent e) {
        list = e.Changed < 0 ? "" : File.Read(e.Path);
        Console.PrintLine("Read " + Path.FileName(e.Path) + " again");
    }

    public void OnTick() { }
    public void OnDestroy() { }
}
```

> [!DEFINE] Separador
> O caractere entre as pastas de um caminho: a barra invertida no Frames e no MC-DOS, a barra comum nos sistemas Unix.

## Se algo der errado

> [!PROBLEM] File.Size devolve -1 para um arquivo na pasta compartilhada de outro computador.
> Size, Changed e Watch só leem as unidades desta máquina. Copie o arquivo para cá primeiro.

> [!PROBLEM] Directory.Delete devolve false.
> Apague antes o que tem dentro da pasta, arquivos e outras pastas. A pasta em que o seu prompt está também não pode ser apagada.

> [!PROBLEM] A função do File.Watch nunca é chamada.
> O programa já acabou: um com Main some quando o Main retorna. Vigie o arquivo em um script, que fica rodando ([](jsc:sigma_entry_points)).

> [!SEE] jsc:files_and_file_handles, jsc:file_tree, jsc:network_watches
