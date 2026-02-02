package pri.mentos.campus.parser;

import org.springframework.web.multipart.MultipartFile;

public interface Pdf2MdService {
    void upload(MultipartFile multipartFile);

    void parse2Md(Long pdfRecordId);
}
