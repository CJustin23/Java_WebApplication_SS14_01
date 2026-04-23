package com.demo.ex1;
import jakarta.websocket.Session;

public class Payment {
    public void processPayment(Long orderId, Long walletId, double totalAmount) {
        Session session = HibernateUtils.getSessionFactory().openSession();
        Transaction tx = null;

        try {
            // Bắt đầu transaction
            tx = session.beginTransaction();

            // 2. Cập nhật trạng thái đơn hàng
            Order order = session.get(Order.class, orderId);
            order.setStatus("PAID");
            session.update(order);

            // Giả lập lỗi
            if (true) throw new RuntimeException("Kết nối đến cổng thanh toán thất bại!");


            // 3. Trừ tiền
            Wallet wallet = session.get(Wallet.class, walletId);
            if (wallet.getBalance() < totalAmount) {
                throw new RuntimeException("Số dư không đủ!");
            }

            wallet.setBalance(wallet.getBalance() - totalAmount);
            session.update(wallet);

            // 4.Commit nếu tất cả thành công
            tx.commit();

        } catch (Exception e) {
            // 5. Rollback nếu có lỗi
            if (tx != null) {
                tx.rollback();
            }
            System.out.println("Lỗi hệ thống: " + e.getMessage());
        } finally {
            session.close();
        }
    }
}