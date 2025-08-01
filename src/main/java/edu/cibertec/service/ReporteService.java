package edu.cibertec.service;

import edu.cibertec.entity.*;
import edu.cibertec.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.query.Query;

import java.time.LocalDate;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

public class ReporteService {

    public boolean validarConexion() {
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            session.createNativeQuery("SELECT 1").getSingleResult();
            System.out.println("Conexión a base de datos exitosa");
            return true;
        } catch (Exception e) {
            System.err.println("Error de conexión: " + e.getMessage());
            return false;
        } finally {
            if (session != null) {
                session.close();
            }
        }
    }

    public void listarCursosConInscripciones() {
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();

            String hql = "SELECT c.nombre, c.codigo, COUNT(i), AVG(CAST(c.creditos AS double)) " +
                    "FROM Curso c " +
                    "LEFT JOIN c.inscripciones i " +
                    "GROUP BY c.idCurso, c.nombre, c.codigo " +
                    "HAVING COUNT(i) >= 2 " +
                    "ORDER BY COUNT(i) DESC";

            Query<Object[]> query = session.createQuery(hql, Object[].class);
            List<Object[]> resultados = query.getResultList();

            System.out.println("\n" + "=".repeat(80));
            System.out.println("CURSOS CON INSCRIPCIONES (mínimo 2)");
            System.out.println("=".repeat(80));
            System.out.printf("%-30s %-12s %-15s %-15s%n", "CURSO", "CÓDIGO", "INSCRIPCIONES", "PROM. CRÉDITOS");
            System.out.println("-".repeat(80));

            if (resultados.isEmpty()) {
                System.out.println("No se encontraron cursos con al menos 2 inscripciones");
            } else {
                for (Object[] resultado : resultados) {
                    String nombreCurso = (String) resultado[0];
                    String codigo = (String) resultado[1];
                    Long totalInscripciones = (Long) resultado[2];
                    Double promedioCreditos = (Double) resultado[3];

                    System.out.printf("%-30s %-12s %-15d %-15.2f%n",
                            nombreCurso.length() > 28 ? nombreCurso.substring(0, 28) + ".." : nombreCurso,
                            codigo,
                            totalInscripciones,
                            promedioCreditos);
                }
            }
            System.out.println("=".repeat(80));

        } catch (Exception e) {
            System.err.println("Error en consulta de cursos: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (session != null) {
                session.close();
            }
        }
    }
    public void estudiantesConMasDe2Cursos() {
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();

            String hql = "SELECT e.nombre, e.apellido, e.email, " +
                    "(SELECT COUNT(i2) FROM Inscripcion i2 WHERE i2.estudiante = e) as cantidadCursos " +
                    "FROM Estudiante e " +
                    "WHERE e.idEstudiante IN (" +
                    "    SELECT i.estudiante.idEstudiante " +
                    "    FROM Inscripcion i " +
                    "    GROUP BY i.estudiante.idEstudiante " +
                    "    HAVING COUNT(i) > 2" +
                    ") " +
                    "ORDER BY cantidadCursos DESC";

            Query<Object[]> query = session.createQuery(hql, Object[].class);
            List<Object[]> resultados = query.getResultList();

            System.out.println("\n" + "=".repeat(90));
            System.out.println("🎓 ESTUDIANTES CON MÁS DE 2 CURSOS");
            System.out.println("=".repeat(90));
            System.out.printf("%-15s %-15s %-35s %-10s%n", "NOMBRE", "APELLIDO", "EMAIL", "CURSOS");
            System.out.println("-".repeat(90));

            if (resultados.isEmpty()) {
                System.out.println("No se encontraron estudiantes con más de 2 cursos");
            } else {
                for (Object[] resultado : resultados) {
                    String nombre = (String) resultado[0];
                    String apellido = (String) resultado[1];
                    String email = (String) resultado[2];
                    Long cantidadCursos = (Long) resultado[3];

                    System.out.printf("%-15s %-15s %-35s %-10d%n",
                            nombre, apellido, email, cantidadCursos);
                }
            }
            System.out.println("=".repeat(90));

        } catch (Exception e) {
            System.err.println("Error en consulta de estudiantes: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (session != null) {
                session.close();
            }
        }
    }

    public void buscarInscripcionesPorFiltros(LocalDate fechaInicio, LocalDate fechaFin,
                                              EstadoInscripcion estado, String nombreEstudiante,
                                              String codigoCurso) {
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();

            StringBuilder hql = new StringBuilder("SELECT i, e.nombre, e.apellido, c.codigo, c.nombre " +
                    "FROM Inscripcion i " +
                    "JOIN i.estudiante e " +
                    "JOIN i.curso c " +
                    "WHERE 1=1 ");

            Map<String, Object> parametros = new HashMap<>();
            if (fechaInicio != null && fechaFin != null) {
                hql.append("AND i.fechaInscripcion BETWEEN :fechaInicio AND :fechaFin ");
                parametros.put("fechaInicio", fechaInicio);
                parametros.put("fechaFin", fechaFin);
            }
            if (estado != null) {
                hql.append("AND i.estado = :estado ");
                parametros.put("estado", estado);
            }
            if (nombreEstudiante != null && !nombreEstudiante.trim().isEmpty()) {
                hql.append("AND (LOWER(e.nombre) LIKE LOWER(:nombreEstudiante) OR LOWER(e.apellido) LIKE LOWER(:nombreEstudiante)) ");
                parametros.put("nombreEstudiante", "%" + nombreEstudiante.trim() + "%");
            }
            if (codigoCurso != null && !codigoCurso.trim().isEmpty()) {
                hql.append("AND c.codigo LIKE :codigoCurso ");
                parametros.put("codigoCurso", "%" + codigoCurso.trim() + "%");
            }
            hql.append("ORDER BY i.fechaInscripcion DESC");
            Query<Object[]> query = session.createQuery(hql.toString(), Object[].class);
            for (Map.Entry<String, Object> entry : parametros.entrySet()) {
                query.setParameter(entry.getKey(), entry.getValue());
            }

            List<Object[]> resultados = query.getResultList();

            System.out.println("\n" + "=".repeat(100));
            System.out.println("INSCRIPCIONES CON FILTROS APLICADOS");
            System.out.println("=".repeat(100));
            System.out.printf("%-25s %-25s %-15s %-15s %-15s%n",
                    "ESTUDIANTE", "CURSO", "CÓDIGO", "FECHA", "ESTADO");
            System.out.println("-".repeat(100));

            if (resultados.isEmpty()) {
                System.out.println("No se encontraron inscripciones con los filtros aplicados");
            } else {
                for (Object[] resultado : resultados) {
                    Inscripcion inscripcion = (Inscripcion) resultado[0];
                    String nombreEst = (String) resultado[1];
                    String apellidoEst = (String) resultado[2];
                    String codigoCur = (String) resultado[3];
                    String nombreCur = (String) resultado[4];

                    String estudiante = nombreEst + " " + apellidoEst;
                    String curso = nombreCur.length() > 23 ? nombreCur.substring(0, 20) + "..." : nombreCur;

                    System.out.printf("%-25s %-25s %-15s %-15s %-15s%n",
                            estudiante.length() > 23 ? estudiante.substring(0, 20) + "..." : estudiante,
                            curso,
                            codigoCur,
                            inscripcion.getFechaInscripcion().toString(),
                            inscripcion.getEstado().toString());
                }
            }
            System.out.println("=".repeat(100));

        } catch (Exception e) {
            System.err.println("Error en búsqueda con filtros: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (session != null) {
                session.close();
            }
        }
    }
    public void reporteProfesoresCargaAcademica() {
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();

            String hql = "SELECT p.nombre, p.apellido, p.especialidad, SUM(c.creditos) as cargaTotal, " +
                    "COUNT(c) as totalCursos " +
                    "FROM Profesor p " +
                    "JOIN p.cursos c " +
                    "GROUP BY p.idProfesor, p.nombre, p.apellido, p.especialidad " +
                    "HAVING COUNT(c) > 0 " +
                    "ORDER BY SUM(c.creditos) DESC";

            Query<Object[]> query = session.createQuery(hql, Object[].class);
            List<Object[]> resultados = query.getResultList();

            System.out.println("\n" + "=".repeat(100));
            System.out.println("REPORTE DE CARGA ACADÉMICA POR PROFESOR");
            System.out.println("=".repeat(100));
            System.out.printf("%-25s %-30s %-10s %-15s%n",
                    "PROFESOR", "ESPECIALIDAD", "CURSOS", "CRÉDITOS TOTAL");
            System.out.println("-".repeat(100));

            if (resultados.isEmpty()) {
                System.out.println("No se encontraron profesores con cursos asignados");
            } else {
                long totalCreditos = 0;
                for (Object[] resultado : resultados) {
                    String nombre = (String) resultado[0];
                    String apellido = (String) resultado[1];
                    String especialidad = (String) resultado[2];
                    Long cargaTotal = (Long) resultado[3];
                    Long totalCursos = (Long) resultado[4];

                    String profesor = nombre + " " + apellido;
                    String especialidadCorta = especialidad.length() > 28 ?
                            especialidad.substring(0, 25) + "..." : especialidad;

                    System.out.printf("%-25s %-30s %-10d %-15d%n",
                            profesor.length() > 23 ? profesor.substring(0, 20) + "..." : profesor,
                            especialidadCorta,
                            totalCursos,
                            cargaTotal);

                    totalCreditos += cargaTotal;
                }

                System.out.println("-".repeat(100));
                System.out.printf("TOTAL CRÉDITOS EN EL SISTEMA: %d%n", totalCreditos);
            }
            System.out.println("=".repeat(100));

        } catch (Exception e) {
            System.err.println("Error en reporte de profesores: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (session != null) {
                session.close();
            }
        }
    }
}