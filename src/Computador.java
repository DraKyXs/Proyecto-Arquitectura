import java.util.ArrayList;
public class Computador {
    public final Memoria mem = new Memoria();
    public final CPU[] cpus = { new CPU(0, CPU.Estado.EJECUTANDO), new CPU(1, CPU.Estado.DETENIDA) };
    public int ciclo = 0;
    public boolean traza = false;
    public final ArrayList<String> advertencias = new ArrayList<>();

    public boolean enMarcha() {
        return cpus[0].estado == CPU.Estado.EJECUTANDO || cpus[1].estado == CPU.Estado.EJECUTANDO;
    }

    public void paso() {
        CPU.Efecto[] efectos = new CPU.Efecto[2];
        int[] pcAntes = new int[2];
        String[] estadoAntes = new String[2];

        for (CPU cpu : cpus) {
            estadoAntes[cpu.id] = cpu.estado.name();
            pcAntes[cpu.id] = cpu.pc;
            if (cpu.estado != CPU.Estado.EJECUTANDO) continue;
            if (!mem.pcValido(cpu.pc)) {
                advertencias.add("Ciclo " + ciclo + ": CPU " + cpu.id + " con PC=" + cpu.pc
                        + " fuera del programa (falto un STOP). Se detiene.");
                cpu.estado = CPU.Estado.DETENIDA;
                estadoAntes[cpu.id] = "DETENIDA(PC invalido)";
                continue;
            }
            efectos[cpu.id] = cpu.ejecutar(mem);
        }
      
        for (int i = 1; i >= 0; i--){
            CPU.Efecto e = efectos[i];
            if (e != null && e.escribeRam) {
                if (i == 1 && efectos[0] != null && efectos[0].escribeRam && efectos[0].dirRam == e.dirRam) {
                    advertencias.add("Ciclo " + ciclo + ": ambas CPUs escriben RAM[" + e.dirRam + "]; gana CPU 0.");
                }
                mem.escribirRam(e.dirRam, e.valorRam);
            }
        }

        for (int i = 0; i < 2; i++) {
            CPU.Efecto e = efectos[i];
            if (e == null || e.control == null) continue;
            CPU objetivo = cpus[e.control.destino];
            switch (e.control.tipo) {
                case "START":
                    if (objetivo.estado == CPU.Estado.DETENIDA) {
                        objetivo.pc = e.control.pcInicio & 0x7FFF;
                        objetivo.estado = CPU.Estado.EJECUTANDO;
                    } else if (objetivo.estado == CPU.Estado.PAUSADA) {
                        objetivo.estado = CPU.Estado.EJECUTANDO;
                    } else {
                        advertencias.add("Ciclo " + ciclo + ": START " + objetivo.id + " ignorado (ya ejecutando).");
                    }
                    break;
                case "PAUSE":
                    if (objetivo.estado == CPU.Estado.EJECUTANDO) objetivo.estado = CPU.Estado.PAUSADA;
                    break;
                case "STOP":
                    objetivo.estado = CPU.Estado.DETENIDA;
                    break;
            }
        }

        if (traza) {
            StringBuilder sb = new StringBuilder(String.format("ciclo %3d |", ciclo));
            for (int i = 0; i < 2; i++) {
                if (efectos[i] != null) {
                    sb.append(String.format(" CPU%d pc=%-3d %-12s A=%-5d D=%-6d |", i, pcAntes[i],
                            efectos[i].mnemonico, cpus[i].a, Memoria.conSigno(cpus[i].d)));
                } else {
                    sb.append(String.format(" CPU%d %-47s |", i, "(" + estadoAntes[i] + ")"));
                }
            }
            System.out.println(sb);
        }
        ciclo++;
    }

    public boolean ejecutar(int maxCiclos) {
        while (enMarcha()) {
            if (ciclo >= maxCiclos) return false;
            paso();
        }
        return true;
    }
}
