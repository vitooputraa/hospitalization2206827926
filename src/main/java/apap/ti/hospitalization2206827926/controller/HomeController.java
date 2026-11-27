package apap.ti.hospitalization2206827926.controller;

import apap.ti.hospitalization2206827926.repository.PatientDb;
import apap.ti.hospitalization2206827926.repository.ReservationDb;
import apap.ti.hospitalization2206827926.service.RoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final ReservationDb reservationDb;
    private final RoomService roomService;
    private final PatientDb patientDb;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("reservationCount", reservationDb.countByIsDeletedFalse());
        model.addAttribute("roomCount", roomService.countActiveRooms());
        model.addAttribute("patientCount", patientDb.countByIsDeletedFalse());
        model.addAttribute("activePage", "home");
        return "home";
    }
}