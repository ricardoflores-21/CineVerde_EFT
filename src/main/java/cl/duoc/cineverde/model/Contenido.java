package cl.duoc.cineverde.model;

/**
 * Representa a cualquier título disponible para arriendo en el Video Club CineVerde.
 */
public abstract class Contenido {

    private int id;
    private String titulo;
    private int copias;
    private double duracion;

    protected Contenido() {
    }

    public Contenido(String titulo, int copias, double duracion) {
        setTitulo(titulo);
        setCopias(copias);
        setDuracion(duracion);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new IllegalArgumentException("El título no puede ser nulo ni vacío.");
        }
        this.titulo = titulo.trim();
    }

    public int getCopias() {
        return copias;
    }

    public void setCopias(int copias) {
        if (copias < 0 || copias > 30) {
            throw new IllegalArgumentException("Las copias disponibles deben estar entre 0 y 30.");
        }
        this.copias = copias;
    }

    public double getDuracion() {
        return duracion;
    }

    public void setDuracion(double duracion) {
        if (duracion <= 0) {
            throw new IllegalArgumentException("La duración debe ser mayor que cero.");
        }
        this.duracion = duracion;
    }

    public abstract double calcularCostoArriendo();

    public abstract String getTipo();

    @Override
    public String toString() {
        return "Título: " + titulo + " | Copias: " + copias;
    }
}
