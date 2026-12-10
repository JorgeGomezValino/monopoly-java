package monopoly_core;

import java.util.ArrayList;

public class Avatar{
    public enum TipoAvatar{
        Sombrero("sombrero"),
        Coche("coche"),
        Pelota("pelota"),
        Esfinge("esfinge");

        private String nombre;
        private TipoAvatar(String n){
            this.nombre = n;
        }

        public String getNombre(){
            return this.nombre;
        }
        public static TipoAvatar aTipoAvatar(String n){
            for(TipoAvatar tipo: TipoAvatar.values()){
                if(tipo.getNombre().equals(n)){
                    return tipo;
                }
            }
            return null;
        }
    }
    private char id;
    private TipoAvatar tipo;
    private Casilla casilla;


    private boolean modoAvanzado;
    private ArrayList<Integer> proximosMovimientos;
    private int ultimaTirada;

    //Coche
    private boolean puedeComprar;
    private int turnosPenalizacion;
    private int tiradasRestantes;
    private boolean enMovimientoCoche;
    //Constructor del avatar
    public Avatar(char id,TipoAvatar tAvatar,Casilla salida){
        this.tipo = tAvatar;
        this.id = id;
        this.casilla = salida;
        salida.addAvatar(this);
        puedeComprar = true;
        switch(tAvatar){
            case Coche:
                this.modoAvanzado = false;
                this.turnosPenalizacion = 0;
                this.tiradasRestantes = 4;
                this.enMovimientoCoche = false;
                break;
        }
    }

    // GETTERS
    public char getId(){
        return this.id;
    }
    public Casilla getCasilla(){
        return this.casilla;
    }
    public TipoAvatar getTipo(){
        return this.tipo;
    }
    // SETTER
    public void setCasilla(Casilla c){
        this.casilla.eliminarAvatar(this);
        this.casilla = c;
        this.casilla.addAvatar(this);
    }

    public void setModoAvanzado(boolean b){
        this.modoAvanzado = b;
    }
    public boolean getModoAvanzado(){
        return this.modoAvanzado;
    }
    public void setProximosMovimientos(ArrayList<Integer> movimientos){
        this.proximosMovimientos = movimientos;
    }
    public int getProximoMovimiento(){
        if(this.proximosMovimientos.size() == 0){
            return 0;
        }
        return this.proximosMovimientos.remove(0);
    }
    public int getCantidadProximosMovimientos(){
        return this.proximosMovimientos.size();
    }
    public void setUltimaTirada(int tirada){
        this.ultimaTirada = tirada;
    }
    public int getUltimaTirada(){
        return this.ultimaTirada;
    }

    // Coche
    public void setPuedeComprar(boolean b){
        this.puedeComprar = b;
    }
    public boolean getPuedeComprar(){
        return this.puedeComprar;
    }
    public void setTurnosPenalizacion(int turnos){
        this.turnosPenalizacion = turnos;
    }
    public int getTurnosPenalizacion(){
        return this.turnosPenalizacion;
    }
    public void setTiradasRestantes(int v){
        this.tiradasRestantes = v;
    }
    public int getTiradasRestantes(){
        return this.tiradasRestantes;
    }
    public void setEnMovimientoCoche(boolean b){
        this.enMovimientoCoche = b;
    }
    public boolean getEnMovimientoCoche(){
        return this.enMovimientoCoche;
    }

    @Override
    // Sirve para pasar el objeto a string
    public String toString() {
        return "%c".formatted(this.id);
    }
    public String toString(Jugador j){
        return """
        {
            id: %c,
            tipo: %s,
            casilla: %s,
            jugador: %s
        }""".formatted(this.id,this.tipo.getNombre(),this.casilla.getNombre(),j.getNombre());
    }

}
