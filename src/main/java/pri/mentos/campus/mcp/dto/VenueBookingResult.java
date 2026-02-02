package pri.mentos.campus.mcp.dto;

import lombok.Data;

/**
 * 预约结果 DTO。
 */
@Data
public class VenueBookingResult {
    private boolean success;
    private String bookingId;
    private String message;
}
