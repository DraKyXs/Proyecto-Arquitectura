import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

/**
 * Programa de pruebas integradas para la Máquina Virtual Dual-CPU.
 * Carga los .hack generados, inicializa datos en RAM, ejecuta y muestra resultados.
 */
public class MainPruebas {
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("  PRUEBAS INTEGRADAS - Hack Dual CPU");
        System.out.println("========================================\n");

        // Prueba 1: Suma paralela
        ejecutarPruebaSuma();

        System.out.println("\n" + "=".repeat(50) + "\n");

        // Prueba 2: Multiplicación paralela
        ejecutarPruebaMultiplicacion();

        System.out.println("\n" + "=".repeat(50) + "\n");

        // Prueba 3: PAUSE + reanudación
        ejecutarPruebaPause();

        System.out.println("\n" + "=".repeat(50) + "\n");

        // Prueba 4: Comunicación por memoria compartida
        ejecutarPruebaComunicacion();

        System.out.println("\n" + "=".repeat(50) + "\n");

        // Prueba 5: START sobre CPU ya en ejecución
        ejecutarPruebaStartYaEjecutando();

        System.out.println("\n" + "=".repeat(50) + "\n");

        // Prueba 6: STOP
        ejecutarPruebaStop();
    }

    private static void ejecutarPruebaSuma() {
        System.out.println(">>> PRUEBA 1: Suma paralela (prog1_suma)");
        System.out.println("    CPU0 suma RAM[2048]+RAM[2049] → RAM[2052]");
        System.out.println("    CPU1 suma RAM[2050]+RAM[2051] → RAM[2053]");
        System.out.println("    Luego CPU0 suma ambos resultados → RAM[2054]\n");

        Computador comp = new Computador();
        try {
            int[] programa = cargarHack("Archivos/prog1_suma.hack");
            comp.mem.cargarPrograma(programa);
        } catch (Exception e) {
            System.out.println("Error cargando programa: " + e.getMessage());
            return;
        }

        // Datos de entrada
        comp.mem.escribirRam(2048, 10);
        comp.mem.escribirRam(2049, 20);
        comp.mem.escribirRam(2050, 5);
        comp.mem.escribirRam(2051, 7);

        System.out.println("Datos iniciales:");
        System.out.println("  RAM[2048] = 10, RAM[2049] = 20");
        System.out.println("  RAM[2050] = 5,  RAM[2051] = 7");

        // Ejecutar
        comp.traza = false;
        boolean termino = comp.ejecutar(500);

        System.out.println("\nResultados:");
        System.out.println("  RAM[2052] (suma CPU0) = " + Memoria.conSigno(comp.mem.leerRam(2052)) + "  (esperado: 30)");
        System.out.println("  RAM[2053] (suma CPU1) = " + Memoria.conSigno(comp.mem.leerRam(2053)) + "  (esperado: 12)");
        System.out.println("  RAM[2054] (suma total) = " + Memoria.conSigno(comp.mem.leerRam(2054)) + "  (esperado: 42)");
        System.out.println("  Ciclos ejecutados: " + comp.ciclo);
        System.out.println("  Terminó correctamente: " + termino);

        if (!comp.advertencias.isEmpty()) {
            System.out.println("  Advertencias:");
            for (String adv : comp.advertencias) {
                System.out.println("    - " + adv);
            }
        }
    }

    private static void ejecutarPruebaMultiplicacion() {
        System.out.println(">>> PRUEBA 2: Multiplicación paralela (prog2_mult)");
        System.out.println("    CPU0 calcula RAM[2048] * RAM[2049] → RAM[2052]");
        System.out.println("    CPU1 calcula RAM[2050] * RAM[2051] → RAM[2053]\n");

        Computador comp = new Computador();
        try {
            int[] programa = cargarHack("Archivos/prog2_mult.hack");
            comp.mem.cargarPrograma(programa);
        } catch (Exception e) {
            System.out.println("Error cargando programa: " + e.getMessage());
            return;
        }

        // Datos de entrada
        comp.mem.escribirRam(2048, 6);
        comp.mem.escribirRam(2049, 7);
        comp.mem.escribirRam(2050, 4);
        comp.mem.escribirRam(2051, 5);

        System.out.println("Datos iniciales:");
        System.out.println("  RAM[2048] = 6, RAM[2049] = 7  → esperado 42");
        System.out.println("  RAM[2050] = 4, RAM[2051] = 5  → esperado 20");

        // Ejecutar
        comp.traza = false;
        boolean termino = comp.ejecutar(2000);

        System.out.println("\nResultados:");
        System.out.println("  RAM[2052] (mult CPU0) = " + Memoria.conSigno(comp.mem.leerRam(2052)) + "  (esperado: 42)");
        System.out.println("  RAM[2053] (mult CPU1) = " + Memoria.conSigno(comp.mem.leerRam(2053)) + "  (esperado: 20)");
        System.out.println("  Ciclos ejecutados: " + comp.ciclo);
        System.out.println("  Terminó correctamente: " + termino);

        if (!comp.advertencias.isEmpty()) {
            System.out.println("  Advertencias:");
            for (String adv : comp.advertencias) {
                System.out.println("    - " + adv);
            }
        }
    }

    private static void ejecutarPruebaPause() {
        System.out.println(">>> PRUEBA 3: PAUSE + reanudación (prog3_pause)");
        System.out.println("    CPU0 lanza CPU1, la pausa y luego la reanuda\n");

        Computador comp = new Computador();
        try {
            int[] programa = cargarHack("Archivos/prog3_pause.hack");
            comp.mem.cargarPrograma(programa);
        } catch (Exception e) {
            System.out.println("Error cargando programa: " + e.getMessage());
            return;
        }

        comp.traza = false;
        boolean termino = comp.ejecutar(200);

        System.out.println("Resultados:");
        System.out.println("  RAM[2050] = " + Memoria.conSigno(comp.mem.leerRam(2050)) + "  (esperado: 1, escrito por CPU1)");
        System.out.println("  Ciclos ejecutados: " + comp.ciclo);
        System.out.println("  Terminó correctamente: " + termino);
        if (!comp.advertencias.isEmpty()) {
            System.out.println("  Advertencias:");
            for (String adv : comp.advertencias) System.out.println("    - " + adv);
        }
    }

    private static void ejecutarPruebaComunicacion() {
        System.out.println(">>> PRUEBA 4: Comunicación por memoria compartida (prog4_comunicacion)");
        System.out.println("    CPU1 escribe un valor; CPU0 lo lee y lo duplica\n");

        Computador comp = new Computador();
        try {
            int[] programa = cargarHack("Archivos/prog4_comunicacion.hack");
            comp.mem.cargarPrograma(programa);
        } catch (Exception e) {
            System.out.println("Error cargando programa: " + e.getMessage());
            return;
        }

        comp.traza = false;
        boolean termino = comp.ejecutar(300);

        System.out.println("Resultados:");
        System.out.println("  RAM[2060] (escrito por CPU1) = " + Memoria.conSigno(comp.mem.leerRam(2060)) + "  (esperado: 50)");
        System.out.println("  RAM[2061] (duplicado por CPU0) = " + Memoria.conSigno(comp.mem.leerRam(2061)) + "  (esperado: 100)");
        System.out.println("  Ciclos ejecutados: " + comp.ciclo);
        System.out.println("  Terminó correctamente: " + termino);
        if (!comp.advertencias.isEmpty()) {
            System.out.println("  Advertencias:");
            for (String adv : comp.advertencias) System.out.println("    - " + adv);
        }
    }

    private static void ejecutarPruebaStartYaEjecutando() {
        System.out.println(">>> PRUEBA 5: START sobre CPU ya en ejecución (prog5_start_ya_ejecutando)");
        System.out.println("    CPU0 hace START 1 dos veces seguidas (la segunda debe generar advertencia)\n");

        Computador comp = new Computador();
        try {
            int[] programa = cargarHack("Archivos/prog5_start_ya_ejecutando.hack");
            comp.mem.cargarPrograma(programa);
        } catch (Exception e) {
            System.out.println("Error cargando programa: " + e.getMessage());
            return;
        }

        comp.traza = false;
        boolean termino = comp.ejecutar(200);

        System.out.println("Resultados:");
        System.out.println("  RAM[2070] = " + Memoria.conSigno(comp.mem.leerRam(2070)) + "  (esperado: 99)");
        System.out.println("  Ciclos ejecutados: " + comp.ciclo);
        System.out.println("  Terminó correctamente: " + termino);
        System.out.println("  Advertencias generadas: " + comp.advertencias.size());
        if (!comp.advertencias.isEmpty()) {
            for (String adv : comp.advertencias) System.out.println("    - " + adv);
        }
    }

    private static void ejecutarPruebaStop() {
        System.out.println(">>> PRUEBA 6: Demostración de STOP (prog6_stop)");
        System.out.println("    CPU0 lanza a CPU1 (que entra en bucle) y luego la detiene con STOP 1\n");

        Computador comp = new Computador();
        try {
            int[] programa = cargarHack("Archivos/prog6_stop.hack");
            comp.mem.cargarPrograma(programa);
        } catch (Exception e) {
            System.out.println("Error cargando programa: " + e.getMessage());
            return;
        }

        comp.traza = false;
        boolean termino = comp.ejecutar(100);

        System.out.println("Resultados:");
        System.out.println("  RAM[2080] (escrito por CPU0) = " + Memoria.conSigno(comp.mem.leerRam(2080)) + "  (esperado: 100)");
        System.out.println("  RAM[2081] (escrito por CPU1 antes del STOP) = " + Memoria.conSigno(comp.mem.leerRam(2081)) + "  (esperado: 50)");
        System.out.println("  Estado final CPU0: " + comp.cpus[0].estado);
        System.out.println("  Estado final CPU1: " + comp.cpus[1].estado);
        System.out.println("  Ciclos ejecutados: " + comp.ciclo);
        System.out.println("  Terminó correctamente: " + termino);
        if (!comp.advertencias.isEmpty()) {
            System.out.println("  Advertencias:");
            for (String adv : comp.advertencias) System.out.println("    - " + adv);
        }
    }

    /**
     * Carga un archivo .hack (líneas de 16 bits binarios) y devuelve el arreglo de instrucciones.
     */
    private static int[] cargarHack(String ruta) throws IOException {
        ArrayList<Integer> lista = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(ruta))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty() || linea.startsWith("//")) continue;
                if (linea.length() != 16) {
                    throw new IOException("Línea inválida: " + linea);
                }
                lista.add(Integer.parseInt(linea, 2));
            }
        }
        int[] resultado = new int[lista.size()];
        for (int i = 0; i < lista.size(); i++) {
            resultado[i] = lista.get(i);
        }
        return resultado;
    }
}
