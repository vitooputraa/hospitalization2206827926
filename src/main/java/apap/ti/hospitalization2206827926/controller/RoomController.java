package apap.ti.hospitalization2206827926.controller;

import apap.ti.hospitalization2206827926.dto.request.CreateRoomRequestDTO;
import apap.ti.hospitalization2206827926.dto.request.UpdateRoomRequestDTO;
import apap.ti.hospitalization2206827926.model.Patient;
import apap.ti.hospitalization2206827926.model.Room;
import apap.ti.hospitalization2206827926.service.RoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class RoomController {

    private final RoomService roomService;

    @GetMapping("/rooms")
    public String listRooms(Model model) {
        List<Room> rooms = roomService.getAllRooms();
        model.addAttribute("rooms", rooms);
        model.addAttribute("activePage", "rooms");
        return "room/viewall-room";
    }

    @GetMapping("/rooms/{roomId}")
    public String detailRoom(
            @PathVariable("roomId") String roomId,
            @RequestParam(value = "dateIn", required = false) String dateInStr,
            @RequestParam(value = "dateOut", required = false) String dateOutStr,
            Model model) {
        Room room = roomService.getRoomById(roomId);
        if (room == null) {
            return "redirect:/rooms";
        }

        LocalDate today = LocalDate.now();
        LocalDate dateIn = parseDateFlexible(dateInStr, today);
        LocalDate dateOut = parseDateFlexible(dateOutStr, today);

        if (dateOut.isBefore(dateIn)) {
            dateOut = dateIn;
        }

        List<Patient> filteredPatients = roomService.getFilteredPatientsByDate(roomId, dateIn, dateOut);
        int quotaAvailable = roomService.getAvailableQuota(room, dateIn, dateOut);

        model.addAttribute("room", room);
        model.addAttribute("patients", filteredPatients);
        model.addAttribute("quotaAvailable", quotaAvailable);
        model.addAttribute("dateIn", dateIn.toString());
        model.addAttribute("dateOut", dateOut.toString());
        model.addAttribute("activePage", "rooms");
        return "room/detail-room";
    }

    @GetMapping("/rooms/create")
    public String formCreateRoom(Model model) {
        model.addAttribute("roomDTO", new CreateRoomRequestDTO());
        model.addAttribute("activePage", "rooms");
        return "room/form-create-room";
    }

    @PostMapping("/rooms/create")
    public String createRoom(@ModelAttribute CreateRoomRequestDTO roomDTO, Model model) {
        Room createdRoom = roomService.createRoom(roomDTO);
        model.addAttribute("message", "Berhasil menambahkan ruangan " + createdRoom.getId() + ".");
        model.addAttribute("backUrl", "/rooms");
        model.addAttribute("activePage", "rooms");
        return "response-room";
    }

    @GetMapping("/rooms/{roomId}/update")
    public String formUpdateRoom(@PathVariable("roomId") String roomId, Model model) {
        Room room = roomService.getRoomById(roomId);
        if (room == null) {
            return "redirect:/rooms";
        }

        UpdateRoomRequestDTO roomDTO = new UpdateRoomRequestDTO();
        roomDTO.setId(room.getId());
        roomDTO.setName(room.getName());
        roomDTO.setDescription(room.getDescription());
        roomDTO.setMaxCapacity(room.getMaxCapacity());
        roomDTO.setPricePerDay(room.getPricePerDay());

        model.addAttribute("roomDTO", roomDTO);
        model.addAttribute("activePage", "rooms");
        return "room/form-update-room";
    }

    @PostMapping("/rooms/{roomId}/update")
    public String updateRoom(
            @PathVariable("roomId") String roomId,
            @ModelAttribute UpdateRoomRequestDTO roomDTO,
            Model model) {
        roomDTO.setId(roomId);
        Room updatedRoom = roomService.updateRoom(roomDTO);
        if (updatedRoom == null) {
            return "redirect:/rooms";
        }

        model.addAttribute("message", "Berhasil mengubah ruangan " + updatedRoom.getId() + ".");
        model.addAttribute("backUrl", "/rooms/" + updatedRoom.getId());
        model.addAttribute("activePage", "rooms");
        return "response-room";
    }

    @PostMapping("/rooms/{roomId}/delete")
    public String deleteRoom(@PathVariable("roomId") String roomId, Model model) {
        roomService.softDeleteRoom(roomId);
        model.addAttribute("message", "Berhasil menghapus ruangan " + roomId + ".");
        model.addAttribute("backUrl", "/rooms");
        model.addAttribute("activePage", "rooms");
        return "response-room";
    }

    private LocalDate parseDateFlexible(String rawDate, LocalDate fallback) {
        if (rawDate == null || rawDate.isBlank()) {
            return fallback;
        }
        try {
            return LocalDate.parse(rawDate);
        } catch (DateTimeParseException e) {
            try {
                return LocalDate.parse(rawDate, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            } catch (DateTimeParseException ex) {
                return fallback;
            }
        }
    }
}