# Ejercicio 2.2.10 - Administrador Concurrente de Turnos de Consultorio
## Contexto del Problema
- Un hospital permite solicitar turnos desde recepción y desde un puesto de autoservicio. Ambos componentes se simulan dentro de una misma aplicación. Cuando consultan simultáneamente la disponibilidad de un profesional, pueden asignar el mismo horario a dos pacientes.
## Objetivo
- Integrar Singleton, estado compartido y operaciones atómicas para evitar asignaciones duplicadas.
### Requisitos funcionales:
* Cargar una agenda de horarios disponibles por profesional y fecha.
* Reservar un turno indicando paciente, profesional, fecha y horario.
* Rechazar solicitudes para horarios ya ocupados.
* Cancelar turnos y liberar el horario correspondiente.
* Consultar la agenda actualizada desde ambos componentes.
### Restricciones técnicas:
* Debe existir una única instancia del administrador de turnos, creada de forma segura ante concurrencia.
* La verificación de disponibilidad y la asignación deben ejecutarse como una operación atómica.
* Se debe simular que al menos veinte hilos intentan reservar el mismo turno.
* Solo una de esas solicitudes debe resultar exitosa.
* Cancelar un turno inexistente no debe modificar la agenda.
* Se deben utilizar datos ficticios de pacientes y mantener toda la simulación dentro de un único proceso.
# Salida por Consola
<img width="1056" height="568" alt="image" src="https://github.com/user-attachments/assets/c847e3ee-4259-44bf-a833-f1a4b694c361" />
<img width="1055" height="128" alt="image" src="https://github.com/user-attachments/assets/36e715db-21d3-4dde-8f8f-0168de2e3801" />
