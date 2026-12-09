// Caso 6: Demostración de STOP
// CPU0 lanza a CPU1. CPU1 entra en un bucle.
// CPU0 escribe un valor y luego detiene a CPU1.
// Verificamos que CPU1 no sigue escribiendo después del STOP.

@TAREA_STOP
D=A
START 1

// CPU0 hace un trabajo corto
@100
D=A
@2080
M=D

// Detiene a CPU1
STOP 1

// Se detiene a sí mismo
STOP 0

(TAREA_STOP)
// CPU1 escribe un valor y entra en bucle
@50
D=A
@2081
M=D

(LOOP_STOP)
@LOOP_STOP
0;JMP
