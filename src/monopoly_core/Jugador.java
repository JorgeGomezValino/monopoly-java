package monopoly_core;
import monopoly_game.Monopoly;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

// Se definen los atributos de cada jugador
public class Jugador{

    private String nombre;
    private Avatar avatar;
    private float fortuna;
    private ArrayList<Casilla> propiedades;
    private ArrayList<Casilla> hipotecas;
    private boolean accion;

    private boolean encarcelado;
    private int turnosEnLaCarcel;

    private int vecesDoblesDados;
    private int vueltas;

    private float gastosTotales;

    private float bote;
    private boolean activo;
    //ESTADISTICAS
    private float dineroInvertido;
    private float pagoTasasImpuestos;
    private float pagoAlquileres;
    private float cobroAlquileres;
    private float cobroSalida;
    private float premiosInversionesOBote;
    private int vecesCarcel;
    private int vecesDados;
    // Constructor de un jugador normal
    public Jugador(String nombre,Avatar avatar){
        this.nombre = nombre;
        this.fortuna = 0;
        this.propiedades = new ArrayList<>();
        this.hipotecas = new ArrayList<>();
        this.avatar = avatar;
        this.accion = true;
        this.encarcelado = false;
        this.gastosTotales = 0;
        this.activo = true;
    }
    // Constructor de la banca
    public Jugador(){
        this.nombre = "Banca";
        this.fortuna = -1;
        this.propiedades = new ArrayList<>();
        this.bote = 0;
    }

    // Getters
    public Avatar getAvatar(){
        return this.avatar;
    }
    public String getNombre(){
        return this.nombre;
    }
    public boolean getAccion(){
        return this.accion;
    }
    public float getFortuna(){
        return this.fortuna;
    }
    public int getTurnosCarcel(){
        return this.turnosEnLaCarcel;
    }
    public int getVueltas(){
        return this.vueltas;
    }
    public int getVecesDados(){
        return this.vecesDados;
    }
    public void addVecesDados(){
        this.vecesDados += 1;
    }
    public int getVecesDadosDobles(){
        return this.vecesDoblesDados;
    }
    public float getBote(){
        float bote = this.bote;
        this.bote = 0;
        return bote;
    }
    public float getFortunaTotal(){
        float valorPropiedades = 0;
        float valorEdificios = 0;
        for(Casilla c : this.propiedades){
            valorPropiedades += c.getValor();
            for(Edificio e : c.getEdificios()){
                valorEdificios += e.getValorInicial();
            }
        }
        return this.fortuna + valorPropiedades + valorEdificios;

    }
    public List<Casilla> getPropiedades(){
        return this.propiedades;
    }


    // Setters
    public void setFortuna(float fortuna){
        this.fortuna = fortuna;
    }
    public void setAccion(boolean a){
        this.accion = a;
    }
    public void setActivo(boolean a){
        this.activo = a;
    }
    public void setVecesDadosDobles(int veces){
        this.vecesDoblesDados = veces;
    }
    public void setTurnosCarcel(int t){
        this.turnosEnLaCarcel =  t;
    }

    public void addFortuna(float fortuna){
        this.fortuna += fortuna;
    }
    public void addPropiedad(Casilla c){
        this.propiedades.add(c);
        c.setPropietario(this);
    }
    public void addVueltas(int vueltas){
        this.vueltas +=vueltas;
    }
    public void addBote(float cantidad){
        this.bote += cantidad;
    }
    public void addHipoteca(Casilla c){
        this.hipotecas.add(c);
        c.setHipotecada(true);
    }
    public void removeHipoteca(Casilla c){
        this.hipotecas.remove(c);
        c.setHipotecada(false);
    }
    //////////////////////
    // ESTADISTICAS
    public void addInversion(float cantidad){
        this.dineroInvertido += cantidad;
    }
    public void addGastos(float cantidad){
        this.gastosTotales += cantidad;
    }
    public void addPagoTasasImpuestos(float cantidad){
        this.pagoTasasImpuestos += cantidad;
    }
    public void addPagoAlquileres(float cantidad){
        this.pagoAlquileres += cantidad;
    }
    public void addCobroAlquileres(float cantidad){
        this.cobroAlquileres += cantidad;
    }
    public void addCobroSalida(float cantidad){
        this.cobroSalida += cantidad;
    }
    public void addPremiosInversionesOBote(float cantidad){
        this.premiosInversionesOBote += cantidad;
    }
    public void addVecesCarcel(){
        this.vecesCarcel += 1;
    }
    //////////////////////


    public void incrementarDadosDobles(){
        this.vecesDoblesDados += 1;
    }


    public void removeFortuna(float cantidad){
        gastosTotales += cantidad;
        this.fortuna -= cantidad;
    }
    public void resetVueltas(){
        this.vueltas -= 4;
    }

    public void encarcelar(){
        this.avatar.setModoAvanzado(false);
        this.avatar.setProximosMovimientos(new ArrayList<>());
        this.turnosEnLaCarcel = 0;
        this.encarcelado = true;
    }
    public String desencarcelar(float coste, Monopoly m){
        if(coste == 0){
            return "El jugador ha sacado dados dobles, por lo que sale de la carcel.";
        }
        if(!this.puedePagar(coste)){
            if(m.preguntarHipotecarOBancarrota(m.getBanca(),coste)){
                return "El jugador se ha declarado en bancarrota, por lo que pierde la partida y acaba su turno.";
            }
        }
        this.removeFortuna(coste);
        this.encarcelado = false;
        return "%s paga %.2f€ y sale de la cárcel. Puede lanzar los dados.".formatted(this.nombre,coste);
    }
    public boolean estaEncarcelado(){ return this.encarcelado; };
    public boolean puedePagar(float cantidad){
        return this.fortuna >= cantidad;
    }

    public ArrayList<Casilla> getHipotecables(){
        ArrayList<Casilla> hipotecables = new ArrayList<>();
        for(Casilla c : this.propiedades){
            if(!c.esHipotecada()){
                hipotecables.add(c);
            }
        }
        return hipotecables;
    }

    public String imprimirEstado(){
        return """
            \n\nSituacion de %s{
            fortuna:%.2f,
            propiedades:%s,
            gastos:%.2f
            }""".formatted(this.nombre,this.fortuna,this.propiedadesToString(this.propiedades),this.gastosTotales);
    }
    public void comprarCasilla(){
        Casilla c = this.avatar.getCasilla();
        this.fortuna -= c.getValor();
        this.propiedades.add(c);
        c.setPropietario(this);
        this.dineroInvertido += c.getValor();
        this.gastosTotales += c.getValor();
    }
    public String imprimirEstadisticas(){
        return """
        {
            dineroInvertido: %.2f,
            pagoTasasEImpuestos: %.2f,
            pagoDeAlquileres: %.2f,
            cobroDeAlquileres: %.2f,
            pasarPorCasillaDeSalida: %.2f,
            premiosInversionesOBote: %.2f,
            vecesEnLaCarcel: %d
        }""".formatted(this.dineroInvertido,this.pagoTasasImpuestos,this.pagoAlquileres,this.cobroAlquileres,this.cobroSalida,this.premiosInversionesOBote,this.vecesCarcel);
    }
    public boolean getActivo(){
        return this.activo;
    }
    @Override
    public boolean equals(Object obj) {
        if(this == obj){
            return true;
        }
        if(obj == null){
            return false;
        }
        if(getClass() != obj.getClass()){
            return false;
        }
        final Jugador otro = (Jugador) obj;
        return this.nombre.equals(otro.getNombre());
    }

    @Override
    public String toString() {
        String edificios = "[";
        for(Casilla c : this.propiedades){
            for(Edificio e: c.getEdificios()){
                edificios += e.toString() + ", ";
            }
        }
        edificios += "]";
        return """
        {
            nombre: %s,
            avatar: %c,
            fortuna: %.2f,
            propiedades: %s,
            hipotecas: %s,
            edificios: %s
        }\n""".formatted(this.nombre,this.avatar.getId(),this.fortuna,this.propiedadesToString(this.propiedades),this.propiedadesToString(this.hipotecas),edificios);
    }

    private String propiedadesToString(List<Casilla> casillas){
        String result = "[";
        Iterator<Casilla> it = casillas.iterator();
        while(it.hasNext()){
            Casilla c = it.next();
            if(!it.hasNext()){
                result += c.getNombre();
            }else{
                result += c.getNombre() + ",";
            }
        }
        result += "]";
        return result;
    }

}
