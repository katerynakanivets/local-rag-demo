# Local RAG Demo

Ask questions about the handbook of Linden Workshop, a fictional community makerspace. The demo uses Java 21, Spring Boot, Spring AI and local Ollama models. It answers through a REST API and returns the names of the handbook articles it retrieved.

## Run locally

Install JDK 21+, Maven and [Ollama](https://ollama.com/download). Start the Ollama app or run `ollama serve` in a separate terminal, then run:

```sh
ollama pull qwen2.5:1.5b
ollama pull nomic-embed-text
mvn spring-boot:run
```

The app listens on `127.0.0.1:8080`. It embeds the sample articles at startup, so Ollama and the embedding model must be available before you start Spring Boot.

```sh
curl -sS http://127.0.0.1:8080/api/questions \
  -H 'Content-Type: application/json' \
  -d '{"question":"How many hand tools can I borrow at once?"}'
```

The handbook answer is three hand tools. Look for `tool-loans.md` in `retrievedSources`. If you ask about a topic outside the handbook, such as the distance to the Moon, the app is designed to say it couldn't find the information.

## Example run

The terminal capture shows two actual requests against the app. The first finds the handbook's tool-loan limit, and the second asks about something outside the handbook. The capture uses port 18080. The commands above use the default port 8080.

![Terminal output showing the handbook answer, its source, and the fallback for an unrelated question](docs/rag-demo.png)

## How it works

1. Load the original Markdown articles in `src/main/resources/knowledge/`. Each short article is one retrieval unit.
2. Embed the articles with Ollama and store them in Spring AI's in-memory vector store.
3. For each question, retrieve up to three articles by cosine similarity, applying a minimum score.
4. Send those excerpts to the chat model and return its answer alongside the retrieved filenames. If no article passes the similarity cutoff, return a fallback without calling the chat model.

`retrievedSources` lists the excerpts supplied to the model. The answer's wording can vary, and the model can still make mistakes.

Set `OLLAMA_CHAT_MODEL`, `OLLAMA_EMBEDDING_MODEL`, `OLLAMA_BASE_URL` or `RAG_SIMILARITY_THRESHOLD` in your environment to override the defaults. Restart the app after editing the handbook or changing the embedding model.
