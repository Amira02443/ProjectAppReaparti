package paracare.common.interfaces;

import paracare.common.models.Appointment;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.Date;
import java.util.List;

/**
 * Interface RMI pour le service de planification
 */
public interface ScheduleService extends Remote {
    
    String createAppointment(Appointment appointment) throws RemoteException;
    
    List<Appointment> getAppointmentsByPatient(String patientId) throws RemoteException;
    
    List<Appointment> getAppointmentsByDate(Date date) throws RemoteException;
    
    boolean cancelAppointment(String appointmentId) throws RemoteException;
    
    boolean updateAppointment(Appointment appointment) throws RemoteException;
    
    List<Appointment> getAllAppointments() throws RemoteException;
}