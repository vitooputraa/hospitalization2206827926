package apap.ti.hospitalization2206827926.service;

import apap.ti.hospitalization2206827926.dto.request.CreateReservationRequestDTO;
import apap.ti.hospitalization2206827926.dto.request.UpdateReservationFacilitiesRequestDTO;
import apap.ti.hospitalization2206827926.dto.request.UpdateReservationRoomRequestDTO;
import apap.ti.hospitalization2206827926.dto.response.ReservationResponseDTO;
import apap.ti.hospitalization2206827926.model.Facility;
import apap.ti.hospitalization2206827926.model.Nurse;
import apap.ti.hospitalization2206827926.model.Reservation;
import apap.ti.hospitalization2206827926.model.Room;

import java.time.LocalDate;
import java.util.List;

public interface ReservationService {
    List<Reservation> getAllReservations();

    Reservation getReservationById(String id);

    Reservation createReservation(CreateReservationRequestDTO dto);

    Reservation updateReservationRoom(UpdateReservationRoomRequestDTO dto);

    Reservation updateReservationFacilities(UpdateReservationFacilitiesRequestDTO dto);

    void softDeleteReservation(String id);

    String getReservationStatus(Reservation reservation);

    long calculateStayDays(LocalDate dateIn, LocalDate dateOut);

    double calculateTotalFee(Room room, LocalDate dateIn, LocalDate dateOut, List<Facility> facilities);

    List<Room> getAvailableRoomsForUpdate(String reservationId, LocalDate dateIn, LocalDate dateOut);

    List<Nurse> getAllNurses();

    List<Facility> getAllFacilities();

    ReservationResponseDTO toResponseDTO(Reservation reservation);

    List<Integer> getReservationChartData(String period, int year);
}