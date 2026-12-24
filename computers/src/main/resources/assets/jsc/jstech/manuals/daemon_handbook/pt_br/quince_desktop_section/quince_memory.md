---
section: quince_desktop_section
order: 358
---
# A memória nos sistemas da Quince

## Os sistemas clássicos: um bloco para cada programa

No Quince System e no Quince OS 9, cada programa que você abre ganha um bloco de memória só dele, e fica com ele enquanto roda. No Quince System o bloco tem um tamanho só. No Quince OS 9 são dois, o tamanho preferido e o mínimo: se tiver memória livre para o preferido, o programa abre com ele. Se não tiver, ele abre com o que sobrar, desde que passe do mínimo. Abaixo do mínimo, ele nem abre.

> [!DEFINE] Tamanho Preferido
> O bloco com que um programa abre quando tem essa memória livre.

> [!DEFINE] Tamanho Mínimo
> O menor bloco com que um programa abre no Quince OS 9.

Para mudar os tamanhos, deixe a janela do programa na frente e escolha Obter Informações no menu Arquivo. Ao lado deles aparece o tamanho sugerido, o que o fabricante recomenda. Em Sobre Este Computador, no menu da fruta, cada programa aberto aparece como uma barra, com a parte em uso mais escura.

> [!DEFINE] Obter Informações
> A janela que mostra o que é um arquivo ou programa, e num sistema clássico define a memória de um programa.

## Quince OS X e quinceOS: Forçar Encerrar

Os sistemas mais novos dividem a memória como os outros sistemas. Quando ela acaba, eles não fecham nada por conta própria: todos os programas pausam, e a janela Forçar Encerrar Aplicativos pergunta quais você quer fechar. Escolha um ou mais e aperte Forçar Encerrar. Assim que tem espaço, os programas continuam de onde pararam.

> [!DEFINE] Forçar Encerrar Aplicativos
> A janela que pergunta quais programas fechar quando a memória acaba.

## Se algo der errado

> [!PROBLEM] Um sistema clássico diz que não tem memória para abrir um programa.
> Feche outro programa para liberar o bloco dele, ou diminua o tamanho mínimo do programa em Obter Informações.

> [!PROBLEM] Todos os programas do Quince OS X pararam.
> A memória acabou. Escolha o que fechar em Forçar Encerrar Aplicativos.

> [!SEE] jsc:quince_systems, jsc:quince_crashes
