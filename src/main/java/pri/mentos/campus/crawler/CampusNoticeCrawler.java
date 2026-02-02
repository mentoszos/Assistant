package pri.mentos.campus.crawler;

import pri.mentos.campus.knowledge.KnowledgeInjectionService;
import org.springframework.ai.document.Document;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 官网情报动态注入（动态 RAG）：每日自动爬取学校官网公告栏，将最新通知、讲座信息注入知识库。
 * 对应需求：每日自动爬取学校官网公告栏。
 */
@Component
public class CampusNoticeCrawler {

    private final KnowledgeInjectionService knowledgeInjectionService;

    @Value("${campus.crawler.enabled:true}")
    private boolean enabled;

    @Value("${campus.crawler.base-url:}")
    private String baseUrl;

    @Value("${campus.crawler.notice-path:/notice}")
    private String noticePath;

    public CampusNoticeCrawler(KnowledgeInjectionService knowledgeInjectionService) {
        this.knowledgeInjectionService = knowledgeInjectionService;
    }

    /**
     * 定时任务：每日执行（cron 可在 application.yml 覆盖）。
     */
    @Scheduled(cron = "${campus.crawler.cron:0 0 6 * * ?}")
    public void crawlAndInject() {
        if (!enabled || baseUrl == null || baseUrl.isBlank()) {
            return;
        }
        List<Document> notices = fetchNotices();
        if (!notices.isEmpty()) {
            knowledgeInjectionService.injectDocuments(notices);
        }
    }

    /**
     * 爬取公告列表并转为 Document（source=web）。
     * 具体实现可接入 Jsoup/WebClient 等，此处为骨架。
     */
    private List<Document> fetchNotices() {
        // TODO: 使用 WebClient 或 Jsoup 请求 baseUrl + noticePath，解析 HTML，提取标题+摘要
        // 返回 List<Document>，每个 Document metadata 含 source=web、url、title、date 等
        return List.of(
                new Document("【官网公告骨架】最近学术讲座与通知将在此注入。", Map.of("source", "web", "title", "placeholder"))
        );
    }
}
