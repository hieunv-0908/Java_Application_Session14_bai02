package re.java_application_session14_bai02;

import re.java_application_session14_bai02.entity.Product;
import re.java_application_session14_bai02.service.OrderService;
import re.java_application_session14_bai02.util.HibernateUtils;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.math.BigDecimal;

public class Main {
    
    public static void main(String[] args) {
        OrderService orderService = new OrderService();
        
        try {
            System.out.println("=== BÀI TẬP HOÀN KHO KHI HỦY ĐƠN ===\n");
            
            // 1. Khởi tạo dữ liệu test
            System.out.println("1. Khởi tạo dữ liệu test...");
            initializeTestData();
            
            // 2. Tạo đơn hàng mới
            System.out.println("\n2. Tạo đơn hàng mới...");
            orderService.createOrder(1L, 5); // Mua 5 sản phẩm ID=1
            
            // 3. Tạo đơn hàng thứ hai để test hủy
            System.out.println("\n3. Tạo đơn hàng thứ hai...");
            orderService.createOrder(2L, 3); // Mua 3 sản phẩm ID=2
            
            // 4. Kiểm tra thông tin đơn hàng trước khi hủy
            System.out.println("\n4. Kiểm tra thông tin đơn hàng trước khi hủy...");
            orderService.getOrderInfo(2L);
            
            // 5. Hủy đơn hàng thành công (Transaction commit)
            System.out.println("\n5. Hủy đơn hàng thành công...");
            orderService.cancelOrder(2L);
            
            // 6. Kiểm tra lại thông tin sau khi hủy
            System.out.println("\n6. Kiểm tra thông tin sau khi hủy...");
            orderService.getOrderInfo(2L);
            
            // 7. Test case lỗi: Hủy đơn hàng không tồn tại
            System.out.println("\n7. Test case lỗi: Hủy đơn hàng không tồn tại...");
            orderService.cancelOrder(999L);
            
            // 8. Test case lỗi: Tạo đơn hàng với sản phẩm không tồn tại
            System.out.println("\n8. Test case lỗi: Tạo đơn hàng với sản phẩm không tồn tại...");
            orderService.createOrder(999L, 2);
            
            // 9. Test case rollback: Tạo đơn hàng nhưng không đủ hàng
            System.out.println("\n9. Test case rollback: Tạo đơn hàng nhưng không đủ hàng...");
            orderService.createOrder(1L, 100); // Thử mua 100 sản phẩm nhưng chỉ có 95 còn lại
            
        } catch (Exception e) {
            System.err.println("Lỗi trong main: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // 10. Đóng SessionFactory
            System.out.println("\n10. Đóng Hibernate SessionFactory...");
            HibernateUtils.shutdown();
        }
    }
    
    private static void initializeTestData() {
        Session session = HibernateUtils.getSessionFactory().openSession();
        Transaction transaction = null;
        
        try {
            transaction = session.beginTransaction();
            
            // Tạo sản phẩm 1
            Product product1 = new Product("Laptop Dell XPS", "Laptop cao cấp", new BigDecimal("25000000"), 100);
            session.save(product1);
            System.out.println("✓ Đã tạo sản phẩm: " + product1.getName() + " (Stock: " + product1.getStock() + ")");
            
            // Tạo sản phẩm 2
            Product product2 = new Product("Mouse Gaming", "Chuột gaming RGB", new BigDecimal("500000"), 50);
            session.save(product2);
            System.out.println("✓ Đã tạo sản phẩm: " + product2.getName() + " (Stock: " + product2.getStock() + ")");
            
            transaction.commit();
            System.out.println("✓ Khởi tạo dữ liệu test thành công!");
            
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("Lỗi khi khởi tạo dữ liệu: " + e.getMessage());
        } finally {
            session.close();
        }
    }
}
