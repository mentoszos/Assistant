package pri.mentos.campus.knowledge;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 知识注入服务：对应技术文档 3.1。
 * - 用户手动注入（众包情报，source=user）
 * - 与 PDF/爬虫注入共用同一 VectorStore，通过 metadata 区分来源。
 */
@Service
public class KnowledgeInjectionService {

    private final VectorStore vectorStore;

    public KnowledgeInjectionService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    /**
     * 处理用户手动注入的信息（众包情报），metadata 中建议带 source=user。
     */
    public void injectUserTip(String content, Map<String, Object> metadata) {
        if (metadata != null && !metadata.containsKey("source")) {
            metadata = new java.util.HashMap<>(metadata);
            metadata.put("source", "user");
        } else if (metadata == null) {
            metadata = Map.of("source", "user");
        }
        Document doc = new Document(content, metadata);
        vectorStore.add(List.of(doc));
    }

    /**
     * 通用文档注入，由调用方指定 source（如 guide / web / user）。
     */
    public void injectDocuments(List<Document> documents) {
        vectorStore.add(documents);
    }
}
