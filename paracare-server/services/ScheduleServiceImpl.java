package paracare.server.services;

import paracare.common.interfaces.ScheduleService;
import paracare.common.models.Appointment;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class ScheduleServiceImpl extends UnicastRemoteObject implements ScheduleService {
    
    private final Map<String, Appointment> appointments;
    
    public ScheduleServiceImpl() throws RemoteException {
        super();
        this.appointments = new ConcurrentHashMap<>();
        initializeSampleAppointments();
    }
    
    private void initializeSampleAppointments() {
        try {
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.HOUR_OF_DAY, 10);
            cal.set(Calendar.MINUTE, 0);
            
            Appointment apt1 = new Appointment(
                "P001", "Ahmed Ben Salem", cal.getTime(), 
                "Consultation", "Infirmière Sonia"
            );
            apt1.setDurationMinutes(45);
            apt1.setNotes("Contrôle tension et glycémie");
            appointments.put(apt1.getAppointmentId(), apt1);
            
            cal.add(Calendar.DAY_OF_MONTH, 1);
            cal.set(Calendar.HOUR_OF_DAY, 14);
            
            Appointment apt2 = new Appointment(
                "P002", "Leila Trabelsi", cal.getTime(),
                "Soins", "Infirmier Karim"
            );
            apt2.setDurationMinutes(30);
            appointments.put(apt2.getAppointmentId(), apt2);
            
            cal.add(Calendar.DAY_OF_MONTH, 1);
            cal.set(Calendar.HOUR_OF_DAY, 9);
            
            Appointment apt3 = new Appointment(
                "P003", "Mohamed Jebali", cal.getTime(),
                "Urgence", "Dr. Amari"
            );
            apt3.setDurationMinutes(60);
            appointments.put(apt3.getAppointmentId(), apt3);
            
            System.out.println("✅ " + appointments.size() + " rendez-vous initialisés");
        } catch (Exception e) {
            System.err.println("⚠️ Erreur initialisation RDV: " + e.getMessage());
        }
    }
    
    @Override
    public String createAppointment(Appointment appointment) throws RemoteException {
        try {
            if (appointment.getAppointmentId() == null) {
                appointment.setAppointmentId(
                    "APT-" + System.currentTimeMillis() + "-" + (int)(Math.random() * 1000)
                );
            }
            appointments.put(appointment.getAppointmentId(), appointment);
            System.out.println("✅ RDV créé: " + appointment);
            return appointment.getAppointmentId();
        } catch (Exception e) {
            throw new RemoteException("Erreur création RDV", e);
        }
    }
    
    @Override
    public List<Appointment> getAppointmentsByPatient(String patientId) throws RemoteException {
        try {
            return appointments.values().stream()
                .filter(apt -> patientId.equals(apt.getPatientId()))
                .sorted(Comparator.comparing(Appointment::getAppointmentDate))
                .collect(Collectors.toList());
        } catch (Exception e) {
            throw new RemoteException("Erreur récupération RDV", e);
        }
    }
    
    @Override
    public List<Appointment> getAppointmentsByDate(Date date) throws RemoteException {
        try {
            Calendar targetCal = Calendar.getInstance();
            targetCal.setTime(date);
            
            return appointments.values().stream()
                .filter(apt -> {
                    Calendar aptCal = Calendar.getInstance();
                    aptCal.setTime(apt.getAppointmentDate());
                    return targetCal.get(Calendar.YEAR) == aptCal.get(Calendar.YEAR) &&
                           targetCal.get(Calendar.DAY_OF_YEAR) == aptCal.get(Calendar.DAY_OF_YEAR);
                })
                .sorted(Comparator.comparing(Appointment::getAppointmentDate))
                .collect(Collectors.toList());
        } catch (Exception e) {
            throw new RemoteException("Erreur RDV par date", e);
        }
    }
    
    @Override
    public boolean cancelAppointment(String appointmentId) throws RemoteException {
        try {
            Appointment apt = appointments.get(appointmentId);
            if (apt != null) {
                apt.cancel();
                System.out.println("❌ RDV annulé: " + appointmentId);
                return true;
            }
            return false;
        } catch (Exception e) {
            throw new RemoteException("Erreur annulation", e);
        }
    }
    
    @Override
    public boolean updateAppointment(Appointment appointment) throws RemoteException {
        try {
            if (appointment == null || appointment.getAppointmentId() == null) {
                return false;
            }
            if (!appointments.containsKey(appointment.getAppointmentId())) {
                return false;
            }
            appointments.put(appointment.getAppointmentId(), appointment);
            System.out.println("✏️ RDV mis à jour: " + appointment.getAppointmentId());
            return true;
        } catch (Exception e) {
            throw new RemoteException("Erreur mise à jour", e);
        }
    }
    
    @Override
    public List<Appointment> getAllAppointments() throws RemoteException {
        try {
            List<Appointment> allApts = new ArrayList<>(appointments.values());
            allApts.sort(Comparator.comparing(Appointment::getAppointmentDate));
            return allApts;
        } catch (Exception e) {
            throw new RemoteException("Erreur liste RDV", e);
        }
    }
}