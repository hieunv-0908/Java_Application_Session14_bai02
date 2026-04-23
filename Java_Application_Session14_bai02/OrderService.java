import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.HibernateException;

public class OrderService {
    
    public void cancelOrder(Long orderId) {
        Session session = HibernateUtils.getSessionFactory().openSession();
        Transaction transaction = null;
        
        try {
            // TODO: Khởi tạo Transaction ở đây?
            transaction = session.beginTransaction();
            
            Order order = session.get(Order.class, orderId);
            if (order == null) {
                throw new Exception("Đơn hàng không tồn tại!");
            }

            // Bước 1: Hủy đơn hàng
            order.setStatus("CANCELLED");
            session.update(order);

            // Bước 2: Hoàn kho (Giả sử đơn hàng có 1 sản phẩm chính)
            Product product = session.get(Product.class, order.getProductId());
            if (product == null) {
                throw new Exception("Sản phẩm không tồn tại!");
            }
            product.setStock(product.getStock() + order.getQuantity());
            session.update(product);

            // TODO: Xác nhận hoàn tất tất cả các bước trên?
            transaction.commit();
            System.out.println("Đã hủy đơn hàng và hoàn kho thành công!");
            
        } catch (Exception e) {
            // TODO: Xử lý để khôi phục dữ liệu nếu bước "Hoàn kho" thất bại?
            if (transaction != null) {
                transaction.rollback();
                System.out.println("Đã rollback toàn bộ giao dịch do lỗi!");
            }
            System.out.println("Lỗi: " + e.getMessage());
        } finally {
            session.close();
        }
    }
}
