package by.mebelminsk.controller;

import by.mebelminsk.dao.ProductDAO;
import by.mebelminsk.model.Product;
import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/api/products/*")
public class ProductServlet extends HttpServlet {
    private final ProductDAO productDAO = new ProductDAO();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json; charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");

        String pathInfo = req.getPathInfo();

        if (pathInfo == null || "/".equals(pathInfo)) {
            List<Product> products = productDAO.getAllProducts();
            resp.getWriter().write(gson.toJson(products));
        } else {
            try {
                int productId = Integer.parseInt(pathInfo.substring(1));
                Product product = productDAO.getProductById(productId);

                if (product != null) {
                    resp.getWriter().write(gson.toJson(product));
                } else {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                }
            } catch (NumberFormatException e) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json; charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");

        if (!isAdmin(req)) {
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        Product product = gson.fromJson(req.getReader(), Product.class);
        Map<String, Object> response = new HashMap<>();

        if (productDAO.createProduct(product)) {
            response.put("success", true);
            response.put("message", "Товар успешно добавлен");
        } else {
            response.put("success", false);
            response.put("message", "Ошибка добавления товара");
        }

        resp.getWriter().write(gson.toJson(response));
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json; charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");

        if (!isAdmin(req)) {
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        Product product = gson.fromJson(req.getReader(), Product.class);
        Map<String, Object> response = new HashMap<>();

        if (productDAO.updateProduct(product)) {
            response.put("success", true);
            response.put("message", "Товар успешно обновлен");
        } else {
            response.put("success", false);
            response.put("message", "Ошибка обновления товара");
        }

        resp.getWriter().write(gson.toJson(response));
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json; charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");

        if (!isAdmin(req)) {
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String pathInfo = req.getPathInfo();
        Map<String, Object> response = new HashMap<>();

        try {
            int productId = Integer.parseInt(pathInfo.substring(1));

            if (productDAO.deleteProduct(productId)) {
                response.put("success", true);
                response.put("message", "Товар успешно удален");
            } else {
                response.put("success", false);
                response.put("message", "Ошибка удаления товара");
            }
        } catch (NumberFormatException e) {
            response.put("success", false);
            response.put("message", "Неверный ID товара");
        }

        resp.getWriter().write(gson.toJson(response));
    }

    private boolean isAdmin(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session != null && Boolean.TRUE.equals(session.getAttribute("isAdmin"));
    }
}
