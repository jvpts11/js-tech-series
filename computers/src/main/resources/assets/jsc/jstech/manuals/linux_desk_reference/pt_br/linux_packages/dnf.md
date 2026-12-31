---
section: linux_packages
order: 292
---
# dnf, verbo por verbo

O dnf é o gerenciador de pacotes do Fedora, o comando que instala, remove e atualiza programas pelo nome. Ele funciona igual ao apt: digite dnf, um verbo e o nome do programa, e ele busca no Mirror da rede ([](jsc:mirror_and_packages)). No Ubuntu e no Debian ele não existe, e o shell responde "comando não encontrado: dnf".

Os verbos são os mesmos do apt, com uma diferença: no dnf, update já instala as atualizações, em vez de só ler as listas. O upgrade faz a mesma coisa, então use a palavra que preferir.

Table: Os verbos do dnf

| Comando | O que faz |
| --- | --- |
| `dnf install <pacote>` | Instala o programa a partir do Mirror. |
| `dnf remove <pacote>` | Remove o programa. purge e erase fazem o mesmo. |
| `dnf search [termo]` | Lista os pacotes que têm o termo. |
| `dnf list` | Lista os pacotes instalados. |
| `dnf update` | Atualiza os pacotes instalados. |
| `dnf upgrade` | Atualiza os pacotes instalados, como o dnf update. full-upgrade e dist-upgrade fazem o mesmo. |
| `dnf check-update` | Lista os pacotes que têm versão nova no Mirror, com a versão nova. Não instala nada. |

```command
id: jsc:command/linux/dnf
```

Para instalar um programa, digite dnf search e uma palavra do nome dele, ache o nome do comando na primeira coluna, e digite dnf install com esse nome. O programa está pronto quando a última linha diz Concluído!

Uma instalação no Fedora escreve estas linhas, nesta ordem ({{table}}).

```table
{"caption": "O que o dnf escreve numa instalação", "heads": ["Linha", "O que significa"], "rows": [[{"literal": "Última verificação de expiração dos metadados: há <tempo>."}, {"words": "Quando as listas de pacotes foram lidas pela última vez."}], [{"literal": "Dependências resolvidas."}, {"words": "Ele viu quais outros pacotes o programa precisa."}], [{"literal": "Instalando:  <pacote>  x86_64  <versão>  mirror  <MB> MB"}, {"words": "O programa, a versão e o tamanho."}], [{"literal": "Baixando Pacotes:"}, {"words": "O download do Mirror começa, com uma linha que mostra a velocidade e quanto já veio."}], [{"literal": "Executando transação"}, {"words": "O programa está sendo gravado no computador."}], [{"literal": "Instalado:"}, {"words": "O nome do programa vem em seguida."}], [{"literal": "Concluído!"}, {"words": "A instalação acabou."}]]}
```

```text
{"text": "Ao remover, no lugar das linhas de instalação aparece \"Removendo:  <pacote>\". As recusas dizem o mesmo que as do apt ([](jsc:apt)), e começam com \"Erro: \"."}
```

## Se algo der errado

> [!PROBLEM] bash: dnf: comando não encontrado
> Esse sistema não é o Fedora. O Ubuntu, o Debian, o Linux Mint e o ChromoOS usam o apt, então digite apt no lugar ([](jsc:apt)).

> [!PROBLEM] Erro: não foi possível resolver mirror:// - conecte este computador a uma rede com um Mirror
> O computador não está numa rede com um Mirror ligado. Veja como resolver em [](jsc:mirror_and_packages).

> [!PROBLEM] Erro: não foi possível localizar o pacote <nome>
> O nome está errado, ou o Mirror ainda não tem esse programa. Procure com dnf search. Se não aparecer, leve para o Mirror o disco em que ele vem.

> [!PROBLEM] <nome> já é a versão mais recente
> Você não precisa fazer nada. O dnf update atualiza tudo que está instalado.

> [!SEE] jsc:apt, jsc:mirror_and_packages
