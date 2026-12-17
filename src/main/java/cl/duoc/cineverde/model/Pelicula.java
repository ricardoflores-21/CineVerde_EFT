package cl.duoc.cineverde.model;

/**
 * Película disponible en el video club. Participa en el programa de promociones.
 * Costo de arriendo: base $3.000; si es un estreno, recargo del 30%.
 */
public class Pelicula extends Contenido implements Promocionable {

    private static final double COSTO_BASE = 3000;
    private static final double RECARGO_ESTRENO = 0.30;

    private String genero;
    private boolean estreno;
    private boolean enPromocion;

    public Pelicula() {
    }

    public Pelicula(String titulo, int copias, double duracion, String genero, boolean estreno) {
        super(titulo, copias, duracion);
        setGenero(genero);
        setEstreno(estreno);
        this.enPromocion = false;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public boolean isEstreno() {
        return estreno;
    }

    public void setEstreno(boolean estreno) {
        this.estreno = estreno;
    }

    @Override
    public boolean estaEnPromocion() {
        return enPromocion;
    }

    @Override
    public void marcarEnPromocion() {
        this.enPromocion = true;
    }

    @Override
    public double calcularCostoArriendo() {
        if (estreno) {
            return COSTO_BASE + COSTO_BASE * RECARGO_ESTRENO;
        }
        return COSTO_BASE;
    }

    @Override
    public String getTipo() {
        return "Película";
    }
}
