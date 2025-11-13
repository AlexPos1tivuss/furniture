package by.mebelminsk.server;

import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.servlet.ServletHolder;
import org.eclipse.jetty.servlet.DefaultServlet;
import by.mebelminsk.controller.*;

public class JettyServer {
    private static final int PORT = 5000;

    public static void main(String[] args) throws Exception {
        Server server = new Server(PORT);

        ServletContextHandler context = new ServletContextHandler(ServletContextHandler.SESSIONS);
        context.setContextPath("/");
        server.setHandler(context);

        context.addServlet(new ServletHolder(new AuthServlet()), "/api/auth/*");
        context.addServlet(new ServletHolder(new ProductServlet()), "/api/products/*");
        context.addServlet(new ServletHolder(new OrderServlet()), "/api/orders/*");
        context.addServlet(new ServletHolder(new AdminServlet()), "/api/admin/*");

        ServletHolder staticServlet = new ServletHolder("static", DefaultServlet.class);
        staticServlet.setInitParameter("resourceBase", "src/main/webapp");
        staticServlet.setInitParameter("pathInfoOnly", "true");
        staticServlet.setInitParameter("dirAllowed", "false");
        context.addServlet(staticServlet, "/*");

        System.out.println("Запуск сервера Мебель Минск на порту " + PORT);
        System.out.println("Откройте браузер: http://localhost:" + PORT);
        System.out.println("Данные для входа:");
        System.out.println("  Администратор: admin / admin123");
        System.out.println("  Пользователь: user / user123");

        server.start();
        server.join();
    }
}
