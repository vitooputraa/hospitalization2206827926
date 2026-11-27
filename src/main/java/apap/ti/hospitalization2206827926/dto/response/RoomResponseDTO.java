package apap.ti.hospitalization2206827926.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomResponseDTO {
    private String id;
    private String name;
    private String description;
    private int maxCapacity;
    private double pricePerDay;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;
}