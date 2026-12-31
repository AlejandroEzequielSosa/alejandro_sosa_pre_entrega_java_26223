package com.techlab.articulo;

import com.techlab.articulo.model.Articulo;
import com.techlab.articulo.model.ArticuloAlimenticio;
import com.techlab.articulo.model.ArticuloElectronico;
import com.techlab.articulo.model.Categoria;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class PruebasPreentrega {
    public static void main(String[] args) {
        probarValidacionesDelModelo();
        probarCrud();
        System.out.println("Todas las pruebas pasaron.");
    }

    private static void probarValidacionesDelModelo() {
        Categoria categoria = new Categoria(1, "Categoría de prueba", "Artículos de prueba");
        ArticuloElectronico electronico = new ArticuloElectronico(10, "  Cable  ", 0, categoria, 0);
        ArticuloAlimenticio alimento = new ArticuloAlimenticio(20, "Arroz", 0, categoria, 0);

        verificar("Cable".equals(electronico.getNombre()), "El nombre debe guardarse sin espacios externos");
        verificar(electronico.getPrecio() == 0, "Debe aceptar un precio de cero");
        verificar("Garantía: 0 meses".equals(electronico.getDetalleEspecifico()), "Detalle del electrónico");
        verificar("Días para vencimiento: 0".equals(alimento.getDetalleEspecifico()), "Detalle del alimento");

        for (String nombre : new String[] {null, "", " \t "}) {
            esperarExcepcion(IllegalArgumentException.class,
                    () -> new ArticuloElectronico(10, nombre, 0, categoria, 0));
            esperarExcepcion(IllegalArgumentException.class, () -> electronico.setNombre(nombre));
        }

        for (double precio : new double[] {-1, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY}) {
            esperarExcepcion(IllegalArgumentException.class,
                    () -> new ArticuloElectronico(10, "Cable", precio, categoria, 0));
            esperarExcepcion(IllegalArgumentException.class, () -> electronico.setPrecio(precio));
        }

        esperarExcepcion(IllegalArgumentException.class,
                () -> new ArticuloElectronico(10, "Cable", 0, null, 0));
        esperarExcepcion(IllegalArgumentException.class, () -> electronico.setCategoria(null));
        esperarExcepcion(IllegalArgumentException.class,
                () -> new ArticuloElectronico(10, "Cable", 0, categoria, -1));
        esperarExcepcion(IllegalArgumentException.class, () -> electronico.setGarantiaMeses(-1));
        esperarExcepcion(IllegalArgumentException.class,
                () -> new ArticuloAlimenticio(20, "Arroz", 0, categoria, -1));
        esperarExcepcion(IllegalArgumentException.class, () -> alimento.setDiasParaVencimiento(-1));

        verificar("Cable".equals(electronico.getNombre()) && electronico.getPrecio() == 0
                && electronico.getCategoria() == categoria && electronico.getGarantiaMeses() == 0
                && alimento.getDiasParaVencimiento() == 0, "Un setter rechazado debe conservar el valor anterior");
    }

    private static void probarCrud() {
        ArrayList<Articulo> articulos = new ArrayList<>();
        ArrayList<Categoria> categorias = new ArrayList<>();
        App.precargarCategorias(categorias);

        PrintStream salidaOriginal = System.out;
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        try (PrintStream consola = new PrintStream(salida, true);
             Scanner entrada = new Scanner("1\n101\n Teclado \nNaN\nInfinity\n-1\n1250,50\n99\n2\n-1\n12\n"
                     + "1\n101\n2\n202\nArroz\n450.25\n3\n30\n"
                     + "101\nTeclado USB\n1800\n1\n24\n202\nArroz integral\n550,50\n3\n15\n"
                     + "101\n202\n202\n")) {
            System.setOut(consola);

            App.ingresarArticulo(entrada, articulos, categorias);
            Articulo encontrado = App.buscarArticuloPorCodigo(articulos, 101);
            verificar(encontrado instanceof ArticuloElectronico, "La búsqueda debe encontrar el electrónico");
            ArticuloElectronico electronico = (ArticuloElectronico) encontrado;
            verificar(electronico.getPrecio() == 1250.50 && electronico.getGarantiaMeses() == 12,
                    "El alta debe aceptar coma decimal y reintentar ante valores inválidos");

            App.ingresarArticulo(entrada, articulos, categorias);
            verificar(articulos.size() == 1, "El alta debe rechazar un código duplicado");
            App.ingresarArticulo(entrada, articulos, categorias);
            encontrado = App.buscarArticuloPorCodigo(articulos, 202);
            verificar(encontrado instanceof ArticuloAlimenticio, "La búsqueda debe encontrar el alimento");
            ArticuloAlimenticio alimento = (ArticuloAlimenticio) encontrado;
            verificar(alimento.getPrecio() == 450.25, "El alta debe aceptar punto decimal");

            App.modificarArticulo(entrada, articulos, categorias);
            App.modificarArticulo(entrada, articulos, categorias);
            verificar("Teclado USB".equals(electronico.getNombre()) && electronico.getPrecio() == 1800
                    && electronico.getCategoria().getCodigo() == 1 && electronico.getGarantiaMeses() == 24,
                    "La modificación debe actualizar los datos del electrónico");
            verificar("Arroz integral".equals(alimento.getNombre()) && alimento.getPrecio() == 550.50
                    && alimento.getCategoria().getCodigo() == 3 && alimento.getDiasParaVencimiento() == 15,
                    "La modificación debe actualizar los datos del alimento");

            for (Articulo articulo : articulos) {
                String estadoAnterior = articulo.toString();
                try (Scanner entradaInterrumpida = new Scanner(articulo.getCodigo() + "\nNuevo nombre\n99\n4\n-1\n")) {
                    esperarExcepcion(NoSuchElementException.class,
                            () -> App.modificarArticulo(entradaInterrumpida, articulos, categorias));
                }
                verificar(estadoAnterior.equals(articulo.toString()),
                        "La modificación interrumpida debe conservar los datos del artículo");
            }

            salida.reset();
            App.listarArticulos(articulos);
            verificar(salida.toString().contains("Teclado USB") && salida.toString().contains("Arroz integral"),
                    "El listado debe mostrar los dos artículos");

            salida.reset();
            App.consultarArticulo(entrada, articulos);
            App.consultarArticulo(entrada, articulos);
            verificar(salida.toString().contains("Detalle específico: Garantía: 24 meses")
                    && salida.toString().contains("Detalle específico: Días para vencimiento: 15"),
                    "La consulta debe mostrar el detalle polimórfico de cada subtipo");

            App.eliminarArticulo(entrada, articulos);
            verificar(articulos.size() == 1 && App.buscarArticuloPorCodigo(articulos, 202) == null,
                    "El artículo eliminado debe desaparecer de la lista");
            verificar(App.buscarArticuloPorCodigo(articulos, 101) == electronico,
                    "La eliminación debe conservar los otros artículos");
        } finally {
            System.setOut(salidaOriginal);
        }
    }

    private static void esperarExcepcion(Class<? extends RuntimeException> tipo, Runnable operacion) {
        try {
            operacion.run();
        } catch (RuntimeException excepcion) {
            if (tipo.isInstance(excepcion)) {
                return;
            }
            throw excepcion;
        }
        throw new AssertionError("Se esperaba " + tipo.getSimpleName());
    }

    private static void verificar(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError(mensaje);
        }
    }
}
