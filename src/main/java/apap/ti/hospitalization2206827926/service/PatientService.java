package apap.ti.hospitalization2206827926.service;

import apap.ti.hospitalization2206827926.dto.request.CreatePatientRequestDTO;
import apap.ti.hospitalization2206827926.model.Patient;

import java.util.UUID;

public interface PatientService {
    Patient getPatientByNik(String nik);

    Patient getPatientById(UUID id);

    Patient createPatient(CreatePatientRequestDTO patientDTO);
}