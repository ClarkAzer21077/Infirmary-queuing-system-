package com.infirmary.view.gateway;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Demo backend that saves its data locally so records remain available after
 * the application is closed. Demo login: admin / admin123.
 */
public class InMemoryClinicGateway implements ClinicGateway {
    private static final int FILE_VERSION = 1;
    private static final int MAX_RECORDS = 100_000;

    private final Path storageFile;
    private final List<PersonRecord> patients = new ArrayList<>();
    private final List<PersonRecord> doctors = new ArrayList<>();
    private final List<AppointmentRecord> appointments = new ArrayList<>();
    private int patientCounter;
    private int doctorCounter;
    private int appointmentCounter;

    public InMemoryClinicGateway() {
        this(Path.of(System.getProperty("user.home"), ".infirmary-queuing-system", "clinic-data.bin"));
    }

    public InMemoryClinicGateway(Path storageFile) {
        this.storageFile = storageFile.toAbsolutePath().normalize();
        try {
            if (Files.exists(this.storageFile)) {
                load();
            } else {
                seedDemoData();
                persist(patients, doctors, appointments,
                        patientCounter, doctorCounter, appointmentCounter);
            }
        } catch (IOException | ClinicException e) {
            throw new IllegalStateException(
                    "Unable to load or initialize saved clinic data at " + this.storageFile, e);
        }
    }

    @Override
    public String login(String username, String password) throws ClinicException {
        if ("admin".equals(username) && "admin123".equals(password)) {
            return "Admin";
        }
        throw new ClinicException("Incorrect username or password.");
    }

    @Override
    public List<PersonRecord> getPatients() {
        return new ArrayList<>(patients);
    }

    @Override
    public void savePatient(PersonRecord patient) throws ClinicException {
        int nextCounter = patient.isNew() ? patientCounter + 1 : patientCounter;
        List<PersonRecord> updated = new ArrayList<>(patients);
        if (patient.isNew()) {
            updated.add(new PersonRecord(String.format("P-%03d", nextCounter),
                    patient.getName(), patient.getAge(), patient.getGender(), patient.getAddress()));
        } else {
            replace(updated, patient);
        }

        persist(updated, doctors, appointments, nextCounter, doctorCounter, appointmentCounter);
        replaceContents(patients, updated);
        patientCounter = nextCounter;
    }

    @Override
    public void deletePatient(String id) throws ClinicException {
        for (AppointmentRecord appointment : appointments) {
            if (appointment.getPatient().getId().equals(id)) {
                throw new ClinicException("This patient still has appointments. Delete those first.");
            }
        }
        List<PersonRecord> updated = new ArrayList<>(patients);
        updated.removeIf(patient -> patient.getId().equals(id));
        persist(updated, doctors, appointments, patientCounter, doctorCounter, appointmentCounter);
        replaceContents(patients, updated);
    }

    @Override
    public List<PersonRecord> getDoctors() {
        return new ArrayList<>(doctors);
    }

    @Override
    public void saveDoctor(PersonRecord doctor) throws ClinicException {
        int nextCounter = doctor.isNew() ? doctorCounter + 1 : doctorCounter;
        List<PersonRecord> updated = new ArrayList<>(doctors);
        if (doctor.isNew()) {
            updated.add(new PersonRecord(String.format("D-%03d", nextCounter),
                    doctor.getName(), doctor.getAge(), doctor.getGender(), doctor.getAddress()));
        } else {
            replace(updated, doctor);
        }

        persist(patients, updated, appointments, patientCounter, nextCounter, appointmentCounter);
        replaceContents(doctors, updated);
        doctorCounter = nextCounter;
    }

    @Override
    public void deleteDoctor(String id) throws ClinicException {
        for (AppointmentRecord appointment : appointments) {
            if (appointment.getDoctor().getId().equals(id)) {
                throw new ClinicException("This doctor still has appointments. Delete those first.");
            }
        }
        List<PersonRecord> updated = new ArrayList<>(doctors);
        updated.removeIf(doctor -> doctor.getId().equals(id));
        persist(patients, updated, appointments, patientCounter, doctorCounter, appointmentCounter);
        replaceContents(doctors, updated);
    }

    @Override
    public List<AppointmentRecord> getAppointments() {
        return new ArrayList<>(appointments);
    }

    @Override
    public void saveAppointment(AppointmentRecord appointment) throws ClinicException {
        for (AppointmentRecord other : appointments) {
            boolean sameRecord = !appointment.isNew() && other.getId().equals(appointment.getId());
            if (!sameRecord && other.getDoctor().getId().equals(appointment.getDoctor().getId())
                    && other.getDateTime().equals(appointment.getDateTime())) {
                throw new ClinicException(appointment.getDoctor().getName()
                        + " already has an appointment at that time.");
            }
        }

        int nextCounter = appointment.isNew() ? appointmentCounter + 1 : appointmentCounter;
        List<AppointmentRecord> updated = new ArrayList<>(appointments);
        if (appointment.isNew()) {
            updated.add(new AppointmentRecord(String.format("A-%03d", nextCounter),
                    appointment.getDateTime(), appointment.getPatient(),
                    appointment.getDoctor(), appointment.getStatus()));
        } else {
            boolean found = false;
            for (int i = 0; i < updated.size(); i++) {
                if (updated.get(i).getId().equals(appointment.getId())) {
                    updated.set(i, appointment);
                    found = true;
                    break;
                }
            }
            if (!found) {
                throw new ClinicException("That appointment no longer exists.");
            }
        }

        persist(patients, doctors, updated, patientCounter, doctorCounter, nextCounter);
        replaceContents(appointments, updated);
        appointmentCounter = nextCounter;
    }

    @Override
    public void deleteAppointment(String id) throws ClinicException {
        List<AppointmentRecord> updated = new ArrayList<>(appointments);
        updated.removeIf(appointment -> appointment.getId().equals(id));
        persist(patients, doctors, updated, patientCounter, doctorCounter, appointmentCounter);
        replaceContents(appointments, updated);
    }

    private void seedDemoData() {
        patients.add(new PersonRecord("P-001", "Miguel Anselmo", 19, "Male", "Tanza, Cavite"));
        patients.add(new PersonRecord("P-002", "Gabriela Nave", 20, "Female", "Indang, Cavite"));
        patients.add(new PersonRecord("P-003", "Ashtoinne Turingan", 21, "Male", "Trece Martires, Cavite"));
        doctors.add(new PersonRecord("D-001", "Dr. Gwayne B. Nueva", 34, "Female", "Silang, Cavite"));
        doctors.add(new PersonRecord("D-002", "Dr. Samuel Jacob Saclolo", 41, "Male", "Tagaytay, Cavite"));
        doctors.add(new PersonRecord("D-003", "Dr. Azer Marayag", 38, "Male", "Dasmarinas, Cavite"));

        LocalDate today = LocalDate.now();
        appointments.add(new AppointmentRecord("A-001", today.atTime(14, 55),
                patients.get(0), doctors.get(0), AppointmentStatus.DONE));
        appointments.add(new AppointmentRecord("A-002", today.atTime(15, 24),
                patients.get(1), doctors.get(1), AppointmentStatus.ONGOING));
        appointments.add(new AppointmentRecord("A-003", today.atTime(15, 45),
                patients.get(2), doctors.get(2), AppointmentStatus.PENDING));

        patientCounter = patients.size();
        doctorCounter = doctors.size();
        appointmentCounter = appointments.size();
    }

    private void load() throws IOException {
        try (DataInputStream input = new DataInputStream(
                new BufferedInputStream(Files.newInputStream(storageFile)))) {
            int version = input.readInt();
            if (version != FILE_VERSION) {
                throw new IOException("Unsupported clinic data version: " + version);
            }

            patientCounter = input.readInt();
            doctorCounter = input.readInt();
            appointmentCounter = input.readInt();
            readPeople(input, patients);
            readPeople(input, doctors);

            int appointmentCount = readCount(input);
            for (int i = 0; i < appointmentCount; i++) {
                String id = input.readUTF();
                LocalDateTime dateTime = LocalDateTime.parse(input.readUTF());
                PersonRecord patient = findById(patients, input.readUTF(), "patient");
                PersonRecord doctor = findById(doctors, input.readUTF(), "doctor");
                AppointmentStatus status;
                try {
                    status = AppointmentStatus.valueOf(input.readUTF());
                } catch (IllegalArgumentException e) {
                    throw new IOException("Saved appointment has an unknown status.", e);
                }
                appointments.add(new AppointmentRecord(id, dateTime, patient, doctor, status));
            }

            if (input.read() != -1) {
                throw new IOException("Saved clinic data contains unexpected trailing data.");
            }
        } catch (EOFException e) {
            throw new IOException("Saved clinic data is incomplete.", e);
        } catch (RuntimeException e) {
            throw new IOException("Saved clinic data is invalid.", e);
        }
    }

    private void readPeople(DataInputStream input, List<PersonRecord> records) throws IOException {
        int count = readCount(input);
        for (int i = 0; i < count; i++) {
            records.add(new PersonRecord(input.readUTF(), input.readUTF(),
                    input.readInt(), input.readUTF(), input.readUTF()));
        }
    }

    private int readCount(DataInputStream input) throws IOException {
        int count = input.readInt();
        if (count < 0 || count > MAX_RECORDS) {
            throw new IOException("Saved clinic data contains an invalid record count.");
        }
        return count;
    }

    private PersonRecord findById(List<PersonRecord> records, String id, String type) throws IOException {
        return records.stream()
                .filter(record -> record.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new IOException("Saved appointment references a missing " + type + "."));
    }

    private void persist(List<PersonRecord> patientRecords, List<PersonRecord> doctorRecords,
                         List<AppointmentRecord> appointmentRecords, int patientsNextId,
                         int doctorsNextId, int appointmentsNextId) throws ClinicException {
        Path parent = storageFile.getParent();
        Path temporaryFile = parent.resolve(storageFile.getFileName() + ".tmp");
        try {
            Files.createDirectories(parent);
            try (DataOutputStream output = new DataOutputStream(
                    new BufferedOutputStream(Files.newOutputStream(temporaryFile)))) {
                output.writeInt(FILE_VERSION);
                output.writeInt(patientsNextId);
                output.writeInt(doctorsNextId);
                output.writeInt(appointmentsNextId);
                writePeople(output, patientRecords);
                writePeople(output, doctorRecords);

                output.writeInt(appointmentRecords.size());
                for (AppointmentRecord appointment : appointmentRecords) {
                    output.writeUTF(appointment.getId());
                    output.writeUTF(appointment.getDateTime().toString());
                    output.writeUTF(appointment.getPatient().getId());
                    output.writeUTF(appointment.getDoctor().getId());
                    output.writeUTF(appointment.getStatus().name());
                }
            }

            try {
                Files.move(temporaryFile, storageFile, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporaryFile, storageFile, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            try {
                Files.deleteIfExists(temporaryFile);
            } catch (IOException cleanupError) {
                e.addSuppressed(cleanupError);
            }
            throw new ClinicException("Unable to save clinic data locally: " + e.getMessage());
        }
    }

    private void writePeople(DataOutputStream output, List<PersonRecord> records) throws IOException {
        output.writeInt(records.size());
        for (PersonRecord record : records) {
            output.writeUTF(record.getId());
            output.writeUTF(record.getName());
            output.writeInt(record.getAge());
            output.writeUTF(record.getGender());
            output.writeUTF(record.getAddress());
        }
    }

    private void replace(List<PersonRecord> records, PersonRecord updated) throws ClinicException {
        for (int i = 0; i < records.size(); i++) {
            if (records.get(i).getId().equals(updated.getId())) {
                records.set(i, updated);
                return;
            }
        }
        throw new ClinicException("That record no longer exists.");
    }

    private <T> void replaceContents(List<T> target, List<T> updated) {
        target.clear();
        target.addAll(updated);
    }
}
