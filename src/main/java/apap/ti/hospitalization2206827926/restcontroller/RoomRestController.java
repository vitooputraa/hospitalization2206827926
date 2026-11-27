package apap.ti.hospitalization2206827926.restcontroller;

import apap.ti.hospitalization2206827926.dto.request.CreateRoomRequestDTO;
import apap.ti.hospitalization2206827926.dto.response.RoomResponseDTO;
import apap.ti.hospitalization2206827926.model.Room;
import apap.ti.hospitalization2206827926.service.RoomService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class RoomRestController {

    private final RoomService roomService;

    public RoomRestController(RoomService roomService) {
        this.roomService = roomService;
    }

    @PostMapping("/rooms")
    public ResponseEntity<?> createRoomApi(@RequestBody CreateRoomRequestDTO roomDTO) {
        if (roomDTO.getName() == null || roomDTO.getName().isBlank() || roomDTO.getMaxCapacity() <= 0) {
            Map<String, Object> error = new LinkedHashMap<>();
            error.put("status", HttpStatus.BAD_REQUEST.value());
            error.put("message", "Nama ruangan wajib diisi dan maxCapacity harus lebih dari 0.");
            return ResponseEntity.badRequest().body(error);
        }

        Room created = roomService.createRoom(roomDTO);
        RoomResponseDTO responseDTO = RoomResponseDTO.builder()
                .id(created.getId())
                .name(created.getName())
                .description(created.getDescription())
                .maxCapacity(created.getMaxCapacity())
                .pricePerDay(created.getPricePerDay())
                .createdDate(created.getCreatedDate())
                .updatedDate(created.getUpdatedDate())
                .build();

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", HttpStatus.CREATED.value());
        response.put("message", "Berhasil menambahkan ruangan " + created.getId());
        response.put("data", responseDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}