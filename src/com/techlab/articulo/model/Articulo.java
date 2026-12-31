package com.techlab.articulo.model;

public abstract class Articulo {
    private int codigo;
    private String nombre;
    private double precio;
    private Categoria categoria;

    public Articulo(int codigo, String nombre, double precio, Categoria categoria) {
        this.codigo = codigo;
        setNombre(nombre);
        setPrecio(precio);
        setCategoria(categoria);
    }

    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public final void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del artículo no puede estar vacío");
        }
        this.nombre = nombre.trim();
    }

    public double getPrecio() {
        return precio;
    }

    public final void setPrecio(double precio) {
        if (!Double.isFinite(precio) || precio < 0) {
            throw new IllegalArgumentException("El precio debe ser un número finito y no negativo");
        }
        this.precio = precio;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public final void setCategoria(Categoria categoria) {
        if (categoria == null) {
            throw new IllegalArgumentException("El artículo debe tener una categoría");
        }
        this.categoria = categoria;
    }

    public abstract String getTipoArticulo();

    public abstract String getDetalleEspecifico();

    @Override
    public String toString() {
        return "Articulo {\n" +
               "  codigo=" + codigo + ",\n" +
               "  nombre='" + nombre + "',\n" +
               "  precio=" + precio + ",\n" +
               "  categoria='" + categoria.getNombre() + "',\n" +
               "  tipo='" + getTipoArticulo() + "',\n" +
               "  detalle='" + getDetalleEspecifico() + "'\n" +
               "}";
    }
}
