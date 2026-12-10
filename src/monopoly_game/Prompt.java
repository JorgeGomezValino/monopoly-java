package monopoly_game;

import java.util.*;

import monopoly_core.*;
import monopoly_core.Casilla.TipoCasillaEspecial;
import monopoly_core.ColorString.Color;
import monopoly_core.Edificio.TipoEdificio;
import monopoly_core.Avatar.TipoAvatar;


public class Prompt{
    private String ultimoComando;
    private Scanner scanner;

    public Prompt(){
        this.ultimoComando = "";
        this.scanner = new Scanner(System.in);
    }

    public void run(Monopoly m){
        while(true){
            System.out.print("$>");
            this.ultimoComando = this.scanner.nextLine();

            if(Objects.equals(this.ultimoComando,"salir")){
                break;
            }

            System.out.println(procesarComando(m));
        }
        this.scanner.close();
    }

    private String procesarComando(Monopoly m){
        String[] args = this.ultimoComando.split(" ");

        // Antes de que empiece la partida
        if (!m.esPartidaEmpezada()){
            if(args[0].equals("empezar")){

                if(m.getJugadores().size() >= 2){
                    m.empezarPartida();
                    return "La partida ha empezado";
                }

                return "Dos o mas jugadores son necesarios para empezar el juego";

            }else if(args[0].equals("crear")){
                return comandoCrear(m,args);
            }
            return "Ese comando no existe o no está disponible en esta etapa del juego";
        }

        //con la partida empezada
        if(!m.getJugadorActual().getActivo()){
            return m.siguienteTurno();
        }
        switch(args[0]){
            case "ver":
                return comandoVer(m,args);
            case "listar":
                return comandoListar(m,args);
            case "describir":
                return comandoDescribir(m,args);
            case "comandos":
                return comandoComandos();
            case "acabar":
                return comandoAcabar(m,args);
            case "jugador":
                return comandoJugador(m);
            case "comprar":
                return comandoComprar(m,args);
            case "mover":
                return debugMover(m,args);
            case "lanzar":
                return comandoLanzarDados(m,args);
            case "edificar":
                return comandoEdificar(m,args);
            case "estadisticas":
                return comandoEstadisticas(m,args);
            case "vender":
                return comandoVender(m,args);
            case "avanzar":
                return comandoAvanzar(m,args);
            case "cambiar":
                return comandoCambiar(m,args);
            case "hipotecar":
                return comandoHipotecar(m,args);
            case "deshipotecar":
                return comandoDeshipotecar(m,args);
            case "bancarrota":
                return comandoBancarrota(m,args);
            case "debugBroke":
                m.getJugadorActual().setFortuna(0);
                return "";
            case "salir":
                return comandoSalir(m,args);
            default:
                return "Ese comando no existe";
        }

    }
    private String comandoVer(Monopoly m,String[] args){
        return args.length > 1 &&  args[1].equals("tablero") ? m.getTablero().toString() : "- ver: <tablero>";
    }

    private String comandoListar(Monopoly m,String[] args){
        if(args.length < 2){
            return "- listar <jugadores | avatares | edificios> <grupoEdificio>";
        }

        String result = "";
        switch(args[1]){
            case "jugadores":
                for(Jugador j: m.getJugadores()){
                    result += j.toString();
                }
                return result;
            case "avatares":
                for(Jugador j: m.getJugadores()) {
                    result += j.getAvatar().toString(j);
                }
                return result;
            case "edificios":
                if(args.length == 2){
                    for(Casilla s: m.getCasillasPorTipo(Casilla.TipoCasilla.SOLAR)){
                        for(Edificio e : s.getEdificios()){
                            result += e.toString(s);
                        }
                    }
                    return result.isEmpty() ? "No hay edificios en el tablero." : result;
                }
                Color grupo = null;
                for(Color c : Color.values()){
                    if(c.name().toUpperCase().equals(args[2].toUpperCase())){
                        grupo = c;
                    }
                }
                if(grupo == null){
                    return "Ese grupo de edificios no existe.";
                }
                for(Casilla s: m.getCasillasPorGrupo(grupo)){
                    result += s.imprimirListarGrupo();
                }
                Map<TipoEdificio, Integer> edificios = m.cupoEdificios(grupo);
                String mensaje1 = "Aún se pueden edificar ";
                String mensaje2 = "Ya no se pueden construir ";
                Iterator<Map.Entry<TipoEdificio,Integer>> it = edificios.entrySet().iterator();
                while(it.hasNext()){
                    Map.Entry<TipoEdificio,Integer> e = it.next();
                    if(e.getValue() > 0){

                        if(!it.hasNext()){
                            mensaje1 += e.getValue() + " " + e.getKey().getValue() + (e.getValue() == 1 ? "" : "s");
                            break;
                        }
                        mensaje1 += e.getValue() + " " + e.getKey().getValue() + (e.getValue() == 1 ? "" : "s")+ ", ";
                    }else{
                        if(!it.hasNext()){
                            mensaje2 += e.getValue() +" " + e.getKey().getValue() + (e.getValue() == 1 ? "" : "s");
                            break;
                        }
                        mensaje2 += e.getValue() +" " + e.getKey().getValue() + (e.getValue() == 1 ? "" : "s") + ", ";
                    }
                }
                mensaje1 += ".";
                if(mensaje1.equals("Aún se pueden edificar ")){
                    return result + mensaje2;
                }else if(mensaje2.equals("Ya no se pueden construir ")){
                    return result + mensaje1;
                }
                return result + "\n" + mensaje1 + ". " + mensaje2;

            case "enventa":
                return m.getEnVenta();
            default:
                return "- listar <jugadores | avatares | edificios> <grupoEdificio>";
        }
    }

    private String comandoDescribir(Monopoly m, String[] args){
        if(args.length < 2){
            return "- describir <nombreCasilla | jugador | avatar> < nombreJugador| nombreAvatar | >";
        }
        switch(args[1]){
            case "jugador":
                if(args.length != 3){
                    return "- describir <nombreCasilla | jugador | avatar> < nombreJugador| nombreAvatar | >";
                }
                Jugador j = m.getJugador(args[2]);
                if(j == null){
                    return "Ese jugador no existe.";
                }
                return j.toString();
            case "avatar":
                Avatar av = m.getAvatar(args[2].charAt(0));
                if(av == null){
                    return "Ese avatar no existe.";
                }
                Jugador jAsociado = m.getJugadorPorId(av.getId());
                return av.toString(jAsociado);
            default:
                Casilla c = m.getCasillaPorNombre(args[1]);
                if(c != null){

                    if(c.esCasillaEspecial(TipoCasillaEspecial.CARCEL) || c.esCasillaEspecial(TipoCasillaEspecial.PARKING)){
                        return c.toString(m);
                    }

                    return c.toString();
                }
                return "Esa casilla no existe";
        }
    }

    private String comandoComandos(){
        return """
            - ver tablero
            - crear <jugador> <nombre> <avatar>
            - listar <jugadores | avatares | edificios> <grupoEdificio>
            - describir <nombreCasilla | jugador | avatar> < nombreJugador| nombreAvatar | >
            - acabar <turno>
            - lanzar <dados>
            - jugador
            - estadisticas <jugador>
            - vender <tipoEdificio> <casilla> <cantidad>
            - hipotecar <casilla>
            - deshipotecar <casilla>
            - bancarrota
            - edificar <tipoEdificio>
            - cambiar modo
            - avanzar
            - comandos
            """;
    }

    private String comandoAcabar(Monopoly m,String[] args){
        if(args.length != 2 || !Objects.equals(args[1],"turno")){
            return "- acabar <turno>";
        }
        return m.siguienteTurno();
    }
    private String comandoJugador(Monopoly m){
        Jugador j = m.getJugadorActual();
        return String.format("""
                {
                    nombre: %s,
                    avatar: %s
                }
                """, j.getNombre(),j.getAvatar().getId());
    }
    private String comandoComprar(Monopoly m,String[] args){
        if(args.length != 2){
            return "- comprar <casilla>";
        }
        return m.comprar(m.getJugadorActual(),args[1]);
    }

    private String debugMover(Monopoly m, String[] args){
        return m.mover(Integer.parseInt(args[1]));

    }

    private String comandoLanzarDados(Monopoly m,String[] args){
        if(args.length < 2 || !args[1].equals("dados")){
            return "- lanzar <dados>";
        }
        if(m.getJugadorActual().getAvatar().getTipo().equals(TipoAvatar.Coche) && m.getJugadorActual().getAvatar().getTurnosPenalizacion() != 0){
            return "El avatar actual no puede lanzar los dados hasta que termine su penalización. Turnos restantes:%d".formatted(m.getJugadorActual().getAvatar().getTurnosPenalizacion());
        }
        Dado d = null;
        if(args.length >= 3 && args[2].equals("debug")){
            d = new Dado(Integer.parseInt(args[3]),Integer.parseInt(args[4]));
        }
        if(m.getJugadorActual().getAvatar().getModoAvanzado()){
            return m.lanzarDadosAvanzado(d) + "\n" + m.getTablero() + m.getJugadorActual().imprimirEstado();
        }
        return m.lanzarDados(d) + "\n" + m.getTablero() + m.getJugadorActual().imprimirEstado();
    }

    private String comandoCrear(Monopoly m,String[] args){
        if(args.length != 4 && args[1].equals("jugador")){
            return "- crear <jugador> <nombre> <avatar>";
        }
        return m.anhadirNuevoJugador(args[2], args[3]);
    }
    private String comandoVender(Monopoly m,String[] args){
        if(args.length != 4){
            return "- vender <edificio> <casilla> <cantidad>";
        }
        return m.vender(args);
    }

    private String comandoSalir(Monopoly m,String[] args){
        if(args.length != 2 || !args[1].equals("carcel")){
            return "- salir <carcel>";
        }
        Jugador j = m.getJugadorActual();
        if(!j.estaEncarcelado()){
            return "El jugador actual no esta en la carcel";
        }
        if(!j.getAccion()){
            return "%s ya ha intentado salir de la carcel lanzando los dados.".formatted(j.getNombre());
        }
        float coste = m.getPremioVuelta()*0.25f;
        if(!j.puedePagar(coste)){
            if(j.getTurnosCarcel() == 3){
                m.preguntarHipotecarOBancarrota(m.getBanca(),coste);
            }
            return "%s no puede pagar salir de la carcel.".formatted(j.getNombre());
        }
        j.desencarcelar(coste,m);
        return "%s paga %f€ y sale de la cárcel. Puede lanzar los dados.".formatted(j.getNombre(),coste);
    }
    //Opciones: estadisticas o estadisticas <jugador>
    private String comandoEstadisticas(Monopoly m,String[] args){
        if(args.length == 1){
            return m.estadisticasGlobales();
        }
        if(args.length != 2){
            return "- estadisticas <jugador>";
        }
        Jugador j = m.getJugador(args[1]);
        if(j == null){
            return "Ese jugador no existe.";
        }
        return j.imprimirEstadisticas();
    }
    //Avanzar en modo avanzado
    private String comandoAvanzar(Monopoly m,String[] args){
        Jugador j = m.getJugadorActual();
        Avatar a = j.getAvatar();
        if(j.estaEncarcelado()){
            return "El jugador actual está encarcelado.";

        }
        if(!a.getModoAvanzado()){
            return "El avatar actual no está en modo avanzado.";
        }
        if(a.getCantidadProximosMovimientos() == 0){
            return "Ya se acabo el movimiento avanzado.";
        }
        int mov = a.getProximoMovimiento();
        return m.mover(mov) + "\n" + m.getTablero() + m.getJugadorActual().imprimirEstado();
    }
    //Cambiar modo
    private String comandoCambiar(Monopoly m,String[] args){
        if(args.length != 2){
            return "- cambiar modo";
        }
        Jugador j = m.getJugadorActual();
        Avatar a = j.getAvatar();

        if(a.getModoAvanzado() && (a.getCantidadProximosMovimientos() != 0 || a.getEnMovimientoCoche())){
            return "El avatar actual no puede cambiar de modo mientras esté en movimiento avanzado.";
        }
        if(a.getModoAvanzado()){
            a.setModoAvanzado(false);
            return "A partir de ahora el avatar %c, de tipo %s, se moverá en modo normal.".formatted(a.getId(),a.getTipo().getNombre());
        }
        a.setModoAvanzado(true);
        a.setProximosMovimientos(new ArrayList<Integer>());
        return "A partir de ahora el avatar %c, de tipo %s, se moverá en modo avanzado.".formatted(a.getId(),a.getTipo().getNombre());

    }
    private String comandoEdificar(Monopoly m,String[] args){
        if(args.length != 2){
            return "- edificar <tipoEdificio>";
        }
        return m.edificar(args[1]);
    }
    private String comandoDeshipotecar(Monopoly m, String[] args) {
        if (args.length != 2) {
            return "- deshipotecar <casilla>";
        }
        return m.deshipotecar(m.getJugadorActual(), args[1]);
    }

    private String comandoHipotecar(Monopoly m, String[] args) {
        if (args.length != 2) {
            return "- hipotecar <casilla>";
        }
        return m.hipotecar(m.getJugadorActual(), args[1]);
    }
    private String comandoBancarrota(Monopoly m, String[] args){
        Jugador j = m.getJugadorActual();
        m.declararBancarrota(m.getBanca());
        return "El jugador %s se ha declarado en bancarrota. Sus propiedades pasan a estar de nuevo en venta al precio al que estaban.".formatted(j.getNombre()) +
                "El jugador actual es %s".formatted(m.getJugadorActual().getNombre());
    }

}
