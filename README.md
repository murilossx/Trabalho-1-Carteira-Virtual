# Carteira Virtual 💰

Trabalho 1 – DS151 Desenvolvimento para Dispositivos Móveis (UFPR, 2026/2).

Aplicativo Android de carteira virtual: depósito em reais, lista dos recursos em cada moeda e conversão entre Real, Dólar, Euro, Bitcoin e Ethereum usando a cotação em tempo real da [AwesomeAPI](https://docs.awesomeapi.com.br/api-de-moedas).

## Integrantes

| Nome | GRR |
|---|---|
|  |  |
|  |  |
|  |  |
|  |  |

## Funcionalidades

- **Tela inicial:** saldo em R$ e acesso a Depositar, Listar Recursos e Converter.
- **Depositar:** adiciona um valor em R$ à carteira.
- **Listar Recursos:** mostra o valor que o usuário tem em cada moeda.
- **Converter:** converte um valor de uma moeda para outra pela cotação atual, conferindo antes se há saldo suficiente.

Os valores ficam salvos no aparelho com SQLite.

## Tecnologias

- Kotlin, minSdk 29
- SQLite (SQLiteOpenHelper + DAO)
- RecyclerView
- Retrofit + Gson
- Corrotinas

## API utilizada

AwesomeAPI: `https://economia.awesomeapi.com.br/`

- `json/last/USD-BRL,EUR-BRL,BTC-BRL,ETH-BRL` para as cotações em reais

## Como executar

1. Clone o repositório.
2. Abra o projeto no Android Studio.
3. Aguarde a sincronização do Gradle.
4. Execute o app em um emulador ou dispositivo com Android 10 (API 29) ou superior.
