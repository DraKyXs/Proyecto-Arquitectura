public class Memoria {
    public static final int N = 32768;
    private final int[] rom = new int[N];
    private final int[] ram = new int[N];
    private int largoProg = 0;

    public void cargarPrograma(int[] instrucciones) {
        if (instrucciones.length > N) {
            throw new IllegalArgumentException("Programa más grande que la ROM: " + instrucciones.length);
        }
        for (int i = 0; i < instrucciones.length; i++) {
            rom[i] = instrucciones[i] & 0xFFFF;
        }
        largoProg = instrucciones.length;
    }

    public int largoProg() {
        return largoProg;
    }

    public boolean pcValido(int pc) {
        return pc >= 0 && pc < largoProg;
    }

    public int leerRom(int direccion) {
        return rom[direccion & 0x7FFF];
    }

    public int leerRam(int direccion) {
        return ram[direccion & 0x7FFF];
    }

    public void escribirRam(int direccion, int valor) {
        ram[direccion & 0x7FFF] = valor & 0xFFFF;
    }

    public static int conSigno(int valor) {
        return (short) valor;
    }
}
