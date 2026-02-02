package pri.mentos.campus.mcp;

import pri.mentos.campus.mcp.dto.VenueAvailabilityDto;
import pri.mentos.campus.mcp.dto.VenueBookingRequest;
import pri.mentos.campus.mcp.dto.VenueBookingResult;
import pri.mentos.campus.mcp.dto.VenueDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Collections;
import java.util.List;

/**
 * MCP 场馆预约客户端：封装学校现有场馆预约 REST API。
 * 对应技术文档 2.2：list_venues / check_availability / create_booking。
 */
@Component
public class VenueMcpClient {

    private final RestClient restClient;

    public VenueMcpClient(@Value("${campus.venue.api-base-url:http://localhost:8081/api}") String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    /**
     * 查询场馆列表。若远端 API 不可用则返回空列表。
     */
    public List<VenueDto> listVenues() {
        try {
            List<VenueDto> list = restClient.get()
                    .uri("/venues")
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
            return list != null ? list : Collections.emptyList();
        } catch (RestClientException e) {
            return Collections.emptyList();
        }
    }

    /**
     * 查询余位（场馆、日期、时段等由 DTO 或参数约定）。
     */
    public VenueAvailabilityDto checkAvailability(String venueId, String date, String timeSlot) {
        try {
            return restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/venues/{id}/availability")
                            .queryParam("date", date)
                            .queryParam("timeSlot", timeSlot)
                            .build(venueId))
                    .retrieve()
                    .body(VenueAvailabilityDto.class);
        } catch (RestClientException e) {
            VenueAvailabilityDto dto = new VenueAvailabilityDto();
            dto.setVenueId(venueId);
            dto.setDate(date);
            dto.setTimeSlot(timeSlot);
            dto.setSlots(Collections.emptyList());
            return dto;
        }
    }

    /**
     * 执行预约逻辑。
     */
    public VenueBookingResult createBooking(VenueBookingRequest request) {
        try {
            return restClient.post()
                    .uri("/bookings")
                    .body(request)
                    .retrieve()
                    .body(VenueBookingResult.class);
        } catch (RestClientException e) {
            VenueBookingResult result = new VenueBookingResult();
            result.setSuccess(false);
            result.setMessage("预约服务暂不可用: " + e.getMessage());
            return result;
        }
    }
}
