package com.example.crudangelfirebase;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity {

    // --- VARIABLES ---
    private DatabaseReference mDatabase;    // Referencia a la tabla "videojuegos" en Firebase
    private RecyclerView recyclerView;      // El contenedor de la lista visual
    private VideojuegoAdapter adapter;      // El "puente" entre los datos y la lista visual
    private List<Videojuego> listaCompleta; // Todos los juegos que bajamos de internet
    private List<Videojuego> listaFiltrada; // Solo los juegos que coinciden con el buscador
    private EditText etBuscar;              // El cuadro de búsqueda
    private ValueEventListener firebaseListener; // El "vigilante" que avisa si hay cambios en Firebase

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // 1. Inicializamos las listas y la conexión a Firebase
        listaCompleta = new ArrayList<>();
        listaFiltrada = new ArrayList<>();
        mDatabase = FirebaseDatabase.getInstance().getReference("videojuegos");

        // 2. Configuramos el RecyclerView (La lista)
        etBuscar = findViewById(R.id.etBuscar);
        recyclerView = findViewById(R.id.rvVideojuegos);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // El adaptador siempre trabaja con la "listaFiltrada" para que el buscador funcione
        adapter = new VideojuegoAdapter(listaFiltrada);
        recyclerView.setAdapter(adapter);

        // --- BOTÓN CERRAR SESIÓN ---
        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            // Antes de salir, quitamos el vigilante de Firebase para evitar errores de permisos
            if (mDatabase != null && firebaseListener != null) {
                mDatabase.removeEventListener(firebaseListener);
            }

            // Cerramos sesión y volvemos al Login (MainActivity)
            FirebaseAuth.getInstance().signOut();
            Intent i = new Intent(HomeActivity.this, MainActivity.class);
            // Limpiamos el historial de pantallas para que no pueda volver atrás
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            finish();
        });

        // --- BOTÓN AÑADIR NUEVO ---
        findViewById(R.id.btnNuevo).setOnClickListener(v -> {
            Intent i = new Intent(HomeActivity.this, InsertEditActivity.class);
            startActivity(i);
        });

        // --- LÓGICA DEL BUSCADOR (Punto 6.2 del guion) ---
        // Se activa cada vez que el usuario escribe o borra una letra
        etBuscar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filtrar(s.toString()); // Llamamos a la función de filtrar
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // 3. Empezamos a bajar los datos de internet
        leerDatosDeFirebase();
    }

    // MÉTODO PARA FILTRAR LA LISTA SEGÚN EL TEXTO
    private void filtrar(String texto) {
        listaFiltrada.clear(); // Vaciamos la lista que se ve
        for (Videojuego juego : listaCompleta) {
            // Si el título del juego contiene lo que hemos escrito (sin importar mayúsculas)
            if (juego.getTitulo().toLowerCase().contains(texto.toLowerCase())) {
                listaFiltrada.add(juego); // Lo añadimos a los resultados
            }
        }
        // Le avisamos al adaptador que la lista ha cambiado para que refresque la pantalla
        adapter.notifyDataSetChanged();
    }

    // MÉTODO PARA LEER DE FIREBASE EN TIEMPO REAL
    private void leerDatosDeFirebase() {
        // Creamos un "vigilante" (Listener)
        firebaseListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                listaCompleta.clear(); // Limpiamos para no duplicar datos
                for (DataSnapshot data : snapshot.getChildren()) {
                    // Convertimos el nodo de Firebase al objeto Videojuego
                    Videojuego juego = data.getValue(Videojuego.class);
                    if (juego != null) listaCompleta.add(juego);
                }
                // Actualizamos el filtro (por si había algo escrito en el buscador)
                filtrar(etBuscar.getText().toString());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Si hay un error (ej: no hay internet o no tienes permisos), avisamos
                if (FirebaseAuth.getInstance().getCurrentUser() != null) {
                    Toast.makeText(HomeActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        };
        // Activamos el vigilante en la base de datos
        mDatabase.addValueEventListener(firebaseListener);
    }
}