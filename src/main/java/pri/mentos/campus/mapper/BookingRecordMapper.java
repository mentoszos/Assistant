package pri.mentos.campus.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import pri.mentos.campus.model.entity.BookingRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 预约记录 Mapper（MyBatis-Plus）。
 */
@Mapper
public interface BookingRecordMapper extends BaseMapper<BookingRecord> {

    List<BookingRecord> selectByUserIdOrderByCreatedAtDesc(@Param("userId") String userId);

    List<BookingRecord> selectByUserIdAndStatus(@Param("userId") String userId, @Param("status") String status);
}
