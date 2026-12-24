---
section: wrk_iron_parts
order: 756
---
# Zonas, ou parede sem chão

O Solarix, da versão 10 em diante, tem um truque mais barato. Uma zona parece uma máquina, tanto por dentro quanto pela rede, com nome, endereço e arquivos próprios. Só que embaixo de todas elas tem um sistema só, trabalhando por vários e torcendo para ninguém reparar.

> [!DEFINE] Zona
> Um ambiente próprio em um servidor com Solarix, que divide o sistema do servidor e custa 128 MB.

1. `zonecfg -z shop create` cria a zona.
2. `zonecfg -z shop set capped-memory=2G` diz o máximo que os programas dela podem usar. Se você pular isso, a zona pode comer o servidor.
3. `zonecfg -z shop set cpu-shares=20` diz o quanto ela pode insistir quando todo mundo quer o processador. Uma zona com 20 cotas leva o dobro de uma com 10 cotas.
4. `zoneadm -z shop install`, e depois `zoneadm -z shop boot`.
5. `zlogin shop` coloca você lá dentro, até digitar exit.

Dá para fazer dezenas delas em um servidor só. Muita gente fez. Aí o servidor foi desligado por um minuto, e todo mundo descobriu junto o que morava nele.

> [!PROBLEM] O zlogin diz que só dá para entrar em zonas que estão rodando.
> A zona está instalada, mas dormindo. Ligue ela com o zoneadm.

> [!SEE] jsc:solarix_zones, jsc:virtual_machines
