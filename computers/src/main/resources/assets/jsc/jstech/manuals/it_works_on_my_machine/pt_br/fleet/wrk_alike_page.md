---
section: wrk_fleet_parts
order: 762
---
# Igual em todas as máquinas

Agora você tem um monte de máquinas, e configurou cada uma na mão. Então todas são um pouquinho diferentes, e em algum lugar existe uma que funciona. Parabéns, você trouxe de volta o título deste livro, só que em escala.

A solução é o Courier. Você escreve uma vez como uma máquina deve ser, e ele deixa todas assim. Este arquivo, `machines`, diz quais são:

```text
[web]
shop
forum
```

E este, `site.yml`, diz o que elas devem ter:

```text
- name: web servers
  hosts: web
  tasks:
    - name: the engine
      install: harborer
    - name: the settings
      file: /etc/shop.conf
      content: port=80
```

Digite `courier-play site.yml -i machines`. No fim sai uma linha para cada máquina: changed nas que ele precisou mexer, e ok nas que já estavam certas. Rode de novo e tudo diz ok, que é a coisa mais simpática que um computador consegue dizer.

O `install` instala um programa a partir de um disco em um drive ligado àquela máquina. Em uma máquina virtual é mais fácil instalar pelo nome, por ssh.

> [!NOTE] O Beacon desenha todos os computadores da rede em uma página só, e avisa quando um para. Ele não conserta nada. Só fica sabendo antes de você.

> [!PROBLEM] Uma máquina aparece como unreachable.
> Ela está desligada, recusa outros computadores, ou um firewall fecha a porta 22. Nas outras funciona, é claro.

> [!SEE] jsc:courier_and_beacon, jsc:remote_access, jsc:firewalls
