package apap.ti.hospitalization2206827926.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateReservationRequestDTO {
    private UUID patientId;
    private UUID assignedNurseId;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateIn;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateOut;

    private String roomId;
    private List<UUID> facilityIds = new ArrayList<>();
}