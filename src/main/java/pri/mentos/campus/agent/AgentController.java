package pri.mentos.campus.agent;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pri.mentos.campus.mcp.dto.VenueAvailabilityDto;
import pri.mentos.campus.mcp.dto.VenueBookingRequest;
import pri.mentos.campus.mcp.dto.VenueBookingResult;
import pri.mentos.campus.mcp.dto.VenueDto;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 场馆/Agent 控制器：只做参数接收与调用 Service。
 */
@RestController
@RequestMapping("/api/agent/venue")
@RequiredArgsConstructor
public class AgentController {

    private final VenueService venueService;

    @GetMapping("/list")
    public ResponseEntity<List<VenueDto>> listVenues() {
        return ResponseEntity.ok(venueService.listVenues());
    }

    @GetMapping("/availability")
    public ResponseEntity<VenueAvailabilityDto> checkAvailability(
            @RequestParam String venueId,
            @RequestParam String date,
            @RequestParam String timeSlot) {
        return ResponseEntity.ok(venueService.checkAvailability(venueId, date, timeSlot));
    }

    @PostMapping("/book")
    public ResponseEntity<VenueBookingResult> createBooking(@Valid @RequestBody VenueBookingRequest request) {
        return ResponseEntity.ok(venueService.createBooking(request));
    }
}
