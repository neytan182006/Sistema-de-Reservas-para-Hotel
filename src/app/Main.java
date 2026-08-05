package app;

import dao.HabitacionDAO;
import dao.ReservaDAO;

import java.sql.SQLException;
import java.util.Scanner;

public class Main {

    private static final Scanner TECLADO = new Scanner(System.in);
    private static final HabitacionDAO habitacionDAO = new HabitacionDAO();
    private static final ReservaDAO reservaDAO = new ReservaDAO();

    public static void main(String[] args) {
        int opcion;
        do {
            mostrarMenu();
            opcion = leerEntero("Seleccione una opcion: ");

            try {
                switch (opcion) {
                    case 1 -> habitacionDAO.listarDisponibles();
                    case 2 -> reservarHabitacion();
                    case 3 -> finalizarEstancia();
                    case 4 -> reservaDAO.listarActivas();
                    case 0 -> System.out.println("Hasta luego.");
                    default -> System.out.println("Opcion invalida.");
                }
            } catch (SQLException e) {
                System.out.println("Error de base de datos: " + e.getMessage());
            }
        } while (opcion != 0);
    }

    private static void mostrarMenu() {
        System.out.println("\n=== SISTEMA DE RESERVAS DE HOTEL ===");
        System.out.println("1. Listar habitaciones disponibles");
        System.out.println("2. Reservar habitacion");
        System.out.println("3. Finalizar estancia (check-out)");
        System.out.println("4. Ver reservas activas");
        System.out.println("0. Salir");
    }

    private static void reservarHabitacion() throws SQLException {
        int idHabitacion = leerEntero("Id de la habitacion (ver opcion 1): ");
        int idHuesped = leerEntero("Id del huesped: ");
        System.out.print("Fecha de entrada (YYYY-MM-DD): ");
        String entrada = TECLADO.nextLine();
        System.out.print("Fecha de salida (YYYY-MM-DD): ");
        String salida = TECLADO.nextLine();

        boolean exito = reservaDAO.reservar(idHabitacion, idHuesped, entrada, salida);
        System.out.println(exito ? "Reserva creada." : "Esa habitacion no esta disponible.");
    }

    private static void finalizarEstancia() throws SQLException {
        int idReserva = leerEntero("Id de la reserva (ver opcion 4): ");
        boolean exito = reservaDAO.finalizarEstancia(idReserva);
        System.out.println(exito ? "Estancia finalizada, habitacion liberada." : "No se encontro una reserva activa con ese id.");
    }

    private static int leerEntero(String mensaje) {
        System.out.print(mensaje);
        while (!TECLADO.hasNextInt()) {
            System.out.print("Ingrese un numero valido: ");
            TECLADO.next();
        }
        int valor = TECLADO.nextInt();
        TECLADO.nextLine();
        return valor;
    }
}
