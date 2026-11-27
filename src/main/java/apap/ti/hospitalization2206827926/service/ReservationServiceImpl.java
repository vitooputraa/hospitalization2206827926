package apap.ti.hospitalization2206827926.service;

import apap.ti.hospitalization2206827926.dto.request.CreateReservationRequestDTO;
import apap.ti.hospitalization2206827926.dto.request.UpdateReservationFacilitiesRequestDTO;
import apap.ti.hospitalization2206827926.dto.request.UpdateReservationRoomRequestDTO;
import apap.ti.hospitalization2206827926.dto.response.ReservationResponseDTO;
import apap.ti.hospitalization2206827926.model.*;
import apap.ti.hospitalization2206827926.repository.*;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReservationServiceImpl implements ReservationService {

    private final ReservationDb reservationDb;
    private final PatientDb patientDb;
    private final NurseDb nurseDb;
    private final RoomDb roomDb;
    private final FacilityDb facilityDb;
    private final RoomService roomService;

    // Constructor Dependency Injection
    public ReservationServiceImpl(
            ReservationDb reservationDb,
            PatientDb patientDb,
            NurseDb nurseDb,
            RoomDb roomDb,
            FacilityDb facilityDb,
            RoomService roomService) {
        this.reservationDb = reservationDb;
        this.patientDb = patientDb;
        this.nurseDb = nurseDb;
        this.roomDb = roomDb;
        this.facilityDb = facilityDb;
        this.roomService = roomService;
    }

    @Override
    public List<Reservation> getAllReservations() {
        return reservationDb.findAllByIsDeletedFalseOrderByCreatedDateDesc();
    }

    @Override
    public Reservation getReservationById(String id) {
        return reservationDb.findByIdAndIsDeletedFalse(id).orElse(null);
    }

    @Override
    public Reservation createReservation(CreateReservationRequestDTO dto) {
        Patient patient = patientDb.findById(dto.getPatientId())
                .orElseThrow(() -> new IllegalArgumentException("Patient tidak ditemukan"));
        Nurse nurse = nurseDb.findById(dto.getAssignedNurseId())
                .orElseThrow(() -> new IllegalArgumentException("Nurse tidak ditemukan"));
        Room room = roomService.getRoomById(dto.getRoomId());
        if (room == null) {
            throw new IllegalArgumentException("Room tidak ditemukan");
        }

        if (dto.getDateOut().isBefore(dto.getDateIn())) {
            throw new IllegalArgumentException("Tanggal keluar tidak boleh sebelum tanggal masuk");
        }

        if (roomService.getAvailableQuota(room, dto.getDateIn(), dto.getDateOut()) <= 0) {
            throw new IllegalStateException("Kuota ruangan tidak tersedia pada tanggal yang dipilih");
        }

        List<Facility> selectedFacilities = resolveFacilities(dto.getFacilityIds());
        double totalFee = calculateTotalFee(room, dto.getDateIn(), dto.getDateOut(), selectedFacilities);
        String reservationId = generateReservationId(dto.getDateIn(), dto.getDateOut(), patient.getNik());

        Reservation reservation = Reservation.builder()
                .id(reservationId)
                .patient(patient)
                .assignedNurse(nurse)
                .room(room)
                .dateIn(dto.getDateIn())
                .dateOut(dto.getDateOut())
                .facilities(selectedFacilities)
                .totalFee(totalFee)
                .isDeleted(false)
                .build();

        return reservationDb.save(reservation);
    }

    @Override
    public Reservation updateReservationRoom(UpdateReservationRoomRequestDTO dto) {
        Reservation reservation = getReservationById(dto.getReservationId());
        if (reservation == null) {
            throw new IllegalArgumentException("Reservasi tidak ditemukan");
        }

        if (!LocalDate.now().isBefore(reservation.getDateIn())) {
            throw new IllegalStateException(
                    "Ruangan tidak dapat diubah karena tanggal hari ini sudah sama atau melewati Date In");
        }

        if (dto.getDateOut().isBefore(dto.getDateIn())) {
            throw new IllegalArgumentException("Tanggal keluar tidak boleh sebelum tanggal masuk");
        }

        Room newRoom = roomService.getRoomById(dto.getRoomId());
        Nurse newNurse = nurseDb.findById(dto.getAssignedNurseId())
                .orElseThrow(() -> new IllegalArgumentException("Nurse tidak ditemukan"));

        if (newRoom == null) {
            throw new IllegalArgumentException("Room tidak ditemukan");
        }

        boolean isRoomAvailable = getAvailableRoomsForUpdate(reservation.getId(), dto.getDateIn(), dto.getDateOut())
                .stream()
                .anyMatch(r -> r.getId().equals(newRoom.getId()));

        if (!isRoomAvailable) {
            throw new IllegalStateException("Ruangan tidak tersedia pada tanggal tersebut");
        }

        reservation.setRoom(newRoom);
        reservation.setAssignedNurse(newNurse);
        reservation.setDateIn(dto.getDateIn());
        reservation.setDateOut(dto.getDateOut());
        reservation.setTotalFee(
                calculateTotalFee(newRoom, dto.getDateIn(), dto.getDateOut(), reservation.getFacilities()));

        return reservationDb.save(reservation);
    }

    @Override
    public Reservation updateReservationFacilities(UpdateReservationFacilitiesRequestDTO dto) {
        Reservation reservation = getReservationById(dto.getReservationId());
        if (reservation == null) {
            throw new IllegalArgumentException("Reservasi tidak ditemukan");
        }

        if (!LocalDate.now().isBefore(reservation.getDateOut())) {
            throw new IllegalStateException(
                    "Fasilitas tidak dapat diubah karena tanggal hari ini sudah sama atau melewati Date Out");
        }

        List<Facility> updatedFacilities = resolveFacilities(dto.getFacilityIds());
        reservation.setFacilities(updatedFacilities);
        reservation.setTotalFee(calculateTotalFee(
                reservation.getRoom(),
                reservation.getDateIn(),
                reservation.getDateOut(),
                updatedFacilities));

        return reservationDb.save(reservation);
    }

    @Override
    public void softDeleteReservation(String id) {
        Reservation reservation = getReservationById(id);
        if (reservation != null) {
            reservation.setDeleted(true);
            reservationDb.save(reservation);
        }
    }

    @Override
    public String getReservationStatus(Reservation reservation) {
        LocalDate today = LocalDate.now();
        if (today.isBefore(reservation.getDateIn())) {
            return "Upcoming";
        } else if (today.isAfter(reservation.getDateOut())) {
            return "Done";
        }
        return "Ongoing";
    }

    @Override
    public long calculateStayDays(LocalDate dateIn, LocalDate dateOut) {
        long diff = ChronoUnit.DAYS.between(dateIn, dateOut);
        return Math.max(1, diff);
    }

    @Override
    public double calculateTotalFee(Room room, LocalDate dateIn, LocalDate dateOut, List<Facility> facilities) {
        long days = calculateStayDays(dateIn, dateOut);
        double roomTotal = room.getPricePerDay() * days;
        double facilitiesTotal = (facilities == null) ? 0.0 : facilities.stream().mapToDouble(Facility::getFee).sum();
        return roomTotal + facilitiesTotal;
    }

    @Override
    public List<Room> getAvailableRoomsForUpdate(String reservationId, LocalDate dateIn, LocalDate dateOut) {
        return roomService.getAllRooms().stream()
                .filter(room -> {
                    long overlappingOthers = roomService.getOverlappingReservations(room.getId(), dateIn, dateOut)
                            .stream()
                            .filter(res -> !res.getId().equals(reservationId))
                            .count();
                    return (room.getMaxCapacity() - overlappingOthers) > 0;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<Nurse> getAllNurses() {
        return nurseDb.findAllByIsDeletedFalse();
    }

    @Override
    public List<Facility> getAllFacilities() {
        return facilityDb.findAllByIsDeletedFalse();
    }

    @Override
    public ReservationResponseDTO toResponseDTO(Reservation res) {
        List<String> facilityNames = (res.getFacilities() == null) ? Collections.emptyList()
                : res.getFacilities().stream().map(Facility::getName).collect(Collectors.toList());

        return ReservationResponseDTO.builder()
                .id(res.getId())
                .roomId(res.getRoom().getId())
                .roomName(res.getRoom().getName())
                .patientName(res.getPatient().getName())
                .patientEmail(res.getPatient().getEmail())
                .patientGender(res.getPatient().isGender() ? "Male" : "Female")
                .assignedNurseName(res.getAssignedNurse().getName())
                .dateIn(res.getDateIn())
                .dateOut(res.getDateOut())
                .status(getReservationStatus(res))
                .totalFee(res.getTotalFee())
                .facilities(facilityNames)
                .createdDate(res.getCreatedDate())
                .build();
    }

    @Override
    public List<Integer> getReservationChartData(String period, int year) {
        List<Reservation> activeReservations = getAllReservations().stream()
                .filter(res -> res.getCreatedDate() != null && res.getCreatedDate().getYear() == year)
                .collect(Collectors.toList());

        if ("quarter".equalsIgnoreCase(period)) {
            int[] quarters = new int[4];
            for (Reservation res : activeReservations) {
                int month = res.getCreatedDate().getMonthValue(); // 1..12
                int quarterIndex = (month - 1) / 3; // 0..3
                quarters[quarterIndex]++;
            }
            List<Integer> result = new ArrayList<>();
            for (int q : quarters) {
                result.add(q);
            }
            return result;
        } else {
            int[] months = new int[12];
            for (Reservation res : activeReservations) {
                int monthIndex = res.getCreatedDate().getMonthValue() - 1; // 0..11
                months[monthIndex]++;
            }
            List<Integer> result = new ArrayList<>();
            for (int m : months) {
                result.add(m);
            }
            return result;
        }
    }

    private List<Facility> resolveFacilities(List<UUID> facilityIds) {
        if (facilityIds == null || facilityIds.isEmpty()) {
            return new ArrayList<>();
        }
        List<Facility> result = new ArrayList<>();
        for (UUID id : facilityIds) {
            if (id != null) {
                facilityDb.findById(id)
                        .filter(f -> !f.isDeleted())
                        .ifPresent(result::add);
            }
        }
        return result;
    }

    private String generateReservationId(LocalDate dateIn, LocalDate dateOut, String nik) {
        long diffDays = Math.abs(ChronoUnit.DAYS.between(dateIn, dateOut));
        String daysPart = String.format("%02d", diffDays % 100);

        String dayOfWeekPart = LocalDate.now()
                .getDayOfWeek()
                .getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
                .toUpperCase();

        String cleanNik = (nik == null) ? "" : nik.trim();
        String nikPart = cleanNik.length() >= 4
                ? cleanNik.substring(cleanNik.length() - 4)
                : String.format("%4s", cleanNik).replace(' ', '0');

        long sequence = reservationDb.count();
        String candidateId;
        do {
            String seqPart = String.format("%04d", sequence % 10000);
            candidateId = "RES" + daysPart + dayOfWeekPart + nikPart + seqPart;
            sequence++;
        } while (reservationDb.existsById(candidateId));

        return candidateId;
    }
}