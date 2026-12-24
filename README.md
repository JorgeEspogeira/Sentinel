# Sentinela

App Android que verifica se sites, serviços (portas TCP) e domínios (DNS) estão online ou offline, com histórico e gráfico dos tempos de resposta.

- **Autor:** Jorge Espogeira
- **Unidade curricular:** Computação Móvel, Universidade da Maia (UMAIA)
- **Tecnologias:** Kotlin, Jetpack Compose (Material 3), Firebase Authentication, Cloud Firestore, Android Studio
- **Estado:** em desenvolvimento. Projeto em evolução, com commits progressivos; as funcionalidades já implementadas estão listadas abaixo.

## O que faz

- Login com email e palavra-passe (Firebase Authentication), com opção **Esqueci-me da palavra-passe** (envia um email para a repor).
- Mantém uma lista de itens e mostra se cada um está **Online** (verde) ou **Offline** (vermelho). Até à primeira verificação aparece **Por verificar** (cinzento). Há 3 tipos:
    - **Site**: pedido HTTP/HTTPS ao URL.
    - **Serviço**: ligação TCP a um servidor e porta (ex: SSH 22, RDP 3389, MariaDB 3306).
    - **DNS**: confirma que um domínio resolve para um endereço IP.
- A lista está **agrupada por tipo** (Sites, Serviços, DNS), cada grupo com o número de itens online.
- Nos sites HTTPS mostra os **dias que faltam para o certificado SSL expirar**, com aviso a vermelho abaixo de 15 dias. Nos itens DNS mostra o IP.
- Os sites ficam guardados na conta, no **Cloud Firestore**: aparecem iguais em qualquer telemóvel onde se entre com a mesma conta.
- Verifica os sites sozinha, de 15, 30 ou 60 em 60 segundos (escolhido nas Definições).
- Mostra os sites **Offline primeiro** e tem um filtro **Todos | Só Offline**.
- Tem um **health check** no topo da lista: quantos sites estão online, se o telemóvel tem internet e a hora da última verificação.
- Se o telemóvel não tiver internet, não verifica nada, para não marcar todos os sites como Offline.
- Envia uma **notificação** quando um item passa de Online para Offline. Ao tocar na notificação, abre o detalhe desse item.
- **Pesquisa** por nome, endereço ou informação extra, aberta pela lupa ao lado dos filtros.
- Pede confirmação antes de apagar um item (o caixote do lixo está dentro do detalhe de cada item).
- No detalhe de um site mostra o tempo de resposta, a média, o mais rápido, o mais lento e o uptime, um **gráfico de barras** com a linha da média e as últimas 20 medições.
- Tema **claro e escuro** (tipografia Poppins), à escolha nas Definições: Sistema, Claro ou Escuro.

## Ecrãs

1. **Login**: entrar, criar conta ou recuperar a palavra-passe, com mensagens de erro em português.
2. **Lista**: health check com o número de itens online, filtro Todos / Só Offline, lupa para pesquisar, grupos Sites / Serviços / DNS, cartões coloridos com a barra de uptime das últimas verificações (fundo rosado quando está Offline), informação do SSL ou do IP, roda dentada para as Definições e botão redondo **+** para adicionar.
3. **Novo item**: botão Voltar, escolha do tipo (Site / Serviço / DNS), nome, endereço e porta (só nos serviços), com aviso se faltar algum campo ou a porta não for válida.
4. **Detalhe do item**: estado, estatísticas (média, mais rápido, mais lento, uptime), gráfico de barras com a linha da média (as medições Offline aparecem a vermelho), lista de medições e caixote do lixo para apagar (com confirmação).
5. **Definições**: intervalo de verificação (15 / 30 / 60 s), aparência (Sistema / Claro / Escuro) e terminar sessão.

## Capturas de ecrã

Dados de demonstração genéricos, num emulador Pixel 8.

| Lista | Serviços e DNS | Só Offline |
|---|---|---|
| <img src="docs/screenshots/03-lista-sites.png" width="240"> | <img src="docs/screenshots/04-lista-servicos-dns.png" width="240"> | <img src="docs/screenshots/05-filtro-offline.png" width="240"> |

| Pesquisa | Detalhe | Novo item |
|---|---|---|
| <img src="docs/screenshots/06-pesquisa.png" width="240"> | <img src="docs/screenshots/07-detalhe.png" width="240"> | <img src="docs/screenshots/02-novo-item.png" width="240"> |

Modo escuro:

| Lista | Detalhe | Definições |
|---|---|---|
| <img src="docs/screenshots/09-lista-escuro.png" width="240"> | <img src="docs/screenshots/10-detalhe-escuro.png" width="240"> | <img src="docs/screenshots/08-definicoes-escuro.png" width="240"> |

## Requisitos da cadeira

| Requisito | Como é cumprido |
|---|---|
| Mais que um ecrã | 5 ecrãs, com a troca feita pela variável `ecra` no `MainActivity` |
| Acesso à internet | `HttpURLConnection` (sites e certificado SSL), `Socket` (serviços) e `InetAddress` (DNS) |
| Armazenamento | Cloud Firestore (na cloud): lista de sites de cada conta. `SharedPreferences` (no telemóvel): intervalo de verificação |

## Estrutura do código (`pt.umaia.sentinela`)

| Ficheiro | Função |
|---|---|
| `MainActivity.kt` | Troca de ecrãs, botão voltar e pedido de permissões |
| `SentinelaViewModel.kt` | Estado da app (sessão, lista e ecrã aberto) e o ciclo de verificação |
| `LoginScreen.kt` | Ecrã de login e recuperação da palavra-passe (Firebase) |
| `ListaSitesScreen.kt` | Ecrã da lista, health check, filtro, grupos, confirmação de apagar e `data class Site` |
| `AdicionarSiteScreen.kt` | Ecrã para adicionar um site, serviço ou DNS |
| `DetalheSiteScreen.kt` | Ecrã de detalhe com o gráfico (`Canvas`) |
| `DefinicoesScreen.kt` | Ecrã de definições |
| `Verificacao.kt` | Verificação dos sites, serviços, DNS e certificado SSL, e da internet do telemóvel |
| `Armazenamento.kt` | Guardar e ler os sites (Firestore) e o intervalo (`SharedPreferences`) |
| `Notificacoes.kt` | Notificação de item offline, que abre o detalhe ao tocar |

## Como funciona a verificação

1. Antes de verificar, a app confirma se o telemóvel tem internet (`ConnectivityManager`). Se não tiver, salta essa volta.
2. Cada item é verificado conforme o tipo, sempre com limite de 5 segundos:
    - **Site**: pedido HTTP. Se o URL não tiver `https://`, é acrescentado. Código entre 200 e 399 = Online. Nos sites HTTPS lê também a data de validade do certificado SSL.
    - **Serviço**: tenta abrir uma ligação TCP ao servidor e à porta. Se abrir = Online.
    - **DNS**: pergunta ao DNS o IP do domínio. Se responder = Online.
3. Qualquer erro = Offline.
4. Mede o tempo de resposta e guarda as últimas 20 medições de cada item.
5. Se um item estava Online e passou a Offline, mostra uma notificação.
6. A verificação corre numa corrotina, com os pedidos em `Dispatchers.IO`, porque o Android não deixa usar a internet na tarefa principal. Repete com `while (true)` e `delay()` com o intervalo escolhido. O ciclo está no `ViewModel`, por isso há sempre só um, mesmo ao rodar o telemóvel.

## Como os dados são guardados

- Cada conta tem um documento no Firestore: `utilizadores/<id da conta>`, com um campo `sites` (lista com nome, URL, tipo e porta). Os itens guardados antes de haver tipos são lidos como Site.
- O estado (Online/Offline), o histórico e a informação do SSL ou do IP não são guardados: são medidos pela app.
- As regras de segurança do Firestore só deixam cada utilizador ler e escrever o seu próprio documento:

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /utilizadores/{uid} {
      allow read, write: if request.auth != null && request.auth.uid == uid;
    }
  }
}
```

## Melhorias feitas a partir do feedback do professor

- A verificação deixou de marcar todos os sites como Offline quando o telemóvel fica sem internet.
- Foi acrescentado um health check com o resumo do estado geral.
- A lista passou a mostrar os sites Offline primeiro, com um filtro para ver só esses.
- Os sites passaram a ser guardados no Cloud Firestore, associados à conta, em vez de só no telemóvel.
- Além de sites, a app passou a verificar serviços (portas TCP) e DNS, com a lista agrupada por tipo.
- Foi acrescentada a recuperação da palavra-passe no ecrã de login.
- O botão **+** deixou de ficar por baixo da barra de navegação do telemóvel.
- Extras: validade do certificado SSL, IP do DNS, confirmação antes de apagar e notificação que abre o detalhe do item.

## Como correr o projeto

O ficheiro `app/google-services.json` (configuração do Firebase) não está no repositório, por segurança. Para correr o projeto é preciso criar um projeto Firebase com autenticação por email ativa e uma base de dados Cloud Firestore com as regras acima, e colocar o `google-services.json` na pasta `app`.

## Limitações

- A verificação só corre **com a app aberta**.
- O histórico das medições fica só em memória: perde-se ao fechar a app.
- Se a app for aberta já sem internet, os itens ficam **Por verificar** até haver rede.
- Uma mudança de intervalo só tem efeito depois de acabar a espera que já estava a correr.
- Sites e serviços internos só funcionam se o telemóvel tiver acesso a essa rede.
- Um site com o certificado SSL já expirado aparece Offline (a ligação HTTPS falha), em vez de mostrar o aviso.
- Num item DNS deve escrever-se um nome; um endereço IP aparece sempre Online.
- A notificação encontra o item pelo nome: se houver dois itens com o mesmo nome, abre o primeiro.
- A app usa sempre o modo claro (não tem tema escuro).

## Melhorias futuras

- `WorkManager` para verificar com a app fechada.
- Guardar o histórico no Firestore.
- Só marcar Offline depois de 2 falhas seguidas, para evitar falsos alarmes.
- Editar sites.
- Tema escuro.

## Uso de inteligência artificial

Este trabalho foi desenvolvido com apoio de IA (Claude, da Anthropic). A IA propôs o código passo a passo e explicou cada parte. Eu escrevi o código no projeto, testei cada passo no emulador e no telemóvel, decidi as alterações e fiz os commits.
