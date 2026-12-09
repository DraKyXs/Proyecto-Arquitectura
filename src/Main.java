import java.io.File;

public class Main {
    public static void main(String[] args) {
        try {
            File carpetaArchivos = buscarCarpetaArchivos();
            String rutaBase = carpetaArchivos.getPath() + File.separator;

            new TraduccionASM().ensamblar(rutaBase + "prog1_suma.asm", rutaBase + "prog1_suma.hack");
            System.out.println("Generado: " + rutaBase + "prog1_suma.hack");

            new TraduccionASM().ensamblar(rutaBase + "prog2_mult.asm", rutaBase + "prog2_mult.hack");
            System.out.println("Generado: " + rutaBase + "prog2_mult.hack");
        } catch (Exception e) {
            System.out.println("Error al ensamblar: " + e.getMessage());
        }
    }

    private static File buscarCarpetaArchivos() throws Exception {
        File[] posibles = {
            new File("Archivos"),
            new File("../Archivos")
        };
        for (File f : posibles) {
            if (f.exists() && f.isDirectory()) {
                return f;
            }
        }

        File dirClase = new File(Main.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        File actual = dirClase;
        for (int i = 0; i < 4 && actual != null; i++) {
            File candidato = new File(actual, "Archivos");
            if (candidato.exists() && candidato.isDirectory()) {
                return candidato;
            }
            actual = actual.getParentFile();
        }
        throw new Exception("No se encontró la carpeta 'Archivos' en el proyecto.");
    }
}
