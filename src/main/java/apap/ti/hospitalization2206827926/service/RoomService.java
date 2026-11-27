package apap.ti.hospitalization2206827926.service;

import apap.ti.hospitalization2206827926.dto.request.CreateRoomRequestDTO;
import apap.ti.hospitalization2206827926.dto.request.UpdateRoomRequestDTO;
import apap.ti.hospitalization2206827926.model.Patient;
import apap.ti.hospitalization2206827926.model.Reservation;
import apap.ti.hospitalization2206827926.model.Room;

import java.time.LocalDate;
import java.util.List;

public interface RoomService {
    List<Room> getAllRooms();

    Room getRoomById(String id);

    Room createRoom(CreateRoomRequestDTO roomDTO);

    Room updateRoom(UpdateRoomRequestDTO roomDTO);

    void softDeleteRoom(String id);

    long countActiveRooms();

    List<Reservation> getOverlappingReservations(String roomId, LocalDate dateIn, LocalDate dateOut);

    List<Patient> getFilteredPatientsByDate(String roomId, LocalDate dateIn, LocalDate dateOut);

    int getAvailableQuota(Room room, LocalDate dateIn, LocalDate dateOut);

    List<Room> getAvailableRoomsByDateRange(LocalDate dateIn, LocalDate dateOut);
}