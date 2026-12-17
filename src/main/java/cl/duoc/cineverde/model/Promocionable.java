package cl.duoc.cineverde.model;

/**
 * Contrato que cumplen los títulos que participan en el programa de
 * promociones del video club.
 */
public interface Promocionable {
    boolean estaEnPromocion();
    void marcarEnPromocion();
}
