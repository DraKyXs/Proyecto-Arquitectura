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
        return textoLimpio.toUpperCase().startsWith("STOP");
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
        String texto = textoLimpio.toUpperCase();

        if (texto.startsWith("STOP ")) {
            String numeroCpu = texto.substring(5).trim();
            if (numeroCpu.equals("0")){
                return "1010000000000110";
            }
            if (numeroCpu.equals("1")){
                return "1010000000000111";
            }
            throw new IllegalArgumentException("STOP requiere 0 o 1: " + textoLimpio);
        }
        if (texto.startsWith("START ")) {
            String numeroCpu = texto.substring(6).trim();
            if (numeroCpu.equals("0")) {
                return "1010000000000010";
            }
            if (numeroCpu.equals("1")) {
                return "1010000000000011";
            }
            throw new IllegalArgumentException("START necesita 0 o 1: " + textoLimpio);
        }
        if (texto.startsWith("PAUSE ")) {
            String numeroCpu = texto.substring(6).trim();
            if (numeroCpu.equals("0")) {
                return "1010000000000100";
            }
            if (numeroCpu.equals("1")) {
                return "1010000000000101";
            }
            throw new IllegalArgumentException("PAUSE necesita 0 o 1: " + textoLimpio);
        }

        String linea = textoLimpio.replace(" ", "").replace("\t", "");

        if (linea.startsWith("@")) {
            String simbolo = linea.substring(1);
            if (simbolo.isEmpty()) {
                throw new IllegalArgumentException("A-instruccion vacia");
            }
            if (esNumero(simbolo)) {
                if (simbolo.length() > 5 || Integer.parseInt(simbolo) > 32767) {
                    throw new IllegalArgumentException("Numero fuera de rango: " + simbolo);
                }
                return convertirA16Bits(Integer.parseInt(simbolo));
            }
            int direccion = tabla.obtenerDireccion(simbolo, enSubprogramaCpu1);
            return convertirA16Bits(direccion);
        }

        String dest = "";
        String comp = linea.toUpperCase();
        String jump = "";

        int posIgual = comp.indexOf("=");
        if (posIgual != -1) {
            dest = comp.substring(0, posIgual);
            comp = comp.substring(posIgual + 1);
        }
        int posPuntoComa = comp.indexOf(";");
        if (posPuntoComa != -1) {
            jump = comp.substring(posPuntoComa + 1);
            comp = comp.substring(0, posPuntoComa);
        }
        return "111" + compBits(comp) + destBits(dest) + jumpBits(jump);
    }

    private String compBits(String comp) {
        switch (comp) {
            case "0":
                return "0101010";
            case "1":
                return "0111111";
            case "-1":
                return "0111010";
            case "D":
                return "0001100";
            case "A":
                return "0110000";
            case "!D":
                return "0001101";
            case "!A":
                return "0110001";
            case "-D":
                return "0001111";
            case "-A":
                return "0110011";
            case "D+1":
                return "0011111";
            case "A+1":
                return "0110111";
            case "D-1":
                return "0001110";
            case "A-1":
                return "0110010";
            case "D+A":
            case "A+D":
                return "0000010";
            case "D-A":
                return "0010011";
            case "A-D":
                return "0000111";
            case "D&A":
            case "A&D":
                return "0000000";
            case "D|A":
            case "A|D":
                return "0010101";
            case "M":
                return "1110000";
            case "!M":
                return "1110001";
            case "-M":
                return "1110011";
            case "M+1":
                return "1110111";
            case "M-1":
                return "1110010";
            case "D+M":
            case "M+D":
                return "1000010";
            case "D-M":
                return "1010011";
            case "M-D":
                return "1000111";
            case "D&M":
            case "M&D":
                return "1000000";
            case "D|M":
            case "M|D":
                return "1010101";
            default:
                throw new IllegalArgumentException("Operacion invalida: " + comp);
        }
    }

    private String destBits(String dest) {
        for (int i = 0; i < dest.length(); i++) {
            char c = dest.charAt(i);
            if (c != 'A' && c != 'D' && c != 'M') {
                throw new IllegalArgumentException("Destino invalido: " + dest);
            }
        }
        String bitA = "0";
        String bitD = "0";
        String bitM = "0";
        if (dest.contains("A")) {
            bitA = "1";
        }
        if (dest.contains("D")) {
            bitD = "1";
        }
        if (dest.contains("M")) {
            bitM = "1";
        }
        return bitA + bitD + bitM;
    }

    private String jumpBits(String jump) {
        switch (jump) {
            case "":
                return "000";
            case "JGT":
                return "001";
            case "JEQ":
                return "010";
            case "JGE":
                return "011";
            case "JLT":
                return "100";
            case "JNE":
                return "101";
            case "JLE":
                return "110";
            case "JMP":
                return "111";
            default:
                throw new IllegalArgumentException("Salto invalido: " + jump);
        }
    }
}
