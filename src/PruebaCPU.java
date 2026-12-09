import java.io.File;
import java.util.ArrayList;
import java.util.Scanner;

public class PruebaCPU {
    public static void main(String[] args) throws Exception {
        ArrayList<Integer> palabras = new ArrayList<>();
        Scanner lector = new Scanner(new File(args[0]));
        while (lector.hasNextLine()) {
            String linea = lector.nextLine().trim();
            if (!linea.isEmpty()) palabras.add(Integer.parseInt(linea, 2));
        }
        lector.close();
        int[] prog = new int[palabras.size()];
        for (int i = 0; i < prog.length; i++) prog[i] = palabras.get(i);

        Memoria mem = new Memoria();
        mem.cargarPrograma(prog);
        CPU cpu = new CPU(0);

        if (args.length > 4) {
            for (String par : args[4].split(",")) {
                String[] kv = par.split("=");
                mem.escribirRam(Integer.parseInt(kv[0].trim()), Integer.parseInt(kv[1].trim()));
            }
        }

        int ciclos = args.length > 1 ? Integer.parseInt(args[1]) : prog.length;
        for (int c = 0; c < ciclos && mem.pcValido(cpu.pc); c++) {
            CPU.Efecto ef = cpu.ejecutar(mem);
            if (ef.escribeRam) mem.escribirRam(ef.dirRam, ef.valorRam);
        }

        System.out.printf("A=%d D=%d PC=%d%n", cpu.a, Memoria.conSigno(cpu.d), cpu.pc);
        if (args.length > 3) {
            for (int dir = Integer.parseInt(args[2]); dir <= Integer.parseInt(args[3]); dir++) {
                System.out.printf("RAM[%d] = %d%n", dir, Memoria.conSigno(mem.leerRam(dir)));
            }
        }
    }
}
