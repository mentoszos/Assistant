package pri.mentos.campus.agent;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pri.mentos.campus.mcp.VenueMcpClient;
import pri.mentos.campus.mcp.dto.VenueAvailabilityDto;
import pri.mentos.campus.mcp.dto.VenueBookingRequest;
import pri.mentos.campus.mcp.dto.VenueBookingResult;
import pri.mentos.campus.mcp.dto.VenueDto;

import java.util.List;

/**
 * 场馆业务层：封装 MCP 客户端，对外提供场馆列表、余位、预约。
 */
@Service
@RequiredArgsConstructor
public class VenueService {

    private final VenueMcpClient venueMcpClient;

    public List<VenueDto> listVenues() {
        List<VenueDto> list = venueMcpClient.listVenues();
        return list != null ? list : List.of();
    }

    public VenueAvailabilityDto checkAvailability(String venueId, String date, String timeSlot) {
        return venueMcpClient.checkAvailability(venueId, date, timeSlot);
    }

    public VenueBookingResult createBooking(VenueBookingRequest request) {
        return venueMcpClient.createBooking(request);
    }
}
