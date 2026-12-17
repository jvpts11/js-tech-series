---
section: clusters
order: 69
icon: jsc:server_rack
---
# Courier, Beacon e Serviceward

## Courier

O Courier roda um playbook que você escreve sobre as máquinas de um inventário, em todas de uma vez. Os dois são arquivos na máquina que o roda. O inventário nomeia máquinas da rede em grupos:

```
[web]
web-1
web-2
```

O playbook diz, play a play, para que grupo é e o que fazer lá:

```
- name: web servers
  hosts: web
  tasks:
    - name: install the engine
      install: harborer
    - name: write the settings
      file: /etc/shop.conf
      content: port=80
      notify: restart the shop
  handlers:
    - name: restart the shop
```

`courier-play site.yml -i machines` recolhe os fatos de cada máquina e depois faz cada tarefa onde ela ainda é precisa: instala um programa que falta numa máquina, pelo próprio instalador dessa máquina, e escreve um arquivo cujas palavras diferem. Um handler roda uma vez em cada máquina que uma tarefa mudou. Cada máquina acaba ok, changed, unreachable (a sua máquina não respondeu) ou failed.

> [!DEFINE] Courier Tower
> A janela do Courier: o último job, as suas máquinas e a sua saída, os últimos vinte jobs, e um modelo rodado de novo.

## Beacon

O Beacon desenha a rede num painel, lendo-a a cada quinze segundos enquanto a janela está aberta: as máquinas que respondem, os itens guardados, a energia que as máquinas consomem, os processadores das três máquinas mais ocupadas, o tráfego da rede, cada máquina como um quadrado, o armazenamento usado e os alertas disparados, uma máquina que parou ou uma rodando quente.

## Serviceward

No PK-UX, o Serviceward mantém os pacotes de um cluster rodando. `cmapplyconf <cluster> <nó> <nó>` nomeia o cluster e os seus nós, `cmmakepkg <serviço>` adiciona um pacote, `cmviewcl` mostra como estão. Um pacote roda no primeiro nó, na ordem do cluster, que responde e tem o seu serviço instalado; quando esse nó cai, o próximo o assume.

> [!DEFINE] Serviceward Manager
> A janela do Serviceward: os nós e os pacotes do cluster, e onde cada pacote roda.

> [!DEFINE] OverView Network Node Manager
> O mapa da Pakard dos nós da rede, cada um colorido por como está, com os alarmes ao lado.

> [!SEE] jsc:containers_and_helmsman, jsc:virtual_machines
