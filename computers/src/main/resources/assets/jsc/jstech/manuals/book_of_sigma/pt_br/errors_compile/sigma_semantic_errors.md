---
section: errors_compile
order: 489
---
# Erros de semântica

Um erro de semântica é uma linha que está bem escrita, mas em que os nomes ou os tipos não combinam: um nome que nunca foi declarado, um texto onde precisava de um número, uma chamada com os valores errados. O compilador só confere isso depois que todos os arquivos passam sem erro de sintaxe, então esses códigos aparecem por último ([](jsc:sigma_compile_errors)).

Aqui estão todos eles. Não precisa ler a página inteira: procure o código do seu erro em uma das tabelas, ou use a busca do livro.

As palavras entre < e > ficam no lugar do que o compilador encontrou no seu arquivo: um nome, um tipo, um membro de um tipo, um número ou um token. Na sua mensagem aparecem as palavras de verdade.

> [!DEFINE] buraco
> Um lugar dentro de um texto onde entra um valor: as chaves de uma string interpolada, ou uma marca de um formato de printf, que o formato preenche com um valor.

A {{table}} mostra os códigos de nomes e declarações:

Table: Nomes e declarações

| Código | Mensagem | O que quer dizer e como corrigir |
| --- | --- | --- |
| `S2012` | '<nome>' nomeia um namespace; escreva 'using <nome>.\*;' para trazer tudo o que há nele, ou nomeie um dos seus tipos | Você escreveu um namespace onde precisava de um tipo. Escreva a linha using com o asterisco, ou diga um dos tipos do namespace. |
| `S3001` | '<nome>' não nomeia nada aqui | Esse nome não foi declarado no lugar em que você usou. Confira se está escrito certo, ou declare ele antes desta linha. |
| `S3002` | '<nome>' já está declarado aqui | Tem duas coisas com o mesmo nome no mesmo lugar. Mude o nome de uma delas. |
| `S3040` | '<nome>' está em <namespace>; adicione 'using <namespace>.\*;' ou 'using <namespace>.<nome>;' no topo do arquivo | O nome existe, mas em um namespace que este arquivo não trouxe. Copie a linha using da mensagem para o começo do arquivo. No Sigma puro, a mensagem é: '<nome>' está na biblioteca <biblioteca>; escreva 'use <biblioteca>;' no topo do arquivo. |
| `S3059` | '<nome>' já está atrás de '<nome>', então não pode também estar à frente dele | Dois tipos usam um ao outro como base, em círculo. Tire a base que fecha o círculo. |
| `S3060` | '<nome>' é <private ou protected> de '<tipo>', então não pode ser alcançado daqui | O membro é private, que é como fica um membro escrito sem nenhuma palavra de acesso, ou é protected, e só o tipo dele e os que herdam dele alcançam. Marque ele como public, ou use de dentro do tipo. |
| `S3031` | só uma classe ou uma interface pode ficar depois dos dois-pontos, e '<nome>' não é nenhuma delas | A base que você colocou depois dos dois-pontos não é uma classe nem uma interface. Coloque uma das duas ali. |
| `S3041` | uma struct pode implementar interfaces mas não pode estar sobre uma classe, e '<nome>' é uma classe | Uma struct não herda de uma classe, só implementa interfaces. Tire a classe dali, ou transforme o tipo em uma classe. |
| `S3015` | '<nome>' não tem uma classe base | O programa usa base em um tipo que não herda de nenhum outro. Dê uma classe base para o tipo, ou apague esse uso. |
| `S3057` | '<nome>' precisa do <linguagem> <versão>; este projeto é <linguagem> <versão> | O que você usou só existe em uma versão da linguagem mais nova que a do projeto. Aumente a versão do projeto, atualize o compilador, ou faça de outro jeito. |
| `S3028` | '<nome>' não nomeia um tipo | Esta mensagem não deve aparecer para você: um tipo que ninguém declarou dá S3001. Se aparecer, escreva o nome de um tipo ali. |

Quando um valor de um tipo é usado onde precisava de outro, o código é um destes:

Table: Tipos e conversões

| Código | Mensagem | O que quer dizer e como corrigir |
| --- | --- | --- |
| `S3003` | não é possível converter '<tipo>' para '<tipo>' | O valor é de um tipo e o lugar pede outro, e não tem como converter sozinho sem risco. Use um valor do tipo certo, ou converta ele com um cast ou uma chamada do Convert. |
| `S3019` | '<nome>' recebe <quantidade> argumentos de tipo | Um tipo genérico recebeu a quantidade errada de tipos entre < e >. Coloque a quantidade que a mensagem diz: List recebe um, Map recebe dois. |
| `S3039` | o número de um enum precisa ser escrito como um número | O número de um enum foi escrito como uma conta, como 1 + 1. Escreva o resultado direto. |
| `S3009` | uma condição é um bool, não '<tipo>' | Um if ou um loop testa algo que não é verdadeiro nem falso. Escreva um teste, como count > 0 no lugar de count. |
| `S3022` | só um objeto pode ser descartado, não '<tipo>' | O dispose só serve para objetos, e não para um valor simples, como um int. |
| `S3042` | só um objeto pode ser bloqueado, não '<tipo>' | O lock só serve para objetos. Use um objeto nele. |
| `S3023` | o foreach percorre um array ou uma lista, não '<tipo>' | O foreach precisa de um array ou de uma list. Para um Map, percorra a list que o Keys() dele devolve. |

Quando um operador, uma chamada ou um membro não combina com os valores que você usou, aparece um destes:

Table: Operadores, chamadas e membros

| Código | Mensagem | O que quer dizer e como corrigir |
| --- | --- | --- |
| `S3007` | '<operador>' não pode ser aplicado a '<tipo>' e '<tipo>' | Esse operador não funciona com esses dois valores juntos. Use valores de um tipo que ele aceita. |
| `S3008` | '<operador>' não pode ser aplicado a '<tipo>' | O operador não aceita esse tipo. Use um valor de um tipo que ele aceita. |
| `S3024` | '<tipo>' não pode ser indexado por '<tipo>' | O que está entre os colchetes não serve para esse tipo, ou o tipo nem aceita colchetes. Um array e uma list pedem um número inteiro; um Map pede uma das chaves dele. |
| `S3025` | '<nome>' não é algo que possa ser chamado | Você chamou um nome que não é método nem delegate. Confira se está escrito certo, ou chame um método. |
| `S3026` | '<tipo>' não pode ser criado com new | O new não cria esse tipo de coisa, como um int, um enum ou uma interface. Crie um objeto de uma classe. |
| `S3050` | '<tipo>' é abstract, então não pode ser criado com new | Um tipo abstract não tem objetos dele mesmo. Crie um objeto de um tipo que herda dele. |
| `S3005` | nenhuma versão de '<nome>' aceita esses argumentos | Os valores não servem para nenhuma versão do método: a quantidade, a ordem ou os tipos estão errados. Passe os que uma das versões aceita. |
| `S3006` | a chamada a '<nome>' se encaixa em mais de uma versão dele | Os valores servem igualmente para mais de uma versão. Passe um valor de um tipo que só sirva para uma, com um cast, se precisar. |
| `S3004` | '<tipo>' não tem um membro chamado '<nome>' | Esse tipo não tem esse membro. Confira se está escrito certo, com as maiúsculas também, ou use um que ele tenha. |
| `S3020` | '<membro>' pertence ao tipo, não a um de seus objetos | Antes do ponto, escreva o nome do tipo, e não o de um objeto dele. |
| `S3021` | '<membro>' pertence a um objeto, não ao tipo | Você usou o nome do tipo para chegar em algo que é de cada objeto. Use um objeto do tipo. |
| `S3014` | '<nome>' não está disponível em um membro estático | Um membro static não tem objeto, então esse valor não existe ali. Tire o static, ou crie um objeto e use ele. |
| `S3033` | '<nome>' é um método: chame-o, ou passe-o onde um delegate de seu formato for esperado | Um método foi usado como valor, sem os parênteses. Chame ele, ou passe para algo que espera um delegate. |
| `S3027` | esta lambda não tem o formato que '<formato>' espera | Os valores da lambda não batem com os do delegate que vai receber ela. Deixe a lambda com os mesmos valores do delegate. |

Um break, um continue ou um return fora do lugar, ou dois cases com o mesmo rótulo em um switch, dão estes códigos:

Table: Loops, switches e returns

| Código | Mensagem | O que quer dizer e como corrigir |
| --- | --- | --- |
| `S3029` | este switch já tem esse rótulo | Dois cases do switch têm o mesmo rótulo. Deixe só um. |
| `S3010` | 'break' só significa algo dentro de um loop ou de um switch | O break está fora de qualquer loop ou switch. Coloque dentro de um, ou apague. |
| `S3011` | 'continue' só significa algo dentro de um loop | O continue está fora de qualquer loop. Coloque dentro de um, ou apague. |
| `S3012` | um método que devolve '<tipo>' precisa retornar um valor | O método pode terminar sem devolver nada. Devolva um valor desse tipo em todos os caminhos, inclusive depois do último if. |
| `S3013` | um método que não devolve nada não pode retornar um valor | O método é void e devolve um valor. Tire o valor do return, ou troque o void pelo tipo que ele devolve. |

Um argumento com out quando o método só lê ele, ou sem out quando o método preenche ele, dá um destes códigos, e o uso errado de ref e de eventos também:

Table: Out, ref e eventos

| Código | Mensagem | O que quer dizer e como corrigir |
| --- | --- | --- |
| `S3034` | '<nome>' é preenchido pelo método, então o argumento é escrito com out | É o método que coloca o valor nesse argumento. Escreva out antes dele. |
| `S3035` | '<nome>' é lido pelo método, então o argumento não pode ser escrito com out | O método só lê esse argumento. Tire o out. |
| `S3036` | um argumento out é exatamente '<tipo>', sem conversão no meio do caminho | A variável do out tem que ser exatamente do tipo que o método preenche. Declare ela com esse tipo. |
| `S3037` | '<nome>' é preenchido por este método, então precisa receber um valor antes de toda saída | O método pode terminar por um caminho em que o out ficou vazio. Dê um valor a ele antes de cada return. |
| `S3038` | '<nome>' não é um lugar onde um método possa escrever | O método só consegue escrever em uma variável ou em um campo, e isso não é nenhum dos dois, ou é readonly. Passe uma variável sua. |
| `S3030` | um evento só pode ser disparado dentro do tipo que o declara | O evento foi disparado de fora do tipo dele. Dispare de dentro, em um método que você chama de fora. |
| `S3032` | o tipo de um evento precisa ser um delegate, e '<tipo>' não é um | Um evento precisa de um delegate, como Action. |
| `S3058` | 'ref' só se escreve no strcat, que junta ao texto que '<nome>' guarda; um método preenche com out | O ref só serve para juntar texto com o strcat. Em um método que preenche um valor, use out. |

Escrever em um valor readonly depois do construtor, substituir um método sem override, ou usar override sem nada para substituir, dá estes códigos:

Table: Override, abstract e modificadores

| Código | Mensagem | O que quer dizer e como corrigir |
| --- | --- | --- |
| `S3016` | '<nome>' é readonly, então só pode ser escrito onde é declarado ou em um construtor | Um valor readonly foi mudado depois que o objeto já existia. Leve isso para o construtor, ou tire o readonly. |
| `S3043` | '<método>' já existe em '<tipo>', então escreva-o com override para substituí-lo | O método substitui um da classe base. Escreva override antes dele. |
| `S3044` | '<método>' em '<tipo>' não é virtual, então nada pode substituí-lo; marque-o como virtual lá | O método da base não aceita ser substituído. Marque ele como virtual no tipo dele. |
| `S3045` | '<método>' é escrito com override mas nada acima de '<tipo>' o tem | O override está em um método que nenhuma base tem. Tire o override, ou confira o nome e os tipos que ele recebe. |
| `S3046` | '<método>' não tem corpo, então '<tipo>' precisa ser declarado abstract | Se um método não tem corpo, o tipo dele precisa ser abstract. |
| `S3047` | '<método>' é abstract, então é escrito com um ponto e vírgula e sem corpo | Um método abstract termina em ponto e vírgula. Tire o corpo dele. |
| `S3048` | '<método>' não tem corpo, então é escrito com abstract | O método termina em ponto e vírgula onde devia ter um corpo. Escreva o corpo, ou coloque abstract antes dele. |
| `S3049` | '<tipo>' não é abstract, então precisa dar um corpo a '<método>' | Um tipo que não é abstract precisa escrever todos os métodos abstract que herdou. Escreva o método, com override. |
| `S3018` | '<tipo>' diz que é um '<interface>' mas não tem '<membro>' | O tipo diz que implementa a interface, mas falta um membro dela. Escreva o que falta. |
| `S3051` | '<nome>' não pode ser escrito com <modificador> | Esse modificador não serve para esse membro, como um virtual dentro de uma struct. Tire ele. |

Um programa sem ponto de partida, ou um arquivo em Sigma que usa algo que só o Sigma# tem, dá estes códigos:

Table: O ponto de partida, e o que é do Sigma#

| Código | Mensagem | O que quer dizer e como corrigir |
| --- | --- | --- |
| `S3017` | um programa precisa de exatamente um ponto de partida, seja uma classe que implementa IScript ou uma classe com um Main estático, e este tem <quantidade> | O programa não tem por onde começar, ou tem mais de um lugar. Deixe só uma classe que implementa IScript ou que tem um static Main. |
| `S3052` | Sigma não tem <recurso>; <alternativa> | Um arquivo em Sigma usa um recurso, ou uma parte da biblioteca, que só o Sigma# tem. Escreva o arquivo em Sigma#, ou use a alternativa que a mensagem sugere. |

Um arquivo que só tem classes para os outros usarem não começa em lugar nenhum, então ele dá S3017 se for compilado sozinho. Compile ele junto com o arquivo que tem o Main: o sgsc aceita vários arquivos no mesmo comando.

Um arquivo em Sigma com um array sem tamanho, com uma palavra do Sigma#, ou com uma biblioteca que não existe, dá estes códigos:

Table: As funções e as structs do Sigma

| Código | Mensagem | O que quer dizer e como corrigir |
| --- | --- | --- |
| `S3201` | '<nome>' é um array sem tamanho: escreva-o entre os colchetes, ou dê a ele um valor que o diga | O array foi declarado com os colchetes vazios, e nada diz o tamanho dele. Escreva o tamanho, como em int values[16];. |
| `S3202` | '<palavra>' é Σ#, não Σ: <alternativa> | O arquivo é Sigma e usa uma palavra do Sigma#, como class, string ou new. Use o que a mensagem sugere. |
| `S3203` | isto é o Σ antigo, escrito com classes: renomeie o arquivo para .sgs e compile-o com o sgsc, como Σ# | O arquivo foi escrito no Sigma de antes, que hoje é o Sigma#. Mude o final do nome para .sgs e compile com o sgsc. |
| `S3204` | não há biblioteca chamada '<nome>': use standard, kernel, create, ae2, refined ou cc | A linha use pede uma biblioteca que não existe. Use um dos nomes que a mensagem lista. |
| `S3205` | esperava uma função, uma variável, uma struct, um enum, um typedef ou use, mas encontrou <token> | Tem algo solto no arquivo que não é nenhuma dessas coisas. Coloque as instruções dentro de uma função. |
| `S3206` | '<nome>' tem um array, então vive na memória: declare um array dela, ou peça uma ao calloc | Uma struct que tem um array dentro foi usada sozinha, como um valor. Declare um array dela, nem que seja de uma só, ou peça memória para ela com o calloc. |
| `S3207` | <arquivo> é um arquivo Σ; o Σ# é compilado só de Σ#: compile-o com o scc | Tem um arquivo .sg no meio dos arquivos de um programa em Sigma#. Tire ele dali e compile com o scc. |
| `S3208` | o bus_items preenche um array de uma struct com um array de char chamado name e um int ou um long chamado amount | Falta um desses campos na struct que você passou para o bus_items. Coloque os dois. |
| `S3209` | '<nome>' é um array dentro da sua struct: dê valores aos seus elementos, ou copie texto para ele com strcpy | Um array recebeu um valor com =. Copie o texto para ele com o strcpy, ou preencha um elemento de cada vez. |
| `S3210` | um programa começa em um main, ou em on_init e on_tick em um arquivo, e este tem <quantidade> | O programa em Sigma não tem main, ou tem mais de um. Deixe um main só, ou escreva o on_init e o on_tick em um arquivo. |
| `S3211` | esta tupla guarda tuplas dentro de tuplas, e escrito por extenso o tipo dela passa de <quantidade> letras: escreva uma struct | Um arquivo em Sigma# colocou tuplas demais dentro de tuplas. Faça uma struct para os valores, com um nome para cada um. |

Um formato de printf que o compilador não consegue ler, ou com buracos que não batem com os valores da chamada, dá estes códigos. O nome no começo da mensagem é o da chamada: printf, sprintf, fprintf, scanf ou fscanf.

Table: Formatos de printf

| Código | Mensagem | O que quer dizer e como corrigir |
| --- | --- | --- |
| `S3053` | o formato do <chamada> precisa ser escrito por extenso onde é usado, entre aspas, para que seus buracos possam ser lidos | O formato está guardado em uma variável. Escreva ele como texto, entre aspas, na própria chamada. |
| `S3054` | <chamada>: <problema> | O formato está errado, e a segunda parte da mensagem diz por quê, como uma letra que não é um buraco, ou um scanf com mais de um. |
| `S3055` | <chamada>: o formato tem <quantidade> e a chamada dá <quantidade> | O formato tem uma quantidade de buracos diferente da quantidade de valores. Passe um valor para cada buraco. |
| `S3056` | <chamada>: '%<letra>' espera <espécie>, e isto é <tipo> | Cada buraco aceita um tipo de valor, e o que você passou é de outro. Passe um valor que o buraco aceite, ou troque a letra dele. |

Um sistema ou uma área de trabalho seus que se declaram do jeito errado dão estes códigos:

Table: O seu sistema e a sua área de trabalho

| Código | Mensagem | O que quer dizer e como corrigir |
| --- | --- | --- |
| `S3061` | '<nome>' é escrito com =>, então o valor dele tem de ser um que o compilador conhece: um escrito por extenso, ou um que a biblioteca nomeia | Uma propriedade escrita com => usa um valor calculado enquanto o programa roda. Escreva o valor direto, como "Lantern OS" ou 48, ou use um da biblioteca, como Era.Legacy. |
| `S3062` | '<tipo>' diz o que é com '<propriedade>', escrito com => e um valor que o compilador conhece, e não tem nenhum | O sistema ou a área de trabalho deixou de fora uma das propriedades que precisa declarar. Escreva a que a mensagem diz, com =>. |
| `S3063` | '<valor>' não é um de <opções> | O sistema ou a área de trabalho declara uma palavra que o mod não conhece, como um escalonador ou o lugar de um painel. Use uma das que a mensagem lista. |
| `S3064` | um programa tem no máximo um sistema e um desktop, e este tem <quantidade> <espécie> | Na mesma compilação, duas classes implementam ISystem, ou duas implementam IDesktop. Deixe uma de cada, e compile a outra em uma pasta só dela. |
| `S3065` | '<nome>' escolhe para um kernel próprio do sistema: comece-o com Kernel.Own(), pois Kernel.Of toma um dos kernels do mod como ele é | Uma escolha como Scheduler foi feita depois de Kernel.Of. Para escolher essas coisas, comece o kernel com Kernel.Own(); senão, deixe só o Kernel.Of. |

O que chegou na versão 3 da linguagem, como const, goto, exceções e ponteiros, tem os próprios códigos ([](jsc:sigma_version_three)):

Table: A versão 3 da linguagem

| Código | Mensagem | O que quer dizer e como corrigir |
| --- | --- | --- |
| `S3066` | '<nome>' é uma const, então o valor dela nunca muda | Alguma linha tenta mudar uma const. Use uma variável para um valor que muda. |
| `S3067` | '<nome>' é uma const, então o valor dela é um conhecido ao compilar: um número, um bool, um char, uma string, o valor de um enum ou null, ou um calculado a partir deles | O valor chama um método ou lê uma variável. Monte ele só com valores escritos direto, outras consts e operadores. |
| `S3068` | o valor da const '<nome>' é calculado a partir dela mesma | Duas consts dependem uma da outra. Dê a uma delas um valor próprio. |
| `S3069` | '<nome>' é uma const, então recebe o seu valor onde é declarada | Escreva o valor depois de um =, na mesma linha da const. |
| `S3070` | uma const não pode ser um '<tipo>' a não ser que seja null: uma const guarda um número, um bool, um char, uma string ou o valor de um enum | Para qualquer outra coisa, use um campo static readonly. |
| `S3071` | o rótulo '<nome>' está escrito duas vezes neste método | Dê um nome diferente para cada rótulo do método. |
| `S3072` | não há rótulo '<nome>' neste método | Um goto, um comefrom ou um abstainfrom fala de um rótulo que o método não tem. Confira se está escrito certo. |
| `S3073` | '<nome>' está dentro de um bloco em que isto não pode entrar: um salto pode sair de um bloco, nunca entrar num | Leve o rótulo para fora do bloco. |
| `S3074` | o switch em que isto está não tem <braço> | Um goto case ou goto default fala de um braço que o switch não tem. Escreva esse braço. |
| `S3075` | 'goto <braço>' salta dentro do switch em que está, e não há nenhum | Use goto case e goto default só dentro de um switch. |
| `S3076` | o rótulo '<nome>' já tem um comefrom, e só aceita um | Deixe só um comefrom para cada rótulo. |
| `S3077` | um comefrom fica num bloco que contém o seu rótulo, e '<nome>' não está neste | Leve o comefrom para o bloco do rótulo, ou para um que fique em volta dele. |
| `S3078` | só uma variável local, um campo ou um campo estático podem ser ignorados ou lembrados | Depois de ignore e remember, escreva uma variável ou um campo. |
| `S3079` | '<nome>' é sealed, então nada pode se apoiar nele nem substituí-lo | Tire o sealed da classe ou do método, ou herde de outro. |
| `S3080` | '<nome>' não substitui nada, então não há nada para o sealed impedir: sealed vai com override | Use sealed só em um método com override. |
| `S3081` | '<nome>' está numa classe estática, então também tem de ser estático | Escreva static no membro. |
| `S3082` | '<nome>' é uma classe estática, então nunca é criada com new | Chame os membros dela pelo nome da classe. |
| `S3083` | uma classe estática não se apoia em nada, então '<nome>' não pode ficar depois dos seus dois-pontos | Tire a classe base da classe static. |
| `S3084` | params vai no último parâmetro, e '<nome>' não é o último | Passe o parâmetro com params para o fim. |
| `S3085` | um parâmetro params é um array que o método lê, e '<nome>' não é | Escreva o parâmetro como um array, como em params int[] values. |
| `S3086` | nameof recebe um nome: uma variável local, um membro ou um tipo, escrito como é lido | Passe um nome para o nameof, e não um valor calculado. |
| `S3087` | '<nome>' é uma função local, então nada pode ser escrito nela | Use outro nome para a variável. |
| `S3088` | uma tupla tem de dois a oito lugares, e esta tem <quantidade> | Deixe de dois a oito valores, ou faça uma struct. |
| `S3089` | o lugar de uma tupla guarda um valor, e '<tipo>' não é nenhum: dê um valor ao lugar, ou escreva o tipo da tupla | Dentro da tupla tem uma chamada que não devolve nada, ou um null sozinho. |
| `S3090` | '<tipo>' não é uma tupla de <quantidade> lugares, então não pode ser desmontada neles | Desmonte a tupla em tantos lugares quantos ela tem. |
| `S3091` | 'this' vai no primeiro parâmetro de um método de extensão, um comum, e '<nome>' não é isso | Escreva this só no primeiro parâmetro, e que ele não tenha out. |
| `S3092` | um método de extensão é um método estático de uma classe estática no topo de um namespace, e '<nome>' não é | Leve o método para uma classe assim, e escreva static nele. |
| `S3093` | '<sinal>' não é um operador que um tipo pode declarar: um operador é public e static, e recebe tantos valores comuns quantos lados o seu sinal tem; ++ e -- devolvem o tipo que recebem | Escreva public static, e tantos valores quantos o sinal pede. |
| `S3094` | um operador de '<tipo>' recebe um '<tipo>' como um dos seus valores | Dê ao operador um parâmetro do próprio tipo. |
| `S3095` | '<tipo>' declara o operador <sinal>, então também declara <sinal>, recebendo os mesmos valores | Declare também a comparação que faz par com ela, como != junto de ==. |
| `S3096` | um indexador é de um objeto, e recebe um valor entre os seus colchetes: '<tipo>' não | Deixe o indexador com um parâmetro, e sem static. |
| `S3097` | um catch recebe uma exceção, e '<tipo>' não é uma: é Exception ou uma classe que se apoia nela | Capture Exception, ou uma classe que herda dela. |
| `S3098` | um catch antes deste já recebe todo '<tipo>', então este nunca é alcançado | Coloque primeiro o catch do tipo mais específico. |
| `S3099` | nada sai de um finally a não ser o seu próprio fim: nenhum return, break, continue ou salto para fora dele | Tire o return, break, continue ou salto de dentro do finally. |
| `S3100` | só uma exceção pode ser lançada, e '<tipo>' não é uma | Lance um objeto de Exception, ou de uma classe que herda dela. |
| `S3101` | 'throw;' relança a exceção que um catch recebeu, então fica num catch e não num finally dentro dele | Use throw sozinho só dentro de um catch. Em outro lugar, lance uma exceção nova. |
| `S3102` | um ponteiro só é guardado em código unsafe: escreva o método como unsafe, ou ponha isto num bloco unsafe | Escreva unsafe no método, ou coloque as linhas em um bloco unsafe. |
| `S3103` | '<tipo>\*' não é um ponteiro que a linguagem tem: um ponteiro aponta para int, long, byte, void ou um struct de valores | Aponte para um dos tipos que a mensagem lista. Um char também serve, embora ela não diga. |
| `S3104` | & recebe uma variável local, um parâmetro, ou um lugar que um ponteiro alcança, e isto não é nenhum deles | Pegue o endereço de uma variável, ou de algo que um ponteiro alcança, e não do campo de um objeto nem de um valor. |
| `S3105` | o endereço de '<nome>' não pode ser tomado: um lambda ou uma função local o guarda, e ele vive onde eles vivem | Copie o valor para outra variável, e pegue o endereço dela. |
| `S3106` | '<nome>' vive na memória crua quando o seu endereço é tomado, onde ignore e remember não o alcançam | Não use ignore em uma variável de que você pegou o endereço. |
| `S3107` | sizeof recebe um tipo que fica na memória crua, e '<tipo>' não fica | Use sizeof com um número, um bool, um char, um ponteiro ou uma struct de valores. |

## Se algo der errado

> [!PROBLEM] Aparece que '<nome>' não nomeia nada aqui.
> O nome está escrito errado, ou só é declarado depois desta linha. Maiúsculas contam: Total e total são dois nomes diferentes. Confira como está escrito, ou declare ele antes.

> [!PROBLEM] Aparece que '<nome>' está em System.IO, ou em outro namespace.
> A biblioteca existe, só não foi trazida para este arquivo. Copie a linha using da mensagem para o começo dele.

> [!PROBLEM] Aparece que não é possível converter '<tipo>' para '<tipo>'.
> Escreva o valor no tipo que a mensagem pede, ou mude o tipo do lugar para onde ele vai.

> [!PROBLEM] Aparece que nenhuma versão de '<nome>' aceita esses argumentos.
> Passe os valores que o método recebe, na ordem em que ele recebe.

> [!PROBLEM] Aparece que um programa precisa de exatamente um ponto de partida.
> Deixe só uma classe que implementa IScript ou que tem um static Main. Um Main sem static não conta.

> [!SEE] jsc:sigma_compile_errors
