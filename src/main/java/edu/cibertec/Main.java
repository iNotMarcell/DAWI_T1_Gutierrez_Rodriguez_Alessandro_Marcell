package edu.cibertec;

import edu.cibertec.entity.EstadoInscripcion;
import edu.cibertec.service.ReporteService;
import edu.cibertec.util.HibernateUtil;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final ReporteService reporteService = new ReporteService();
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public static void main(String[] args) {
        System.out.println("SISTEMA DE GESTIÓN ACADÉMICA - CIBERTEC");
        System.out.println("==========================================");
        System.out.println("Estudiante: GUTIERREZ RODRIGUEZ ALESSANDRO MARCELL");
        System.out.println("Curso: Desarrollo de Aplicaciones Web I");
        System.out.println("==========================================\n");

        if (!reporteService.validarConexion()) {
            System.err.println("No se pudo conectar a la base de datos. Verifique la configuración.");
            System.err.println("Revise:");
            System.err.println("Que MySQL esté ejecutándose");
            System.err.println("La contraseña en hibernate.cfg.xml");
            System.err.println("Que la base de datos 'bd_gestion_academica' exista");
            return;
        }

        try {
            mostrarMenu();
        } catch (Exception e) {
            System.err.println("Error inesperado: " + e.getMessage());
            e.printStackTrace();
        } finally {
            scanner.close();
            HibernateUtil.closeSessionFactory();
            System.out.println("\n ¡Hasta luego!");
        }
    }

    private static void mostrarMenu() {
        int opcion;

        do {
            System.out.println("\n" + "=".repeat(60));
            System.out.println("MENÚ PRINCIPAL - REPORTES ACADÉMICOS");
            System.out.println("=".repeat(60));
            System.out.println("1.  Cursos con inscripciones");
            System.out.println("2.  Estudiantes con más de 2 cursos");
            System.out.println("3.  Buscar inscripciones con filtros dinámicos");
            System.out.println("4.  Reporte de carga académica por profesor");
            System.out.println("5.  Salir");
            System.out.println("=".repeat(60));
            System.out.print("Seleccione una opción: ");

            try {
                opcion = Integer.parseInt(scanner.nextLine().trim());

                switch (opcion) {
                    case 1:
                        ejecutarConsulta1();
                        break;
                    case 2:
                        ejecutarConsulta2();
                        break;
                    case 3:
                        ejecutarConsulta3();
                        break;
                    case 4:
                        ejecutarConsulta4();
                        break;
                    case 5:
                        System.out.println("\nSaliendo del sistema...");
                        break;
                    default:
                        System.out.println("Opción inválida. Por favor seleccione del 1 al 5.");
                }

                if (opcion != 5) {
                    pausar();
                }

            } catch (NumberFormatException e) {
                System.out.println("Por favor ingrese un número válido.");
                opcion = 0;
            }

        } while (opcion != 5);
    }

    private static void ejecutarConsulta1() {
        System.out.println("\nEjecutando consulta: Cursos con inscripciones...");
        try {
            reporteService.listarCursosConInscripciones();
        } catch (Exception e) {
            System.err.println("Error al ejecutar la consulta: " + e.getMessage());
        }
    }

    private static void ejecutarConsulta2() {
        System.out.println("\nEjecutando consulta: Estudiantes con más de 2 cursos...");
        try {
            reporteService.estudiantesConMasDe2Cursos();
        } catch (Exception e) {
            System.err.println("Error al ejecutar la consulta: " + e.getMessage());
        }
    }

    private static void ejecutarConsulta3() {
        System.out.println("\nBÚSQUEDA CON FILTROS DINÁMICOS");
        System.out.println("=".repeat(50));
        System.out.println("Puede dejar campos vacíos para omitir filtros");

        try {
            LocalDate fechaInicio = null;
            LocalDate fechaFin = null;

            System.out.print("Fecha inicio (yyyy-MM-dd) o ENTER para omitir: ");
            String fechaInicioStr = scanner.nextLine().trim();
            if (!fechaInicioStr.isEmpty()) {
                try {
                    fechaInicio = LocalDate.parse(fechaInicioStr, formatter);
                } catch (DateTimeParseException e) {
                    System.out.println("Fecha inválida, se omitirá este filtro");
                }
            }

            System.out.print("Fecha fin (yyyy-MM-dd) o ENTER para omitir: ");
            String fechaFinStr = scanner.nextLine().trim();
            if (!fechaFinStr.isEmpty()) {
                try {
                    fechaFin = LocalDate.parse(fechaFinStr, formatter);
                } catch (DateTimeParseException e) {
                    System.out.println("Fecha inválida, se omitirá este filtro");
                }
            }
            EstadoInscripcion estado = null;
            System.out.print("Estado (PENDIENTE/CONFIRMADA/CANCELADA) o ENTER para omitir: ");
            String estadoStr = scanner.nextLine().trim().toUpperCase();
            if (!estadoStr.isEmpty()) {
                try {
                    estado = EstadoInscripcion.valueOf(estadoStr);
                } catch (IllegalArgumentException e) {
                    System.out.println("Estado inválido, se omitirá este filtro");
                }
            }
            System.out.print("Nombre del estudiante o ENTER para omitir: ");
            String nombreEstudiante = scanner.nextLine().trim();
            if (nombreEstudiante.isEmpty()) {
                nombreEstudiante = null;
            }
            System.out.print("Código del curso o ENTER para omitir: ");
            String codigoCurso = scanner.nextLine().trim();
            if (codigoCurso.isEmpty()) {
                codigoCurso = null;
            }

            System.out.println("\nEjecutando búsqueda con filtros...");
            reporteService.buscarInscripcionesPorFiltros(fechaInicio, fechaFin, estado, nombreEstudiante, codigoCurso);

        } catch (Exception e) {
            System.err.println("Error al ejecutar la búsqueda: " + e.getMessage());
        }
    }

    private static void ejecutarConsulta4() {
        System.out.println("\nEjecutando consulta: Reporte de carga académica...");
        try {
            reporteService.reporteProfesoresCargaAcademica();
        } catch (Exception e) {
            System.err.println("Error al ejecutar la consulta: " + e.getMessage());
        }
    }

    private static void pausar() {
        System.out.println("\nPresione ENTER para continuar...");
        scanner.nextLine();
    }
}