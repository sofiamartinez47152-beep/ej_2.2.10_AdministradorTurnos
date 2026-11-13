import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
public class Main {
    public static void main(String[] args) throws InterruptedException {
        System.out.println("SIMULACIÓN CONCURRENTE DE ASIGNACIÓN DE TURNOS.\n");
        //Obtenemos la única instancia compartida desde los componentes simulados (Recepción y Autoservicio)
        AdministradorTurnos recepcion = AdministradorTurnos.getInstance();
        AdministradorTurnos autoservicio = AdministradorTurnos.getInstance();
        //Verificamos que ambos componentes apuntan exactamente a la misma instancia Singleton
        System.out.println("¿Recepción y Autoservicio comparten la misma instancia?: " +(recepcion == autoservicio)+ "\n");
        //Cargamos la agenda inicial con un horario crítico
        String profesional = "Dra. Gómez (Cardiología)";
        String fecha = "2026-11-20";
        String horarioCritico = "10:00";
        recepcion.cargarHorario(profesional, fecha, horarioCritico);
        recepcion.cargarHorario(profesional, fecha, "10:30"); //Horario de respaldo
        //Simulamos 20 hilos intentando reservar el mismo turno en simultáneo
        int totalHilos = 20;
        ExecutorService executor = Executors.newFixedThreadPool(10);
        AtomicInteger reservasExitosas = new AtomicInteger(0);
        System.out.println("\nLANZANDO " +totalHilos+ " HILOS COMPITIENDO POR EL TURNO DE LAS 10:00.");
        for(int i = 1; i <= totalHilos; i++){
            final int idPaciente = i;
            executor.submit(() -> {
                String nombrePaciente = "Paciente-" + idPaciente;
                //Todos los hilos atacan al mismo tiempo intentando apartar el mismo horario
                boolean exito = autoservicio.reservarTurno(profesional, fecha, horarioCritico, nombrePaciente);
                if(exito){
                    reservasExitosas.incrementAndGet();
                }
            });
        }
        //Cerramos el executor y esperamos a que terminen los hilos
        executor.shutdown();
        executor.awaitTermination(3, TimeUnit.SECONDS);
        //Verificamos la restricción técnica: ¡Solo una solicitud debe resultar exitosa
        System.out.println("\n[Informe de Concurrencia]:");
        System.out.println("- Solicitudes simultáneas enviadas: " +totalHilos);
        System.out.println("- Reservas exitosas: " +reservasExitosas.get());
        //Consultamos la agenda actualizada desde el componente de recepción
        recepcion.consultarAgenda();
        //Probamos las cancelaciones seguras
        System.out.println("\nPRUEBAS DE CANCELACIÓN:");
        //Cancelamos el turno ocupado para liberar el horario
        recepcion.cancelarTurno(profesional, fecha, horarioCritico);
        //Intentamos cancelar un turno que ya está libre (no debe romper nada)
        autoservicio.cancelarTurno(profesional, fecha, horarioCritico);
        //Estado final de la agenda
        recepcion.consultarAgenda();
    }
}