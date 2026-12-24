---
section: wrk_fleet_parts
order: 761
---
# Entregando o leme

Uma máquina com dez contêineres é um passatempo. Cinco máquinas com cinquenta já é emprego, e quem trabalha nele é o Helmsman. Você para de dizer "rode isto aqui" e passa a dizer "quero três destes". Onde eles vão ficar, e o que acontece quando uma máquina morre, não estraga mais a sua noite.

> [!DEFINE] Deployment
> O que você pediu: uma imagem, e quantas cópias dela devem existir.

> [!DEFINE] Pod
> Uma dessas cópias, na máquina que o Helmsman escolheu.

> [!DEFINE] Plano de controle
> A máquina em que você digitou helmsman init. Ela guarda a lista do que você pediu, e cobra.

1. Instale o `helmsman` em uma máquina com Linux, da era Transition em diante. Só essa precisa dele.
2. Digite `helmsman init` nela. Agora ela é o plano de controle, e também a primeira da própria tripulação.
3. Digite `helmsman join vault`, com o hostname de cada outra máquina que você quer, até 16 máquinas no total.
4. Peça alguma coisa:

```text
helmsman create deployment shop --image=webshop:2.1 --replicas=3
helmsman get pods -o wide
```

Cada pod aparece como Running, com a máquina em que está. Agora faça o que todo mundo faz na primeira vez: desligue uma dessas máquinas. Os pods dela vão para a próxima que responder. Ligue ela de novo, e eles voltam para casa.

Com `helmsman scale deployment shop --replicas=5` você muda de ideia, o `top nodes` mostra quem está trabalhando e quem está só olhando, e o `delete deployment shop` acaba com tudo. O Helmsman Dashboard tem isso em uma janela, com cada mudança que ele fez enquanto você dormia.

> [!WARNING] O plano de controle é uma máquina só. Se ela cair, não tem ninguém no leme, então não use o servidor que você adora reiniciar.

> [!PROBLEM] O helmsman diz que a conexão foi recusada.
> Você está em uma máquina que não é o plano de controle. Rode helmsman init nesta, ou vá para aquela em que você rodou.

> [!PROBLEM] Os pods ficam esperando e não rodam.
> Nenhuma máquina da tripulação responde. Veja o helmsman get nodes, e depois veja a energia.

> [!SEE] jsc:containers_and_helmsman, jsc:courier_and_beacon
