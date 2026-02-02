package pri.mentos.campus.knowledge;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * RAG 检索服务：根据用户问题检索知识库并返回带出处的文档。
 * 满足需求：RAG 检索需提供原始出处（如来自办事指南第 45 页）。
 */
@Service
public class RagQueryService {

    private final VectorStore vectorStore;

    public RagQueryService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    /**
     * 相似度检索，返回文档列表（含 metadata 出处信息）。
     *
     * @param query 用户问题
     * @param topK  返回条数
     * @return 文档列表，便于上层拼装“来自 xxx 页/来源”的引用
     */
    public List<Document> search(String query, int topK) {
        SearchRequest request = SearchRequest.builder().query(query).topK(topK).build();
        return vectorStore.similaritySearch(request);
    }

    /**
     * 带出处描述的检索结果（简化版，便于 SSE 流式展示“正在搜索…”）。
     */
    public List<String> searchWithSourceHint(String query, int topK) {
        List<Document> docs = search(query, topK);
        return docs.stream()
                .map(d -> {
                    Object page = d.getMetadata().get("page");
                    Object source = d.getMetadata().get("source");
                    String hint = source != null ? source.toString() : "knowledge";
                    if (page != null) {
                        hint = hint + " 第 " + page + " 页";
                    }
                    return "【" + hint + "】 " + d.getText();
                })
                .collect(Collectors.toList());
    }
}
