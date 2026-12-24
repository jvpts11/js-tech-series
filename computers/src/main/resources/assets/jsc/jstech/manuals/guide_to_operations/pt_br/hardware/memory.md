---
section: hardware
order: 20
icon: jsc:ram_simm_4
covers_family: jsc:memory
---
# Memória

A memória, ou RAM, é onde o computador deixa tudo o que está usando naquele momento: o sistema, os programas abertos, o arquivo que você está editando. Ela é muito rápida, mas esquece tudo quando o computador desliga, e é por isso que também existe o disco.

Todo computador precisa de pelo menos um pente de memória para ligar, e os pentes que você coloca se somam. Com mais memória, ele aguenta mais programas abertos ao mesmo tempo. Quando ela acaba, o sistema empresta espaço do disco aos programas, se ele tiver um swap, mas aí fica tudo mais lento ([](jsc:swap)). Para ver quanta memória está em uso, abra o Gerenciador de Tarefas e vá em Desempenho ([](jsc:system_monitor_and_task_manager)).

É na memória também que ficam os itens que o computador está movendo. O jogo chama isso de buffer de RAM, e a conta é um item para cada 4 MB do pente.

> [!DEFINE] Geração de memória
> O padrão que um pente de memória segue, como SIMM, DDR3 ou DDR4.

## Qual pente serve

Uma placa-mãe só aceita algumas gerações de memória, e a dica dela diz quais ([](jsc:motherboards)). A era também tem que bater: existe DDR3 de três eras diferentes, então olhe a era na dica do pente antes de comprar ou montar um. Se você segurar um pente errado em cima do slot, a janela avisa: "A placa-mãe não aceita memória desta geração e era".

As gerações são SIMM, EDO e SDRAM na Vintage; SDRAM, DDR e DDR2 na Legacy; depois DDR2, DDR3, DDR4 e DDR5 nas eras seguintes, e DDR5 e DDR6 na Exa. Os pentes DDR6-PIM, da Exa, ainda fazem contas dentro da própria memória, e as consultas da rede podem aproveitar isso ([](jsc:near_data)).

Dois formatos não entram em nenhuma placa-mãe de mesa, e a dica deles avisa. O SO-DIMM é o dos notebooks, um pente curto das mesmas gerações, do EDO ao DDR5 ([](jsc:notebooks)). E o E3.S, da Exa, é uma unidade de memória para o CXL Memory Pool de um rack ([](jsc:cxl)).

Você monta um pente na Bancada de Eletrônica da era dele ([](jsc:electronics_workbench)). O nome dos pentes de mesa sempre começa com Stratix Layer, como em Stratix Layer SIMM-4, e a {{table}} traz o resto de cada nome.

```table
{"caption": "Os pentes de memória", "heads": ["Pente", "Era e geração", "Buffer de RAM", "Consumo"], "rows": [[{"words": "SIMM-4"}, {"words": "Vintage, SIMM"}, {"words": "1 item"}, {"amount": 1, "unit": "W"}], [{"words": "SIMM-16"}, {"words": "Vintage, SIMM"}, {"words": "4 itens"}, {"amount": 2, "unit": "W"}], [{"words": "EDO-16"}, {"words": "Vintage, EDO"}, {"words": "4 itens"}, {"amount": 2, "unit": "W"}], [{"words": "EDO-32"}, {"words": "Vintage, EDO"}, {"words": "8 itens"}, {"amount": 3, "unit": "W"}], [{"words": "EDO-64"}, {"words": "Vintage, EDO"}, {"words": "16 itens"}, {"amount": 4, "unit": "W"}], [{"words": "SDRAM-32"}, {"words": "Vintage, SDRAM"}, {"words": "8 itens"}, {"amount": 3, "unit": "W"}], [{"words": "SDRAM-64"}, {"words": "Vintage, SDRAM"}, {"words": "16 itens"}, {"amount": 4, "unit": "W"}], [{"words": "SDRAM-128"}, {"words": "Legacy, SDRAM"}, {"words": "32 itens"}, {"amount": 5, "unit": "W"}], [{"words": "SDRAM-256"}, {"words": "Legacy, SDRAM"}, {"words": "64 itens"}, {"amount": 6, "unit": "W"}], [{"words": "DDR-256"}, {"words": "Legacy, DDR"}, {"words": "64 itens"}, {"amount": 7, "unit": "W"}], [{"words": "DDR-512"}, {"words": "Legacy, DDR"}, {"words": "128 itens"}, {"amount": 10, "unit": "W"}], [{"words": "DDR-1024"}, {"words": "Legacy, DDR"}, {"words": "256 itens"}, {"amount": 12, "unit": "W"}], [{"words": "DDR2-512"}, {"words": "Legacy, DDR2"}, {"words": "128 itens"}, {"amount": 9, "unit": "W"}], [{"words": "DDR2-1024"}, {"words": "Transition, DDR2"}, {"words": "256 itens"}, {"amount": 10, "unit": "W"}], [{"words": "DDR2-2048"}, {"words": "Transition, DDR2"}, {"words": "512 itens"}, {"amount": 12, "unit": "W"}], [{"words": "DDR2-4096 RDIMM"}, {"words": "Transition, DDR2"}, {"words": "1.024 itens"}, {"amount": 15, "unit": "W"}], [{"words": "DDR3-1024"}, {"words": "Transition, DDR3"}, {"words": "256 itens"}, {"amount": 8, "unit": "W"}], [{"words": "DDR3-2048"}, {"words": "Transition, DDR3"}, {"words": "512 itens"}, {"amount": 10, "unit": "W"}], [{"words": "DDR3-4096"}, {"words": "Transition, DDR3"}, {"words": "1.024 itens"}, {"amount": 12, "unit": "W"}], [{"words": "DDR3-8192"}, {"words": "Standard, DDR3"}, {"words": "2.048 itens"}, {"amount": 15, "unit": "W"}], [{"words": "DDR3L-4096"}, {"words": "Standard, DDR3"}, {"words": "1.024 itens"}, {"amount": 10, "unit": "W"}], [{"words": "DDR3-16384 RDIMM"}, {"words": "Standard, DDR3"}, {"words": "4.096 itens"}, {"amount": 18, "unit": "W"}], [{"words": "DDR4-32768 RDIMM"}, {"words": "Standard, DDR4"}, {"words": "8.192 itens"}, {"amount": 16, "unit": "W"}], [{"words": "DDR4-8192"}, {"words": "Advanced, DDR4"}, {"words": "2.048 itens"}, {"amount": 12, "unit": "W"}], [{"words": "DDR4-16384"}, {"words": "Advanced, DDR4"}, {"words": "4.096 itens"}, {"amount": 13, "unit": "W"}], [{"words": "DDR4-32768"}, {"words": "Advanced, DDR4"}, {"words": "8.192 itens"}, {"amount": 15, "unit": "W"}], [{"words": "DDR4-65536 RDIMM"}, {"words": "Advanced, DDR4"}, {"words": "16.384 itens"}, {"amount": 18, "unit": "W"}], [{"words": "DDR3-32768 RDIMM"}, {"words": "Advanced, DDR3"}, {"words": "8.192 itens"}, {"amount": 20, "unit": "W"}], [{"words": "DDR5-16384"}, {"words": "Advanced, DDR5"}, {"words": "4.096 itens"}, {"amount": 12, "unit": "W"}], [{"words": "DDR5-32768"}, {"words": "Advanced, DDR5"}, {"words": "8.192 itens"}, {"amount": 14, "unit": "W"}], [{"words": "DDR5-65536 RDIMM"}, {"words": "Advanced, DDR5"}, {"words": "16.384 itens"}, {"amount": 18, "unit": "W"}], [{"words": "DDR5-131072 RDIMM"}, {"words": "Advanced, DDR5"}, {"words": "32.768 itens"}, {"amount": 22, "unit": "W"}], [{"words": "DDR5-49152"}, {"words": "Exa, DDR5"}, {"words": "12.288 itens"}, {"amount": 14, "unit": "W"}], [{"words": "DDR5-98304"}, {"words": "Exa, DDR5"}, {"words": "24.576 itens"}, {"amount": 16, "unit": "W"}], [{"words": "DDR5-262144 RDIMM"}, {"words": "Exa, DDR5"}, {"words": "65.536 itens"}, {"amount": 24, "unit": "W"}], [{"words": "DDR5-MR12800 MRDIMM"}, {"words": "Exa, DDR5"}, {"words": "32.768 itens"}, {"amount": 28, "unit": "W"}], [{"words": "DDR5-524288 RDIMM"}, {"words": "Exa, DDR5"}, {"words": "131.072 itens"}, {"amount": 30, "unit": "W"}], [{"words": "DDR6-65536"}, {"words": "Exa, DDR6"}, {"words": "16.384 itens"}, {"amount": 14, "unit": "W"}], [{"words": "DDR6-131072"}, {"words": "Exa, DDR6"}, {"words": "32.768 itens"}, {"amount": 18, "unit": "W"}], [{"words": "DDR6-262144 RDIMM"}, {"words": "Exa, DDR6"}, {"words": "65.536 itens"}, {"amount": 26, "unit": "W"}], [{"words": "DDR6-524288 RDIMM"}, {"words": "Exa, DDR6"}, {"words": "131.072 itens"}, {"amount": 32, "unit": "W"}], [{"words": "DDR6-1048576 RDIMM"}, {"words": "Exa, DDR6"}, {"words": "262.144 itens"}, {"amount": 40, "unit": "W"}], [{"words": "DDR6-2097152 RDIMM"}, {"words": "Exa, DDR6"}, {"words": "524.288 itens"}, {"amount": 48, "unit": "W"}], [{"words": "DDR6-PIM 131072"}, {"words": "Exa, DDR6"}, {"words": "32.768 itens"}, {"amount": 30, "unit": "W"}], [{"words": "DDR6-PIM 524288"}, {"words": "Exa, DDR6"}, {"words": "131.072 itens"}, {"amount": 44, "unit": "W"}]]}
```

Num Mainframe, o buffer de RAM tem mais um trabalho: é nele que os itens esperam para entrar ou sair da rede. Por isso, se ele for pequeno, segura até os processadores mais rápidos ([Mainframes](jsc:mainframes)).

## Se algo der errado

> [!PROBLEM] O pente não entra.
> Ele é de uma geração que a placa-mãe não aceita, ou de outra era. Use um que esteja na lista dela, da mesma era.

> [!PROBLEM] A montagem diz que a geração de RAM não é aceita pela placa-mãe.
> Use um pente de uma geração que esteja na dica da placa-mãe.

> [!PROBLEM] A montagem diz que não há RAM.
> Coloque um pente que a placa-mãe aceite. Só os chips Q da Quince funcionam sem nenhum, porque trazem memória dentro deles.

> [!PROBLEM] Um programa não abre, ou programas fecham sozinhos, por falta de memória.
> Coloque mais um pente, se a placa-mãe ainda tiver slot, ou troque por um maior. Outra saída é dar um swap ao sistema ([](jsc:swap)).

> [!SEE] jsc:processors, jsc:motherboards, jsc:mainframes, jsc:swap
