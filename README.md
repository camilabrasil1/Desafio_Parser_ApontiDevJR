# Quake Log Parser & API REST

Aplicação em **Java puro** para parsear logs de partidas do Quake 3 Arena, gerar estatísticas no console e expor os dados via **API REST nativa** (sem dependências externas).

---

## Como Executar

### Pré-requisitos
* Java JDK 17+
* Arquivo `games.log` na raiz do projeto

### Pela IDE
Execute a classe `src/Main.java`.

### Pelo Terminal
```bash
javac -d out/production/Desafio_Parser_ApontiDevJR -sourcepath src src/Main.java
java -cp out/production/Desafio_Parser_ApontiDevJR Main
```
## Regras de Negócio e Solução

* **Arquitetura Modular:** Separação clara entre `model`, `parser`, `service` e `repository`.
* **Regex & Streaming:** Leitura linha a linha do log capturando `InitGame`, `Kill:` e `ShutdownGame:`.
* **Regras de Morte:**
  * **Abate normal:** Assassino ganha +1 kill e contabiliza a arma.
  * **`<world>` ou Suicídio:** Vítima perde -1 kill (o `<world>` não entra como jogador).
* **Armazenamento:** `GameRepository` mantém os dados indexados em memória com busca em tempo $O(1)$.

## Endpoints da API (Porta `8080`)

| Método | Rota | Descrição |
| :--- | :--- | :--- |
| `GET` | `/games` | Retorna o resumo de todas as partidas em JSON |
| `GET` | `/games/{id}` | Retorna os detalhes de uma partida específica (ex: `/games/1`) |

### Exemplo de Resposta (`GET /games/1`):

```json
{
  "game_1": {
    "total_kills": 0,
    "players": ["Isgalamido"],
    "kills": {"Isgalamido": 0},
    "kills_by_means": {}
  }
}
```
### Tratamento de Erros:

* `404 Not Found`: ID inexistente (`/games/999`).
* `400 Bad Request`: ID inválido não numérico (`/games/abc`).
* `405 Method Not Allowed`: Métodos diferentes de `GET`.
