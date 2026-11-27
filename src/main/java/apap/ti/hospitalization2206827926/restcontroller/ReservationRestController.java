package apap.ti.hospitalization2206827926.restcontroller;

import apap.ti.hospitalization2206827926.dto.response.ReservationResponseDTO;
import apap.ti.hospitalization2206827926.model.Reservation;
import apap.ti.hospitalization2206827926.service.ReservationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class ReservationRestController {

    private final ReservationService reservationService;

    public ReservationRestController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping("/reservations")
    public ResponseEntity<List<ReservationResponseDTO>> getAllReservationsApi() {
        List<ReservationResponseDTO> data = reservationService.getAllReservations()
                .stream()
                .map(reservationService::toResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(data);
    }

    // Bonus Fitur 16: GET /api/reservation/{id}
    @GetMapping({ "/reservation/{id}", "/reservations/{id}" })
    public ResponseEntity<?> getReservationByIdApi(@PathVariable("id") String id) {
        Reservation reservation = reservationService.getReservationById(id);
        if (reservation == null) {
            Map<String, Object> error = new LinkedHashMap<>();
            error.put("status", HttpStatus.NOT_FOUND.value());
            error.put("message", "Reservation dengan ID " + id + " tidak ditemukan.");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", HttpStatus.OK.value());
        response.put("message", "Success");
        response.put("data", reservationService.toResponseDTO(reservation));
        return ResponseEntity.ok(response);
    }

    // Fitur 13: GET /api/reservations/chart?period={period}&year={year}
    @GetMapping("reservations/chart")
    public ResponseEntity<?> getReservationChartApi(
            @RequestParam(value = "period", defaultValue = "monthly") String period,
            @RequestParam(value = "year", required = false) Integer year) {
        int targetYear = (year != null) ? year : LocalDate.now().getYear();
        List<Integer> counts = reservationService.getReservationChartData(period, targetYear);

        List<String> labels = "quarter".equalsIgnoreCase(period)
                ? List.of("Q1", "Q2", "Q3", "Q4")
                : List.of("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sept", "Oct", "Nov", "Dec");

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("period", period);
        response.put("year", targetYear);
        response.put("labels", labels);
        response.put("data", counts);

        return ResponseEntity.ok(response);
    }
}