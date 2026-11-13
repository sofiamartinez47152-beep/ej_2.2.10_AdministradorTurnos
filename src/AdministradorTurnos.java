import java.util.HashMap;
import java.util.Map;
public class AdministradorTurnos {
    //Instancia estática volátil para garantizar visibilidad segura entre hilos concurrentes
    private static volatile AdministradorTurnos instanciaUnica;
    //Mapa para gestionar la agenda:
    //Clave: "Profesional | Fecha | Horario" | Valor: Nombre del Paciente (o null si el turno está libre)
    private Map<String, String> agendaTurnos;
    //Constructor privado para evitar que se use 'new AdministradorTurnos()' desde afuera
    private AdministradorTurnos(){
        this.agendaTurnos = new HashMap<>();
        System.out.println("[Sistema] Administrador Concurrente de Turnos inicializado.");
    }
    //Metodo estático de aacceso público (Seguro ante concurrencia)
    public static AdministradorTurnos getInstance(){
        //Si la instancia es única nadie la creó todavía
        if(instanciaUnica == null){
            synchronized(AdministradorTurnos.class){
                if(instanciaUnica == null){
                    //Se crea por primera vez
                    instanciaUnica = new AdministradorTurnos();
                }
            }
        }
        //Devolvemos la instancia que se creó recientemente o que ya estaba creada antes
        return instanciaUnica;
    }
    //Metodo para cargar un horario disponible en la agenda del profesional
    public synchronized void cargarHorario(String profesional, String fecha, String horario){
        String clave = profesional + " | " + fecha + " | " + horario;
        if(!agendaTurnos.containsKey(clave)){
            agendaTurnos.put(clave, null); //null indica que el horario se encuentra libre
            System.out.println("[Agenda] Horario habilitado: " +horario+ " con " +profesional+ " (" +fecha+ ")");
        }
    }
    //Metodo para reservar un turno
    public synchronized boolean reservarTurno(String profesional, String fecha, String horario, String paciente){
        String clave = profesional + " | " + fecha + " | " + horario;
        //Verificamos si el horario existe en la agenda
        if(!agendaTurnos.containsKey(clave)){
            return false;
        }
        //Verificamos si el horario ya fue ocupado por otro paciente
        String pacienteActual = agendaTurnos.get(clave);
        if(pacienteActual != null){
            //El turno ya está tomado, rechazamos la solicitud
            return false;
        }
        //Asignación atómica: Como estamos en un metodo sincronizado, ningún otro hilo puede adelantarse
        agendaTurnos.put(clave, paciente);
        System.out.println("[" +paciente+ "] ¡Reserva exitosa! Turno con " +profesional+ " el " +fecha+ " a las " +horario);
        return true;
    }
    //Metodo para cancelar un turno y liberar el horario correspondiente
    public synchronized boolean cancelarTurno(String profesional, String fecha, String horario){
        String clave = profesional + " | " + fecha + " | " + horario;
        //Si el turno no existe, no altera la agenda
        if(!agendaTurnos.containsKey(clave)){
            System.out.println("Aviso: El turno indicado no existe en la agenda.");
            return false;
        }
        String pacienteOcupante = agendaTurnos.get(clave);
        if(pacienteOcupante == null){
            System.out.println("Aviso: El horario " +horario+ " ya se encontraba libre.");
            return false; //No modifica la agenda
        }
        //Liberamos el turno volviéndolo a marcar como null
        agendaTurnos.put(clave, null);
        System.out.println("Turno cancelado. El horario " +horario+ " con " +profesional+ " vuelve a estar libre.");
        return true;
    }
    //Metodo para consultar el estado actualizado de la agenda desde cualquier componente
    public synchronized void consultarAgenda(){
        System.out.println("\nESTADO ACTUAL DE LA AGENDA MÉDICA:");
        for(Map.Entry<String, String> entry : agendaTurnos.entrySet()){
            String estado = (entry.getValue() == null) ? "LIBRE" : "RESERVADO (Paciente: " +entry.getValue()+ ")";
            System.out.println("• [" +entry.getKey()+ "] ➔ " +estado);
        }
    }
}