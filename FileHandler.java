import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Saves and loads all records in one text file. One record per line:
 * P|id|name|age|contact|gender|email
 * D|id|name|age|contact|gender|email|specialization|slot1;slot2|DAY1;DAY2|passwordHash   (days and password are optional in old files)
 * A|id|patientId|doctorId|date|slot|queue|status
 */
public class FileHandler {
    private final String fileName;
    private String message = "";

    public FileHandler(String fileName) { this.fileName = fileName; }

    public String getMessage() { return message; }

    public boolean saveData(ClinicManager m) {
        try (PrintWriter out = new PrintWriter(new BufferedWriter(new FileWriter(fileName)))) {
            for (Patient p : m.getPatients())
                out.println(join("P", p.getPatientId(), p.getName(), "" + p.getAge(), p.getContactNumber(),
                        p.getGender(), p.getEmail()));
            for (Doctor d : m.getDoctors())
                out.println(join("D", d.getDoctorId(), d.getName(), "" + d.getAge(), d.getContactNumber(),
                        d.getGender(), d.getEmail(), d.getSpecialization(), String.join(";", d.getAvailableSlots()), d.daysCode(), d.getPasswordHash()));
            for (Appointment a : m.getAppointments())
                out.println(join("A", a.getAppointmentId(), a.getPatient().getPatientId(),
                        a.getDoctor().getDoctorId(), a.getDate(), a.getTimeSlot(), "" + a.getQueueNumber(), a.getStatus()));
            message = "Records saved.";
            return !out.checkError();
        } catch (IOException e) {
            message = "Could not save records: " + e.getMessage();
            return false;
        }
    }

    public boolean loadData(ClinicManager m) {
        File f = new File(fileName);
        if (!f.exists()) { message = "No saved records yet."; return true; }
        List<String> problems = new ArrayList<>();
        // Patients and doctors are loaded before appointments so references can be resolved.
        List<String[]> appointmentLines = new ArrayList<>();
        try (BufferedReader in = new BufferedReader(new FileReader(f))) {
            String line;
            int lineNo = 0;
            while ((line = in.readLine()) != null) {
                lineNo++;
                if (line.trim().isEmpty()) continue;
                String[] t = line.split("\\|", -1);
                try {
                    if (t[0].equals("P") && t.length == 7)
                        m.addPatient(new Patient(t[1], t[2], Integer.parseInt(t[3]), t[4], t[5], t[6]));
                    else if (t[0].equals("D") && t.length == 9)      // older file: no days saved, so Mon to Fri
                        m.addDoctor(new Doctor(t[1], t[2], Integer.parseInt(t[3]), t[4], t[5], t[6], t[7], t[8].split(";")));
                    else if (t[0].equals("D") && (t.length == 10 || t.length == 11)) {   // 10: no password saved yet
                        Doctor d = new Doctor(t[1], t[2], Integer.parseInt(t[3]), t[4], t[5], t[6], t[7], t[8].split(";"),
                                Doctor.parseDays(t[9]));
                        if (t.length == 11) d.setPasswordHash(t[10]);
                        m.addDoctor(d);
                    }
                    else if (t[0].equals("A") && t.length == 8) appointmentLines.add(t);
                    else problems.add("line " + lineNo);
                } catch (IllegalArgumentException e) {
                    problems.add("line " + lineNo);
                }
            }
        } catch (IOException e) {
            message = "Could not load records: " + e.getMessage();
            return false;
        }
        for (String[] t : appointmentLines) {
            try {
                Patient p = m.findPatient(t[2]);
                Doctor d = m.findDoctor(t[3]);
                if (p == null || d == null) { problems.add("appointment " + t[1]); continue; }
                m.addAppointment(new Appointment(t[1], p, d, t[4], t[5], Integer.parseInt(t[6]), t[7]));
            } catch (IllegalArgumentException e) {
                problems.add("appointment " + t[1]);
            }
        }
        message = problems.isEmpty() ? "Records loaded." : "Records loaded; skipped damaged entries: " + problems;
        return true;
    }

    private String join(String... fields) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) sb.append('|');
            sb.append(fields[i].replace('|', ' '));
        }
        return sb.toString();
    }
}
