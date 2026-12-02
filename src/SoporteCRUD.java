import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class SoporteCRUD {
    private final String ARCHIVO = "solicitudes.txt";

    // Genera un folio consecutivo revisando los que ya existen (ST001, ST002, etc.)
    public String generarFolioUnico() {
        int numero = 1;
        String folio = String.format("ST%03d", numero);
        
        // Si por alguna razon el folio ya existe, va sumando hasta encontrar uno libre
        while (existeFolio(folio)) {
            numero++;
            folio = String.format("ST%03d", numero);
        }
        return folio;
    }

    // Revisa si un folio ya esta guardado en el archivo
    public boolean existeFolio(String folioBuscado) {
        File file = new File(ARCHIVO);
        if (!file.exists()) {
            return false;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                String[] partes = linea.split("\\|");
                if (partes.length > 0 && partes[0].equalsIgnoreCase(folioBuscado)) {
                    return true;
                }
            }
        } catch (IOException e) {
            System.out.println("Error al revisar folio: " + e.getMessage());
        }
        return false;
    }

    // Guarda una solicitud nueva al final del archivo sin borrar las anteriores
    public void guardarSolicitud(String folio, String nombre, String matricula, String correo,
                                 String categoria, String prioridad, String descripcion) throws IOException {
        
        // Quitamos cualquier barra vertical | de la descripcion para no romper el formato
        String descLimpia = descripcion.replace("|", "-");
        
        // El 'true' en FileWriter abre el archivo en modo append (agregar al final)
        try (FileWriter fw = new FileWriter(ARCHIVO, true);
             BufferedWriter bw = new BufferedWriter(fw)) {
            
            // Orden exacto pedido: Folio|Nombre|Matricula|Correo|Categoria|Prioridad|Descripcion|Estado
            String registro = folio + "|" + nombre + "|" + matricula + "|" + correo + "|" 
                            + categoria + "|" + prioridad + "|" + descLimpia + "|Pendiente";
            bw.write(registro);
            bw.newLine();
        }
    }

    // Lee todas las lineas del archivo y las devuelve en una lista
    public List<String> leerTodas() throws IOException {
        List<String> lista = new ArrayList<>();
        File file = new File(ARCHIVO);
        
        if (!file.exists()) {
            return lista; // Devuelve lista vacia si aun no existe el archivo
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (!linea.trim().isEmpty()) {
                    lista.add(linea);
                }
            }
        }
        return lista;
    }

    // Busca una solicitud por folio leyendo directamente del archivo
    public String[] buscarPorFolio(String folioBuscado) throws IOException {
        List<String> todas = leerTodas();
        for (String linea : todas) {
            String[] partes = linea.split("\\|");
            if (partes.length == 8 && partes[0].equalsIgnoreCase(folioBuscado)) {
                return partes; // Devuelve los 8 campos separados
            }
        }
        return null; // No se encontro
    }

    // Actualiza el estado de un folio y reescribe el archivo sin perder los demas registros
    public boolean actualizarEstado(String folioBuscado, String nuevoEstado) throws IOException {
        List<String> todas = leerTodas();
        boolean encontrado = false;

        for (int i = 0; i < todas.size(); i++) {
            String[] partes = todas.get(i).split("\\|");
            if (partes.length == 8 && partes[0].equalsIgnoreCase(folioBuscado)) {
                partes[7] = nuevoEstado; // Cambiamos la posicion 7 que es el Estado
                todas.set(i, String.join("|", partes));
                encontrado = true;
                break;
            }
        }

        // Si se encontro, volvemos a escribir todo el archivo actualizado
        if (encontrado) {
            try (FileWriter fw = new FileWriter(ARCHIVO, false);
                 BufferedWriter bw = new BufferedWriter(fw)) {
                for (String linea : todas) {
                    bw.write(linea);
                    bw.newLine();
                }
            }
        }
        return encontrado;
    }
    
    
    /*Este es un extra de la asignacion, es el metodo para borrar registros o solicitudes a traves del folio
     y asi esto ocurra al presionar el botón
    */
    public boolean eliminarSolicitud(String folioBuscado) throws IOException {
    // Gaurda todas las líneas del archivo en una lista
    List<String> registros = leerTodas();
    boolean encontrado = false;

    for (int i = 0; i < registros.size(); i++) {
        //separa los datos a traves del |
        String[] datos = registros.get(i).split("\\|");

        if (datos.length == 8 && datos[0].equalsIgnoreCase(folioBuscado)) {
            registros.remove(i);
            encontrado = true;
            break;
        }
    }

    if (encontrado) {
        //reescribe el archivo completamente
        try (BufferedWriter buffw =
                 new BufferedWriter(new FileWriter(ARCHIVO, false))) {
            //y de nuevo guarda cada registro en su lugar
            for (String linea : registros) {
                buffw.write(linea);
                buffw.newLine();
            }
        }
    }

    return encontrado;
}
}
    

