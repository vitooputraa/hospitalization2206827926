package apap.ti.hospitalization2206827926.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreatePatientRequestDTO {
    private String name;
    private String nik;
    private String email;
    private boolean gender; // true = Male, false = Female

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate birthDate;
}