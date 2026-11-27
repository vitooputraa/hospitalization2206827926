package apap.ti.hospitalization2206827926.service;

import apap.ti.hospitalization2206827926.model.Patient;
import apap.ti.hospitalization2206827926.model.Reservation;
import apap.ti.hospitalization2206827926.model.Room;
import apap.ti.hospitalization2206827926.repository.ReservationDb;
import apap.ti.hospitalization2206827926.repository.RoomDb;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoomServiceTest {

    @Mock
    private RoomDb roomDb;

    @Mock
    private ReservationDb reservationDb;

    @InjectMocks
    private RoomServiceImpl roomService;

    private Room sampleRoom;
    private Patient patient1;
    private Patient patient2;
    private Patient patient3;
    private List<Reservation> mockReservations;

    @BeforeEach
    void setUp() {
        sampleRoom = Room.builder()
                .id("RM0001")
                .name("Mawar Premium")
                .maxCapacity(3)
                .pricePerDay(500000.0)
                .isDeleted(false)
                .build();

        patient1 = Patient.builder()
                .id(UUID.randomUUID())
                .nik("3674010101000001")
                .name("Andy Dufresne")
                .email("andy@gmail.com")
                .gender(true)
                .birthDate(LocalDate.of(1990, 5, 10))
                .build();

        patient2 = Patient.builder()
                .id(UUID.randomUUID())
                .nik("3674010101000002")
                .name("Mathilda")
                .email("mathilda@gmail.com")
                .gender(false)
                .birthDate(LocalDate.of(1995, 8, 20))
                .build();

        patient3 = Patient.builder()
                .id(UUID.randomUUID())
                .nik("3674010101000003")
                .name("Gwen Stacy")
                .email("gwen@gmail.com")
                .gender(false)
                .birthDate(LocalDate.of(1998, 12, 1))
                .build();

        // Reservasi 1: 10 Okt - 14 Okt
        Reservation res1 = Reservation.builder()
                .id("RES04THU00010000")
                .room(sampleRoom)
                .patient(patient1)
                .dateIn(LocalDate.of(2024, 10, 10))
                .dateOut(LocalDate.of(2024, 10, 14))
                .isDeleted(false)
                .build();

        // Reservasi 2: 9 Okt - 13 Okt
        Reservation res2 = Reservation.builder()
                .id("RES04WED00020001")
                .room(sampleRoom)
                .patient(patient2)
                .dateIn(LocalDate.of(2024, 10, 9))
                .dateOut(LocalDate.of(2024, 10, 13))
                .isDeleted(false)
                .build();

        // Reservasi 3: 20 Okt - 22 Okt (di luar rentang 9-14 Okt)
        Reservation res3 = Reservation.builder()
                .id("RES02SUN00030002")
                .room(sampleRoom)
                .patient(patient3)
                .dateIn(LocalDate.of(2024, 10, 20))
                .dateOut(LocalDate.of(2024, 10, 22))
                .isDeleted(false)
                .build();

        mockReservations = List.of(res1, res2, res3);
    }

    @Test
    void testGetFilteredPatientsByDate_ReturnsMatchingPatients() {
        when(reservationDb.findAllByRoomIdAndIsDeletedFalse("RM0001"))
                .thenReturn(mockReservations);

        LocalDate filterIn = LocalDate.of(2024, 10, 9);
        LocalDate filterOut = LocalDate.of(2024, 10, 13);

        List<Patient> result = roomService.getFilteredPatientsByDate("RM0001", filterIn, filterOut);

        assertEquals(2, result.size());
        assertTrue(result.contains(patient1));
        assertTrue(result.contains(patient2));
        assertFalse(result.contains(patient3));
        verify(reservationDb, times(1)).findAllByRoomIdAndIsDeletedFalse("RM0001");
    }

    @Test
    void testGetFilteredPatientsByDate_BoundaryDateMatch() {
        when(reservationDb.findAllByRoomIdAndIsDeletedFalse("RM0001"))
                .thenReturn(mockReservations);

        // Filter 14 Okt - 15 Okt: patient1 (dateOut 14 Okt) masih termasuk, patient2 &
        // patient3 tidak
        LocalDate filterIn = LocalDate.of(2024, 10, 14);
        LocalDate filterOut = LocalDate.of(2024, 10, 15);

        List<Patient> result = roomService.getFilteredPatientsByDate("RM0001", filterIn, filterOut);

        assertEquals(1, result.size());
        assertEquals("Andy Dufresne", result.get(0).getName());
        verify(reservationDb, times(1)).findAllByRoomIdAndIsDeletedFalse("RM0001");
    }

    @Test
    void testGetFilteredPatientsByDate_NoOverlapReturnsEmpty() {
        when(reservationDb.findAllByRoomIdAndIsDeletedFalse("RM0001"))
                .thenReturn(mockReservations);

        LocalDate filterIn = LocalDate.of(2024, 10, 16);
        LocalDate filterOut = LocalDate.of(2024, 10, 18);

        List<Patient> result = roomService.getFilteredPatientsByDate("RM0001", filterIn, filterOut);

        assertTrue(result.isEmpty());
        verify(reservationDb, times(1)).findAllByRoomIdAndIsDeletedFalse("RM0001");
    }
}