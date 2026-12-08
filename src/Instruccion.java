public class Instruccion {
    private String textoLimpio;

    public Instruccion(String lineaCruda) {
        int idxComentario = lineaCruda.indexOf("//");
        if (idxComentario != -1) {
            lineaCruda = lineaCruda.substring(0, idxComentario);
        }
        this.textoLimpio = lineaCruda.trim();
    }

    public boolean esVacia() {
        return textoLimpio.isEmpty();
    }

    public boolean esEtiqueta() {
        return textoLimpio.startsWith("(") && textoLimpio.endsWith(")");
    }

    public String obtenerNombreEtiqueta() {
        return textoLimpio.substring(1, textoLimpio.length() - 1).trim();
    }

    public boolean esStop() {
        return textoLimpio.equalsIgnoreCase("STOP");
    }

    private boolean esNumero(String texto) {
        for (int i = 0; i < texto.length(); i++) {
            if (!Character.isDigit(texto.charAt(i))) {
                return false;
            }
        }
        return !texto.isEmpty();
    }

    private String convertirA16Bits(int numero) {
        String bin = Integer.toBinaryString(numero);
        while (bin.length() < 16) {
            bin = "0" + bin;
        }
        return bin;
    }

    public String aBinario(TablaSimbolos tabla, boolean enSubprogramaCpu1) {
        
    }

    private String compBits(String comp) {
        
    }

    private String destBits(String dest) {
        
    }

    private String jumpBits(String jump) {
        
    }
}
