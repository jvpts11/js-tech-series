---
section: solarix_section
order: 371
---
# Zonas e domínios lógicos

A partir do Solarix 10, você divide um servidor em zonas: ambientes com nome e serviços próprios no mesmo sistema ([](jsc:virtual_machines)). O zonecfg cria uma zona e define as suas cotas de CPU e o seu teto de memória; o zoneadm a instala, a inicia e a para, e lista as zonas com list -cv.

```command
id: jsc:command/solarix/zonecfg
```

```command
id: jsc:command/solarix/zoneadm
```

Uma zona em execução é um computador próprio na rede, com o seu próprio endereço: os programas e serviços que você inicia nela respondem ali, um site, uma porta ou ssh, como os de uma máquina. zlogin e o nome da zona dão a você um shell dentro dela, os seus arquivos os da própria zona sob o seu zonepath, até você digitar exit.

```command
id: jsc:command/solarix/zlogin
```

Num servidor SPARC T, o firmware divide a máquina em domínios lógicos, cada um um sistema inteiro: o ldm adiciona um domínio, dá-lhe threads e memória, o inicia e o para.

```command
id: jsc:command/solarix/ldm
```
