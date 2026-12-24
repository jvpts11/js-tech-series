---
section: psg_chain_machines
order: 3
icon: jsc:memory_chip_vintage
---
# Silício e chips

Um chip é uma fatia de silício, o wafer, com o circuito impresso nela camada por camada, depois cortada e encapsulada. Primeiro você faz o silício, depois grava as máscaras que levam o desenho do circuito e, por fim, imprime o chip.

## O silício

1. O Forno de Indução faz silício metalúrgico com areia e coque.
2. O Reator Siemens transforma ele em barras de polissilício, com cloreto de hidrogênio e hidrogênio.
3. O Puxador de Cristais junta 4 barras e um dopante, que é pó de fósforo ou de boro, e puxa uma boule.
4. A Serra de Wafers fatia a boule em 8 wafers.

> [!DEFINE] Boule
> Um cristal único de silício, em forma de barra comprida e redonda, da mesma grossura dos wafers que saem dela.

## As máscaras

Cada chip é impresso através da máscara dele, que leva o desenho do circuito. A Polidora Óptica faz uma placa de máscara com quartzo cultivado, e a Câmara de Deposição cobre ela de cromo: pronto, é uma Máscara Virgem. Coloque ela no slot de máscara da Estação de Litografia Vintage, abra a aba Máscaras, escolha o chip e aperte Gravar. A estação grava a máscara por fotorredução, a partir dos desenhos que ela já tem guardados. Na era Vintage, você não precisa de computador para isso.

## O chip

1. A Estação de Litografia Vintage imprime cada camada no wafer através da máscara, com fotorresiste. O tubo de arco da lâmpada de mercúrio dela sai da Linha de Telas, e leva quartzo, tungstênio e mercúrio.
2. O Gravador a Plasma grava o wafer, com ácido fluorídrico.
3. O Implantador de Íons dopa o wafer, com pó de fósforo ou de boro.
4. A Câmara de Deposição coloca o alumínio.
5. A Linha de Encapsulamento corta o wafer pronto em pastilhas e encapsula cada uma em cerâmica.

A Linha de Encapsulamento também separa os chips de cada wafer, como uma fábrica de verdade: os comuns de um lado, e os das classes A a F cada um na sua caixa. Cada peça pede uma classe do chip dela e não aceita outra, e os chips comuns vão para as placas ([](jsc:chip_factory_machines)).

```multiblock
id: jsc:chain/lithography_vintage
caption: A Estação de Litografia Vintage, montada
height: 160
```

## Se algo der errado

> [!PROBLEM] A bancada não aceita o meu chip.
> Ele é de uma classe diferente da que a peça pede. A receita diz a classe, e o chip também, quando você passa o mouse nele: use os da classe certa.

> [!PROBLEM] O wafer entra e não acontece nada.
> Falta um líquido, um pó ou energia. O Implantador de Íons gasta 8.000 W, mais do que qualquer outra máquina da era Vintage ([](jsc:psg_power)).

> [!SEE] jsc:silicon_machines, jsc:lithography_stations, jsc:chip_factory_machines
