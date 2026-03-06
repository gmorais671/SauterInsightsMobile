# Sauter Insights Mobile 📈

Projeto Android nativo desenvolvido em **Kotlin** para consulta de cotações de ações em tempo real, utilizando a API Alpha Vantage. O projeto segue os mais altos padrões de engenharia de software mobile.

## 🚀 Tecnologias e Arquitetura
- **Clean Architecture**: Separação clara de responsabilidades (Data, Domain, Presentation).
- **MVVM (Model-View-ViewModel)**: Padrão de arquitetura de UI.
- **Jetpack Compose**: UI moderna e declarativa.
- **Hilt (Dagger)**: Injeção de dependência robusta.
- **Coroutines & Flow**: Gerenciamento de concorrência e fluxos de dados reativos.
- **Retrofit & OkHttp**: Consumo de APIs REST com logs de rede.
- **Room Database**: Persistência local para suporte **Offline-first**.
- **Firebase Crashlytics**: Monitoramento de estabilidade e erros non-fatal.

## 🛠️ Funcionalidades
- [x] Busca de cotações por Ticker (ex: AAPL, PETR4).
- [x] Cache local automático (Offline-first).
- [x] Tratamento de erros com feedback visual.
- [x] Monitoramento de falhas em tempo real.

## 📦 Como rodar o projeto
1. Clone o repositório.
2. Adicione sua chave da Alpha Vantage no `StockRepositoryImpl`.
3. Certifique-se de ter o arquivo `google-services.json` na pasta `/app`.
4. Build & Run via Android Studio.

## 🧪 CI/CD
Este projeto utiliza **GitHub Actions** para integração contínua, garantindo que cada Push ou Pull Request passe pelos processos de build e testes unitários automaticamente.