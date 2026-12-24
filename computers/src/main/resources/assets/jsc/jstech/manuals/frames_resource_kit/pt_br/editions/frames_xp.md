---
section: editions
order: 229
---
# Frames XP

O Frames XP é a segunda edição. Ele ainda é da era Legacy, então roda num computador Legacy, só que ocupa muito mais do que o Frames 95: são 1.536 MB, ou 96 itens de um disco Legacy. Em troca, ele roda quase tudo o que o Frames 95 recusa, já que muitos programas pedem o Frames XP ou mais novo.

O CD aparece num baú das construções abandonadas da Legacy ([](jsc:abandoned_buildings)), e um Programador Aprendiz também vende ([](jsc:computer_villagers)).

O Frames XP é preemptivo: quando a vez de um programa acaba, o sistema pega o processador de volta. Assim nenhum programa prende o processador e deixa os outros esperando.

> [!DEFINE] Multitarefa preemptiva
> Um jeito de rodar vários programas em que o sistema tira o processador de cada um quando a vez dele acaba.

O visual é o Luna: a barra de tarefas azul embaixo e o menu Iniciar em duas colunas.

```table
{"caption": "O Frames XP em resumo", "rows": [[{"words": "Era mínima"}, {"words": "Legacy"}], [{"words": "Mídia de instalação"}, {"words": "CD, na Unidade de CD"}], [{"words": "Ocupação"}, {"amount": 1536, "unit": "MB"}], [{"words": "RAM própria"}, {"amount": 128, "unit": "MB"}], [{"words": "Versão que ele informa"}, {"words": "Frames NT 5.1"}]]}
```

```drawing jsc:desktop 97 O Frames XP com a Paciência aberta.
{"system":"jsc:frames_xp","windows":[{"program":"jsc:solitaire","x":60,"y":20,"w":240,"h":170}]}
```

## Instalando o Frames XP

1. Colocar o CD do Frames XP na Unidade de CD e iniciar o computador por ele. Se ele não iniciar pelo CD, abrir o Menu de Inicialização ([](jsc:boot_menu)).
2. Na página "A lista a seguir mostra as partições existentes e o espaço não particionado neste computador.", escolher uma partição ou o espaço livre e apertar [[Enter]].
3. Na página "O Setup vai instalar o Frames XP na partição", escolher como formatar. A primeira linha serve.
4. Esperar na página da cópia, que diz "Aguarde enquanto o Setup copia os arquivos para o disco."
5. Dar um nome ao computador na página "Nome do Computador". O painel do lado mostra "Coletando informações".
6. Esperar enquanto o painel mostra "Instalando Frames" e depois "Finalizando a instalação".
7. Quando aparecer "O Setup terminou.", tirar o CD e reiniciar o computador.

A cópia tem duas partes, uma antes do nome e outra depois. No meio do caminho o instalador muda de cara: começa numa tela azul de texto e termina numa janela com um painel do lado. Cada página está explicada em [](jsc:frames_setup_95_xp).

## O que só ele tem

A janela de arquivos tem barra de menus, barra de ferramentas, uma barra de endereços com o botão Ir e, na esquerda, o painel azul de tarefas. O Meu computador lista as unidades, as pastas podem aparecer em blocos, e as Tarefas do sistema, no painel, levam às Propriedades do sistema, que aqui têm sete abas ([](jsc:file_explorer), [](jsc:system_properties)).

O programa de ajuda se chama Ajuda e Suporte. A janela dele é a Central de Ajuda e Suporte, com um painel chamado "Referência Técnica". O navegador é o Internet Expedition.

O Gerenciador de Tarefas tem cinco abas: Aplicativos, Processos, Desempenho, Rede e Energia, com barra de menus e barra de status ([](jsc:task_manager)). O Gerenciador de Dispositivos é uma janela de console: as visões ficam no menu Exibir, e o botão direito abre o que dá para fazer com cada aparelho.

É a primeira edição com a Área de Trabalho Remota, que abre a área de trabalho de outro computador numa janela ([](jsc:remote_desktop)).

Os efeitos visuais se ajustam nas Opções de desempenho, que ficam em Sistema, nas Configurações. A página tem quatro ajustes prontos e quatro caixas para marcar ([](jsc:effects)).

Num computador novo, o Frames XP não abre uma janela de boas-vindas: aparece só um balão perto da barra de tarefas. Quando ele inicia, a legenda do som é "Frames XP toca", e quando algo dá errado é "Erro do Frames XP".

A tela de abertura é preta, com o logotipo um pouco acima do meio e três blocos correndo numa canaleta.

## Se algo der errado

> [!PROBLEM] O instalador diz "O Frames XP precisa de hardware da era Legacy ou mais recente; esta máquina é da era Vintage."
> Um computador Vintage não roda o Frames XP. Use um Legacy ou mais novo ([](jsc:eras)).

> [!PROBLEM] O instalador diz "Não há espaço para o Frames XP aqui."
> Use uma partição ou um disco com 1.536 MB livres, que são 96 itens de um disco Legacy ([](jsc:disks)).

> [!PROBLEM] O computador inicia, mas fica lento.
> Ele tem só a memória que o sistema já segura para ele, 128 MB. Coloque mais um módulo ([](jsc:frames_memory)).

> [!SEE] jsc:frames_95, jsc:frames_7
