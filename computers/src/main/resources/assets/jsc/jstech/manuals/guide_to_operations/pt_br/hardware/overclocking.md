---
section: hardware
order: 27
icon: jsc:nitrogen_pot
covers: [jsc:nitrogen_pot, jsc:nitrogen_dewar]
---
# Overclock

Todo processador sai de fábrica com um clock que ele aguenta sem problema nenhum, e a maioria aguenta mais do que isso. Fazer overclock é colocar ele para rodar acima do que o fabricante definiu. O computador rende mais, em troca esquenta mais, e se você exagerar, ele trava.

> [!DEFINE] Overclock
> Rodar um processador com um clock mais alto do que aquele com que ele foi vendido.

Isso se faz no firmware de um computador que você mesmo montou. Aperte [[DEL]] enquanto ele liga e procure a página de ajuste, que muda de nome conforme a era da placa-mãe: Frequências, Frequência / Tensão, Ai Tweaker, OC Explorer ou Ajuste ([](jsc:setup_utility)). As máquinas prontas de uma marca, como as workstations da Sun e os computadores da Quince, não deixam mexer nisso. Você não precisa de nenhuma peça especial, só de um bom cooler: quanto mais calor o computador consegue tirar, mais longe você vai ([](jsc:cooling)).

```drawing jsc:firmware 97 O OC Explorer de uma placa Advanced.
{"look":"advanced","page":"tuning"}
```

Só duas coisas mudam ali:

- **O clock.** Mais clock faz mais trabalho e mais calor.
- **A tensão.** Com mais tensão, o processador aguenta um clock maior, só que o calor cresce bem mais rápido do que o clock. Vá aos poucos.

Nada vale enquanto você não salvar. Ao salvar, o computador reinicia já com os ajustes novos.

## O primeiro overclock

Para achar o limite do seu processador, você deve:

1. Subir o clock alguns passos e salvar.
2. Colocar o computador para trabalhar um pouco e olhar a temperatura.
3. Se ele não travar nem ficar lento por causa do calor, subir mais um pouco.
4. Quando travar, baixar o clock um passo, ou aumentar a tensão em 25 mV, se a temperatura ainda permitir.

## Quanto um processador aguenta

A {{table}} mostra quanto acima do clock de fábrica um processador aguenta a 60 °C, sem mexer na tensão.

Table: Quanto um processador aguenta acima do clock de fábrica

| Era do processador | Aguenta |
| --- | --- |
| Vintage | 20% |
| Legacy | 12% |
| Transition e Standard | 18% |
| Advanced | 8% |
| Exa | 5% |

Cada 100 mV a mais de tensão rendem outros 7,5%. Cada 10 °C a menos rendem mais 1,4%, e cada 10 °C a mais tiram o mesmo tanto. Já os processadores mais baratos, como o Celer, aguentam 15% além disso, porque são o mesmo chip dos caros, só que vendido mais lento.

Da Standard em diante, a Integra trava quase todos os processadores dela. Só ficam livres os que têm o número terminado em K ou X, e também o Pentix G3258; os travados passam no máximo 5% do original. A Velocion não trava nenhum.

E se você passar do limite? Passando pouco, o computador liga, mas o sistema trava mais cedo ou mais tarde. Passando muito, mais de 8%, ele nem liga: apaga, e a placa-mãe devolve o processador aos ajustes de fábrica.

> [!TIP]
> A placa-mãe também pode fazer isso por você. O botão Mais rápido, da Standard, o Game Boost, da Advanced, e o "Achar o melhor", da Exa, escolhem o clock mais alto que aguenta com uma folguinha. Depois é só salvar.

A placa-mãe da Advanced ainda guarda uma configuração para depois: "Salvar no Perfil 1" salva o que está na página, e a linha Perfil traz de volta.

## Nitrogênio líquido

Os últimos megahertz pedem um frio que ventoinha nenhuma consegue dar. É para isso que serve o Pote de Nitrogênio: ele vai em cima do processador, no lugar do cooler, num gabinete da Transition em diante, e leva 1.000 mB de nitrogênio líquido. Enquanto tiver nitrogênio nele, o processador fica muito abaixo de zero.

Para usar, você deve:

1. Encher um Dewar de Nitrogênio numa Unidade de Separação de Ar que já tenha feito nitrogênio, clicando nela com ele na mão ([](jsc:chemistry_machines)). Cabem 8.000 mB.
2. Desligar o computador e encaixar o pote em cima do processador, no lado REFRIGERAÇÃO da tela de montagem.
3. Tirar a tampa lateral do computador.
4. Clicar no computador com o Dewar para despejar o nitrogênio, e repetir antes que o pote seque.
5. Ligar o computador, abrir o Setup e subir o clock.

O nitrogênio vai evaporando, e quanto mais watts as peças do computador puxam, mais rápido ele acaba. Um pote cheio dura uns sete minutos num computador de 300 W, e uns quatro num de 600 W, então deixe o Dewar por perto. Seco, o pote é só um copo de cobre, e o clock que aguentava até agora há pouco não aguenta mais.

```recipes
type: jsc:transition_electronics
making: jsc:nitrogen_pot
```

```recipes
type: jsc:transition_electronics
making: jsc:nitrogen_dewar
```

## Se algo der errado

> [!PROBLEM] O sistema trava de vez em quando desde que você mexeu no clock.
> O clock está um pouco acima do que o processador aguenta. Baixe um passo, aumente 25 mV, ou melhore a refrigeração.

> [!PROBLEM] O computador apagou, e o clock voltou ao de fábrica.
> Os ajustes passavam muito do limite, e a placa-mãe desfez tudo. Tente um clock menor.

> [!PROBLEM] O clock subiu, mas o computador ficou mais lento.
> É o calor: com o clock novo, ele esquenta mais do que consegue tirar e se segura sozinho. Melhore a refrigeração, ou diminua a tensão ([](jsc:cooling)).

> [!PROBLEM] O clock não passa de 5% acima.
> O processador é travado. Procure um com o número terminado em K ou X ([](jsc:processors)).

> [!PROBLEM] O Dewar não despeja.
> O computador ainda está com a tampa lateral, ou está sem o Pote de Nitrogênio, ou o pote já está cheio, ou o Dewar está vazio. A linha em cima da hotbar diz qual é o caso.

> [!SEE] jsc:cooling, jsc:setup_utility, jsc:processors
