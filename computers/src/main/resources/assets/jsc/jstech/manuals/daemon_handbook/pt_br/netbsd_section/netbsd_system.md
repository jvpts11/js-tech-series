---
section: netbsd_section
order: 390
---
# O pkgsrc, o swap e a área de trabalho do NetBSD

O NetBSD roda num x86, num 68k, num PowerPC, num SPARC ou num ARM. Os seus pacotes vêm compilados do espelho da rede, ou você os compila a partir do pkgsrc, a árvore das suas receitas em /usr/pkgsrc: o cvs checkout pkgsrc baixa a árvore, e o make install na pasta de um pacote o compila.

```command
id: jsc:command/netbsd/cvs
```

O swapctl -l lista cada área de swap que a máquina tem, com quanto dela está em uso, e o swapctl -s dá a você o total delas.

```command
id: jsc:command/netbsd/swapctl
```

> [!DEFINE] CTWM
> O gerenciador de janelas que o X do NetBSD inicia: as suas áreas de trabalho, o seu gerenciador de ícones, e os próprios clientes do X, xterm, xedit, xcalc e xman.

O firewall do NetBSD é o IPFilter: ipf -f carrega as regras de um arquivo, como /etc/ipf.conf, e ipfstat -io mostra as regras em vigor, o que pode entrar e o que pode sair ([](jsc:firewalls)).

```command
id: jsc:command/netbsd/ipf
```

```command
id: jsc:command/netbsd/ipfstat
```
