package pri.mentos.campus.parser;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import pri.mentos.campus.common.BaseResponse;
import pri.mentos.campus.exception.BusinessException;
import pri.mentos.campus.exception.ErrorCode;
import java.io.File;
import java.io.IOException;


/**
 * pdf预处理
 */
@Slf4j
@RestController
@RequestMapping("/parser")
@RequiredArgsConstructor
public class ParserController {

    @Autowired
    private Pdf2MdService pdf2MdService;
    private final String CONTENT_TYPE_STREAM = "application/octet-stream";

    @PostMapping(value = "/upload", consumes = "multipart/form-data")
    public BaseResponse<?> uploadPdf(@RequestParam("file") MultipartFile file) {
        log.info("上传pdf");
        if(file.isEmpty()) throw new BusinessException(ErrorCode.NOT_FOUND_ERROR,"上传的文件为空");
        if (!file.getContentType().equals(CONTENT_TYPE_STREAM) ) throw new BusinessException(ErrorCode.NOT_FOUND_ERROR,"上传文件只支持pdf");
        pdf2MdService.upload(file);
        return BaseResponse.success();
    }
    @GetMapping("/pdf2md")
    public BaseResponse<?> pdf2md(@RequestParam Long id){
        log.info("pdf转md：{}",id);
        pdf2MdService.parse2Md(id);
        return BaseResponse.success();
    }
}
