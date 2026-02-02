package pri.mentos.campus.chat;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import pri.mentos.campus.knowledge.RagQueryService;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 对话业务层：RAG 检索 + LLM 问答（普通 / SSE 流式）。
 */
@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatClient.Builder chatClientBuilder;
    private final RagQueryService ragQueryService;

    private static final int RAG_TOP_K = 5;

    /**
     * 普通 RAG 问答，返回答案与出处。
     */
    public Map<String, Object> ask(String question) {
        List<Document> docs = ragQueryService.search(question, RAG_TOP_K);
        String context = docs.stream()
                .map(d -> getDocumentText(d))
                .collect(Collectors.joining("\n\n"));

        ChatClient client = chatClientBuilder.build();
        String answer = client.prompt()
                .user(u -> u.text("根据以下参考资料回答用户问题。若无法从资料中得到答案，请说明。\n\n参考资料：\n" + context + "\n\n用户问题：" + question))
                .call()
                .content();

        return Map.of(
                "answer", answer,
                "sources", docs.stream()
                        .map(d -> {
                            String content = getDocumentText(d);
                            return Map.<String, Object>of(
                                    "content", content.substring(0, Math.min(200, content.length())),
                                    "metadata", d.getMetadata()
                            );
                        })
                        .collect(Collectors.toList())
        );
    }

    private static String getDocumentText(Document d) {
        String text = d.getText();
        return text != null ? text : "";
    }

    /**
     * SSE 流式 RAG 问答：先发检索事件，再发来源，再流式输出回答。
     */
    public void stream(String question, SseEmitter emitter) {
        try {
            emitter.send(SseEmitter.event().name("search").data("正在检索知识库…"));

            List<Document> docs = ragQueryService.search(question, RAG_TOP_K);
            String context = docs.stream()
                    .map(ChatService::getDocumentText)
                    .collect(Collectors.joining("\n\n"));

            emitter.send(SseEmitter.event().name("sources").data(
                    docs.stream()
                            .map(d -> Map.of("content", getDocumentText(d), "metadata", d.getMetadata()))
                            .collect(Collectors.toList())
            ));
            emitter.send(SseEmitter.event().name("thinking").data("正在生成回答…"));

            ChatClient client = chatClientBuilder.build();
            StringBuilder full = new StringBuilder();
            Flux<String> flux = client.prompt()
                    .user("根据以下参考资料回答用户问题。\n\n参考资料：\n" + context + "\n\n用户问题：" + question)
                    .stream()
                    .content();
            flux.doOnNext(token -> {
                        full.append(token);
                        try {
                            emitter.send(SseEmitter.event().name("content").data(token));
                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }
                    })
                    .doOnComplete(() -> {
                        try {
                            emitter.send(SseEmitter.event().name("done").data(full.toString()));
                            emitter.complete();
                        } catch (Exception e) {
                            emitter.completeWithError(e);
                        }
                    })
                    .doOnError(emitter::completeWithError)
                    .blockLast();
        } catch (Exception e) {
            emitter.completeWithError(e);
        }
    }
}
