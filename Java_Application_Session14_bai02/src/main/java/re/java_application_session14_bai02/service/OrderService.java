package re.java_application_session14_bai02.service;

import org.springframework.boot.web.server.servlet.Session;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;
import re.java_application_session14_bai02.util.HibernateUtils;

@Service
public class OrderService {

    public void cancelOrder(Long orderId) {
        Session session = HibernateUtils.getSessionFactory().openSession();
        Transaction tx = null;

        try {
            // 1. Bắt đầu transaction
            tx = session.beginTransaction();

            // 2. Kiểm tra Order
            Order order = session.get(Order.class, orderId);
            if (order == null) {
                throw new Exception("Đơn hàng không tồn tại!");
            }

            // 3. Hủy đơn
            order.setStatus("CANCELLED");
            session.update(order);

            // 4. Hoàn kho
            if (order.getProductId() == null) {
                throw new Exception("Sản phẩm không hợp lệ!");
            }

            Product product = session.get(Product.class, order.getProductId());
            if (product == null) {
                throw new Exception("Sản phẩm không tồn tại!");
            }

            product.setStock(product.getStock() + order.getQuantity());
            session.update(product);

            // 5. Commit nếu tất cả thành công
            tx.commit();

        } catch (Exception e) {
            // 6. Rollback nếu có lỗi
            if (tx != null) {
                tx.rollback();
            }
            System.out.println("Lỗi: " + e.getMessage());
        } finally {
            session.close();
        }
    }
}
