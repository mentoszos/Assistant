package pri.mentos.campus.knowledge;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 知识注入 REST：众包情报（用户手动输入情报）。
 */
@RestController
@RequestMapping("/api/knowledge")
@RequiredArgsConstructor
public class KnowledgeController {

    private final KnowledgeInjectionService knowledgeInjectionService;

    /**
     * 用户手动注入情报（众包情报共享）。
     * 请求体示例：{ "content": "某办公室最近装修不办公", "metadata": {} }
     */
    @PostMapping("/inject")
    public ResponseEntity<Map<String, String>> inject(@RequestBody Map<String, Object> body) {
        String content = (String) body.get("content");
        @SuppressWarnings("unchecked")
        Map<String, Object> metadata = (Map<String, Object>) body.getOrDefault("metadata", Map.of());
        if (content == null || content.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "content 不能为空"));
        }
        knowledgeInjectionService.injectUserTip(content, metadata);
        return ResponseEntity.ok(Map.of("status", "ok", "message", "情报已注入知识库"));
    }
}
