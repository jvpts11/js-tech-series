---
section: frd_padlock_parts
order: 781
---
# O cadeado

No http, qualquer um no caminho consegue ler o que passa. No https vai tudo trancado, e o navegador mostra um cadeado, que as pessoas aprenderam a procurar e nunca a entender.

Você precisa de um certificado, e de alguém em quem os navegadores confiem para assinar. A sua rede pode assinar os dela:

1. No Gerenciador de Rede, abra Endereçamento, depois Certificados, e crie uma autoridade certificadora. Isso se faz uma vez na vida da rede.
2. Emita um certificado com o nome que as pessoas vão digitar, `www.ores.shop`. Um certificado vale para aquele nome, e para mais nenhum.
3. Instale o site de novo, escutando na porta 443, com https.

Digite `https://www.ores.shop` em um navegador da sua rede. Se o cadeado apareceu, está pronto.

> [!DEFINE] Certificado
> Um crachá que diz que este servidor é mesmo quem o nome diz, assinado por uma autoridade em que o navegador confia.

## Visitas de fora

Para outra rede abrir a sua loja, as duas precisam estar ligadas ([](jsc:wan_gateways)), e o seu gateway precisa mandar a porta 80 ou a porta 443 para o seu servidor ([](jsc:ports_and_forwarding)). Os navegadores de lá não conhecem a sua autoridade, e vão reclamar bastante. Mande o certificado raiz para eles, ou ensine a clicar em Continuar, como o resto do mundo aprendeu.

> [!WARNING] Uma visita de fora pode apertar tudo o que está na página. Passeie pelo seu site uma vez como alguém que não gosta de você.

> [!PROBLEM] O navegador diz que o certificado é de outro nome.
> Você digitou o endereço em números, ou o nome do próprio servidor. Digite o que está no certificado.

> [!PROBLEM] O navegador diz que o certificado expirou.
> Renove na mesma página em que você criou. Foi em uma sexta, se não me engano.

> [!SEE] jsc:web_and_certificates, jsc:ports_and_forwarding, jsc:firewalls
