public class Desensamblador {
    private static final String[] COMP_A = new String[64];
    private static final String[] COMP_M = new String[64];
    static {
        String[][] t = {
            {"101010","0"},{"111111","1"},{"111010","-1"},{"001100","D"},{"110000","A"},
            {"001101","!D"},{"110001","!A"},{"001111","-D"},{"110011","-A"},{"011111","D+1"},
            {"110111","A+1"},{"001110","D-1"},{"110010","A-1"},{"000010","D+A"},{"010011","D-A"},
            {"000111","A-D"},{"000000","D&A"},{"010101","D|A"}
        };
        for (String[] e : t) {
            int c = Integer.parseInt(e[0], 2);
            COMP_A[c] = e[1];
            COMP_M[c] = e[1].replace('A', 'M');
        }
    }

    public static String texto(int inst) {
        if ((inst & 0x8000) == 0) return "@" + (inst & 0x7FFF);
        int prefijo = (inst >> 13) & 7;
        if (prefijo == 0b101) {
            int op = (inst >> 1) & 3, cpu = inst & 1;
            String[] n = {"???", "START", "PAUSE", "STOP"};
            return op == 0 ? "???" : n[op] + " " + cpu;
        }
        if (prefijo != 0b111) return "???";
        int comp = (inst >> 6) & 0x3F;
        String c = ((inst >> 12) & 1) == 1 ? COMP_M[comp] : COMP_A[comp];
        if (c == null) c = "?";
        int dest = (inst >> 3) & 7, jump = inst & 7;
        String d = (((dest & 4) != 0) ? "A" : "") + (((dest & 2) != 0) ? "D" : "") + (((dest & 1) != 0) ? "M" : "");
        String[] j = {"", "JGT", "JEQ", "JGE", "JLT", "JNE", "JLE", "JMP"};
        return (d.isEmpty() ? "" : d + "=") + c + (jump == 0 ? "" : ";" + j[jump]);
    }
}
