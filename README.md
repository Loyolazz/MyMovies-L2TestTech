# MyMovies

App Android feito em Kotlin/Compose que consome a API do TMDb para listar filmes populares, permitir busca e deixar o usuário controlar o que já viu ou pretende ver.

## Funcionalidades principais

- **Catálogo com scroll infinito**: a tela Home carrega os populares do TMDb e puxa novas páginas quando chega no fim da lista.
- **Busca**: o campo de pesquisa troca a lista para resultados filtrados no servidor, também com paginação.
- **Gestão pessoal**: é possível marcar cada filme como "Assistido" ou "Quero ver", além de agendar um horário. Esses dados ficam guardados localmente com Room.
- **Tela de gerenciamento**: seção dedicada mostra três blocos (assistidos, quero assistir e agendados).
- **Integração com agenda**: quando existe agendamento salvo, dá para criar um evento no app de calendário do aparelho.
- **Modo escuro manual**: botão no topo alterna entre o tema claro e tema dark.

## Configurando a chave da API

Crie um arquivo `local.properties` ou utilize a linha de comando para informar a chave do TMDb:

```
TMDB_API_KEY="sua_chave_aqui"
```

Ao rodar o Gradle o valor é injetado em `BuildConfig.TMDB_API_KEY` automaticamente.
