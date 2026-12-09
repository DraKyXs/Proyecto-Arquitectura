public class CPU {
    public static class Efecto {
        public boolean escribeRam = false;
        public int dirRam, valorRam;
    }

    public final int id;
    public int a = 0, d = 0, pc = 0;

    public CPU(int id) {
        this.id = id;
    }

    public Efecto ejecutar(Memoria mem) {
        Efecto ef = new Efecto();
        int inst = mem.leerRom(pc);

        if ((inst & 0x8000) == 0) {
            a = inst & 0x7FFF;
            pc = (pc + 1) & 0x7FFF;
            return ef;
        }

        if (((inst >> 13) & 0x7) != 0b111) {
            pc = (pc + 1) & 0x7FFF;
            return ef;
        }

        int aBit = (inst >> 12) & 1;
        int comp = (inst >> 6) & 0x3F;
        int dest = (inst >> 3) & 0x7;
        int jump = inst & 0x7;

        int dirM = a;
        int x = d;
        int y = aBit == 1 ? mem.leerRam(dirM) : a;
        int salida = alu(x, y, comp);

        boolean zr = salida == 0;
        boolean ng = (salida & 0x8000) != 0;
        boolean salta = ((jump & 4) != 0 && ng)
                     || ((jump & 2) != 0 && zr)
                     || ((jump & 1) != 0 && !zr && !ng);

        if ((dest & 1) != 0) {
            ef.escribeRam = true;
            ef.dirRam = dirM & 0x7FFF;
            ef.valorRam = salida;
        }
        if ((dest & 2) != 0) d = salida;
        int pcSiguiente = salta ? (a & 0x7FFF) : ((pc + 1) & 0x7FFF);
        if ((dest & 4) != 0) a = salida & 0x7FFF;
        pc = pcSiguiente;
        return ef;
    }

    static int alu(int x, int y, int c) {
        if ((c & 0x20) != 0) x = 0;
        if ((c & 0x10) != 0) x = ~x & 0xFFFF;
        if ((c & 0x08) != 0) y = 0;
        if ((c & 0x04) != 0) y = ~y & 0xFFFF;
        int out = (c & 0x02) != 0 ? (x + y) & 0xFFFF : (x & y);
        if ((c & 0x01) != 0) out = ~out & 0xFFFF;
        return out;
    }
}
