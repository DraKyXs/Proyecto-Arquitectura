public class Main {
    public static void main(String[] args) {
        try {
            new TraduccionASM().ensamblar("Archivos/prog1_suma.asm", "Archivos/prog1_suma.hack");
            System.out.println("Generado: Archivos/prog1_suma.hack");

            new TraduccionASM().ensamblar("Archivos/prog2_suma.asm", "Archivos/prog2_mult.hack");
            System.out.println("Generado: Archivos/prog2_mult.hack");
        } catch (Exception e) {
            System.out.println("Error al ensamblar: " + e.getMessage());
        }
    }
}
