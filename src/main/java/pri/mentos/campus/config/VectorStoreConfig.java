package pri.mentos.campus.config;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 向量库配置。当未配置 PgVector 时提供内存向量库占位，便于本地开发。
 */
@Configuration
public class VectorStoreConfig {

    /**
     * 若已有 VectorStore（如 Qdrant 自动配置），则不再注册内存实现。
     */
//    @Bean
//    @ConditionalOnMissingBean(VectorStore.class)
//    public VectorStore inMemoryVectorStore(EmbeddingModel embeddingModel) {
//        return new SimpleVectorStore(embeddingModel);
//    }
}
