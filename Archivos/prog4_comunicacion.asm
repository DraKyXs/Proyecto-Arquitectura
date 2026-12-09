// Caso 4: Comunicación por memoria compartida (con espera activa)
@TAREA
D=A
START 1

// Espera activa hasta que CPU1 escriba en RAM[2060]
(ESPERAR)
@2060
D=M
@ESPERAR
D;JEQ

// Duplica el valor
@2060
D=M
D=D+M
@2061
M=D
STOP 0

(TAREA)
@50
D=A
@2060
M=D
STOP 1
