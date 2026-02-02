package pri.mentos.campus.mcp.dto;

import lombok.Data;

/**
 * 场馆信息 DTO。
 */
@Data
public class VenueDto {
    private String id;
    private String name;
    private String type;   // 如：乒乓球馆、羽毛球馆
    private String location;
}
