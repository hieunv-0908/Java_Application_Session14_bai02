package re.java_application_session14_bai02.util;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.hibernate.HibernateException;

public class HibernateUtils {
    
    private static final SessionFactory sessionFactory;
    
    static {
        try {
            // Tạo SessionFactory từ file hibernate.cfg.xml
            sessionFactory = new Configuration().configure().buildSessionFactory();
            System.out.println("Hibernate SessionFactory created successfully!");
        } catch (HibernateException ex) {
            System.err.println("Failed to create SessionFactory: " + ex);
            throw new ExceptionInInitializerError(ex);
        }
    }
    
    // Phương thức để lấy SessionFactory
    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }
    
    // Phương thức để đóng SessionFactory
    public static void shutdown() {
        getSessionFactory().close();
        System.out.println("Hibernate SessionFactory closed!");
    }
}
