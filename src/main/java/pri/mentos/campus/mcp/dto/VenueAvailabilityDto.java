package pri.mentos.campus.mcp.dto;

import lombok.Data;

import java.util.List;

/**
 * 余位查询结果 DTO。
 */
@Data
public class VenueAvailabilityDto {
    private String venueId;
    private String date;
    private String timeSlot;
    private List<SlotDto> slots;

    @Data
    public static class SlotDto {
        private String tableId;   // 如 6 号桌
        private boolean available;
    }
}
