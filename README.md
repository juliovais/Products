# Products

O projeto usa Jetpack Compose com Material Design 3, MVVM, Hilt, Room, Retrofit, Moshi, Kotlin Coroutines/Flow, StateFlow e Navigation Compose com rotas type-safe.

## Requisitos

- Android Studio Panda 4 | 2025.3.4 Patch 1

## Compilação

Gerar APK de debug:

Windows:

```powershell
.\gradlew.bat assembleDebug
```

macOS/Linux:

```powershell
./gradlew assembleDebug
```

## Funcionalidades implementadas

- Funcionalidade 1 – Listagem local com paginação
- Funcionalidade 2 – Pesquisa avançada
- Funcionalidade 3 – Detalhe do produto

### 1. Listagem local com paginação
- A integração de rede é feita com Retrofit e Moshi através de ProductsApi.
- A sincronização usa paginação com limit e skip.
- Os produtos recebidos são guardados localmente em Room, na base de dados products.db.
- A listagem lê os dados locais através de Flow, expondo o estado da UI com StateFlow.
- A sincronização arranca em ProductsApplication, num CoroutineScope em Dispatchers.IO.
- Se o download for interrompido, o próximo arranque continua a sincronização a partir da quantidade de produtos já guardada localmente.
- Produtos já persistidos não são descarregados novamente. A sincronização avança usando a contagem local como skip.

Em ecrãs compactos, a listagem é apresentada como lista. Em larguras maiores, a UI adapta-se para grelha usando WindowWidthSizeClass.

### 2. Pesquisa avançada

O ecrã de listagem inclui pesquisa em tempo real.

A normalização da pesquisa é feita no ProductListViewModel com Normalizer, remoção de diacríticos e conversão para lowercase com Locale.ROOT. Os termos digitados são separados por espaços e todos devem existir no texto normalizado do produto.

Foi utilizado um StateFlow com combine entre a lista de produtos e o campo de pesquisa. Dessa maneira, o Composable observa apenas uma fonte de dados que é atualizada sempre que qualquer um desses valores é alterado.

### 3. Detalhe do produto

Ao selecionar um item da listagem, a aplicação navega para o detalhe do produto usando Navigation Compose com rotas type-safe.

A imagem principal é carregada com Coil a partir do thumbnail recebido da API. No layout compacto e médio, a imagem fica no topo do conteúdo e acompanha o scroll. Em layouts expandidos, o detalhe adapta-se para uma composição em duas colunas, com a imagem ocupando a área lateral disponível.

### Arquitetura

O projeto segue uma separação simples em camadas:

- data: acesso remoto, persistência local, DTOs, entidades Room e implementação do repository.
- domain: modelo de domínio e contrato ProductRepository.
- presentation: ViewModels e Composables.
- navigation: rotas tipadas e configuração do NavHost.
- di: módulos Hilt para injeção de dependências.

## Screenshots

### Smartphone
<img src="./phone_list_portrait.png" width="300"/> 
<img src="./phone_list_landscape.png" width="600"/> 
<img src="./phone_detail_portrait.png" width="300"/> 
<img src="./phone_detail_landscape.png" width="300"/>

### Tablet
<img src="./tablet_list.png" width="600"/> 
<img src="./tablet_detail.png" width="600"/>