package pri.mentos.campus.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import lombok.Data;

/**
 * pdf转的md
 * @TableName md_record
 */
@TableName(value ="md_record")
@Data
public class MdRecord implements Serializable {
    /**
     * 
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 文件名
     */
    @TableField(value = "file_name")
    private String file_name;

    /**
     * 对应pdf中的id
     */
    @TableField(value = "pdf_id")
    private Long pdf_id;

    /**
     * 是否被向量化
     */
    @TableField(value = "is_vectorized")
    private Integer is_vectorized;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}