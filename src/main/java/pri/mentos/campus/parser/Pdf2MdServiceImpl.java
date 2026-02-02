package pri.mentos.campus.parser;

import cn.hutool.core.lang.UUID;
import cn.hutool.http.HttpStatus;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import pri.mentos.campus.model.dto.Pdf2MdRequest;
import pri.mentos.campus.model.entity.MdRecord;
import pri.mentos.campus.model.entity.PdfRecord;
import pri.mentos.campus.exception.BusinessException;
import pri.mentos.campus.exception.ErrorCode;
import pri.mentos.campus.service.MdRecordService;
import pri.mentos.campus.service.PdfRecordService;

import java.io.*;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Service
public class Pdf2MdServiceImpl implements Pdf2MdService{
    private final String UPLOAD_PATH_PREFIX = "D:/code/hhuAssistant/mineru_output/";
    private final String URL = "http://localhost:8000/file_parse";

    @Autowired
    PdfRecordService pdfRecordService;
    @Autowired
    MdRecordService mdRecordService;
    @Autowired
    OkHttpClient httpClient;

    @Override
    public void upload(MultipartFile multipartFile) {
        String uploadPath = UPLOAD_PATH_PREFIX+multipartFile.getOriginalFilename();
        try {
            String fileName = multipartFile.getOriginalFilename();
            LambdaQueryWrapper<PdfRecord> wrapper = new LambdaQueryWrapper<>();
            wrapper.select(PdfRecord::getId).eq(PdfRecord::getFileName,fileName);
            PdfRecord pdfRecord = pdfRecordService.getOne(wrapper);
            if (pdfRecord == null) {
                pdfRecord = new PdfRecord();
                pdfRecord.setFileName(fileName);
                pdfRecord.setIsParse2md(0);
                pdfRecordService.save(pdfRecord);
            }
            else{
                throw new BusinessException(ErrorCode.OPERATION_ERROR,"上传文件失败，或许已有同名文件");
            }
            multipartFile.transferTo(new File(uploadPath));
        } catch (IOException e) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR,"上传文件失败，或许已有同名文件");
        }
    }

    @Override
    @Transactional
    public void parse2Md(Long pdfRecordId) {
        PdfRecord pdfRecord = pdfRecordService.getById(pdfRecordId);
        if (pdfRecord == null) throw new BusinessException(ErrorCode.OPERATION_ERROR,"当前选择的pdf文件不在数据库记录");
        if (pdfRecord.getIsParse2md().intValue() == 1) throw new BusinessException(ErrorCode.OPERATION_ERROR,"正在向量化");
        pdfRecord.setIsParse2md(1);
        pdfRecordService.updateById(pdfRecord);
        MultipartBody.Builder builder = new MultipartBody.Builder();
        Pdf2MdRequest pdf2MdRequest = new Pdf2MdRequest();
        builder.addFormDataPart("output_dir", pdf2MdRequest.getOutput_dir())
                .addFormDataPart("backend", pdf2MdRequest.getBackend())
                .addFormDataPart("parse_method", pdf2MdRequest.getParse_method())
                .addFormDataPart("server_url", pdf2MdRequest.getServer_url().trim()) // 自动去掉定义的空格

                // --- 语言列表：根据你要求的格式拼接成 "ch" ---
                .addFormDataPart("lang_list", "ch")
                // --- 布尔值转换：必须转为 "true"/"false" 字符串 ---
                .addFormDataPart("formula_enable", "true")
                .addFormDataPart("table_enable", "true")
                .addFormDataPart("return_md", "true")
                .addFormDataPart("response_format_zip", "true")
                .addFormDataPart("return_middle_json", "false")
                .addFormDataPart("return_model_output", "false")
                .addFormDataPart("return_content_list","false")
                .addFormDataPart("return_images", "true")
                .setType(MultipartBody.FORM);
        File pdfFile = new File(UPLOAD_PATH_PREFIX+pdfRecord.getFileName());
        builder.addFormDataPart("files",pdfRecord.getFileName(),RequestBody.create(pdfFile, MediaType.parse("application/pdf")));
        MultipartBody multipartBody = builder.build();
        Request request = new Request.Builder()
                .url(URL)
                .post(multipartBody)
                .build();
        try {
            Response res = httpClient.newCall(request).execute();
            if (res.code() == 200){
                // 此时 responseBody 是 ZIP 文件的内容
                InputStream is = res.body().byteStream();

                String fileName = pdfRecord.getFileName();
                String destDirPath = "D:/code/hhuAssistant/mineru_output/"+fileName.substring(0,fileName.length()-4)+"/";
                File folder = new File(destDirPath);
                if (!folder.exists()) {
                    // mkdirs() 会自动创建所有不存在的父文件夹（比如 UUID 层和 文件名层）
                    boolean success = folder.mkdirs();
                    if (success) {
                        System.out.println("文件夹创建成功: " + destDirPath);
                    }
                }
                String zipPath = destDirPath+fileName.substring(0,fileName.length()-4)+".zip";
                FileOutputStream fos = new FileOutputStream(zipPath);
                byte[] buffer = new byte[4096];
                int len;
                while ((len = is.read(buffer)) != -1) {
                    fos.write(buffer, 0, len);
                }
                fos.close();
                unzip(zipPath, destDirPath);
                // 4. 删除 ZIP 源文件
                File zipFile = new File(zipPath);
                if (zipFile.delete()) {
                    System.out.println("临时压缩包已删除，解压目录: " + destDirPath);
                }


                MdRecord mdRecord = new MdRecord();
                mdRecord.setFile_name(fileName.substring(0,fileName.length()-4)+".md");
                mdRecord.setIs_vectorized(0);
                mdRecord.setPdf_id(pdfRecordId);
                mdRecordService.save(mdRecord);
                pdfRecord.setIsParse2md(2);
                pdfRecord.setMdId(mdRecord.getId());
                pdfRecordService.updateById(pdfRecord);
            }
            else{
                String content = res.body().string();
                throw new BusinessException(ErrorCode.OPERATION_ERROR,content);
            }
        } catch (IOException e) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR,e.getMessage());
        }


    }
    // --- 封装的解压工具方法 ---
    public static void unzip(String zipFilePath, String destDirectory) throws IOException {
        File destDir = new File(destDirectory);
        if (!destDir.exists()) destDir.mkdirs();

        try (ZipInputStream zipIn = new ZipInputStream(new FileInputStream(zipFilePath))) {
            ZipEntry entry = zipIn.getNextEntry();
            while (entry != null) {
                String filePath = destDirectory + File.separator + entry.getName();
                if (!entry.isDirectory()) {
                    // 如果是文件，提取内容
                    extractFile(zipIn, filePath);
                } else {
                    // 如果是目录，创建目录
                    new File(filePath).mkdirs();
                }
                zipIn.closeEntry();
                entry = zipIn.getNextEntry();
            }
        }
    }
    private static void extractFile(ZipInputStream zipIn, String filePath) throws IOException {
        // 确保父目录存在
        new File(filePath).getParentFile().mkdirs();
        try (BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(filePath))) {
            byte[] bytesIn = new byte[4096];
            int read;
            while ((read = zipIn.read(bytesIn)) != -1) {
                bos.write(bytesIn, 0, read);
            }
        }
    }
}