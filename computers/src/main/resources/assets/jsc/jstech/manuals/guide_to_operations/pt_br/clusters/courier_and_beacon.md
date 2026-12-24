---
section: clusters
order: 69
icon: jsc:server_rack
---
# Courier, Beacon e Serviceward

São três ferramentas para cuidar de muitas máquinas. O Courier deixa todas configuradas do mesmo jeito a partir de um arquivo só, o Beacon fica de olho nelas, e o Serviceward mantém um serviço rodando quando um servidor cai. O Courier e o Beacon rodam no Linux, da Transition em diante, e o Serviceward no PK-UX, da Legacy em diante. Instale cada um como qualquer programa ([](jsc:programs)).

## Courier

O Courier roda um playbook, que você escreve, nas máquinas de um inventário, em todas de uma vez. Só a máquina de onde você roda precisa ter o Courier.

Primeiro, escreva os dois arquivos nessa máquina, em qualquer editor de texto. O inventário lista as máquinas da rede em grupos, pelo hostname de cada uma ([](jsc:addresses)):

```
[web]
web-1
web-2
```

O playbook diz, play por play, para qual grupo ele é e o que fazer lá. `hosts: all` quer dizer todas as máquinas do inventário:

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

Depois, digite `courier-play site.yml -i machines`, com os nomes que você deu aos dois arquivos. O Courier colhe as informações de cada máquina e só faz cada tarefa onde ela ainda é necessária ({{table}}). Por isso você pode rodar de novo sem medo: uma máquina que já está do jeito certo fica como está.

Table: O que uma tarefa pode fazer

| Linha da tarefa | O que faz |
| --- | --- |
| `install:` | Instala o programa com esse nome na máquina que ainda não tem ele. O disco precisa estar numa unidade ligada a essa máquina. |
| `file:` com `content:` | Escreve um arquivo, se o conteúdo dele for diferente do que você deu. |
| `notify:` | Chama um handler, que a saída conta uma vez para cada máquina que uma tarefa mudou. |

No fim vem um resumo, com uma linha por máquina ({{table}}).

Table: Como uma máquina termina

| Resultado | O que significa |
| --- | --- |
| ok | A máquina já estava como o playbook pede. |
| changed | Uma tarefa mudou alguma coisa nela. |
| unreachable | Ela está desligada, recusa outros computadores com `config remote off` ([](jsc:remote_access)), ou tem um firewall que fecha a porta 22 ([](jsc:firewalls)). |
| failed | Uma tarefa não pôde ser feita nela, como uma instalação sem o disco. |

> [!DEFINE] Courier Tower
> A janela do Courier: o último job, com as máquinas e a saída dele, os últimos vinte jobs, e os modelos para rodar de novo.

## Beacon

O Beacon mostra a rede inteira num painel, e lê tudo de novo a cada quinze segundos enquanto a janela está aberta. Não tem nada para configurar: instale, abra, e todos os computadores e servidores da rede já estão lá.

Ele mostra as máquinas que respondem, os itens guardados, a energia que os computadores gastam, o processador das três máquinas mais ocupadas, o tráfego da rede, cada máquina como um quadradinho, o armazenamento usado e os alertas. Um alerta é uma máquina que parou, ou um computador quente demais, com 85 °C ou mais. Os servidores dos racks não entram na conta da energia nem na do calor, mas a tela do próprio rack mostra os dois ([](jsc:server_racks)).

## Serviceward

No PK-UX, o Serviceward mantém os serviços de um cluster rodando. Cada serviço de que ele cuida é um pacote, e o pacote roda no primeiro nó, na ordem do cluster, que responde e tem o serviço instalado. Se esse nó cai, o próximo assume.

1. Instale o mesmo serviço em dois ou mais servidores da rede ([](jsc:network_services)).
2. Numa máquina com PK-UX e o Serviceward, digite `cmapplyconf web pk-1 pk-2`: o nome do cluster e, depois, o hostname de cada nó, na ordem que você quer, até 16.
3. Digite `cmmakepkg backup_service` para adicionar um pacote. Escreva o nome completo do serviço, em inglês, com letras minúsculas e sublinhados.
4. Digite `cmviewcl`. Cada pacote aparece como up, running, com o nó onde está.

`cmdeleteconf` esquece o cluster. Os serviços continuam instalados.

> [!DEFINE] Serviceward Manager
> A janela do Serviceward: os nós e os pacotes do cluster, e onde cada pacote está rodando.

> [!DEFINE] OverView Network Node Manager
> O mapa da Pakard com os nós da rede, cada um com a cor de como ele está, e os alarmes ao lado.

## Se algo der errado

> [!PROBLEM] O courier-play diz que não foi possível ler um arquivo.
> Ele procura os dois arquivos a partir da pasta em que você está. Vá até a pasta deles, ou digite o caminho completo.

> [!PROBLEM] Uma tarefa de instalação termina em failed.
> A máquina não tem uma unidade com o disco desse programa, ou não tem o que ele pede. Coloque o disco numa unidade ligada a ela e rode o playbook de novo.

> [!PROBLEM] O cmviewcl mostra um pacote como down, halted.
> Nenhum nó que responde tem esse serviço. Confira o nome que você deu ao cmmakepkg, como `load_balancer`, e se o serviço está instalado nos nós.

> [!SEE] jsc:containers_and_helmsman, jsc:virtual_machines, jsc:network_services
