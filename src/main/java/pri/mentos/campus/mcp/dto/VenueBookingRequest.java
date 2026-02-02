package pri.mentos.campus.mcp.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * 预约请求 DTO。
 */
@Data
public class VenueBookingRequest {
    @NotBlank
    private String venueId;
    @NotBlank
    private String date;
    @NotBlank
    private String timeSlot;
    private String tableId;   // 如 6 号桌
    private String userId;    // 与业务用户体系对接
}
