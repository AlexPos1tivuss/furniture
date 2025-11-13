package by.mebelminsk.controller;

import by.mebelminsk.dao.ProductDAO;
import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/api/admin/*")
public class AdminServlet extends HttpServlet {
    private final ProductDAO productDAO = new ProductDAO();
    private final Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json; charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");

        HttpSession session = req.getSession(false);
        if (session == null || !Boolean.TRUE.equals(session.getAttribute("isAdmin"))) {
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String pathInfo = req.getPathInfo();

        if ("/restock".equals(pathInfo)) {
            handleRestock(req, resp);
        } else if ("/calculate".equals(pathInfo)) {
            handleCalculate(req, resp);
        } else {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void handleRestock(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Map<String, Object> data = gson.fromJson(req.getReader(), Map.class);

        int productId = ((Double) data.get("productId")).intValue();
        int quantity = ((Double) data.get("quantity")).intValue();

        Map<String, Object> response = new HashMap<>();

        if (productDAO.updateQuantity(productId, quantity)) {
            response.put("success", true);
            response.put("message", "Товар успешно пополнен");
        } else {
            response.put("success", false);
            response.put("message", "Ошибка пополнения товара");
        }

        resp.getWriter().write(gson.toJson(response));
    }

    private void handleCalculate(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Map<String, Object> data = gson.fromJson(req.getReader(), Map.class);

        double revenue = ((Double) data.getOrDefault("revenue", 0.0));
        double cost = ((Double) data.getOrDefault("cost", 0.0));
        int units = ((Double) data.getOrDefault("units", 0.0)).intValue();

        Map<String, Object> result = new HashMap<>();
        result.put("profit", revenue - cost);
        result.put("profitPerUnit", units > 0 ? (revenue - cost) / units : 0);
        result.put("profitMargin", revenue > 0 ? ((revenue - cost) / revenue) * 100 : 0);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("result", result);

        resp.getWriter().write(gson.toJson(response));
    }
}
