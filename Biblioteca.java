import java.util.ArrayList;
import java.util.Scanner;
import java.time.LocalDate;

class Libro {
    String titulo;
    String autor;
    int codigo;
    boolean disponible;

    public Libro(String titulo, String autor, int codigo) {
        this.titulo = titulo;
        this.autor = autor;
        this.codigo = codigo;
        this.disponible = true;
    }

    public void mostrarDatos() {
        System.out.println("Título: " + titulo + ", Autor: " + autor + ", Código: " + codigo + ", Disponible: " + disponible);
    }

    public void marcarPrestado() {
        disponible = false;
    }

    public void marcarDisponible() {
        disponible = true;
    }
}

class Usuario {
    String nombre;
    int idUsuario;
    int librosPrestados;

    public Usuario(String nombre, int idUsuario) {
        this.nombre = nombre;
        this.idUsuario = idUsuario;
        this.librosPrestados = 0;
    }

    public void mostrarDatos() {
        System.out.println("Usuario: " + nombre + ", ID: " + idUsuario + ", Libros prestados: " + librosPrestados);
    }
}

class Prestamo {
    Libro libro;
    Usuario usuario;
    LocalDate fechaInicio;
    LocalDate fechaLimite;

    public Prestamo(Libro libro, Usuario usuario) {
        this.libro = libro;
        this.usuario = usuario;
        this.fechaInicio = LocalDate.now();
        this.fechaLimite = fechaInicio.plusDays(7); // 7 días de préstamo
    }

    public void mostrarDatos() {
        System.out.println("Préstamo -> Libro: " + libro.titulo + ", Usuario: " + usuario.nombre + ", Inicio: " + fechaInicio + ", Límite: " + fechaLimite);
    }
}

public class Biblioteca {
    ArrayList<Libro> libros = new ArrayList<>();
    ArrayList<Usuario> usuarios = new ArrayList<>();
    ArrayList<Prestamo> prestamos = new ArrayList<>();
    Scanner sc = new Scanner(System.in);

    public void registrarLibro() {
        System.out.print("Título: ");
        String titulo = sc.nextLine();
        System.out.print("Autor: ");
        String autor = sc.nextLine();
        System.out.print("Código: ");
        int codigo = sc.nextInt();
        sc.nextLine();
        libros.add(new Libro(titulo, autor, codigo));
        System.out.println("Libro registrado.");
    }

    public void registrarUsuario() {
        System.out.print("Nombre: ");
        String nombre = sc.nextLine();
        System.out.print("ID: ");
        int id = sc.nextInt();
        sc.nextLine();
        usuarios.add(new Usuario(nombre, id));
        System.out.println("Usuario registrado.");
    }

    public void prestarLibro() {
        System.out.print("ID Usuario: ");
        int id = sc.nextInt();
        System.out.print("Código Libro: ");
        int codigo = sc.nextInt();
        sc.nextLine();

        Usuario u = buscarUsuario(id);
        Libro l = buscarLibro(codigo);

        if (u != null && l != null) {
            if (l.disponible && u.librosPrestados < 3) {
                l.marcarPrestado();
                u.librosPrestados++;
                prestamos.add(new Prestamo(l, u));
                System.out.println("Préstamo registrado con éxito.");
            } else {
                System.out.println("No se puede prestar (libro no disponible o usuario ya tiene 3).");
            }
        } else {
            System.out.println("Usuario o libro no encontrado.");
        }
    }

    public void devolverLibro() {
        System.out.print("ID Usuario: ");
        int id = sc.nextInt();
        System.out.print("Código Libro: ");
        int codigo = sc.nextInt();
        sc.nextLine();

        Prestamo encontrado = null;
        for (Prestamo p : prestamos) {
            if (p.usuario.idUsuario == id && p.libro.codigo == codigo) {
                encontrado = p;
                break;
            }
        }

        if (encontrado != null) {
            encontrado.libro.marcarDisponible();
            encontrado.usuario.librosPrestados--;
            LocalDate hoy = LocalDate.now();
            if (hoy.isAfter(encontrado.fechaLimite)) {
                long diasRetraso = java.time.temporal.ChronoUnit.DAYS.between(encontrado.fechaLimite, hoy);
                long multa = diasRetraso * 500;
                System.out.println("Libro devuelto con retraso. Multa: $" + multa);
            } else {
                System.out.println("Libro devuelto a tiempo.");
            }
            prestamos.remove(encontrado);
        } else {
            System.out.println("No se encontró el préstamo.");
        }
    }

    public void mostrarLibrosDisponibles() {
        System.out.println("Libros disponibles:");
        for (Libro l : libros) {
            if (l.disponible) l.mostrarDatos();
        }
    }

    public void mostrarUsuarios() {
        System.out.println("Usuarios registrados:");
        for (Usuario u : usuarios) {
            u.mostrarDatos();
        }
    }

    public void mostrarHistorialPrestamos() {
        System.out.println("Préstamos activos:");
        for (Prestamo p : prestamos) {
            p.mostrarDatos();
        }
    }

    private Usuario buscarUsuario(int id) {
        for (Usuario u : usuarios) {
            if (u.idUsuario == id) return u;
        }
        return null;
    }

    private Libro buscarLibro(int codigo) {
        for (Libro l : libros) {
            if (l.codigo == codigo) return l;
        }
        return null;
    }

    public static void main(String[] args) {
        Biblioteca b = new Biblioteca();
        Scanner sc = new Scanner(System.in);
        int opcion;

        do {
            System.out.println("\n--- Menú Biblioteca ---");
            System.out.println("1. Registrar libro");
            System.out.println("2. Registrar usuario");
            System.out.println("3. Prestar libro");
            System.out.println("4. Devolver libro");
            System.out.println("5. Mostrar libros disponibles");
            System.out.println("6. Mostrar usuarios");
            System.out.println("7. Mostrar préstamos activos");
            System.out.println("0. Salir");
            System.out.print("Opción: ");
            opcion = sc.nextInt();
            sc.nextLine();

            switch (opcion) {
                case 1: b.registrarLibro(); break;
                case 2: b.registrarUsuario(); break;
                case 3: b.prestarLibro(); break;
                case 4: b.devolverLibro(); break;
                case 5: b.mostrarLibrosDisponibles(); break;
                case 6: b.mostrarUsuarios(); break;
                case 7: b.mostrarHistorialPrestamos(); break;
            }
        } while (opcion != 0);

        System.out.println("Saliendo del sistema...");
        sc.close();
    }
}

