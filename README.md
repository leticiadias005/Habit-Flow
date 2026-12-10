# HabitFlow

Aplicativo Android para acompanhar hábitos diários (beber água, ler, meditar,
etc.). O objetivo é **ajudar a pessoa a visualizar seus pequenos hábitos do dia,
marcar os que já cumpriu e consultar os detalhes de cada um**.

Nesta versão final, toda a interface é feita em **Jetpack Compose** (sem layouts
XML), em uma **única `Activity`**, com navegação por **Navigation 3**, estado
gerenciado por **`ViewModel`**, operações assíncronas com **coroutines** e dados
lidos/gravados com **`kotlinx.serialization`**.

> **Dados sensíveis:** o app não usa API, banco remoto, chaves nem senhas. Por isso
> **não é necessário nenhum arquivo `secrets.properties`** para compilar e rodar.
> O app também não escreve nada no Logcat (nenhuma chamada a `Log`).

## Telas e fluxo

1. **Boas-vindas** (`WelcomeScreen`) → toque em "Começar".
2. **Lista de hábitos** (`HabitListScreen`) → carrega os hábitos (com *loading*),
   mostra o progresso do dia, filtros (`LazyRow`) e a lista (`LazyColumn`). Marcar
   o checkbox atualiza a tela na hora; tocar no hábito abre os detalhes.
3. **Detalhes do hábito** (`HabitDetailScreen`) → descrição, meta semanal, lembrete
   e situação de hoje, com botão para marcar/desmarcar.

## Pré-requisitos

- **Android Studio** recente (Meerkat 2024.3.1 ou mais novo), com **Android SDK 36**
  instalado (SDK Manager).
- **JDK 17** (o JDK embutido do Android Studio serve).
- Internet na primeira sincronização, para baixar o Gradle 8.11.1 e as dependências.
- Emulador ou aparelho com **Android 8.0 (API 26) ou superior**.

## Como compilar e executar

1. Clone o repositório:
   ```bash
   git clone https://github.com/leticiadias005/Habit-Flow.git
   ```
2. No Android Studio, use **File → Open** e selecione a pasta do projeto. O Android
   Studio cria sozinho o `local.properties` (caminho do SDK); ele **não** é
   versionado.
3. Aguarde o *Gradle Sync* terminar.
4. Selecione um emulador/aparelho e clique em **Run ▶** (configuração `app`).

Pela linha de comando (com `ANDROID_HOME` configurado):
```bash
./gradlew assembleDebug
```

## Como testar os estados da lista

| Estado | Como ver |
|---|---|
| **Loading** | Ao abrir a lista (há ~1,2 s de latência simulada) e ao tocar em recarregar (ícone ↻). |
| **Success** | Depois do carregamento. |
| **Lista vazia** | Filtro **Concluídos** sem nenhum hábito marcado, ou filtro **Pendentes** com tudo marcado. Também aparece se `habits.json` for `[]`. |
| **Erro** | Estrague temporariamente o `app/src/main/assets/habits.json` (ex.: apague uma vírgula) e abra a lista; use "Tentar novamente" depois de corrigir. |

## Como os requisitos foram atendidos

| Requisito | Onde está |
|---|---|
| 3 telas conectadas, tudo em Compose, sem XML de layout | `ui/screens/WelcomeScreen.kt`, `HabitListScreen.kt`, `HabitDetailScreen.kt`. Não existe pasta `res/layout`. |
| `LazyRow` / `LazyColumn` | `HabitListScreen.kt`: `LazyRow` com os filtros e `LazyColumn` com os hábitos. |
| `ViewModel` | `ui/HabitViewModel.kt`: expõe `StateFlow<HabitsUiState>`, trata filtro, recarga e marcação de hábitos. |
| Operação assíncrona com coroutines | `data/HabitRepository.kt` (`suspend`, `Dispatchers.IO`, `delay`) chamada em `viewModelScope.launch` no `HabitViewModel`. |
| Feedback para cada estado | `HabitsUiState` (`Loading`, `Error`, `Success`) + lista vazia; telas em `ui/components/StateViews.kt`. Falha ao salvar vira *Snackbar* e a marcação é revertida. |
| Navigation 3 em uma única `Activity` | `navigation/Routes.kt` (chaves `NavKey` serializáveis) e `navigation/HabitFlowApp.kt` (`NavDisplay` + `entryProvider`). Só existe `MainActivity`. |
| Valores opcionais | `Habit.description: String?`, `Habit.reminderTime: String?`, `Habit.weeklyGoal: Int?`; tratados com `?.let`, `?.takeIf` e `?:` na lista e nos detalhes. |
| `kotlinx.serialization` | Desserializa `assets/habits.json` para `List<Habit>` e serializa/desserializa o progresso do dia (`HabitProgress`) em `SharedPreferences`. Chaves de navegação também são `@Serializable`. |
| Dados sensíveis fora do repositório e dos logs | Nenhum segredo no projeto; `.gitignore` bloqueia `local.properties`, `secrets.properties`, `.env` e keystores; sem uso de `Log`. |

## Decisões técnicas

- **Uma `Activity` e Navigation 3**: o back stack é uma lista (`rememberNavBackStack`)
  de chaves `@Serializable`, então sobrevive à rotação e à recriação do processo.
  Ao tocar em "Começar", a boas-vindas é removida do back stack.
- **Um `ViewModel` compartilhado**: como as três telas usam o mesmo conjunto de
  hábitos, um único `HabitViewModel` (escopo da `Activity`) é a fonte da verdade.
  A tela de detalhes recebe só o `habitId` na rota e busca o hábito no estado.
- **Estado como `sealed interface`**: `Loading`, `Error` e `Success` tornam
  impossível mostrar a lista e o erro ao mesmo tempo.
- **Atualização otimista**: o checkbox muda na hora; se a gravação falhar, o
  `ViewModel` reverte e avisa por Snackbar.
- **Persistência leve**: o progresso é salvo como JSON em `SharedPreferences` com a
  data do dia, então as marcações zeram automaticamente no dia seguinte.
- **`Mutex` no repositório**: evita que duas gravações simultâneas se sobrescrevam.
- **Json tolerante**: `ignoreUnknownKeys` e `coerceInputValues` (categoria
  desconhecida vira `OTHER`, como no hábito 6 do `habits.json`).

## Estrutura de pastas

```
app/src/main/
├── assets/habits.json          # dados dos hábitos (desserializados no app)
├── java/com/example/habitflow/
│   ├── MainActivity.kt         # única Activity
│   ├── model/                  # Habit, HabitCategory
│   ├── data/                   # HabitRepository, HabitProgress, AppJson
│   ├── ui/                     # HabitViewModel, HabitsUiState
│   │   ├── components/         # Loading / Error / Empty / Snackbar
│   │   ├── screens/            # Welcome, HabitList, HabitDetail
│   │   └── theme/              # tema Material 3
│   └── navigation/             # Routes (NavKey) e HabitFlowApp (NavDisplay)
└── res/                        # strings, tema da janela e ícone (sem layouts)
```
