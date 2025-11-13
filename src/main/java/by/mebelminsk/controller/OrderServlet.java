package by.mebelminsk.controller;

import by.mebelminsk.dao.OrderDAO;
import by.mebelminsk.dao.ProductDAO;
import by.mebelminsk.model.Order;
import by.mebelminsk.model.OrderItem;
import by.mebelminsk.model.Product;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import com.google.gson.reflect.TypeToken;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/api/orders/*")
public class OrderServlet extends HttpServlet {
    private final OrderDAO orderDAO = new OrderDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final Gson gson = new GsonBuilder()
        .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
        .create();
    
    private static class LocalDateTimeAdapter extends TypeAdapter<LocalDateTime> {
        private final DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
        
        @Override
        public void write(JsonWriter out, LocalDateTime value) throws IOException {
            if (value == null) {
                out.nullValue();
            } else {
                out.value(value.format(formatter));
            }
        }
        
        @Override
        public LocalDateTime read(JsonReader in) throws IOException {
            return LocalDateTime.parse(in.nextString(), formatter);
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json; charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        int userId = (int) session.getAttribute("userId");
        boolean isAdmin = Boolean.TRUE.equals(session.getAttribute("isAdmin"));

        String pathInfo = req.getPathInfo();

        if ("/my".equals(pathInfo)) {
            List<Order> orders = orderDAO.getOrdersByUserId(userId);
            resp.getWriter().write(gson.toJson(orders));
        } else if ("/all".equals(pathInfo) && isAdmin) {
            List<Order> orders = orderDAO.getAllOrders();
            resp.getWriter().write(gson.toJson(orders));
        } else if ("/statistics".equals(pathInfo) && isAdmin) {
            Map<String, Object> stats = orderDAO.getStatistics();
            resp.getWriter().write(gson.toJson(stats));
        } else {
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json; charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        int userId = (int) session.getAttribute("userId");

        Map<String, Object> requestData = gson.fromJson(req.getReader(), 
            new TypeToken<Map<String, Object>>(){}.getType());

        List<Map<String, Object>> cartItems = (List<Map<String, Object>>) requestData.get("items");

        Order order = new Order();
        order.setUserId(userId);

        double totalAmount = 0;

        for (Map<String, Object> item : cartItems) {
            int productId = ((Double) item.get("productId")).intValue();
            int quantity = ((Double) item.get("quantity")).intValue();

            Product product = productDAO.getProductById(productId);

            if (product == null || product.getQuantity() < quantity) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Недостаточно товара: " + (product != null ? product.getName() : ""));
                resp.getWriter().write(gson.toJson(response));
                return;
            }

            OrderItem orderItem = new OrderItem(
                productId,
                product.getName(),
                quantity,
                product.getPrice()
            );

            order.getItems().add(orderItem);
            totalAmount += orderItem.getSubtotal();

            productDAO.updateQuantity(productId, -quantity);
        }

        order.setTotalAmount(totalAmount);

        int orderId = orderDAO.createOrder(order);

        Map<String, Object> response = new HashMap<>();
        if (orderId > 0) {
            response.put("success", true);
            response.put("orderId", orderId);
            response.put("message", "Заказ успешно создан");
        } else {
            response.put("success", false);
            response.put("message", "Ошибка создания заказа");
        }

        resp.getWriter().write(gson.toJson(response));
    }
}
