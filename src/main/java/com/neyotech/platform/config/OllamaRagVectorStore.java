package com.neyotech.platform.config;

import org.springframework.ai.ollama.OllamaEmbeddingModel;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.ai.ollama.api.OllamaEmbeddingOptions;
import org.springframework.ai.ollama.management.ModelManagementOptions;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore.PgDistanceType;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore.PgIndexType;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class OllamaRagVectorStore implements InitializingBean {

    private final PgVectorStore delegate;

    public OllamaRagVectorStore(
            JdbcTemplate jdbcTemplate,
            OllamaApi ollamaApi,
            @Value("${app.rag.ollama.embedding-model:nomic-embed-text}") String embeddingModel,
            @Value("${app.rag.ollama.dimensions:768}") int dimensions,
            @Value("${app.rag.ollama.table-name:vector_store_ollama}") String tableName) {
        OllamaEmbeddingModel ollamaEmbeddingModel = OllamaEmbeddingModel.builder()
                .ollamaApi(ollamaApi)
                .options(OllamaEmbeddingOptions.builder().model(embeddingModel).build())
                .modelManagementOptions(ModelManagementOptions.defaults())
                .build();

        this.delegate = PgVectorStore.builder(jdbcTemplate, ollamaEmbeddingModel)
                .vectorTableName(tableName)
                .dimensions(dimensions)
                .distanceType(PgDistanceType.COSINE_DISTANCE)
                .indexType(PgIndexType.HNSW)
                .initializeSchema(true)
                .build();
    }

    public PgVectorStore getVectorStore() {
        return this.delegate;
    }

    @Override
    public void afterPropertiesSet() {
        this.delegate.afterPropertiesSet();
    }
}
