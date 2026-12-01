package dev.fieldnotes.rag;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.Resource;

@SpringBootApplication
public class LocalRagApplication {

    public static void main(String[] args) {
        SpringApplication.run(LocalRagApplication.class, args);
    }

    @Bean
    VectorStore knowledgeIndex(EmbeddingModel embeddingModel,
            @Value("classpath:/knowledge/*.md") Resource[] articles) throws IOException {
        List<Document> documents = new ArrayList<>();
        for (Resource article : articles) {
            String content = article.getContentAsString(StandardCharsets.UTF_8);
            documents.add(Document.builder()
                    .text(content)
                    .metadata("source", article.getFilename())
                    .build());
        }

        if (documents.isEmpty()) {
            throw new IllegalStateException("No Markdown articles found in the knowledge folder.");
        }
        VectorStore index = SimpleVectorStore.builder(embeddingModel).build();
        index.add(documents);
        return index;
    }
}
