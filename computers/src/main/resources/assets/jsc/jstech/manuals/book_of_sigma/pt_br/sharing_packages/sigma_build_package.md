---
section: sharing_packages
order: 494
---
# Montando um pacote

Montar é juntar o manifesto e os arquivos dele em um arquivo de pacote só, que é o que você publica. Nada é compilado nessa hora: o programa que o manifesto cita já precisa existir, feito pelo compilador ([](jsc:sigma_compile)) ou pela compilação de um projeto. O sgpack build só lê os seus arquivos e junta tudo.

Um pacote pronto é um arquivo de texto com o nome do pacote, como mypkg-1.0.0.cpk. Ele começa com a linha ".pkg 1", depois vêm as linhas do manifesto, e então cada arquivo, em um bloco que começa com três traços e o nome dele. Como é tudo texto, dá para ler o pacote de outra pessoa linha por linha antes de instalar.

Se um arquivo seu tem uma linha que começa com três traços ou com uma barra invertida, ela ganha uma marca, para ninguém confundir com o começo de outro arquivo. Na hora de instalar a marca sai, e o seu arquivo volta exatamente como era.

## Montando

1. Vá para a pasta em que está o package.cpk ([](jsc:sigma_package_manifest)) e confira se todos os arquivos que ele cita estão lá.
2. Digite sgpack build e aperte [[Enter]].
3. Leia a linha que aparece.

Se deu certo, aparece uma linha como compilado mypkg-1.0.0.cpk (2 arquivos, 512 bytes): o nome do arquivo, quantos arquivos tem dentro e o tamanho do texto, em caracteres. Ele fica na mesma pasta, ao lado do manifesto, então já dá para publicar ([](jsc:sigma_publish_mirror)).

Mudou alguma coisa no programa? Compile de novo, aumente o número na linha version e monte o pacote outra vez, porque ele guarda uma cópia dos arquivos de quando foi montado.

## Os nomes dos arquivos em um pacote

O nome de cada arquivo precisa ficar dentro da pasta do próprio pacote: nomes simples separados por barras, sem . ou .. no meio, sem barra invertida e sem dois-pontos. Qualquer outro nome o jogo recusa.

## Se algo der errado

> [!PROBLEM] Aparece nenhum package.cpk aqui; execute 'sgpack init' primeiro.
> Rode o sgpack init nesta pasta, ou vá para a pasta em que está o seu manifesto.

> [!PROBLEM] Aparece sgpack: e o nome de um arquivo, e que ele está indicado no manifesto, mas não está aqui.
> Copie esse arquivo para a pasta, ou tire a linha file dele do package.cpk.

> [!PROBLEM] Aparece package.cpk: files: e um nome, e depois "não é um nome de arquivo que um pacote possa levar; ele precisa ficar dentro da própria pasta do pacote".
> Dê um nome simples ao arquivo, como tools/run.asm, e mude a linha file dele também.

> [!PROBLEM] O programa instalado continua sendo o antigo.
> O pacote foi montado antes de você compilar. Compile primeiro, depois monte o pacote, e então publique.

> [!SEE] jsc:sigma_publish_mirror, jsc:sigma_sharing_errors
