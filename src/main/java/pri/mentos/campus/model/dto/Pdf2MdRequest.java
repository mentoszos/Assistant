package pri.mentos.campus.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Pdf2MdRequest {
    // 必填：上传的 PDF 或图片文件数组
    private MultipartFile[] files;

    // 必填：解析结果存放的本地目录（容器内路径）
    private String output_dir = "/root/output";

    // 选填：语言列表，例如 ["ch"] 或 ["en"]
    private List<String> lang_list = List.of("ch");

    // 选填：解析引擎，建议 "vlm-auto-engine" 或 "pipeline"
    private String backend = "vlm-auto-engine";

    // 选填：解析方式，"auto", "txt", "ocr"
    private String parse_method = "auto";

    // 选填：是否开启公式解析
    private boolean formula_enable = true;

    // 选填：是否开启表格解析
    private boolean table_enable = true;

    // 选填：是否直接在响应中返回 Markdown 内容
    private boolean return_md = false;

    // 选填：是否返回 ZIP 压缩包
    private boolean response_format_zip = false;

    // 选填：起始页码（从 0 开始）
    private Integer start_page_id;

    // 选填：结束页码
    private Integer end_page_id;
    private String server_url = " http://127.0.0.1:30000";
    // 其他返回控制参数（默认可设为 false）
    private boolean return_middle_json = false;
    private boolean return_model_output = false;
    private boolean return_content_list = false;
    private boolean return_images = false;
}