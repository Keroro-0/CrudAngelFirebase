package com.example.crudangelfirebase;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class InsertEditActivity extends AppCompatActivity {

    // --- VARIABLES ---
    private EditText etId, etTitulo, etPrecio, etFoto;
    private Button btnGuardar;
    private DatabaseReference mDatabase;
    private boolean esEdicion = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_insert_edit);

        // 1. Nos conectamos al nodo "videojuegos" de Firebase
        mDatabase = FirebaseDatabase.getInstance().getReference("videojuegos");

        // 2. Enlazamos las variables con los elementos visuales del XML
        etId = findViewById(R.id.etId);
        etTitulo = findViewById(R.id.etTitulo);
        etPrecio = findViewById(R.id.etPrecio);
        etFoto = findViewById(R.id.etFoto);
        btnGuardar = findViewById(R.id.btnGuardar);

        // --- LÓGICA DE DETECCIÓN ---
        // Intentamos recoger un objeto "videojuego" enviado desde la pantalla anterior (Home)
        Videojuego juegoRecibido = (Videojuego) getIntent().getSerializableExtra("videojuego");

        if (juegoRecibido != null) {
            // Si recibimos un juego, significa que el usuario quiere EDITAR
            esEdicion = true;
            rellenarCampos(juegoRecibido);         // Ponemos los datos actuales en los cuadros
            btnGuardar.setText("Actualizar Videojuego"); // Cambiamos el texto del botón
        }

        // 3. Al pulsar el botón, ejecutamos la función de guardado
        btnGuardar.setOnClickListener(v -> guardarVideojuego());
    }

    // MÉTODO PARA RELLENAR LOS CAMPOS SI VAMOS A EDITAR
    private void rellenarCampos(Videojuego v) {
        etId.setText(v.getId());
        etId.setEnabled(false); // BLOQUEO DEL ID: El código no se puede cambiar al editar
        etTitulo.setText(v.getTitulo());
        etPrecio.setText(String.valueOf(v.getPrecio()));
        etFoto.setText(v.getUrlFoto());
    }

    // MÉTODO PRINCIPAL PARA GUARDAR O ACTUALIZAR EN FIREBASE
    private void guardarVideojuego() {
        // Obtenemos los textos de los cuadros y quitamos espacios en blanco
        String id = etId.getText().toString().trim();
        String titulo = etTitulo.getText().toString().trim();
        String precioStr = etPrecio.getText().toString().trim();
        String foto = etFoto.getText().toString().trim();

        // VALIDACIÓN: Comprobamos que no haya campos obligatorios vacíos
        if (id.isEmpty() || titulo.isEmpty() || precioStr.isEmpty()) {
            Toast.makeText(this, "Rellena los campos obligatorios", Toast.LENGTH_SHORT).show();
            return;
        }

        // Convertimos el precio de texto a número decimal (double)
        double precio;
        try {
            precio = Double.parseDouble(precioStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Precio no válido", Toast.LENGTH_SHORT).show();
            return;
        }

        // Creamos un nuevo objeto Videojuego con los datos recogidos
        Videojuego juego = new Videojuego(id, titulo, precio, foto);

        // GUARDADO EN FIREBASE:
        // Usamos .child(id).setValue(juego)
        // - Si el ID no existe: Firebase crea un registro NUEVO (Inserción).
        // - Si el ID ya existe: Firebase sobreescribe los datos (Edición).
        mDatabase.child(id).setValue(juego)
                .addOnSuccessListener(aVoid -> {
                    // Si todo sale bien, mostramos mensaje y volvemos a la pantalla principal
                    String msg = esEdicion ? "Actualizado correctamente" : "Guardado correctamente";
                    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
                    finish(); // Cierra esta pantalla
                })
                .addOnFailureListener(e -> {
                    // Si falla (ej: error de conexión), avisamos al usuario
                    Toast.makeText(this, "Error en Firebase: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}