# Esconderijo · Planejamento completo do aplicativo

Documento de planejamento para aprovação de Victor antes de qualquer código.
Data: 26/12/2026. Plataforma: Android. iPhone fica para uma etapa futura.

## 1. O que é o Esconderijo

Aplicativo cristão, gratuito para sempre, para ajudar pessoas a vencer a pornografia.
Sem conta, sem anúncios, sem assinatura, sem servidor. Todos os dados ficam no celular da pessoa.

Nome: **Esconderijo**, do Salmo 91:1. Na loja: Esconderijo: vencer a pornografia com Deus.
Frase que define o app: não é esconder o erro, é se esconder em Deus na hora da tentação.

Público: brasileiro, cristão, principalmente homens, sem excluir mulheres na linguagem.
Tom: direto, acolhedor, sem sermão e sem vergonha. Recaída não apaga o que já foi conquistado.

## 2. Identidade visual

Direção aprovada em conversa: minimalista, fundo escuro, sem vermelho dominando.
A primeira proposta, asas sobre coração em preto com vinho, foi rejeitada por Victor.

### Símbolo de avanço

O app precisa de um símbolo próprio de subida e superação, sem copiar a montanha do Victtor.
A ideia central de Victor: a pessoa vai subindo em direção ao topo, mas o topo nunca chega nesta vida, até a volta de Jesus.

Candidatos em aberto, decisão de Victor:

1. **A escada**, ideia de Victor. Cada dia limpo é um degrau. Um bonequinho sobe um degrau por dia, com animação simples. Referência bíblica: a escada de Jacó, Gênesis 28:12, uma escada apoiada na terra cujo topo alcança o céu. O topo não se alcança aqui, e é isso que a imagem comunica.
2. **A vereda**, de Provérbios 4:18. Um caminho que sobe e clareia como a luz da alvorada, até ser dia perfeito. O dia perfeito ainda não chegou.
3. **As pedras**, de 1 Samuel 7:12. Cada marco vira uma pedra empilhada, até aqui o Senhor nos ajudou. Pode entrar como os marcos dentro da escada ou da vereda.

Recomendação registrada: escada como símbolo principal, porque degrau por dia é a leitura mais imediata do contador, e pedras douradas marcando os marcos de 7, 14, 30, 60, 90 e 180 dias.

### O gráfico de progresso

- Cena animada e interativa na tela Hoje ou Jornada: o bonequinho sobe um degrau a cada dia limpo, com animação ao abrir o app e ao fechar o check-in.
- Tocar num degrau ou marco mostra o que aconteceu naquele dia: check-in, devocional, missão cumprida.
- Em recaída, o bonequinho não cai nem volta ao início. Ele para, senta no degrau, e a sequência recomeça sem apagar o total. Visualmente, os degraus já subidos continuam lá.
- O céu clareia conforme o total de dias cresce. Nunca clareia por completo.
- Desenho final precisa ser profissional, não esboço. Os esboços mostrados até aqui são só conceito.

### Cores e estilo

- Base: noite azulada e grafite, fundo escuro.
- Texto: areia, quase branco quente.
- Apoio: névoa, cinza azulado para textos secundários.
- Luz: dourado fosco, usado pouco, só em marcos, progresso e detalhes.
- Vinho: no máximo detalhe mínimo, por exemplo no botão de emergência. Não domina mais.
- Tipografia limpa, poucos elementos por tela, muito respiro, ícones de linha fina.
- Ícone do app: discreto na tela inicial, sem entregar o tema. Escada mínima subindo para um ponto de luz, sobre fundo escuro.

## 3. Funcionalidades

### Versão 1, o MVP

1. **Pacto inicial.** Na primeira abertura, a pessoa escreve seus motivos, seus gatilhos, seus horários de risco e um plano se-então: se a vontade vier em tal situação, então eu faço tal coisa. Isso alimenta a tela de emergência.
2. **Contador duplo.** Sequência atual de dias limpos e total de dias limpos que nunca zera.
3. **Escada de progresso animada**, como descrito acima, com marcos em 1, 7, 14, 30, 60, 90 e 180 dias.
4. **Botão de emergência**, sempre visível na tela Hoje. Abre um fluxo de cerca de 90 segundos: respiração guiada, os motivos da pessoa, o plano se-então, um versículo, uma oração guiada e o botão de chamar o guardião.
5. **Check-in diário** de cerca de 30 segundos: vontade de 0 a 10, humor, sono e gatilho do dia.
6. **Mapa de risco.** A partir dos check-ins, o app mostra os horários e situações em que a vontade mais aperta e avisa antes, com discrição.
7. **Três missões simples por dia**, sorteadas de uma lista própria: devocional, movimento do corpo, celular fora do quarto, falar com o guardião, entre outras.
8. **Trilha da Palavra de 30 dias.** Textos próprios e curtos, cerca de dois minutos, um por dia, com versículo, reflexão e oração.
9. **Registro de recaída sem vergonha.** O que aconteceu antes, qual foi o gatilho e uma mudança concreta para a próxima vez. A sequência recomeça, o total fica.
10. **Guardião de confiança.** A pessoa escolhe alguém e pode ligar ou mandar mensagem pelo próprio celular. Sem servidor: o app só abre o WhatsApp ou o telefone com uma mensagem pronta que a pessoa revisa antes de enviar.
11. **Notificações discretas**, que nunca nomeiam o assunto: lembrete do check-in, aviso antes do horário de risco e versículo da manhã, nos horários que a pessoa escolher.
12. **Trava do app** por PIN ou biometria.
13. **Backup exportável** em arquivo criptografado com senha da própria pessoa, para trocar de celular sem perder a jornada.
14. **Guia de proteção** dentro do app: passo a passo para ativar o DNS privado com filtro familiar no Android, com telas ilustradas.

### Versão 2, depois de validar

1. **Bloqueio de sites adultos** por VPN local de filtro DNS no próprio aparelho.
   Limitação conhecida: a Google Play exige conta de desenvolvedor de organização, com número D-U-N-S, para apps aprovados no VpnService, além de declaração, aviso de consentimento e possivelmente vídeo de demonstração.
2. **Atrito para desligar a proteção:** espera obrigatória, digitar o próprio pacto ou pedir código ao guardião.
3. **Bloqueio de aplicativos** escolhidos pela pessoa, com as declarações que a Play exige para acessibilidade.
4. **iPhone**, se o Android provar valor, sabendo das permissões especiais da Apple e do custo anual da conta de desenvolvedor.

### Fora do escopo, de propósito

- Companheiro de IA na nuvem e comunidade com servidor. São os custos que fazem os concorrentes cobrarem assinatura.
- Conta, login, analytics, SDK de anúncios e qualquer envio de dados.
- Promessa de cura ou de recuperação cerebral como fato médico. O app é apoio e acompanhamento de hábito, não diagnóstico nem tratamento. Indica profissional de saúde quando necessário e o CVV 188 em situação de risco.

## 4. Telas e botões

Navegação inferior com quatro abas: **Hoje, Jornada, Palavra e Guardião**. Ajustes pelo ícone no topo da tela Hoje.

### Primeira abertura

1. Boas-vindas: nome, frase do app e Salmo 91:1. Botão: Começar.
2. Como funciona: gratuito, sem conta, dados só no celular. Botão: Entendi.
3. Seu pacto: motivos, em texto livre. Botão: Continuar.
4. Seus gatilhos: lista de chips mais texto livre. Botão: Continuar.
5. Seus horários de risco: seleção de faixas de horário. Botão: Continuar.
6. Seu plano se-então: dois campos guiados. Botão: Continuar.
7. Seu guardião, opcional: nome e telefone, ou Pular por agora.
8. Trava do app, opcional: criar PIN ou usar biometria, ou Pular por agora.
9. Pronto: a escada aparece com o primeiro degrau. Botão: Começar o dia 1.

### Hoje

- Saudação discreta e versículo do dia.
- Contador grande da sequência e total que nunca zera.
- Escada de progresso animada, tocável nos marcos.
- Missões de hoje, com caixas de marcar.
- Botão grande de emergência: A vontade apertou? Entre no esconderijo.
- Botão de check-in, que muda para Check-in feito depois de registrado.
- Acesso aos ajustes no topo.

### Emergência

- Respiração guiada animada, cerca de 90 segundos, com botão de pular.
- Seus motivos, escritos pela pessoa no pacto.
- Seu plano se-então.
- Versículo e oração guiada, com botão de trocar o versículo.
- Botão: Chamar meu guardião, abre ligação ou WhatsApp com mensagem pronta revisável.
- Botão: A vontade passou, registra a vitória e volta para Hoje.
- Link discreto: Hoje eu caí, leva ao registro de recaída.

### Check-in

- Vontade hoje, escala de 0 a 10.
- Humor e sono, em chips.
- O que pesou hoje, gatilhos em chips mais texto livre opcional.
- Botão: Fechar o dia em paz.
- Link discreto: Hoje eu caí.

### Registro de recaída

- Abertura acolhedora, sem linguagem de culpa, com 1 João 1:9.
- O que aconteceu antes, em texto livre.
- Gatilho principal, em chips.
- Uma mudança concreta para a próxima vez, em texto livre.
- Botão: Recomeçar hoje. A sequência volta a 1, o total e os degraus ficam.
- Botão opcional: Avisar meu guardião.

### Jornada

- Escada completa, rolável, com marcos e datas.
- Calendário visual dos dias limpos, recaídas e check-ins.
- Mapa de risco: horários e gatilhos mais frequentes, em linguagem simples.
- Recordes: maior sequência, total de dias, emergências vencidas.

### Palavra

- Devocional de hoje, dia X de 30, com versículo, reflexão curta e oração.
- Botão: Marcar como lido.
- Lista dos dias anteriores para reler. Dias futuros ficam fechados, um por dia.

### Guardião

- Quem é o guardião, com botões de ligar e mandar mensagem.
- Mensagens prontas revisáveis: pedir oração, avisar recaída, compartilhar marco.
- Botão para trocar o guardião.
- Explicação honesta: nada é enviado sem a pessoa apertar enviar no próprio celular.

### Proteção, dentro de Ajustes

- Guia do DNS privado com filtro familiar, passo a passo ilustrado.
- Botão que abre as configurações do Android no lugar certo, quando o sistema permitir.
- Aviso honesto: nenhum filtro é prisão, a proteção cria atrito e tempo para a vontade passar.

### Ajustes

- Notificações: horários e quais avisos ligar.
- Trava do app: PIN e biometria.
- Backup: exportar e importar arquivo criptografado.
- Editar pacto, gatilhos, horários de risco e plano se-então.
- Privacidade: o que fica no celular, em linguagem simples.
- Sobre: versão, propósito, aviso de que não substitui ajuda profissional e CVV 188.

## 5. Versículos

Tradução preferida de Victor: Nova Almeida Atualizada, NAA.
Cuidado jurídico: tradução com direitos autorais não se embute em massa sem licença. O plano é usar poucos trechos curtos com referência, buscar licença se o app crescer, ou usar tradução de domínio público nos textos longos. Decisão final antes da publicação.

Versículos centrais, por uso:

- **Identidade:** Salmo 91:1 e 91:4, o esconderijo e as asas.
- **Subida:** Gênesis 28:12, a escada de Jacó. Provérbios 4:18, a vereda que clareia. 1 Samuel 7:12, até aqui o Senhor nos ajudou.
- **Emergência:** Salmo 16:1, guarda-me, ó Deus. 1 Coríntios 10:13, Deus dá o escape. Tiago 4:7, resisti ao diabo. 2 Timóteo 2:22, foge das paixões da mocidade. Hebreus 4:15 e 16, socorro em tempo oportuno.
- **Coração:** Provérbios 4:23, guarda o teu coração. Salmo 51:10, cria em mim um coração puro. Ezequiel 36:26, coração novo. Mateus 5:8, bem-aventurados os limpos de coração. Jó 31:1, fiz aliança com os meus olhos.
- **Recomeço:** 1 João 1:9, confissão e perdão. Lamentações 3:22 e 23, as misericórdias se renovam cada manhã. Isaías 41:10, não temas, eu te ajudo.
- **Dia a dia:** Mateus 6:34, um dia de cada vez. Filipenses 4:13, tudo posso naquele que me fortalece. Romanos 12:2, mente renovada. Gálatas 5:16, andai no Espírito. Salmo 119:9 e 11, guardar a palavra no coração.

A trilha de 30 dias usa um versículo por dia dessa base, expandida com textos próprios de reflexão e oração. Os 30 textos serão escritos e aprovados por Victor antes de entrar no app.

## 6. Tecnologia

- **Android nativo em Kotlin, com Jetpack Compose.** As peças centrais são serviços nativos do Android, então nada de web embrulhado.
- **Dados locais** em Room, sobre SQLite, com proteção apoiada no Android Keystore.
- **Notificações e tarefas locais** com WorkManager.
- **Sem servidor, sem login, sem analytics, sem SDK de anúncios** na versão 1.
- **Animações** da escada e da respiração em Compose, leves, rodando bem em celular simples.
- **Testes** no POCO X6 Pro de Victor, por etapa, antes de qualquer publicação.
- **Publicação:** conta de desenvolvedor da Google Play custa US$ 25 uma única vez. Conta pessoal nova pode exigir teste fechado com 12 testadores por 14 dias antes da publicação aberta. Publicar na Play ou distribuir APK direto no começo é decisão pendente de Victor, assim como código aberto ou fechado.

## 7. Como vamos construir, com o Antigravity

Victor vai explicar ao Jota como usa o Google Antigravity no computador dele.
O fluxo combinado: o Jota abre o computador de Victor, manda o prompt ao Antigravity seguindo este planejamento, lê a resposta, confere contra o plano, corrige com um novo prompt e segue etapa por etapa, sempre com aprovação de Victor nos pontos de decisão.

Regras do processo:

1. Uma etapa por vez, pequena e testável. Nada de pedir o app inteiro num prompt só.
2. Cada prompt diz o que construir, o que não construir ainda e como saber que ficou pronto.
3. Depois de cada etapa, compilar e testar no POCO X6 Pro antes de seguir.
4. Guardar o projeto com controle de versão desde o primeiro dia, para poder voltar atrás.
5. Identidade visual e textos aprovados por Victor antes de virar tela definitiva.
6. Nenhuma dependência paga, nenhum serviço na nuvem sem decisão explícita de Victor.

Ordem sugerida das etapas de construção:

1. Esqueleto do projeto Android, navegação das quatro abas e tema visual aprovado.
2. Banco de dados local e contador duplo.
3. Tela Hoje com a escada animada.
4. Primeira abertura e pacto.
5. Emergência completa.
6. Check-in, recaída e mapa de risco.
7. Missões e notificações discretas.
8. Trilha da Palavra de 30 dias, com os textos aprovados.
9. Guardião, trava do app e backup criptografado.
10. Guia de DNS privado e tela de ajustes.
11. Testes com poucas pessoas de confiança, correções e decisão de publicação.

## 8. Decisões pendentes de Victor

1. Símbolo final: escada, vereda, ou escada com pedras nos marcos.
2. Identidade visual final, a partir do símbolo escolhido, com desenho profissional.
3. Publicar na Google Play desde a versão 1 ou testar antes com APK direto.
4. Código aberto desde o início ou só depois de validar.
5. Licenciamento dos versículos na NAA ou uso de tradução de domínio público.
6. Nome final da trilha de 30 dias e aprovação dos textos.
7. Se e quando entra o bloqueio por VPN, que pede conta de organização na Play.

## 9. Cuidados permanentes

- Não copiar nome, logo, textos, telas nem a montanha do Victtor. O Esconderijo tem identidade própria.
- Não prometer cura. Apoio e acompanhamento de hábito, com indicação de ajuda profissional e CVV 188.
- Diário, recaídas e gatilhos são dados sensíveis e não saem do aparelho na versão 1, o que simplifica a LGPD.
- Classificação etária e página da loja honestas e discretas.
- Notificação nunca nomeia o assunto. Quem olhar o celular da pessoa não descobre nada.

## 10. Atualizações de Victor em 26/12/2026, depois da primeira leitura

### Escada, pedras e altar

Victor aprovou a combinação escada mais pedras. Cada degrau é um dia limpo. As pedras marcam 7, 14, 30, 60, 90 e 180 dias. Na tela Hoje, a pessoa vê só uma janela da escada, o trecho onde está e o próximo degrau e marco. Na Jornada, ela abre o gráfico completo e vê todos os degraus já subidos. Ao completar um marco, a animação mostra o bonequinho colocando uma pedra, como Abraão erguia um altar de pedras para Deus onde chegava. O altar de pedras cresce ao lado da escada e nunca é desfeito em recaída.

### Símbolo final

O primeiro símbolo não agradou porque parecia coração, não escudo. A direção para o ícone é um escudo minimalista e moderno, desenhado como escudo de verdade, com a escada subindo dentro dele em linha fina até um ponto de luz. Proteção e avanço no mesmo desenho, discreto na tela inicial.

### Código aberto e GitHub

Decisão de Victor: código aberto desde o início, no GitHub. O Antigravity já tem permissão no computador dele. No primeiro prompt da construção, instruir: criar um novo repositório no GitHub para o Esconderijo e fazer commit a cada modificação importante, mantendo o projeto sempre salvo e atualizado.

### Trilha de 30 dias

É a trilha da Palavra: um devocional curto por dia, durante 30 dias, com versículo, reflexão de cerca de dois minutos e oração. Um por dia, sem adiantar os futuros. Depois dos 30, a pessoa pode recomeçar a trilha ou seguir com o versículo diário.

### Direitos autorais da Bíblia, em linguagem simples

O texto bíblico original é antigo e livre. O que tem dono é a tradução moderna, porque tradutores e editoras investiram anos de trabalho nela. A NAA é da Sociedade Bíblica do Brasil, com direitos reservados desde 2017. Citar versículos soltos, com referência, é o uso normal e aceito. Embutir a tradução inteira, ou centenas de versículos, num aplicativo distribuído para o público pede licença da editora. Caminhos para o Esconderijo: usar poucos versículos curtos citados com referência e sigla, escrever reflexões e orações próprias, e, se um dia quiser muito texto bíblico dentro do app, pedir licença à SBB ou usar uma tradução livre, como a Bíblia Livre, de licença aberta, ou a Almeida de 1911, de domínio público mas com linguagem antiga. A decisão final é antes da publicação, sem travar a construção.

### DNS e VPN, em linguagem simples

DNS é a agenda de contatos da internet: o celular pergunta qual é o número de um site antes de abrir. Um DNS com filtro familiar, como o da Cloudflare ou o CleanBrowsing, se recusa a entregar o endereço de sites adultos conhecidos, e a página não abre. Isso já bloqueia de verdade a maioria dos sites adultos, em qualquer navegador, e é gratuito e simples de ativar no Android. Os limites: a pessoa pode desligar o DNS privado nas configurações em segundos, um site adulto novo pode não estar na lista, e conteúdo adulto dentro de aplicativo liberado, como rede social, o DNS não enxerga.

VPN local é outra coisa: o próprio aplicativo vira um porteiro dentro do celular e confere cada endereço que o aparelho pede, com a lista de bloqueio do próprio Esconderijo. Isso dá mais controle: lista atualizável pelo app, categorias, horários e atrito para desligar, como espera obrigatória ou código do guardião. O custo é a burocracia da Google Play, que exige conta de desenvolvedor de organização para esse tipo de app, e o fato de que só pode haver uma VPN ativa por vez no Android. Mesmo assim, nenhum dos dois é prisão: quem quer muito, desinstala. O objetivo honesto é criar atrito e tempo para a vontade passar.

Plano mantido: versão 1 com guia de DNS familiar, que já bloqueia; versão 2 avalia a VPN local se o app provar valor e a conta de organização fizer sentido.
