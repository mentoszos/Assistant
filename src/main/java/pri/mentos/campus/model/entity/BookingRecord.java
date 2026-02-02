package pri.mentos.campus.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.Instant;

/**
 * 预约记录实体（PostgreSQL 存储用户状态与预约记录）。
 */
@Data
@TableName("booking_record")
public class BookingRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String userId;
    private String venueId;
    private String date;
    private String timeSlot;
    private String tableId;
    private String externalBookingId;  // 学校 API 返回的预约单号

    private String status = BookingStatus.CREATED.name();

    @TableField("created_at")
    private Instant createdAt;
    @TableField("updated_at")
    private Instant updatedAt;

    public enum BookingStatus {
        CREATED, CONFIRMED, CANCELLED
    }
}
