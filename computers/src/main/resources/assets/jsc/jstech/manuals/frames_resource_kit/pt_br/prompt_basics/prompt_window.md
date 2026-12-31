---
section: prompt_basics
order: 233
---
# A janela do Prompt de Comando e as suas teclas

O Prompt de Comando é a janela em que você digita um comando e lê o que a máquina responde. Ele faz o que as janelas da área de trabalho fazem e mais um monte de coisa que elas não fazem: um comando pode mexer na rede, em outro computador ou ficar agendado para uma hora. Um comando é uma palavra que chama um programa, seguida das palavras que dizem com o que ele vai trabalhar. Para rodar a linha, aperte [[Enter]].

> [!DEFINE] Comando
> Um programa que você chama pelo nome, com as palavras que dizem com o que ele vai trabalhar logo depois.

> [!DEFINE] Programa
> Um conjunto de instruções que o computador roda quando você chama ele pelo nome.

No Frames, abra ele pelo Menu Iniciar ([](jsc:start_menus)) ou pelo ícone na área de trabalho. Ele vem em todas as edições, então não precisa instalar nada. Já no MC-DOS, o sistema operacional de disco (DOS), não existe janela: o prompt é a tela inteira, e aceita os mesmos comandos e as mesmas teclas ([](jsc:dos_prompt)).

Do Frames 7 em diante existe um segundo prompt ao lado dele, o Megashell, com comandos próprios. O Linux e os outros sistemas Unix têm o terminal deles, e o MC-NET, o prompt dele.

Experimente com duas linhas. Digite dir e aperte [[Enter]], e você vê os arquivos da pasta em que está. Digite help, e aparece tudo que a máquina sabe fazer ([](jsc:finding_a_command)).

```drawing jsc:desktop 97 A janela do Prompt de Comando no Frames 10.
{"system":"jsc:frames_10","windows":[{"program":"jsc:command_prompt","x":30,"y":20,"w":300,"h":180}],"zoom":1.5,"zoom_x":0,"zoom_y":0}
```

Acima da linha que você digita, a janela guarda o que a máquina já respondeu. É o histórico de rolagem, e a roda do mouse sobe por ele: são 256 linhas na janela do Frames e 512 na tela do MC-DOS. Enquanto você está lá em cima, a janela mostra "rolagem +" e um número de linhas.

> [!DEFINE] Histórico de rolagem
> O que a janela guarda acima do prompt, para você reler o que já saiu pelo topo.

## As teclas

Table: As teclas do prompt

| Tecla | O que faz |
| --- | --- |
| `Enter` | Roda a linha digitada. |
| `Tab` | Completa a palavra que você está digitando. Quando mais de um nome serve, cada toque passa para o próximo, e Shift com Tab volta. |
| `Cima` | Traz a linha que você digitou antes, uma de cada vez. |
| `Baixo` | Volta para a linha que você digitou depois. |
| `Esc` | Devolve o que você tinha digitado, se o Tab acabou de mudar a linha. Fora isso, sai do monitor, e a janela continua aberta para quando você voltar. |
| `Ctrl+C` | Copia o texto que você selecionou com o mouse. Sem nada selecionado, interrompe a ferramenta que está rodando. |
| `Ctrl+V` | Cola um texto de até 16 linhas. Todas menos a última rodam na hora em que chegam. |
| `Ctrl+L` | Limpa a janela, como o cls. O que você estava digitando fica. |
| `Page Up, Page Down` | Sobem e descem pelo que já foi respondido, uma página de cada vez. |
| Roda do mouse | Sobe e desce pelo que já foi respondido. |

> [!DEFINE] Completar com Tab
> Deixar o prompt terminar a palavra que você começou, para não precisar digitar ela inteira.

> [!DEFINE] Interrupção
> Um sinal que pede para uma ferramenta parar.

Alguns comandos são ferramentas que demoram ou que fazem perguntas, como uma instalação ou uma verificação de disco. Enquanto uma delas roda, o prompt é dela. Espere ela terminar, ou aperte [[Ctrl]]+[[C]] para interromper.

## Completando uma palavra com Tab

A primeira palavra da linha é um comando que esta máquina tem. Depois dela, o [[Tab]] oferece o que o comando aceita: uma pasta depois do cd, um arquivo ou uma pasta depois do type, uma opção assim que você digita a barra dela, e os nomes de unidades, pacotes, serviços e outros computadores quando o comando pede um. Um nome com espaço vai entre aspas. Na janela da área de trabalho, o run também completa os programas que ele pode abrir.

Quando mais de um nome serve, o primeiro toque escreve as letras que eles têm em comum, e os seguintes passam pelos nomes um por um. O prompt nunca mostra a lista deles. Maiúscula e minúscula aqui são a mesma coisa, então cd doc acha a pasta Documents. Se você continuar digitando, a linha segue do nome que está ali. E quando nada serve, ela fica como estava.

## Limites e histórico

Uma linha tem no máximo 256 caracteres. A máquina guarda as linhas que você digita, e é por isso que as teclas Cima e Baixo trazem elas de volta. Uma linha vazia nunca é guardada, e a mesma linha digitada duas vezes seguidas é guardada uma vez só. Abrir a janela começa com o histórico de rolagem vazio, mas as linhas digitadas continuam lá.

## Se algo der errado

> [!PROBLEM] A linha sai cortada.
> Cabem no máximo 256 caracteres. Divida em duas linhas, ou coloque a parte comprida num arquivo.

> [!PROBLEM] O que você digita não faz nada enquanto uma ferramenta roda.
> O prompt está com a ferramenta. Espere ela terminar, ou aperte [[Ctrl]]+[[C]].

> [!PROBLEM] O Ctrl+C não para uma ferramenta.
> Ela precisa estar rodando nesta janela. Uma que ficou em segundo plano não responde ao Ctrl+C: pare ela com o taskkill ([](jsc:tasks_and_jobs)).

> [!PROBLEM] O Ctrl+C parou a ferramenta quando você queria copiar.
> Não havia nada selecionado. Arraste o mouse sobre o texto primeiro, e só depois aperte [[Ctrl]]+[[C]].

> [!PROBLEM] O Esc sai do monitor, mas o editor continua aberto.
> Um editor toma o prompt inteiro até você sair dele pela tecla de saída dele ([](jsc:editors_overview)).

> [!SEE] jsc:finding_a_command, jsc:help_on_a_computer, jsc:the_systems
