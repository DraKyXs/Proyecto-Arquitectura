import java.util.*;

public class TablaSimbolos {
    private HashMap<String, Integer> simbolos = new HashMap<>();      
    private HashMap<String, Integer> variablesCpu0 = new HashMap<>(); 
    private HashMap<String, Integer> variablesCpu1 = new HashMap<>(); 

    private int siguienteCpu0 = 16;
    private int siguienteCpu1 = 256;

    public TablaSimbolos() {
        simbolos.put("SP", 0);
        simbolos.put("LCL", 1);
        simbolos.put("ARG", 2);
        simbolos.put("THIS", 3);
        simbolos.put("THAT", 4);
        simbolos.put("SCREEN", 16384);
        simbolos.put("KBD", 24576);
        for (int i = 0; i < 16; i++) {
            simbolos.put("R" + i, i);
        }
    }

    public void agregarEtiqueta(String nombre, int direccionRom) {
        if (simbolos.containsKey(nombre)) {
            throw new IllegalArgumentException("Simbolo duplicado: " + nombre);
        }
        simbolos.put(nombre, direccionRom);
    }

    public int obtenerDireccion(String simbolo, boolean enSubprogramaCpu1) {
        if (simbolos.containsKey(simbolo)) {
            return simbolos.get(simbolo);
        }

        if (enSubprogramaCpu1) {
            if (!variablesCpu1.containsKey(simbolo)) {
                if (siguienteCpu1 > 511) {
                    throw new IllegalArgumentException("Demasiadas variables en la CPU 1: " + simbolo);
                }
                variablesCpu1.put(simbolo, siguienteCpu1);
                siguienteCpu1++;
            }
            return variablesCpu1.get(simbolo);
        } else {
            if (!variablesCpu0.containsKey(simbolo)) {
                if (siguienteCpu0 > 255) {
                    throw new IllegalArgumentException("Demasiadas variables en la CPU 0: " + simbolo);
                }
                variablesCpu0.put(simbolo, siguienteCpu0);
                siguienteCpu0++;
            }
            return variablesCpu0.get(simbolo);
        }
    }
}
