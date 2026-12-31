package com.techlab.articulo.model;

public class ArticuloAlimenticio extends Articulo {
    private int diasParaVencimiento;

    public ArticuloAlimenticio(int codigo, String nombre, double precio, Categoria categoria, int diasParaVencimiento) {
        super(codigo, nombre, precio, categoria);
        setDiasParaVencimiento(diasParaVencimiento);
    }

    public int getDiasParaVencimiento() {
        return diasParaVencimiento;
    }

    public final void setDiasParaVencimiento(int diasParaVencimiento) {
        if (diasParaVencimiento < 0) {
            throw new IllegalArgumentException("Los días para vencimiento no pueden ser negativos");
        }
        this.diasParaVencimiento = diasParaVencimiento;
    }

    @Override
    public String getTipoArticulo() {
        return "Alimenticio";
    }

    @Override
    public String getDetalleEspecifico() {
        return "Días para vencimiento: " + diasParaVencimiento;
    }

    @Override
    public String toString() {
        return super.toString() + " [subtipo alimenticio]";
    }
}
