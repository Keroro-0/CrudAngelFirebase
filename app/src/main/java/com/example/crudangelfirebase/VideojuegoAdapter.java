package com.example.crudangelfirebase;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.google.firebase.database.FirebaseDatabase;
import java.util.List;

// El Adaptador es el encargado de llenar el RecyclerView con nuestros datos
public class VideojuegoAdapter extends RecyclerView.Adapter<VideojuegoAdapter.ViewHolder> {

    private List<Videojuego> lista; // La lista de juegos que queremos mostrar

    // Constructor: Recibimos la lista desde la HomeActivity
    public VideojuegoAdapter(List<Videojuego> lista) {
        this.lista = lista;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflamos el diseño de cada fila (item_videojuego.xml)
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_videojuego, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        // Obtenemos el juego correspondiente a esta posición de la lista
        Videojuego juego = lista.get(position);

        // Ponemos el título y el precio (formateado con el símbolo de Euro)
        holder.tvTitulo.setText(juego.getTitulo());
        holder.tvPrecio.setText(String.format("%.2f €", juego.getPrecio()));

        // --- CARGA DE IMAGENES CON GLIDE ---
        // Glide descarga la imagen de la URL y la pone en el ImageView automáticamente
        Glide.with(holder.itemView.getContext())
                .load(juego.getUrlFoto())
                .placeholder(android.R.drawable.ic_menu_report_image) // Imagen mientras carga
                .error(android.R.drawable.ic_menu_close_clear_cancel) // Imagen si falla la URL
                .into(holder.imgFoto);

        // --- BOTÓN DE EDITAR  ---
        holder.btnEditar.setOnClickListener(v -> {
            // Creamos un Intent para ir a la pantalla de edición
            Intent intent = new Intent(holder.itemView.getContext(), InsertEditActivity.class);
            // Pasamos el objeto juego completo (importante que sea Serializable)
            intent.putExtra("videojuego", juego);
            holder.itemView.getContext().startActivity(intent);
        });

        // --- BOTÓN DE BORRAR ---
        holder.btnEliminar.setOnClickListener(v -> {
            // Buscamos el nodo por su ID en Firebase y lo eliminamos
            // Gracias al ValueEventListener de la Home, la lista se actualizará sola al borrar
            FirebaseDatabase.getInstance().getReference("videojuegos")
                    .child(juego.getId()).removeValue();
        });
    }

    // Le dice al RecyclerView cuántos elementos tiene la lista
    @Override
    public int getItemCount() {
        return lista.size();
    }

    // Esta clase interna "sujeta" las vistas de cada fila para no tener que buscarlas cada vez
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitulo, tvPrecio;
        ImageView imgFoto;
        ImageButton btnEliminar, btnEditar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            // Enlazamos las variables con los IDs del layout item_videojuego.xml
            tvTitulo = itemView.findViewById(R.id.tvTitulo);
            tvPrecio = itemView.findViewById(R.id.tvPrecio);
            imgFoto = itemView.findViewById(R.id.imgJuego);
            btnEliminar = itemView.findViewById(R.id.btnEliminar);
            btnEditar = itemView.findViewById(R.id.btnEditar);
        }
    }
}