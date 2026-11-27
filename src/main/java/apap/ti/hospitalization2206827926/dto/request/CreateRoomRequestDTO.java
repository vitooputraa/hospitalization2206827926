package apap.ti.hospitalization2206827926.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateRoomRequestDTO {
    private String name;
    private String description;
    private int maxCapacity;
    private double pricePerDay;
}