---
section: wrk_harborer_parts
order: 757
---
# A caixa

Uma máquina virtual é um computador inteiro que você leva junto só para um programa se sentir em casa. Um dia alguém olhou para aquilo e perguntou se o programa não podia vir sozinho, de chinelo.

Isso é um contêiner, e quem roda eles é o Harborer. Você precisa de um Linux da era Transition em diante. Instale o programa `harborer`, pelo Mirror ou pelo disco dele ([](jsc:programs)), e digite:

```text
harborer run -d --name shop -p 8080:80 -m 1g webshop:2.1
harborer ps
```

Leia a primeira linha por partes, porque você vai digitar ela até se aposentar:

Table: As partes de um harborer run

| Parte | O que ela diz |
| --- | --- |
| `-d` | Rode por trás e me devolva o prompt. |
| `--name shop` | O nome dele é shop. Sem isso, ele escolhe um sozinho. |
| `-p 8080:80` | A porta 80 dele é a 8080 desta máquina. Primeiro a de fora, depois a de dentro, e todo mundo erra isso uma vez. |
| `-m 1g` | Ele pode usar 1 GB, e nem um byte a mais. |
| `webshop:2.1` | O que rodar, e em qual versão. |

Deu certo se a resposta começa com "shop iniciado", e o `harborer ps` mostra ele. Se você prefere botões, o Harborer Desktop mostra a mesma coisa em uma janela.

> [!DEFINE] Imagem
> É de onde sai um contêiner: o programa, empacotado e com etiqueta, esperando no registro da rede.

> [!PROBLEM] O prompt não conhece a palavra harborer.
> Ele não está instalado nesta máquina, ou esta máquina não roda Linux. Na sua funciona, com certeza.

> [!PROBLEM] A resposta diz que a porta já está atribuída.
> Outro contêiner está com ela. Troque o número antes dos dois-pontos: `-p 8081:80`.

> [!SEE] jsc:containers_and_helmsman, jsc:programs
