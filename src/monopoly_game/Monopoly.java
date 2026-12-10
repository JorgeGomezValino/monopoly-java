package monopoly_game;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;

import monopoly_core.*;
import monopoly_core.Avatar.TipoAvatar;
import monopoly_core.Casilla.TipoCasilla;
import monopoly_core.Edificio.TipoEdificio;
import monopoly_core.Casilla.TipoCasillaEspecial;
import monopoly_core.ColorString.Color;

public class Monopoly{
    public static final int NCASILLAS = 40;
    public static final int NJUGADORES = 6;

    private Map<String,Jugador> jugadores;
    private ArrayList<Casilla> casillas;
    private Map<Character,Avatar> avatares;
    private HashMap<Color,ArrayList<Casilla>> casillasPorColores;
    private HashMap<TipoCasilla,ArrayList<Casilla>> casillasPorTipos;

    private Queue<String> colajugadores;

    private Tablero tablero;
    private Jugador banca;
    private boolean partidaEmpezada;

    private float premioVuelta;

    private int nCasasCreadas;
    private int nHotelesCreados;
    private int nPiscinasCreadas;
    private int nPistasDeporteCreadas;


    Baraja baraja;


    public Monopoly(File f){
        try {
            Scanner sc = new Scanner(f);

            ArrayList<Casilla> casillas = new ArrayList<>(NCASILLAS);
            Comparator<Casilla> comparador = Comparator.comparingInt(Casilla::getPos);
            this.casillasPorColores = new HashMap<>();
            this.casillasPorTipos = new HashMap<>();
            for(Color c: Color.values()){
                this.casillasPorColores.put(c,new ArrayList<>());
            }
            for(TipoCasilla c: TipoCasilla.values()){
                this.casillasPorTipos.put(c,new ArrayList<>());
            }

            int i = 0;
            while(sc.hasNextLine()){
                String line = sc.nextLine();
                String[] args = line.split(" ");
                Casilla nuevaCasilla;
                if(args.length == 2){
                    nuevaCasilla = new Casilla(args[0],args[1],posArrayAPosTablero(i));
                }else if(args.length == 3){
                    nuevaCasilla = new Casilla(args[0],args[1],args[2],posArrayAPosTablero(i));
                }else{
                    nuevaCasilla = new Casilla(args[0],args[1],args[2],Float.parseFloat(args[3]),posArrayAPosTablero(i));
                }
                casillas.add(nuevaCasilla);
                if(nuevaCasilla.getGrupo() != null){
                    this.casillasPorColores.get(nuevaCasilla.getGrupo()).add(nuevaCasilla);
                }
                this.casillasPorTipos.get(nuevaCasilla.getTipo()).add(nuevaCasilla);
                i++;
            }

            this.jugadores = new HashMap<>();
            this.avatares = new HashMap<>();
            this.tablero = new Tablero(casillas);
            this.partidaEmpezada = false;
            this.casillas = new ArrayList<>(casillas);
            this.casillas.sort(comparador);
            this.colajugadores = new ArrayDeque<>(NJUGADORES);
            this.baraja = new Baraja();
            sc.close();
        }
        catch(FileNotFoundException e){
            System.out.println("No se pudo crear el tablero");
            System.exit(1);
        }

    }

    //GETTERS
    public Tablero getTablero(){
        return this.tablero;
    }
    public Jugador getBanca(){
        return this.banca;
    }
    public List<Casilla> getCasillasPorTipo(TipoCasilla t){
        return this.casillasPorTipos.get(t);
    }
    public List<Casilla> getCasillasPorGrupo(Color c){
        return this.casillasPorColores.get(c);
    }
    public Casilla getSalida(){
        for(Casilla c : this.casillasPorTipos.get(TipoCasilla.ESPECIAL)){
            if(c.esCasillaEspecial(TipoCasillaEspecial.SALIDA)){
                return c;
            }
        }
        return null;
    }
    public Casilla getCarcel(){
        for(Casilla c: this.casillasPorTipos.get(TipoCasilla.ESPECIAL)){
            if(c.esCasillaEspecial(TipoCasillaEspecial.CARCEL)){
                return c;
            }
        }
        return null;
    }
    public Collection<Jugador> getJugadores(){
        return this.jugadores.values();
    }
    public Casilla getCasillaPorNombre(String nombre){
        for(Casilla c : this.casillas){
            if(nombre.equals(c.getNombre())){
                return c;
            }
        }
        return null;
    }
    public Jugador getJugador(String nombre){
        return this.jugadores.get(nombre);
    }
    public Avatar getAvatar(char c){
        return this.avatares.get(c);
    }
    public Jugador getJugadorActual(){
        String nombreActual = this.colajugadores.peek();
        return this.jugadores.get(nombreActual);
    }
    public float getPremioVuelta(){
        return premioVuelta;
    }
    public Jugador getJugadorPorId(char id){
        for(Jugador j : this.jugadores.values()){
            if(j.getAvatar().getId() == id){
                return j;
            }
        }
        return null;
    }
    public String getEnVenta(){
        String resultado = "";
        for(Casilla c : this.casillasPorTipos.get(TipoCasilla.SOLAR)){
            if(c.getPropietario().equals(this.banca)){
                resultado += """
                {
                    nombre:%s,
                    tipo:%s,
                    grupo:%s,
                    valor:%.2f,
                },\n""".formatted(c.getNombre(),c.getTipo(),c.getGrupo(),c.getValor());
            }
        }
        for(Casilla c : this.casillasPorTipos.get(TipoCasilla.TRANSPORTE)){
            if(c.getPropietario().equals(this.banca)){
                resultado += """
                {
                    nombre:%s,
                    tipo:%s,
                    valor:%.2f,
                },\n""".formatted(c.getNombre(),c.getTipo(),c.getValor());
            }
        }
        for(Casilla c : this.casillasPorTipos.get(TipoCasilla.SERVICIOS)){
            if(c.getPropietario().equals(this.banca)){
                resultado += """
                {
                    nombre:%s,
                    tipo:%s,
                    valor:%.2f,
                },\n""".formatted(c.getNombre(),c.getTipo(),c.getValor());
            }
        }
        return resultado;
    }

    public ArrayList<Edificio> getEdificios(){
        ArrayList<Edificio> edificios = new ArrayList<>();
        for(Casilla c : this.casillasPorTipos.get(TipoCasilla.SOLAR)){
            edificios.addAll(c.getEdificios());
        }
        return edificios;
    }
    public ArrayList<Edificio> getEdificiosPorGrupo(Color color){
        ArrayList<Edificio> edificios = new ArrayList<>();
        for(Casilla c : this.casillasPorColores.get(color)){
            edificios.addAll(c.getEdificios());
        }
        return edificios;
    }
    public ArrayList<Edificio> getEdificiosDeJugadorPorGrupo(Jugador j,Color color){
        ArrayList<Edificio> edificios = new ArrayList<>();
        for(Casilla c : j.getPropiedades()){
            if(c.getGrupo().equals(color)){
                edificios.addAll(c.getEdificios());
            }
        }
        return edificios;
    }

    public int getNumeroEdificiosEnGrupo(Color color,TipoEdificio tEd){
        int acumulado = 0;
        for(Casilla c : this.casillasPorColores.get(color)){
            acumulado += c.getNumeroEdificios(tEd);
        }
        return acumulado;
    }

    public void addFortunaInicial(){
        float fortunaInicial = getTotalSolares()/3;
        for(Jugador j: this.jugadores.values()){
            j.setFortuna(fortunaInicial);
        }
    }
    private void addBanca(){
        this.banca = new Jugador();
        for(Casilla c: this.casillas){
            this.banca.addPropiedad(c);
        }
    }
    private void addImpuesto(){
        float impuesto = this.premioVuelta;
        for(Casilla c : this.casillasPorTipos.get(TipoCasilla.IMPUESTOS)){
            c.setImpuestos(impuesto);
            impuesto /= 2;
        }
    }
    private void anhadirTransporte(){
        float valorTransporte = this.premioVuelta;
        for(Casilla c : this.casillasPorTipos.get(TipoCasilla.TRANSPORTE)){
            c.setValor(valorTransporte);
            c.setAlquiler(this.premioVuelta);
        }
    }
    private void anhadirServicio(){
        float valorServicio = this.premioVuelta*0.75f;
        for(Casilla c : this.casillasPorTipos.get(TipoCasilla.SERVICIOS)){
            c.setValor(valorServicio);
            c.setAlquiler(this.premioVuelta/200);
        }
    }
    private String anhadirPrecioVueltas(){
        for(Jugador j: this.jugadores.values()){
            if(j.getVueltas()  < 4){
                return "";
            }
        }
        for(Jugador j :this.jugadores.values()){
            j.resetVueltas();
        }
        for(Casilla c : this.casillasPorTipos.get(TipoCasilla.SOLAR)){
            if(c.getPropietario().equals(this.banca)){
                c.setValor(c.getValor()*1.05f);
            }
        }
        for(Casilla c : this.casillasPorTipos.get(TipoCasilla.TRANSPORTE)){
            if(c.getPropietario().equals(this.banca)){
                c.setValor(c.getValor()*1.05f);
            }
        }
        for(Casilla c : this.casillasPorTipos.get(TipoCasilla.SERVICIOS)){
            if(c.getPropietario().equals(this.banca)){
                c.setValor(c.getValor()*1.05f);
            }
        }
        return "Todos los jugadores han dado 4 vueltas, por lo tanto las casillas sin dueño incrementan su valor en un 5%";
    }
    public String anhadirNuevoJugador(String nombre,String avatar){

        if(this.jugadores.values().size() > NJUGADORES){
            return "No se pueden añadir mas jugadores.";
        }

        TipoAvatar tAvatar = TipoAvatar.aTipoAvatar(avatar);
        if(tAvatar == null){
            return "Este tipo de avatar no es valido. Los tipos disponibles son: sombrero, pelota, coche y esfinge.";
        }
        if(this.jugadores.containsKey(nombre)){
            return "Este jugador ya esta dado de alba";
        }
        Avatar nuevoAvatar = new Avatar(generarLetraAvatar(),tAvatar,this.getSalida());
        this.avatares.put(nuevoAvatar.getId(),nuevoAvatar);
        Jugador nuevoJugador = new Jugador(nombre,nuevoAvatar);
        this.jugadores.put(nombre, nuevoJugador);
        this.colajugadores.add(nombre);
        return
                """
                {
                nombre: %s,
                avatar:%c
                }""".formatted(nombre,nuevoAvatar.getId());
    }

    public boolean esPartidaEmpezada(){
        return partidaEmpezada;
    }
    public boolean tieneTodosSolares(Jugador j,Color color){
        for(Casilla c : this.casillasPorColores.get(color)){
            if(!c.getPropietario().equals(j)){
                return false;
            }
        }
        return true;
    }

    /*
     *
     *      LOGICA JUEGO
     *
     */

    public void empezarPartida(){
        this.partidaEmpezada = true;
        addFortunaInicial();
        this.premioVuelta = getTotalSolares()/this.casillasPorTipos.get(TipoCasilla.SOLAR).size();
        addBanca();
        addImpuesto();
        anhadirTransporte();
        anhadirServicio();
        System.out.println(this.tablero.toString());
    }

    public String comprar(Jugador j,String nombreCasilla){
        Avatar av = j.getAvatar();
        if(av.getModoAvanzado() && av.getTipo().equals(TipoAvatar.Coche)){
            if(av.getPuedeComprar()){
                av.setPuedeComprar(false);
            }else{
                return "El jugador no puede comprar casillas en este turno.";
            }
        }

        Casilla c = j.getAvatar().getCasilla();
        if(!c.getNombre().equals(nombreCasilla)){
            return "%s no puede comprar %s".formatted(j.getNombre(),nombreCasilla);
        }
        if(!c.getPropietario().equals(this.banca)){
            return "%s no puede comprar %s ya que pertenece a otro jugador.".formatted(j.getNombre(),nombreCasilla);
        }
        if(c.getTipo() != TipoCasilla.SOLAR && c.getTipo() != TipoCasilla.TRANSPORTE && c.getTipo() != TipoCasilla.SERVICIOS){
            return "%s no puede comprar %s porque es una casilla de tipo %s".formatted(j.getNombre(),nombreCasilla,c.getTipo());
        }
        if(!j.puedePagar(c.getValor())){
            return "%s no puede comprar %s, ya que tiene %f€ y necesita por lo menos %f€".formatted(j.getNombre(),nombreCasilla,j.getFortuna(),c.getValor());
        }
        j.comprarCasilla();
        this.banca.addBote(c.getValor());
        if(this.tieneTodosSolares(j,c.getGrupo())){
            for(Casilla cs : this.casillasPorColores.get(c.getGrupo())){
                cs.setAlquiler(cs.getAlquiler()*2);
            }
        }

        return "El jugador %s compra la casilla %s por %f€. Su fortuna actual es %f€.".formatted(j.getNombre(),c.getNombre(),c.getValor(),j.getFortuna());

    }
    public String lanzarDados(Dado d){
        Jugador jugadorActual = this.getJugadorActual();
        if(!jugadorActual.getAccion()){
            return "El jugador ya ha lanzado los dados";
        }
        jugadorActual.addVecesDados();
        jugadorActual.setAccion(false);
        int cantidad;
        if(d == null){
            d = new Dado();
            cantidad = d.lanzar();
        }else {
            cantidad = d.debugLanzar();
        }
        //Si esta en la carcel
        if(jugadorActual.estaEncarcelado()){
            int turnosCarcel = jugadorActual.getTurnosCarcel();
            if(turnosCarcel == 2){
                float coste = this.premioVuelta*0.25f;
                jugadorActual.setAccion(true);
                return jugadorActual.desencarcelar(coste,this);
            }
            if(d.getFueronDobles()){
                return mover(cantidad) + jugadorActual.desencarcelar(0,this);
            }
            jugadorActual.setTurnosCarcel(turnosCarcel + 1);
            return "El jugador no ha sacado dados dobles, por lo que sigue en la carcel.";
        }

        //Si saca dados dobles
        if(d.getFueronDobles()){
            jugadorActual.incrementarDadosDobles();

            //Si saco dados dobles 3 veces, a la carcel
            if(jugadorActual.getVecesDadosDobles() == 3){
                jugadorActual.getAvatar().setCasilla(this.getCarcel());
                return "El jugador ha sacado dados dobles tres veces, por lo que va a la carcel.";
            }
            //Puede volver a lanzar los dados
            jugadorActual.setAccion(true);
            return "El jugador ha sacado dados dobles, por lo tanto puede volver a lanzar los dados." + mover(cantidad);
        }

        //Tirada normal
        jugadorActual.setVecesDadosDobles(0);
        jugadorActual.getAvatar().setUltimaTirada(cantidad);
        return mover(cantidad);
    }
    public String mover(int cantidad){
        Jugador j = this.getJugadorActual();
        Avatar av = j.getAvatar();
        Casilla oldCasilla = av.getCasilla();
        int oldPos = oldCasilla.getPos();
        int newPos = oldPos + cantidad;

        String mensaje = "";
        //Si newPos es negativo
        if(newPos < 0){
            newPos = 40 + newPos;
            j.addVueltas(-newPos / 40);
            if(!j.puedePagar(this.premioVuelta)){
                if(this.preguntarHipotecarOBancarrota(this.banca,this.premioVuelta)){
                    return "El jugador %s ha perdido la partida.".formatted(j.getNombre());
                }
            }
            mensaje += "El jugador %s paga %f€ de premio ya que paso por la Salida en sentido contrario.".formatted(j.getNombre(),this.premioVuelta);
            j.removeFortuna(this.premioVuelta);
            newPos = newPos % 40;
        }
        if( newPos > 39){
            j.addFortuna(this.premioVuelta);
            j.addVueltas(newPos / 40);
            j.addCobroSalida(this.premioVuelta);
            mensaje += "El jugador %s recibe %f€ de premio ya que paso por la Salida.".formatted(j.getNombre(),this.premioVuelta);
            mensaje += "\n" + this.anhadirPrecioVueltas();

            newPos = newPos % 40;
        }
        Casilla newCasilla = this.casillas.get(newPos);

        mensaje += String.format("El avatar %c avanza %d posiciones, desde %s hasta %s.",av.getId(),cantidad,oldCasilla.getNombre(),newCasilla.getNombre());
        if(newCasilla.esCasillaEspecial(TipoCasillaEspecial.IRCARCEL)){
            av.setCasilla(this.getCarcel());
            //Eliminar de modo avanzado
            av.setModoAvanzado(false);
            j.addVecesCarcel();
            j.encarcelar();
            return mensaje + "El avatar se coloca en la casilla Carcel.";
        }
        av.setCasilla(newCasilla);
        if(newCasilla.getPropietario().equals(j)){
            if(newCasilla.esTipo(TipoCasilla.SOLAR)){
                newCasilla.addVecesContador(j);
            }
            return mensaje;
        }

        if(newCasilla.getTipo() == TipoCasilla.SERVICIOS){
            float multiplicador = 0;
            for(Casilla c : this.casillasPorTipos.get(TipoCasilla.SERVICIOS)){
                if(c.getPropietario().equals(newCasilla.getPropietario())){
                    multiplicador += 1;
                }
            }
            multiplicador = multiplicador == 1 ? 4*av.getUltimaTirada() : 10*av.getUltimaTirada();
            return mensaje + newCasilla.caer(j,multiplicador,this);
        }
        if(newCasilla.esTipo(TipoCasilla.SOLAR)){
            newCasilla.addVecesContador(j);
            return mensaje + newCasilla.caer(j,1,this);
        }

        if(newCasilla.esTipo(TipoCasilla.COMUNIDAD)){
            System.out.println(mensaje);
            return this.baraja.elegirCartaComunidad(this);
        }
        if(newCasilla.esTipo(TipoCasilla.SUERTE)){
            System.out.println(mensaje);
            return this.baraja.elegirCartaSuerte(this);
        }

        if(newCasilla.esTipo(TipoCasilla.TRANSPORTE)){
            float multiplicador =  0;
            for(Casilla c : this.casillasPorTipos.get(TipoCasilla.TRANSPORTE)){
                if(c.getPropietario().equals(newCasilla.getPropietario())){
                    multiplicador += 1;
                }
            }
            return mensaje + newCasilla.caer(j,multiplicador*0.25f,this);
        }

        return mensaje + newCasilla.caer(j,this);
    }
    public String lanzarDadosAvanzado(Dado d){

        Jugador actual = this.getJugadorActual();
        if(actual.estaEncarcelado()){
            return "%s no puede lanzar los dados en modo avanzado ya que está en la carcel.".formatted(actual.getNombre());
        }

        switch(this.getJugadorActual().getAvatar().getTipo()){
            case Coche:
                return lanzarCoche(d);
            case Esfinge:
                return "El jugador no puede lanzar los dados avanzados porque su avatar es una esfinge";
            case Pelota:
                return lanzarPelota(d);
            case Sombrero:
                return "TODO";
            default:
                return "El jugador no tiene un avatar valido";
        }
    }
    public String lanzarPelota(Dado d){
        Jugador j = this.getJugadorActual();
        Avatar av = j.getAvatar();
        if(!j.getAccion()){
            return "El jugador ya ha lanzado los dados";
        }
        j.setAccion(false);
        int cantidad;
        if(d == null){
            d = new Dado();
            cantidad = d.lanzar();
        }else {
            cantidad = d.debugLanzar();
        }
        ArrayList<Integer> proximosMovimientos = new ArrayList<>();
        if(cantidad > 4){
            proximosMovimientos.add(5);
            for(int i = 6; i <= cantidad; i++){
                if(i % 2 != 0){
                    proximosMovimientos.add(2);
                }
            }
            if(cantidad % 2 == 0){
                proximosMovimientos.add(1);
            }
        }else{
            proximosMovimientos.add(-cantidad);
        }
        av.setProximosMovimientos(proximosMovimientos);
        av.setModoAvanzado(true);
        av.setUltimaTirada(cantidad);
        return "El jugador ha lanzado los dados avanzados y ha sacado un %d.".formatted(cantidad)
                + mover(av.getProximoMovimiento())
                + (av.getCantidadProximosMovimientos() == 0 ? "" : "Utiliza 'avanzar' para consumir los %d movimientos restantes.".formatted(av.getCantidadProximosMovimientos()));

    }
    public String lanzarCoche(Dado d){
        Jugador j = this.getJugadorActual();
        Avatar av = j.getAvatar();

        if(!j.getAccion()){
            return "El jugador ya ha lanzado los dados";
        }
        if(!av.getEnMovimientoCoche()){
            av.setEnMovimientoCoche(true);
            av.setTiradasRestantes(4);
        }
        if(av.getTiradasRestantes() == 0){
            return "El jugador no puede lanzar los dados ya que no le quedan tiradas restantes en modo coche.";
        }
        int cantidad;
        if(d == null){
            d = new Dado();
            cantidad = d.lanzar();
        }else {
            cantidad = d.debugLanzar();
        }
        av.setUltimaTirada(cantidad);
        if(cantidad <= 4){
            av.setTiradasRestantes(0);
            av.setTurnosPenalizacion(3);
            j.setAccion(false);
            return "El jugador ha sacado un %d, por lo tanto no puede lanzar los dados en los proximos dos turnos y acaba el movimiento avanzado.".formatted(cantidad) + mover(-cantidad);
        }
        av.setTiradasRestantes(av.getTiradasRestantes() - 1);
        if(av.getTiradasRestantes() == 0){
            j.setAccion(false);
            return "El jugador ha sacado un %d y acaba el movimiento avanzado.".formatted(cantidad) + mover(cantidad);
        }
        return "El jugador ha sacado un %d, mayor que cuatro, por lo tanto puede volver a lanzar los dados.".formatted(cantidad) + mover(cantidad);
    }
    public String siguienteTurno(){
        Jugador jugadorActual = this.getJugadorActual();
        if(jugadorActual.getActivo() && jugadorActual.getAvatar().getModoAvanzado() && jugadorActual.getAvatar().getCantidadProximosMovimientos() != 0){
            return "El jugador debe acabar de moverse antes de acabar su turno.";
        }
        if(jugadorActual.getActivo() && jugadorActual.getAccion()){
            return "El jugador debe lanzar los dados antes de acabar su turno.";
        }
        this.colajugadores.poll();
        String nombreNuevoJugador = this.colajugadores.peek();
        Jugador nuevoJugador = this.jugadores.get(nombreNuevoJugador);
        nuevoJugador.setAccion(true);
        if(jugadorActual.getActivo()){
            this.colajugadores.offer(jugadorActual.getNombre());
        }
        Avatar av = nuevoJugador.getAvatar();
        switch(av.getTipo()){
            case Coche:
                av.setTiradasRestantes(4);
                av.setModoAvanzado(false);
                if(av.getTurnosPenalizacion() != 0){
                    av.setTurnosPenalizacion(av.getTurnosPenalizacion() - 1);
                    if(av.getTurnosPenalizacion() == 0){
                        nuevoJugador.setAccion(true);
                    }else {
                        nuevoJugador.setAccion(false);
                    }
                }
                break;
        }
        return "El jugador actual es %s".formatted(nombreNuevoJugador);
    }

    public void run(){
        System.out.println("""
                Bienvenido al Monopoly!
                Crea jugadores con 'crear jugador <nombre> <avatar>'
                y cuando ya tengas mas de dos jugadores escribe 'empezar'
                """);
        Prompt prompt = new Prompt();
        prompt.run(this);
    }
    public String edificar(String tipo){
        TipoEdificio t = TipoEdificio.aTipoEdificio(tipo);
        if (t == null){
            return "El tipo de edificio no es valido. Los tipos disponibles son: casa, hotel, piscina y pista de deporte.";
        }
        Jugador j = this.getJugadorActual();
        Avatar a = j.getAvatar();
        Casilla c = a.getCasilla();
        String nombre = "";
        if (c.getTipo() != TipoCasilla.SOLAR){
            return "El jugador actual no esta en una casilla de tipo solar.";
        }
        if(!c.getPropietario().equals(j)){
            return "El jugador actual no es el propietario de la casilla %s".formatted(c.getNombre());
        }
        switch(t){
            case CASA:
                if(c.getNumeroEdificios(t) == 4){
                    return "La casilla %s ya tiene 4 casas.".formatted(c.getNombre());
                }
                if(!tieneTodosSolares(j,c.getGrupo()) && c.getVecesContador(j) <=2 ){
                    return "El jugador no puede edificar casas en la casilla %s porque no tiene todos los solares del grupo %s o no ha caido más de dos veces en la casilla".formatted(c.getNombre(),c.getGrupo());
                }
                if(!comprobarCupoEdificios(t,c)){
                    return "El jugador no puede edificar casas en la casilla %s porque se pasa del máximo del grupo".formatted(c.getNombre());
                }
                this.nCasasCreadas++;
                nombre += "casa-" + this.nCasasCreadas;
                break;
            case HOTEL:
                if(c.getNumeroEdificios(TipoEdificio.CASA) != 4){
                    return "La casilla %s no tiene 4 casas.".formatted(c.getNombre());
                }

                if(!comprobarCupoEdificios(t,c)){
                    return "El jugador no puede edificar hoteles en la casilla %s".formatted(c.getNombre());
                }
                this.nHotelesCreados++;
                nombre += "hotel-" + this.nHotelesCreados;

                break;
            case PISCINA:
                if(!comprobarCupoEdificios(t,c)){
                    return "El jugador no puede edificar piscinas en la casilla %s".formatted(c.getNombre());
                }
                this.nPiscinasCreadas++;
                nombre += "piscina-" + this.nPiscinasCreadas;
                break;
            case PISTA_DE_DEPORTE:
                if(c.getNumeroEdificios(t) == 1){
                    return "La casilla %s ya tiene una pista de deporte.".formatted(c.getNombre());
                }
                if(c.getNumeroEdificios(TipoEdificio.HOTEL) != 2){
                    return "La casilla %s no tiene 2 hoteles.".formatted(c.getNombre());
                }

                if(!comprobarCupoEdificios(t,c)){
                    return "El jugador no puede edificar pistas de deporte en la casilla %s".formatted(c.getNombre());
                }
                this.nPistasDeporteCreadas++;
                nombre += "pista-" + this.nPistasDeporteCreadas;
                break;
        }

        return c.edificar(t,this.premioVuelta,nombre);
    }
    public String vender(String[] args){
        TipoEdificio t = TipoEdificio.aTipoEdificio(args[1]);
        if (t == null){
            return "El tipo de edificio no es valido. Los tipos disponibles son: casa, hotel, piscina y pista de deporte.";
        }
        Casilla solar = this.getCasillaPorNombre(args[2]);
        if(solar == null){
            return "La casilla %s no existe.".formatted(args[2]);
        }
        Jugador j = this.getJugadorActual();
        if(!solar.getPropietario().equals(j)){
            return "No se pueden vender %s en %s. Esta propiedad no pertenece a %s".formatted(t.getValue(),solar.getNombre(),j.getNombre());
        }
        if(solar.getNumeroEdificios(t) == 0){
            return "No se pueden vender %s en %s. No hay ningún edificio de ese tipo en esta propiedad.".formatted(t.getValue(),solar.getNombre());
        }
        int cantidad = Integer.parseInt(args[3]);
        if(cantidad < 0){
            return "No se pueden vender hoteles en %s. La cantidad debe ser positiva.".formatted(solar.getNombre());
        }
        if(cantidad > solar.getNumeroEdificios(t)){
            return "Solamente se puede vender %d %s. Recibiendo %f€".formatted(solar.getNumeroEdificios(t),t.getValue(),solar.venderEdificio(t,solar.getNumeroEdificios(t)));
        }
        return "%s ha vendido %d %s en %s, recibiendo %f€. En la propiedad queda %d %s".formatted(j.getNombre(),cantidad,t.getValue(),solar.getNombre(),solar.venderEdificio(t,cantidad),solar.getNumeroEdificios(t),t.getValue());
    }
    public String estadisticasGlobales(){
        Casilla cMasRentable = null;
        Color grupoMasRentable = null;
        float maximo = 0;
        Casilla cMasFrecuentada = null;
        float veces = 0;
        for(Color g: Color.values()){
            float rentabilidadGrupoActual = 0;
            //Ignorar grupo blanco
            if(g == Color.Blanco){
                continue;
            }
            for(Casilla s: this.casillasPorColores.get(g)){

                if(cMasRentable == null || s.getTotalesGastados() > cMasRentable.getTotalesGastados()){
                    cMasRentable = s;
                }
                rentabilidadGrupoActual += s.getTotalesGastados();
                if(cMasFrecuentada == null || s.getTotalVecesCaidas() > veces){
                    cMasFrecuentada = s;
                    veces = s.getTotalVecesCaidas();
                }
                rentabilidadGrupoActual += s.getTotalesGastados();
            }
            if(rentabilidadGrupoActual > maximo){
                maximo = rentabilidadGrupoActual;
                grupoMasRentable = g;
            }
        }
        Jugador jMasVueltas = null;
        int vueltas = 0;
        Jugador jMasDados = null;
        int dados = 0;
        Jugador jEnCabeza = null;
        for(Jugador j: this.jugadores.values()){
            if(jMasVueltas == null || j.getVueltas() > vueltas){
                jMasVueltas = j;
                vueltas = j.getVueltas();
            }
            if(jMasDados == null || j.getVecesDados() > dados){
                jMasDados = j;
                dados = j.getVecesDados();
            }
            if(jEnCabeza == null || j.getFortuna() > jEnCabeza.getFortuna()){
                jEnCabeza = j;

            }
        }
        return """
        {
        casillaMasRentable: %s,
        grupoMasRentable: %s,
        casillaMasFrecuentada: %s,
        jugadorMasVueltas: %s,
        jugadorMasVecesDados: %s,
        jugadorEnCabeza: %s
        }""".formatted(cMasRentable.getNombre(),grupoMasRentable == null ? "_" : grupoMasRentable,cMasFrecuentada.getNombre(),jMasVueltas.getNombre(),jMasDados.getNombre(),jEnCabeza.getNombre());
    }

    public String deshipotecar(Jugador j, String nombreCasilla) {

        Casilla c = getCasillaPorNombre(nombreCasilla);
        // se comprueba si la propiedad está hipotecada
        if (!c.esHipotecada()) {
            return "%s no puede deshipotecar %s porque no está hipotecada.".formatted(c.getNombre(), nombreCasilla);
        }
        //Comprueba que la casilla es del jugador
        if(!c.getPropietario().equals(j)){
            return "%s no puede deshipotecar %s porque no es de su propiedad.".formatted(j.getNombre(), nombreCasilla);
        }
        // Cada vez que un jugador deshipoteca una casilla de solar, de transporte o de servicio debe pagar un
        // recargo del 10% adicional sobre el valor de la hipoteca.
        float valorHipoteca = 1.1f*(c.getValorInicial()/2.0f);
        // mirar si puede pagarlo para deshipotecar
        if(!j.puedePagar(valorHipoteca)){
            if(this.preguntarHipotecarOBancarrota(this.banca,valorHipoteca)){
                return "El jugador %s ha perdido la partida.".formatted(j.getNombre());
            }
            return "%s no puede deshipotecar %s porque no tiene suficiente dinero.".formatted(j.getNombre(), nombreCasilla);
        }

        j.removeHipoteca(c);

        return "%s paga %.2f por deshipotecar %s.".formatted(j.getNombre(), valorHipoteca, nombreCasilla);

    }
    public  String hipotecar(Jugador j, String nombreCasilla) {

        Casilla c = getCasillaPorNombre(nombreCasilla);

        // comprobar que la casilla pertenece al jugador
        if(c.getPropietario() != j) {
            return "%s no puede hipotecar esta casilla porque no es de su propiedad".formatted(j.getNombre());
        }

        // comprobar que la casilla no está hipotecada
        if(c.esHipotecada()) {
            return "%s no puede hipotecar %s porque ya esta hipotecada".formatted(j.getNombre(), nombreCasilla);
        }

        // comprobar que la casilla es un solar, un transporte o las casillas que se pueden comprar
        if(c.getTipo() != TipoCasilla.SOLAR && c.getTipo() != TipoCasilla.TRANSPORTE && c.getTipo() != TipoCasilla.SERVICIOS){
            return "%s no puede hipotecar %s porque es una casilla de tipo %s".formatted(j.getNombre(), nombreCasilla, c.getTipo());
        }

        // si se hipoteca una casilla tiene que haber 0 edificios en ella
        if(c.getNumeroEdificios(TipoEdificio.CASA) != 0 ||  c.getNumeroEdificios(TipoEdificio.HOTEL) != 0 || c.getNumeroEdificios(TipoEdificio.PISCINA) != 0 || c.getNumeroEdificios(TipoEdificio.PISTA_DE_DEPORTE) != 0) {
            return "%s no puede hipotecar %s porque primero tiene que vender los edificios que contiene.".formatted(j.getNombre(), nombreCasilla);
        }

        // se añade a propiedades hipotecadas
        j.addHipoteca(c);

        // se añade el dinero a la cuenta del jugador
        j.addFortuna((c.getValor())/2.0f);
        return "%s recibe %.2f por hipotecar %s.".formatted(j.getNombre(), (c.getValor())/2.0f, nombreCasilla);

    }
    public boolean preguntarHipotecarOBancarrota(Jugador jugadorAPagar,float cantidadAPagar){
        Jugador jActual = this.getJugadorActual();
        if(jActual.puedePagar(cantidadAPagar)){
            return false;
        }
        //Pregunta si quiere hipotecar o se quiere declarar en bancarrota
        ArrayList<Casilla> hipotecables = jActual.getHipotecables();
        if(hipotecables.isEmpty()){
            this.declararBancarrota(jugadorAPagar);
            return true;
        }
        System.out.println("El jugador %s no puede pagar %f€. ¿Quiere hipotecar alguna propiedad?(s/n)".formatted(jActual.getNombre(),cantidadAPagar));
        Scanner sc = new Scanner(System.in);
        String respuesta = sc.nextLine();
        if(respuesta.equals("s")){
            System.out.println("El jugador %s tiene las siguientes propiedades hipotecables:".formatted(jActual.getNombre()));
            for(int i = 0; i < hipotecables.size(); i++){
                System.out.println("%d. %s".formatted(i+1,hipotecables.get(i).getNombre()));
            }
            System.out.println("¿Que propiedad quiere hipotecar?(Introduzca el número)");
            int respuestaInt = sc.nextInt();
            Casilla c = hipotecables.get(respuestaInt-1);
            //Vende todos los edifios de la casilla antes de hipotecar
            for(TipoEdificio tEd: TipoEdificio.values()){
                c.venderEdificio(tEd,c.getNumeroEdificios(tEd));
            }
            this.hipotecar(jActual,c.getNombre());
            return this.preguntarHipotecarOBancarrota(jugadorAPagar,cantidadAPagar);
        }else{
            this.declararBancarrota(jugadorAPagar);
            return true;
        }
    }
    public void declararBancarrota(Jugador jugadorAPagar){
        Jugador jActual = this.getJugadorActual();
        for(Casilla c : jActual.getPropiedades()){
            c.setPropietario(jugadorAPagar);
        }
        jugadorAPagar.addFortuna(jActual.getFortuna());
        jActual.setFortuna(0);
        jActual.setActivo(false);

        int contador = 0;
        for(Jugador j: this.jugadores.values()){
            contador += j.getActivo() ? 1 : 0;
        }
        if(contador == 1){
            this.finPartida();
        }

        this.siguienteTurno();
    }
    private void finPartida(){
        for(Jugador j: this.jugadores.values()){
            if(j.getActivo()){
                System.out.println("El jugador %s ha ganado la partida.".formatted(j.getNombre()));
                System.exit(0);
            }
        }
    }
    private int posArrayAPosTablero(int i){
        if(i <= 10){
            return i+ 20;
        }
        if(i < 30){
            return i % 2 != 0 ? 19-(i-11)/2 : 31 + (i-12)/2;
        }
        return 39-i;
    }
    private char generarLetraAvatar(){
        Random r = new Random();
        char randomChar = (char)(r.nextInt(90-65)+65);
        if(this.avatares.containsKey(randomChar)){
            return generarLetraAvatar();
        }
        return randomChar;
    }
    private float getTotalSolares(){
        float acumulado = 0;
        for(Casilla c : this.casillasPorTipos.get(TipoCasilla.SOLAR)){
            acumulado += c.getValor();
        }
        return acumulado;
    }
    public Map<TipoEdificio, Integer> cupoEdificios(Color grupo){
        Map<TipoEdificio,Integer> cupo = new HashMap<>();
        List<Casilla> solares = this.casillasPorColores.get(grupo);
        int nCasillasPorGrupo = solares.size();
        for(TipoEdificio tEd: TipoEdificio.values()){
            cupo.put(tEd,nCasillasPorGrupo);
        }
        int nCasas = 0;
        for(Casilla solar: solares){
            for(TipoEdificio tEd: TipoEdificio.values()){
                if(tEd != TipoEdificio.CASA){
                    cupo.put(tEd,cupo.get(tEd) - solar.getNumeroEdificios(tEd));
                }else{
                    nCasas += solar.getNumeroEdificios(tEd);
                }
            }
        }
        if(cupo.get(TipoEdificio.HOTEL) == 0){
            cupo.put(TipoEdificio.CASA,nCasillasPorGrupo - nCasas);
        }else if(cupo.get(TipoEdificio.HOTEL) == 1){
            if(nCasas - 4 > nCasillasPorGrupo){
                cupo.put(TipoEdificio.HOTEL,0);
                cupo.put(TipoEdificio.CASA,nCasillasPorGrupo*4 - nCasas);
            }else{
                cupo.put(TipoEdificio.CASA,nCasillasPorGrupo*4 - nCasas);
            }
        }else{
            cupo.put(TipoEdificio.CASA,nCasillasPorGrupo*4 - nCasas);
        }
        return cupo;
    }
    private boolean comprobarCupoEdificios(TipoEdificio tEd,Casilla c){
        Color color = c.getGrupo();
        switch(tEd){
            case CASA:
                return c.getNumeroEdificios(tEd) < 4 && this.cupoEdificios(color).get(tEd) > 0;
            case HOTEL:
                return c.getNumeroEdificios(TipoEdificio.CASA) == 4 && this.cupoEdificios(color).get(tEd) > 0;
            case PISCINA:
                //Tiene que haber 2 hoteles y dos casas en el grupo
                int nHoteles = 0;
                int nCasas = 0;
                for(Casilla s : this.casillasPorColores.get(color)){
                    nHoteles += s.getNumeroEdificios(TipoEdificio.HOTEL);
                    nCasas += s.getNumeroEdificios(TipoEdificio.CASA);
                }
                return nHoteles >= 1 && nCasas >= 2 && this.cupoEdificios(color).get(tEd) > 0;
            case PISTA_DE_DEPORTE:
                //Tiene que haber 2 hoteles en el grupo
                int nHoteles2 = 0;
                for(Casilla s : this.casillasPorColores.get(color)){
                    nHoteles2 += s.getNumeroEdificios(TipoEdificio.HOTEL);
                }
                return nHoteles2 >= 2 && this.cupoEdificios(color).get(tEd) > 0;
        }
        return false;
    }

}
