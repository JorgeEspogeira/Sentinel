# Sentinela

App Android que verifica se uma lista de sites está online ou offline, com histórico e gráfico dos tempos de resposta.

- **Autor:** Jorge Espogeira (A046409)
- **Unidade curricular:** Computação Móvel, Universidade da Maia (UMAIA)
- **Tecnologias:** Kotlin, Jetpack Compose (Material 3), Firebase Authentication, Cloud Firestore, Android Studio

## O que faz

- Login com email e palavra-passe (Firebase Authentication).
- Mantém uma lista de sites e mostra se cada um está **Online** (verde) ou **Offline** (vermelho).
- Os sites ficam guardados na conta, no **Cloud Firestore**: aparecem iguais em qualquer telemóvel onde se entre com a mesma conta.
- Verifica os sites sozinha, de 15, 30 ou 60 em 60 segundos (escolhido nas Definições).
- Mostra os sites **Offline primeiro** e tem um filtro **Todos | Só Offline**.
- Tem um **health check** no topo da lista: quantos sites estão online, se o telemóvel tem internet e a hora da última verificação.
- Se o telemóvel não tiver internet, não verifica nada, para não marcar todos os sites como Offline.
- Envia uma **notificação** quando um site passa de Online para Offline.
- No detalhe de um site mostra o tempo de resposta, um **gráfico de barras** e as últimas 20 medições.

## Ecrãs

1. **Login**: entrar ou criar conta, com mensagens de erro em português.
2. **Lista de sites**: health check com o número de sites online, filtro Todos / Só Offline, cartões com uma bolinha verde ou vermelha (fundo rosado quando o site está Offline), caixote do lixo para apagar, roda dentada para as Definições e botão redondo **+** para adicionar.
3. **Novo site**: nome e URL, com aviso se faltar algum campo.
4. **Detalhe do site**: estado, tempo de resposta, gráfico de barras (as medições Offline aparecem a vermelho) e lista de medições.
5. **Definições**: intervalo de verificação (15 / 30 / 60 s) e terminar sessão.

## Requisitos da cadeira

| Requisito | Como é cumprido |
|---|---|
| Mais que um ecrã | 5 ecrãs, com a troca feita pela variável `ecra` no `MainActivity` |
| Acesso à internet | `HttpURLConnection` faz um pedido a cada site |
| Armazenamento | Cloud Firestore (na cloud): lista de sites de cada conta. `SharedPreferences` (no telemóvel): intervalo de verificação |

## Estrutura do código (`pt.umaia.sentinela`)

| Ficheiro | Função |
|---|---|
| `MainActivity.kt` | Login, estado da app, troca de ecrãs e carregamento dos sites depois do login |
| `LoginScreen.kt` | Ecrã de login (Firebase) |
| `ListaSitesScreen.kt` | Ecrã da lista, health check, filtro e `data class Site` |
| `AdicionarSiteScreen.kt` | Ecrã para adicionar um site |
| `DetalheSiteScreen.kt` | Ecrã de detalhe com o gráfico (`Canvas`) |
| `DefinicoesScreen.kt` | Ecrã de definições |
| `Verificacao.kt` | Verificação dos sites e da internet do telemóvel |
| `Armazenamento.kt` | Guardar e ler os sites (Firestore) e o intervalo (`SharedPreferences`) |
| `Notificacoes.kt` | Notificação de site offline |

## Como funciona a verificação

1. Antes de verificar, a app confirma se o telemóvel tem internet (`ConnectivityManager`). Se não tiver, salta essa volta.
2. Para cada site faz um pedido HTTP com limite de 5 segundos. Se o URL não tiver `https://`, é acrescentado.
3. Código HTTP entre 200 e 399 = Online. Qualquer outro código ou erro = Offline.
4. Mede o tempo de resposta e guarda as últimas 20 medições.
5. Se um site estava Online e passou a Offline, mostra uma notificação.
6. A verificação corre numa `Thread` à parte, porque o Android não deixa usar a internet na tarefa principal. Repete com `while (true)` e `Thread.sleep()` com o intervalo escolhido.

## Como os dados são guardados

- Cada conta tem um documento no Firestore: `utilizadores/<id da conta>`, com um campo `sites` (lista de nome e URL).
- O estado (Online/Offline) e o histórico não são guardados: são medidos pela app.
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

## Como correr o projeto

O ficheiro `app/google-services.json` (configuração do Firebase) não está no repositório, por segurança. Para correr o projeto é preciso criar um projeto Firebase com autenticação por email ativa e uma base de dados Cloud Firestore com as regras acima, e colocar o `google-services.json` na pasta `app`.

## Limitações

- A verificação só corre **com a app aberta**.
- O histórico das medições fica só em memória: perde-se ao fechar a app.
- Se a app for aberta já sem internet, os sites aparecem Offline até haver rede e serem verificados.
- Uma mudança de intervalo só tem efeito depois de acabar a espera que já estava a correr.
- Sites internos só funcionam se o telemóvel tiver acesso a essa rede.
- A app usa sempre o modo claro (não tem tema escuro).

## Melhorias futuras

- `WorkManager` para verificar com a app fechada.
- Guardar o histórico no Firestore.
- Só marcar Offline depois de 2 falhas seguidas, para evitar falsos alarmes.
- Editar sites.
- Tema escuro.

## Uso de inteligência artificial

Este trabalho foi desenvolvido com apoio de IA (Claude, da Anthropic). A IA propôs o código passo a passo e explicou cada parte. Eu escrevi o código no projeto, testei cada passo no emulador e no telemóvel, decidi as alterações e fiz os commits.