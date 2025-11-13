package by.mebelminsk.controller;

import by.mebelminsk.dao.UserDAO;
import by.mebelminsk.model.User;
import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/api/auth/*")
public class AuthServlet extends HttpServlet {
    private final UserDAO userDAO = new UserDAO();
    private final Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json; charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");

        String pathInfo = req.getPathInfo();

        if ("/login".equals(pathInfo)) {
            handleLogin(req, resp);
        } else if ("/register".equals(pathInfo)) {
            handleRegister(req, resp);
        } else if ("/logout".equals(pathInfo)) {
            handleLogout(req, resp);
        } else {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json; charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");

        String pathInfo = req.getPathInfo();

        if ("/current".equals(pathInfo)) {
            handleCurrentUser(req, resp);
        } else {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void handleLogin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        BufferedReader reader = req.getReader();
        Map<String, String> credentials = gson.fromJson(reader, Map.class);

        String username = credentials.get("username");
        String password = credentials.get("password");

        User user = userDAO.authenticate(username, password);

        Map<String, Object> response = new HashMap<>();

        if (user != null) {
            HttpSession session = req.getSession();
            session.setAttribute("userId", user.getId());
            session.setAttribute("username", user.getUsername());
            session.setAttribute("isAdmin", user.isAdmin());

            response.put("success", true);
            response.put("user", createUserResponse(user));
            resp.getWriter().write(gson.toJson(response));
        } else {
            response.put("success", false);
            response.put("message", "Неверное имя пользователя или пароль");
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getWriter().write(gson.toJson(response));
        }
    }

    private void handleRegister(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        BufferedReader reader = req.getReader();
        Map<String, String> userData = gson.fromJson(reader, Map.class);

        User user = new User();
        user.setUsername(userData.get("username"));
        user.setPassword(userData.get("password"));
        user.setEmail(userData.get("email"));
        user.setFullName(userData.get("fullName"));
        user.setPhone(userData.get("phone"));
        user.setAdmin(false);

        Map<String, Object> response = new HashMap<>();

        if (userDAO.createUser(user)) {
            response.put("success", true);
            response.put("message", "Регистрация успешна");
        } else {
            response.put("success", false);
            response.put("message", "Ошибка регистрации. Пользователь с таким именем уже существует");
        }

        resp.getWriter().write(gson.toJson(response));
    }

    private void handleLogout(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        resp.getWriter().write(gson.toJson(response));
    }

    private void handleCurrentUser(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        Map<String, Object> response = new HashMap<>();

        if (session != null && session.getAttribute("userId") != null) {
            int userId = (int) session.getAttribute("userId");
            User user = userDAO.getUserById(userId);

            if (user != null) {
                response.put("authenticated", true);
                response.put("user", createUserResponse(user));
            } else {
                response.put("authenticated", false);
            }
        } else {
            response.put("authenticated", false);
        }

        resp.getWriter().write(gson.toJson(response));
    }

    private Map<String, Object> createUserResponse(User user) {
        Map<String, Object> userMap = new HashMap<>();
        userMap.put("id", user.getId());
        userMap.put("username", user.getUsername());
        userMap.put("email", user.getEmail());
        userMap.put("fullName", user.getFullName());
        userMap.put("phone", user.getPhone());
        userMap.put("isAdmin", user.isAdmin());
        return userMap;
    }
}
