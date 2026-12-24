---
section: desktop_environments
order: 264
icon: jsc:monitor
---
# KDE Plasma

O KDE Plasma tem um painel embaixo e um menu iniciar na esquerda, então quem conhece os Frames se acha rapidinho nele. Ele roda no Linux e nos BSDs, em hardware Legacy ou mais novo, e o pacote se chama kde-plasma. Quem faz é o KDE Guild.

A cara dele muda com a era: num computador Legacy você vê o KDE 2, num Transition o KDE 4, com o menu Kickoff 4, e da Standard em diante o KDE Plasma.

> [!DEFINE] Kickoff
> O menu iniciar do KDE. Ele abre no painel, com a lista de programas ao lado dos locais.

No KDE Plasma, o Kickoff tem duas colunas: os locais de um lado e os programas do outro. Comece a digitar e ele procura em todos os programas. Embaixo dele, "Desligar" desliga ou reinicia o computador. Já no KDE 4 o menu tem as abas Favoritos, Aplicativos, Computador, Recentes e Sair.

Alguns programas ganham nome próprio no KDE, e a tabela mostra quais. O resto se chama como em todo lugar ([](jsc:desktop_program_names)).

```drawing jsc:desktop 97 O KDE Plasma no Ubuntu.
{"system":"jsc:ubuntu","desktop":"jsc:kde_plasma"}
```

Table: Os nomes próprios do KDE

| Programa | Nome no KDE Plasma |
| --- | --- |
| Arquivos | Dolphin |
| Editor | Kate |
| Prompt de Comando | Konsole |
| Calculadora | KCalc |
| Este Computador | Centro de Informações |
| Configurações | Configurações do Sistema |
| Ajuda | Central de Ajuda |
| Reprodutor de Mídia | Dragon Player |
| Discos | KDE Partition Manager |

Ele também traz o KRDC, que mostra a tela de outro computador ([](jsc:remote_desktop)).

Para instalar, use o comando do seu sistema, em [](jsc:install_a_desktop). No Debian e no Ubuntu é apt install kde-plasma. Nas linhas de boot ele aparece como kde plasma: "Starting kde plasma Display Manager...".

> [!DEFINE] Gerenciador de exibição
> A etapa do boot que abre a área de trabalho. A linha dela diz o nome da que vai abrir.

## Dolphin, o gerenciador de arquivos

O título do Dolphin é a pasta em que você está, seguida do nome dele. Na lateral fica o painel Locais, dividido em quatro partes: Locais, com a sua pasta pessoal, as pastas dela e o lixo; Remoto, com a Rede e o Armazenamento; Recentes, com os últimos arquivos; e Dispositivos, com cada unidade. Embaixo do nome de cada uma, uma barrinha mostra o quanto ela está cheia, e a barra de status termina com o espaço livre de onde a pasta está.

Na barra de ferramentas estão voltar e avançar, os modos de exibição, o caminho das pastas e Dividir, que abre uma segunda vista ao lado da primeira. Quando você seleciona um arquivo ou uma pasta, um painel Informações mostra os dados dele, se a janela for larga o bastante.


## Se algo der errado

> [!PROBLEM] O gerenciador de pacotes diz "kde-plasma precisa de hardware Legacy ou posterior".
> O computador é Vintage. Use um Legacy ou mais novo.

> [!PROBLEM] O gerenciador de pacotes diz "requisitos não atendidos (hardware ou espaço livre em disco)".
> O Plasma ocupa 256 MB de disco. Libere espaço e tente de novo.

> [!SEE] jsc:install_a_desktop, jsc:desktop_program_names, jsc:eras
