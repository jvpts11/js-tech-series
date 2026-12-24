---
section: sharing_packages
order: 496
---
# Tirando um pacote do Mirror

Se você não quer mais que um pacote seja instalado, tire ele do Mirror: depois disso, nenhum computador consegue baixar. Quem já instalou continua com ele. O comando é sgpack unpublish e o nome do pacote, e não o do arquivo.

1. Digite sgpack unpublish mypkg e aperte [[Enter]].
2. Leia a resposta: removido mypkg do Mirror.

Para lançar uma correção, você não precisa disso. Publique o pacote de novo com o mesmo nome, e a versão nova entra no lugar da antiga ([](jsc:sigma_publish_mirror)).

Qualquer jogador da rede consegue tirar qualquer pacote do Mirror, em qualquer computador com o Sigma Runtime. O comando não pergunta quem publicou, então nada impede que um jogador tire o pacote de outro. Por isso, fale com os outros antes de tirar um que eles usam. E guarde o seu arquivo .cpk: com ele, você publica de novo com um comando só.

## Se algo der errado

> [!PROBLEM] Aparece uso: sgpack unpublish <nome>.
> Digite o nome do pacote depois de unpublish.

> [!PROBLEM] Aparece que o Mirror não está servindo o nome que você digitou.
> Esse nome não está no Mirror. Confira se escreveu certo. Digite só o nome do pacote, sem a versão e sem o .cpk.

> [!PROBLEM] Aparece não foi possível resolver mirror://.
> Nenhum Mirror atende esta rede. Entre em uma rede que tenha um ([](jsc:mirror)).

> [!SEE] jsc:sigma_publish_mirror
