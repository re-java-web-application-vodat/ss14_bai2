package com.session14_btap2.service;

import com.session14_btap2.entity.Order;
import com.session14_btap2.entity.Product;
import com.session14_btap2.utils.HibernateUtils;
import org.hibernate.Session;
import org.hibernate.Transaction;

public class CancelOrderService {

    public void cancelOrder(Long orderId) {

        Session session = HibernateUtils
                .getSessionFactory()
                .openSession();

        Transaction tx = null;

        try {

            // 1. Bắt đầu transaction
            tx = session.beginTransaction();

            // 2. Tìm order
            Order order = session.get(Order.class, orderId);

            // 3. Validate order tồn tại
            if (order == null) {
                throw new Exception(
                        "Đơn hàng không tồn tại!"
                );
            }

            // 4. Hủy đơn
            order.setStatus("CANCELLED");

            // 5. Tìm sản phẩm
            Product product = session.get(
                    Product.class,
                    order.getProductId()
            );

            // 6. Validate product
            if (product == null) {
                throw new Exception(
                        "Sản phẩm không tồn tại!"
                );
            }

            // 7. Hoàn kho
            product.setStock(
                    product.getStock()
                            + order.getQuantity()
            );

            // Giả lập lỗi hệ thống
//            if (true) {
//                throw new RuntimeException(
//                        "Lỗi cập nhật kho!"
//                );
//            }

            // 8. Commit toàn bộ
            tx.commit();

            System.out.println(
                    "Hủy đơn và hoàn kho thành công!"
            );

        } catch (Exception e) {

            // 9. Rollback nếu lỗi
            if (tx != null) {
                tx.rollback();
            }

            System.out.println(
                    "Lỗi: " + e.getMessage()
            );

        } finally {

            // 10. Đóng session
            session.close();
        }
    }
}
