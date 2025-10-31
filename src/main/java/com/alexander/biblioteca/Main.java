/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.alexander.biblioteca;

import com.alexander.biblioteca.entidades.Autor;
import com.alexander.biblioteca.entidades.Libro;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import java.util.List;

public class Main {
    private static SessionFactory sessionFactory;
    
    public static void main(String[] args) {
        try {
            inicializarHibernate();
            
            System.out.println("INSERTANDO AUTORES...");
            insertarAutores();
            
            System.out.println("\nINSERTANDO LIBROS...");
            insertarLibros();
            
            System.out.println("\nCONSULTANDO LIBROS...");
            consultarLibros();
            
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (sessionFactory != null) {
                sessionFactory.close();
            }
        }
    }
    
    private static void inicializarHibernate() {
        try {
            sessionFactory = new Configuration().configure("hibernate.cfg.xml").buildSessionFactory();
            System.out.println("SessionFactory creada exitosamente");
            
        } catch (Exception e) {
            System.err.println("Error al crear SessionFactory: " + e.getMessage());
            throw new ExceptionInInitializerError(e);
        }
    }
    
    private static void insertarAutores() {
        Session session = sessionFactory.openSession();
        Transaction transaction = null;
        
        try {
            transaction = session.beginTransaction();
            
            Autor autor1 = new Autor("Alexander del Pino Perez", "Española");
            Autor autor2 = new Autor("Amparo rodriguez", "Graciosera");
            
            session.save(autor1);
            session.save(autor2);
            
            transaction.commit();
            System.out.println("Autores insertados correctamente:");
            System.out.println("- " + autor1);
            System.out.println("- " + autor2);
            
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        } finally {
            session.close();
        }
    }
    
    private static void insertarLibros() {
        Session session = sessionFactory.openSession();
        Transaction transaction = null;
        
        try {
            transaction = session.beginTransaction();
            
            // Obtener los autores previamente insertados
            List<Autor> autores = session.createQuery("FROM Autor", Autor.class).list();
            
            if (autores.size() >= 2) {
                Autor autor1 = autores.get(0);
                Autor autor2 = autores.get(1);
                
                // Crear libros
                Libro libro1 = new Libro("Alfredo el pez", "978-0307474728", 1967, autor1);
                Libro libro2 = new Libro("El puente de la graciosa", "978-0307387738", 1985, autor1);
                Libro libro3 = new Libro("El cabildo de la graciosa", "978-1501117015", 1982, autor2);
                
                // Guardar libros
                session.save(libro1);
                session.save(libro2);
                session.save(libro3);
                
                transaction.commit();
                System.out.println("Libros insertados correctamente:");
                System.out.println("- " + libro1);
                System.out.println("- " + libro2);
                System.out.println("- " + libro3);
            }
            
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        } finally {
            session.close();
        }
    }
    
    private static void consultarLibros() {
        Session session = sessionFactory.openSession();
        
        try {
            List<Libro> libros = session.createQuery("FROM Libro", Libro.class).list();
            
            System.out.println("Total de libros en la base de datos: " + libros.size());
            System.out.println("\nListado de libros:");
            System.out.println("=".repeat(80));
            
            for (Libro libro : libros) {
                System.out.println("ID: " + libro.getId());
                System.out.println("Titulo: " + libro.getTitulo());
                System.out.println("ISBN: " + libro.getIsbn());
                System.out.println("Año de publicación: " + libro.getAnioPublicacion());
                System.out.println("Autor: " + libro.getAutor().getNombre() + 
                                 " (" + libro.getAutor().getNacionalidad() + ")");
                System.out.println("-".repeat(80));
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            session.close();
        }
    }
}