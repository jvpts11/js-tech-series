---
section: choosing_a_distribution
order: 288
---
# Cuidando do ChromoOS

O ChromoOS cuida dos próprios arquivos, então você quase não precisa fazer nada quando um deles some.

> [!DEFINE] Inicialização Verificada
> A conferência que o ChromoOS faz dos próprios arquivos toda vez que liga. Ela devolve os que sumiram, e avisa na tela que está se reparando.

A Inicialização Verificada está sempre ligada. Ela só mexe nos arquivos do sistema, então os seus e os dos programas que você instalou ficam como estão.

> [!DEFINE] Powerwash
> O botão que tira do computador todos os arquivos, programas e configurações, e deixa o ChromoOS como novo. Os itens guardados no disco ficam.

Para fazer um Powerwash, abra as Configurações, escolha Sobre e aperte Redefinir, ao lado de Powerwash. Ele pergunta mais uma vez antes de apagar, e depois o computador reinicia. Se o ChromoOS divide o disco com outro sistema, o Powerwash não funciona.

## Se algo der errado

> [!PROBLEM] O computador para em "O ChromoOS está ausente ou danificado."
> O kernel, que fica em /boot/vmlinuz, sumiu, e é por ele que a Inicialização Verificada começa. Coloque um pen drive do ChromoOS no computador, inicie por ele e escolha Recuperar o ChromoOS: os seus arquivos ficam, e o resto é gravado de novo.

> [!PROBLEM] Ele demora mais para ligar e diz que está se reparando.
> Algum arquivo do sistema foi apagado ou corrompido. Espere: quando a área de trabalho abrir, já está tudo de volta.

> [!SEE] jsc:chromo_os, jsc:first_boot
