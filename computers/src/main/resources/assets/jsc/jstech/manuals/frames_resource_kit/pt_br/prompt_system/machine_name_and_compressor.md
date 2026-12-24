---
section: prompt_system
order: 244
---
# hostname e o Data Compressor

São dois comandos pequenos, e cada um responde uma pergunta: como este computador se chama na rede, e se um servidor está compactando os discos dele.

## hostname

O hostname mostra o nome pelo qual a rede conhece este computador, aquele que os outros digitam depois de ssh ou de ping ([](jsc:addresses)). Quem pergunta esse nome é o instalador, e um computador que não recebeu nenhum se chama pc-, srv- ou mainframe- e mais seis caracteres.

No Frames, o hostname só mostra o nome. Para trocar, abra Configurações, Sistema, Renomear este PC, ou digite config hostname e o nome novo ([](jsc:machine_verbs)). Um hostname tem letras minúsculas, dígitos e hífens, 63 no máximo, e não começa nem termina com hífen.

```command
id: jsc:command/frames/hostname
```

## datacomp

O datacomp diz o que o Data Compressor está fazendo num servidor de armazenamento. O Data Compressor é um serviço que você instala num servidor de rack ([](jsc:network_services)). Ele compacta os itens guardados nos discos das baias do servidor, então cada disco guarda um quinto a mais, e em troca cada leitura leva dois ticks a mais.

Digite datacomp status para ver se ele está compactando, em quais discos ele trabalha e quanto já compactou. Num servidor sem baias ele é instalado do mesmo jeito, só que fica parado, e a instalação avisa isso.

```command
id: jsc:command/frames/datacomp
```

## Se algo der errado

> [!PROBLEM] O hostname NOME diz: "sethostname: Use o Painel de Controle Sistema para alterar o nome do computador."
> No Prompt de Comando do Frames, o hostname não troca o nome. Use as Configurações, ou config hostname.

> [!PROBLEM] O config diz que o nome não é um hostname.
> Tire os espaços, os acentos e qualquer sinal que não seja hífen: pc-do-steve, e não pc do steve.

> [!PROBLEM] O prompt não conhece o datacomp.
> O Data Compressor não está instalado neste computador. Instale ele no servidor em que você quer compactar os discos ([](jsc:software_verbs)).

> [!SEE] jsc:addresses, jsc:machine_verbs, jsc:network_services
