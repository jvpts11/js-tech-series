---
section: par_groups_parts
order: 640
---
# Cuidando de um monte de servidores

Do terceiro servidor em diante, ir andando até cada um perde a graça. O Gerenciador de Cluster cuida de qualquer servidor que a rede alcance, sem você sair da cadeira. Ele só roda num Computador de Gerenciamento de Cluster ([](jsc:cluster_management_computers)), e é pela aba Inventário que você começa.

1. Aperte "Novo grupo..." e dê um nome ao grupo.
2. Aperte "Adicionar um servidor" e informe o nome ou o endereço dele e a senha de administrador, aquela definida com passwd --admin no prompt do próprio servidor. Um servidor sem senha aceita ordens de qualquer um, então defina uma. E que não seja 123456.
3. Numa rede federada, a rede do servidor também precisa dar à sua o direito "call" do BorderLink ([](jsc:fed_rights_table)).

A aba Imagens instala um sistema ou um programa dos Mirrors da rede num grupo inteiro, algumas máquinas de cada vez, conforme as vias da placa. Um sistema vai por boot pela rede, sem disco em unidade nenhuma. Monitoramento mostra o processador, a memória, a memória de vídeo, o disco, a temperatura e o consumo de cada máquina, em vermelho quando ela fica lenta por causa do calor. E Alertas lista o que precisa de atenção e sobre o que você quer ser avisado.

> [!PROBLEM] O servidor não é adicionado.
> Nenhum servidor atende por esse nome ou endereço, ou a senha de administrador é outra. Confira os dois no prompt do próprio servidor.

> [!SEE] jsc:server_groups, jsc:cluster_manager, jsc:mirror_servers
