---
section: openbsd_basics
order: 400
---
# O OpenBSD neste computador

O OpenBSD é um sistema tipo UNIX feito pela Blowfish Project, e é seguro por padrão: inicia no terminal só com o que precisa ligado, e todo o resto espera você ligar. A sua marca é o Puffy, o baiacu.

> [!DEFINE] Seguro por padrão
> Um sistema que sobe com o mínimo rodando, para que nada rode sem você pedir.

O OpenBSD precisa de hardware Legacy ou mais novo. Ocupa 1.024 MB de disco, menos quando você deixa sets de fora no instalador, e 12 MB de memória enquanto roda.

```table
{"caption": "O OpenBSD num relance", "rows": [[{"words": "Era mínima de hardware"}, {"words": "Legacy"}], [{"words": "Espaço em disco do sistema instalado"}, {"amount": 1024, "unit": "MB"}], [{"words": "Memória enquanto roda"}, {"amount": 12, "unit": "MB"}], [{"words": "Versão"}, {"words": "OpenBSD 7.5"}], [{"words": "Kernel"}, {"words": "GENERIC#79"}], [{"words": "Shell"}, {"words": "ksh"}], [{"words": "Gerenciador de pacotes"}, {"words": "pkg_add"}], [{"words": "Console"}, {"words": "ttyC0"}]]}
```

## Como este livro segue

Os capítulos seguem o que você faz com uma máquina OpenBSD nova, em ordem: você encontra o seu CD, o instala, o vê subir pela primeira vez, liga o que ele deve rodar, acrescenta programas e patches, e aprende as ferramentas que cuidam dele. O último capítulo é para o dia em que o seu kernel para.

> [!SEE] jsc:the_systems, jsc:openbsd_getting_it, jsc:openbsd_installer
