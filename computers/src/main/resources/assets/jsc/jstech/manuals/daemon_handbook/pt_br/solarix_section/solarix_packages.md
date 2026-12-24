---
section: solarix_section
order: 373
---
# Pacotes no Solarix

No Solarix você instala programas pelo nome, como nos outros sistemas, a partir do Mirror da rede. Só que o Mirror precisa ter os pacotes do Solarix: envie o disco do Solarix para ele, no repositório solarix ([](jsc:mirror)). As ferramentas mudam conforme a edição ({{table}}).

Table: As ferramentas de cada edição

| Para | Até o Solarix 10 | Do Prophet Solarix 11 em diante |
| --- | --- | --- |
| instalar um programa | `pkgadd -d <pacote>` | `pkg install <pacote>` |
| remover | `pkgrm <pacote>` | `pkg uninstall <pacote>` |
| ver o que está instalado | `pkginfo` | `pkg list` |
| procurar um | `pkginfo -l <termo>` | `pkg search <termo>` |
| atualizar tudo | nada | `pkg update` |

As primeiras trabalham com pacotes SVR4, o formato que os Unix usam desde o System V. O pkg das edições novas é o do Image Packaging System.

> [!DEFINE] Pacote SVR4
> Um programa empacotado como no UNIX System V Release 4, que o pkgadd instala.

```command
id: jsc:command/solarix/pkgadd
```

```command
id: jsc:command/solarix/pkgrm
```

```command
id: jsc:command/solarix/pkginfo
```

Os programas são os mesmos dos outros Unix, mais alguns da própria Sun: o StellarOffice Writer, um editor de texto com páginas, e o Sun Ray Server Software ([](jsc:sun_ray)), os dois do Solarix 8 em diante.

## Vendo o que os programas fazem com o DTrace

O DTrace existe do Solarix 10 em diante, e conta o que os seus programas fazem enquanto rodam: as chamadas ao sistema, o disco e a rede. A página dele está junto com as outras ferramentas de processos ([](jsc:process_tools)). O Chime, no menu da área de trabalho, mostra a mesma coisa numa janela.

```command
id: jsc:command/solarix/dtrace
```

## Se algo der errado

> [!PROBLEM] não foi possível resolver mirror://
> O computador não está numa rede com um Mirror ligado. Coloque ele em uma, ou instale o programa pelo disco dele ([](jsc:programs)).

> [!PROBLEM] não foi possível localizar o pacote
> O nome está errado, ou o Mirror ainda não tem ele. Envie o disco em que o programa vem.

> [!PROBLEM] comando não encontrado: pkgadd
> Esse é o Prophet Solarix 11 ou mais novo. Use pkg install.

> [!SEE] jsc:solarix_editions, jsc:mirror, jsc:programs
