package cl.duoc.cineverde.model;

/**
 * Serie disponible en el video club.
 * Costo de arriendo: base $4.000; si es un pack completo, recargo del 15%.
 */
public class Serie extends Contenido {

    private static final double COSTO_BASE = 4000;
    private static final double RECARGO_PACK_COMPLETO = 0.15;

    private boolean packCompleto;

    public Serie() {
    }

    public Serie(String titulo, int copias, double duracion, boolean packCompleto) {
        super(titulo, copias, duracion);
        setPackCompleto(packCompleto);
    }

    public boolean isPackCompleto() {
        return packCompleto;
    }

    public void setPackCompleto(boolean packCompleto) {
        this.packCompleto = packCompleto;
    }

    @Override
    public double calcularCostoArriendo() {
        if (packCompleto) {
            return COSTO_BASE + COSTO_BASE * RECARGO_PACK_COMPLETO;
        }
        return COSTO_BASE;
    }

    @Override
    public String getTipo() {
        return "Serie";
    }
}
