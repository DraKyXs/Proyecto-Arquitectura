import java.io.File;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Scanner;

public class TraduccionASM {
    public TablaSimbolos tabla;

    public TraduccionASM() {
        this.tabla = new TablaSimbolos();
    }

    public void ensamblar(String rutaEntradaAsm, String rutaSalidaHack) throws Exception {
        ArrayList<Instruccion> instruccionesReales = new ArrayList<>();
        Scanner lector = new Scanner(new File(rutaEntradaAsm));
        int lineaRom = 0;
        while (lector.hasNextLine()) {
            Instruccion inst = new Instruccion(lector.nextLine());
            if (inst.esVacia()) {
                continue;
            }
            if (inst.esEtiqueta()) {
                tabla.agregarEtiqueta(inst.obtenerNombreEtiqueta(), lineaRom);
            }else{
                instruccionesReales.add(inst);
                lineaRom++;
            }
        }
        lector.close();

        PrintWriter escritor = new PrintWriter(rutaSalidaHack);
        boolean enSubprogramaCpu1 = false;
        for (Instruccion inst : instruccionesReales) {
            escritor.println(inst.aBinario(tabla, enSubprogramaCpu1));
            if (inst.esStop()) {
                enSubprogramaCpu1 = true;
            }
        }
        escritor.close();
    }
}