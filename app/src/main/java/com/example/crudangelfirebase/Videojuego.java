package com.example.crudangelfirebase;

import java.io.Serializable;

// La clase debe implementar Serializable para poder enviarla completa
// de una pantalla a otra mediante el Intent (necesario para Editar)
public class Videojuego implements Serializable {

    // Atributos que coinciden con los campos de la base de datos Firebase
    private String id;
    private String titulo;
    private double precio;
    private String urlFoto;

    // [IMPORTANTE] Constructor vacío: Firebase lo necesita obligatoriamente
    // para poder convertir los datos de la nube en un objeto Java automáticamente
    public Videojuego() {}

    // Constructor con parámetros: Lo usamos nosotros para crear objetos nuevos
    public Videojuego(String id, String titulo, double precio, String urlFoto) {
        this.id = id;
        this.titulo = titulo;
        this.precio = precio;
        this.urlFoto = urlFoto;
    }

    // --- MÉTODOS GETTERS Y SETTERS ---
    // Son necesarios para que Firebase pueda leer y escribir en los atributos privados

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }

    public String getUrlFoto() { return urlFoto; }
    public void setUrlFoto(String urlFoto) { this.urlFoto = urlFoto; }
}