package apap.ti.hospitalization2206827926.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservationResponseDTO {
    private String id;
    private String roomId;
    private String roomName;
    private String patientName;
    private String patientEmail;
    private String patientGender;
    private String assignedNurseName;
    private LocalDate dateIn;
    private LocalDate dateOut;
    private String status;
    private double totalFee;
    private List<String> facilities;
    private LocalDateTime createdDate;
}