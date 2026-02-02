package pri.mentos.campus;

import com.alibaba.cloud.ai.dashscope.spec.DashScopeModel;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.ai.deepseek.DeepSeekChatOptions;
import org.springframework.ai.deepseek.api.DeepSeekApi;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Spring Test 示例：启动上下文，验证应用能正常加载。
 */
@SpringBootTest
class CampusOracleApplicationTests {

    @Autowired
    private ChatClient.Builder chatClientBuilder;
    @Autowired
    private EmbeddingModel embeddingModel;
    @Test
    void contextLoads() {
        ChatClient chatClient = chatClientBuilder.build();
        String content = chatClient.prompt().user("你好啊,你是哪家的模型").call().content();
        QuestionAnswerAdvisor.builder(SimpleVectorStore.builder(embeddingModel).build())
                .searchRequest(SearchRequest.builder().topK(4).similarityThreshold(0.6).build())
                .build();
        System.out.println(content);
    }
}
