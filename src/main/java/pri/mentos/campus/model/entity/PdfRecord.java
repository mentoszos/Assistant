package pri.mentos.campus.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import lombok.Data;

/**
 * 记录当前上传的pdf
 * @TableName pdf_record
 */
@TableName(value ="pdf_record")
@Data
public class PdfRecord implements Serializable {
    /**
     *
     */
    @TableId(value = "id")
    private Long id;

    /**
     * pdf名称
     */
    @TableField(value = "file_name")
    private String fileName;

    /**
     * 对应的md表的id
     */
    @TableField(value = "md_id")
    private Long mdId;

    /**
     * 是否被解析为md文件
     */
    @TableField(value = "is_parse2md")
    private Integer isParse2md;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}