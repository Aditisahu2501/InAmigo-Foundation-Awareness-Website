package com.inamigos.foundation;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * ContactServlet
 * ----------------
 * Handles submissions from the footer "Contact Us" form on the
 * InAmigos Foundation website. Validates input, stores the message
 * in the database, and returns a confirmation page.
 *
 * Mapped at: /ContactServlet (see WEB-INF/web.xml)
 */
public class ContactServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        String name = trim(request.getParameter("name"));
        String email = trim(request.getParameter("email"));
        String message = trim(request.getParameter("message"));

        StringBuilder errors = new StringBuilder();
        if (isEmpty(name)) errors.append("Name is required. ");
        if (isEmpty(email) || !email.contains("@")) errors.append("A valid email is required. ");
        if (isEmpty(message)) errors.append("Message cannot be empty. ");

        try (PrintWriter out = response.getWriter()) {
            if (errors.length() > 0) {
                renderResult(out, false, errors.toString());
                return;
            }

            boolean saved = saveContactMessage(name, email, message);

            if (saved) {
                renderResult(out, true,
                        "Thank you, " + escapeHtml(name) + "! Your message has been received. "
                        + "The InAmigos Foundation team will get back to you at "
                        + escapeHtml(email) + " soon.");
            } else {
                renderResult(out, false,
                        "We could not send your message due to a server error. Please try again later.");
            }
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect("index.html#contact");
    }

    private boolean saveContactMessage(String name, String email, String message) {
        String sql = "INSERT INTO contact_messages (name, email, message) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, message);

            int rows = ps.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            System.err.println("ContactServlet DB error: " + e.getMessage());
            return false;
        }
    }

    private void renderResult(PrintWriter out, boolean success, String text) {
        String statusColor = success ? "#2E7D32" : "#C62828";
        String statusTitle = success ? "Message Sent" : "Message Not Sent";

        out.println("<!DOCTYPE html><html lang='en'><head><meta charset='UTF-8'>");
        out.println("<title>" + statusTitle + " | InAmigos Foundation</title>");
        out.println("<link href='https://fonts.googleapis.com/css2?family=Poppins:wght@600;700&family=Montserrat&display=swap' rel='stylesheet'>");
        out.println("<style>");
        out.println("body{font-family:'Montserrat',sans-serif;background:#F8F9FA;color:#333;display:flex;align-items:center;justify-content:center;min-height:100vh;margin:0;padding:20px;}");
        out.println(".card{background:#fff;border-radius:14px;padding:48px;max-width:520px;text-align:center;box-shadow:0 10px 30px rgba(0,0,0,0.1);}");
        out.println("h1{font-family:'Poppins',sans-serif;color:" + statusColor + ";margin-bottom:18px;font-size:1.6rem;}");
        out.println("p{line-height:1.6;margin-bottom:28px;}");
        out.println("a{display:inline-block;background:#2E7D32;color:#fff;padding:12px 28px;border-radius:50px;text-decoration:none;font-weight:600;}");
        out.println("a:hover{background:#1565C0;}");
        out.println("</style></head><body>");
        out.println("<div class='card'>");
        out.println("<h1>" + statusTitle + "</h1>");
        out.println("<p>" + text + "</p>");
        out.println("<a href='index.html'>Back to Home</a>");
        out.println("</div></body></html>");
    }

    private String trim(String s) { return s == null ? "" : s.trim(); }
    private boolean isEmpty(String s) { return s == null || s.isEmpty(); }

    private String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
