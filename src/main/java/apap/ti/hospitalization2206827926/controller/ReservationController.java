package apap.ti.hospitalization2206827926.controller;

import apap.ti.hospitalization2206827926.dto.request.CreatePatientRequestDTO;
import apap.ti.hospitalization2206827926.dto.request.CreateReservationRequestDTO;
import apap.ti.hospitalization2206827926.dto.request.UpdateReservationFacilitiesRequestDTO;
import apap.ti.hospitalization2206827926.dto.request.UpdateReservationRoomRequestDTO;
import apap.ti.hospitalization2206827926.model.Facility;
import apap.ti.hospitalization2206827926.model.Patient;
import apap.ti.hospitalization2206827926.model.Reservation;
import apap.ti.hospitalization2206827926.model.Room;
import apap.ti.hospitalization2206827926.service.PatientService;
import apap.ti.hospitalization2206827926.service.ReservationService;
import apap.ti.hospitalization2206827926.service.RoomService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Controller
public class ReservationController {

    private final ReservationService reservationService;
    private final PatientService patientService;
    private final RoomService roomService;

    public ReservationController(
            ReservationService reservationService,
            PatientService patientService,
            RoomService roomService) {
        this.reservationService = reservationService;
        this.patientService = patientService;
        this.roomService = roomService;
    }

    // Fitur 8: Daftar Reservasi (DataTables via REST API)
    @GetMapping("/reservations")
    public String listReservations(Model model) {
        model.addAttribute("activePage", "reservations");
        return "reservation/viewall-reservation";
    }

    // Fitur 7 (Langkah 0): Search Patient by NIK
    @GetMapping("/reservations/create")
    public String searchPatientForm(
            @RequestParam(value = "nik", required = false) String nik,
            Model model) {
        model.addAttribute("activePage", "reservations");
        if (nik != null && !nik.isBlank()) {
            Patient patient = patientService.getPatientByNik(nik);
            model.addAttribute("searched", true);
            model.addAttribute("searchedNik", nik.trim());
            model.addAttribute("patient", patient);
        } else {
            model.addAttribute("searched", false);
        }
        return "reservation/search-patient";
    }

    // Fitur 7 (Step 1 of 3): Form Create New Patient
    @GetMapping("/reservations/create/new-patient")
    public String formCreatePatient(
            @RequestParam(value = "nik", required = false) String nik,
            Model model) {
        CreatePatientRequestDTO patientDTO = new CreatePatientRequestDTO();
        if (nik != null) {
            patientDTO.setNik(nik);
        }
        patientDTO.setGender(true);
        model.addAttribute("patientDTO", patientDTO);
        model.addAttribute("activePage", "reservations");
        return "reservation/form-create-patient";
    }

    @PostMapping("/reservations/create/new-patient")
    public String submitCreatePatient(@ModelAttribute CreatePatientRequestDTO patientDTO) {
        Patient savedPatient = patientService.createPatient(patientDTO);
        return "redirect:/reservations/create/step-2?patientId=" + savedPatient.getId();
    }

    // Fitur 7 (Step 2 of 3): Find Available Room
    @GetMapping("/reservations/create/step-2")
    public String formCreateReservationStep2(
            @RequestParam("patientId") UUID patientId,
            @RequestParam(value = "assignedNurseId", required = false) UUID assignedNurseId,
            @RequestParam(value = "dateIn", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateIn,
            @RequestParam(value = "dateOut", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateOut,
            Model model) {
        Patient patient = patientService.getPatientById(patientId);
        if (patient == null) {
            return "redirect:/reservations/create";
        }

        model.addAttribute("patient", patient);
        model.addAttribute("nurses", reservationService.getAllNurses());
        model.addAttribute("selectedNurseId", assignedNurseId);
        model.addAttribute("dateIn", dateIn);
        model.addAttribute("dateOut", dateOut);
        model.addAttribute("activePage", "reservations");

        if (dateIn != null && dateOut != null) {
            if (dateOut.isBefore(dateIn)) {
                model.addAttribute("errorMessage", "Reservation Date Out harus sama dengan atau setelah Date In.");
            } else {
                List<Room> availableRooms = roomService.getAvailableRoomsByDateRange(dateIn, dateOut);
                Map<String, Integer> roomQuotas = new HashMap<>();
                for (Room room : availableRooms) {
                    roomQuotas.put(room.getId(), roomService.getAvailableQuota(room, dateIn, dateOut));
                }
                model.addAttribute("searchedRooms", true);
                model.addAttribute("availableRooms", availableRooms);
                model.addAttribute("roomQuotas", roomQuotas);
            }
        }

        return "reservation/form-create-reservation-step2";
    }

    // Fitur 7 (Step 3 of 3): Add Facilities (Optional)
    @GetMapping("/reservations/create/step-3")
    public String formCreateReservationStep3(
            @RequestParam("patientId") UUID patientId,
            @RequestParam("assignedNurseId") UUID assignedNurseId,
            @RequestParam("dateIn") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateIn,
            @RequestParam("dateOut") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateOut,
            @RequestParam("roomId") String roomId,
            Model model) {
        Patient patient = patientService.getPatientById(patientId);
        Room room = roomService.getRoomById(roomId);
        if (patient == null || room == null) {
            return "redirect:/reservations/create";
        }

        CreateReservationRequestDTO reservationDTO = new CreateReservationRequestDTO();
        reservationDTO.setPatientId(patientId);
        reservationDTO.setAssignedNurseId(assignedNurseId);
        reservationDTO.setDateIn(dateIn);
        reservationDTO.setDateOut(dateOut);
        reservationDTO.setRoomId(roomId);

        int quotaAvailable = roomService.getAvailableQuota(room, dateIn, dateOut);

        model.addAttribute("reservationDTO", reservationDTO);
        model.addAttribute("patient", patient);
        model.addAttribute("room", room);
        model.addAttribute("quotaAvailable", quotaAvailable);
        model.addAttribute("facilities", reservationService.getAllFacilities());
        model.addAttribute("activePage", "reservations");

        return "reservation/form-create-reservation-step3";
    }

    @PostMapping("/reservations/create")
    public String submitCreateReservation(
            @ModelAttribute CreateReservationRequestDTO reservationDTO,
            Model model) {
        Reservation created = reservationService.createReservation(reservationDTO);
        model.addAttribute("message", "Berhasil membuat reservasi " + created.getId() + ".");
        model.addAttribute("backUrl", "/reservations");
        model.addAttribute("activePage", "reservations");
        return "response-room";
    }

    // Fitur 9: Detail Reservasi
    @GetMapping("/reservations/{reservationId}")
    public String detailReservation(@PathVariable("reservationId") String reservationId, Model model) {
        Reservation reservation = reservationService.getReservationById(reservationId);
        if (reservation == null) {
            return "redirect:/reservations";
        }

        long stayDays = reservationService.calculateStayDays(reservation.getDateIn(), reservation.getDateOut());
        double roomTotalFee = reservation.getRoom().getPricePerDay() * stayDays;
        String status = reservationService.getReservationStatus(reservation);
        LocalDate today = LocalDate.now();

        boolean canUpdateRoom = today.isBefore(reservation.getDateIn());
        boolean canUpdateFacilities = today.isBefore(reservation.getDateOut());

        model.addAttribute("reservation", reservation);
        model.addAttribute("status", status);
        model.addAttribute("stayDays", stayDays);
        model.addAttribute("roomTotalFee", roomTotalFee);
        model.addAttribute("canUpdateRoom", canUpdateRoom);
        model.addAttribute("canUpdateFacilities", canUpdateFacilities);
        model.addAttribute("activePage", "reservations");
        return "reservation/detail-reservation";
    }

    // Fitur 10: Update Fasilitas Reservasi
    @GetMapping("/reservations/{reservationId}/update-facilities")
    public String formUpdateFacilities(@PathVariable("reservationId") String reservationId, Model model) {
        Reservation reservation = reservationService.getReservationById(reservationId);
        if (reservation == null) {
            return "redirect:/reservations";
        }

        if (!LocalDate.now().isBefore(reservation.getDateOut())) {
            return "redirect:/reservations/" + reservationId;
        }

        UpdateReservationFacilitiesRequestDTO dto = new UpdateReservationFacilitiesRequestDTO();
        dto.setReservationId(reservation.getId());
        if (reservation.getFacilities() != null) {
            dto.setFacilityIds(
                    reservation.getFacilities().stream()
                            .map(Facility::getId)
                            .collect(Collectors.toList()));
        }

        model.addAttribute("reservation", reservation);
        model.addAttribute("updateDTO", dto);
        model.addAttribute("facilities", reservationService.getAllFacilities());
        model.addAttribute("activePage", "reservations");
        return "reservation/form-update-facilities";
    }

    @PostMapping("/reservations/{reservationId}/update-facilities")
    public String submitUpdateFacilities(
            @PathVariable("reservationId") String reservationId,
            @ModelAttribute UpdateReservationFacilitiesRequestDTO updateDTO,
            Model model) {
        updateDTO.setReservationId(reservationId);
        reservationService.updateReservationFacilities(updateDTO);

        model.addAttribute("message", "Berhasil mengubah fasilitas reservasi " + reservationId + ".");
        model.addAttribute("backUrl", "/reservations/" + reservationId);
        model.addAttribute("activePage", "reservations");
        return "response-room";
    }

    // Fitur 11: Update Tanggal, Ruangan, dan Perawat yang Bertugas
    @GetMapping("/reservations/{reservationId}/update-room")
    public String formUpdateRoom(
            @PathVariable("reservationId") String reservationId,
            @RequestParam(value = "assignedNurseId", required = false) UUID assignedNurseId,
            @RequestParam(value = "dateIn", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateIn,
            @RequestParam(value = "dateOut", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateOut,
            Model model) {
        Reservation reservation = reservationService.getReservationById(reservationId);
        if (reservation == null) {
            return "redirect:/reservations";
        }

        if (!LocalDate.now().isBefore(reservation.getDateIn())) {
            return "redirect:/reservations/" + reservationId;
        }

        UUID effectiveNurseId = (assignedNurseId != null) ? assignedNurseId : reservation.getAssignedNurse().getId();
        LocalDate effectiveDateIn = (dateIn != null) ? dateIn : reservation.getDateIn();
        LocalDate effectiveDateOut = (dateOut != null) ? dateOut : reservation.getDateOut();

        model.addAttribute("reservation", reservation);
        model.addAttribute("nurses", reservationService.getAllNurses());
        model.addAttribute("selectedNurseId", effectiveNurseId);
        model.addAttribute("dateIn", effectiveDateIn);
        model.addAttribute("dateOut", effectiveDateOut);
        model.addAttribute("activePage", "reservations");

        if (effectiveDateOut.isBefore(effectiveDateIn)) {
            model.addAttribute("errorMessage", "Reservation Date Out harus sama dengan atau setelah Date In.");
        } else {
            List<Room> availableRooms = reservationService.getAvailableRoomsForUpdate(
                    reservationId, effectiveDateIn, effectiveDateOut);
            Map<String, Integer> roomQuotas = new HashMap<>();
            for (Room room : availableRooms) {
                long overlappingOthers = roomService
                        .getOverlappingReservations(room.getId(), effectiveDateIn, effectiveDateOut)
                        .stream()
                        .filter(res -> !res.getId().equals(reservationId))
                        .count();
                roomQuotas.put(room.getId(), (int) (room.getMaxCapacity() - overlappingOthers));
            }
            model.addAttribute("availableRooms", availableRooms);
            model.addAttribute("roomQuotas", roomQuotas);
        }

        return "reservation/form-update-room";
    }

    @PostMapping("/reservations/{reservationId}/update-room")
    public String submitUpdateRoom(
            @PathVariable("reservationId") String reservationId,
            @ModelAttribute UpdateReservationRoomRequestDTO updateDTO,
            Model model) {
        updateDTO.setReservationId(reservationId);
        reservationService.updateReservationRoom(updateDTO);

        model.addAttribute("message", "Berhasil mengubah ruangan reservasi " + reservationId + ".");
        model.addAttribute("backUrl", "/reservations/" + reservationId);
        model.addAttribute("activePage", "reservations");
        return "response-room";
    }

    // Fitur 12: Soft Delete Reservasi
    @PostMapping("/reservations/{reservationId}/delete")
    public String deleteReservation(@PathVariable("reservationId") String reservationId, Model model) {
        reservationService.softDeleteReservation(reservationId);
        model.addAttribute("message", "Berhasil menghapus reservasi " + reservationId + ".");
        model.addAttribute("backUrl", "/reservations");
        model.addAttribute("activePage", "reservations");
        return "response-room";
    }

    // Fitur 13: Halaman Statistik Reservasi Per Periode
    @GetMapping("/reservations/chart")
    public String chartReservations(Model model) {
        model.addAttribute("defaultYear", LocalDate.now().getYear());
        model.addAttribute("activePage", "reservations");
        return "reservation/chart-reservation";
    }
}