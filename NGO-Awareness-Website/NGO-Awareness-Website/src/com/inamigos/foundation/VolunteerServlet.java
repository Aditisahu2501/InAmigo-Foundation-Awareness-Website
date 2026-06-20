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
 * VolunteerServlet
 * -----------------
 * Handles submissions from the "Volunteer Registration" form on the
 * InAmigos Foundation website. Validates input, stores the record in
 * the database, and returns a confirmation page styled to match the
 * site's branding.
 *
 * Mapped at: /VolunteerServlet (see WEB-INF/web.xml)
 */
public class VolunteerServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        String fullName = trim(request.getParameter("fullName"));
        String email = trim(request.getParameter("email"));
        String phone = trim(request.getParameter("phone"));
        String interest = trim(request.getParameter("interest"));
        String message = trim(request.getParameter("message"));

        // ---- Server-side validation ----
        StringBuilder errors = new StringBuilder();
        if (isEmpty(fullName)) errors.append("Full name is required. ");
        if (isEmpty(email) || !email.contains("@")) errors.append("A valid email is required. ");
        if (isEmpty(phone) || !phone.matches("\\d{10}")) errors.append("A valid 10-digit phone number is required. ");
        if (isEmpty(interest)) errors.append("Please select an area of interest. ");

        try (PrintWriter out = response.getWriter()) {
            if (errors.length() > 0) {
                renderResult(out, false, errors.toString());
                return;
            }

            boolean saved = saveVolunteer(fullName, email, phone, interest, message);

            if (saved) {
                renderResult(out, true,
                        "Thank you, " + escapeHtml(fullName) + "! Your volunteer registration "
                        + "for \"" + escapeHtml(interest) + "\" has been received. "
                        + "Our team will reach out to you at " + escapeHtml(email) + " shortly.");
            } else {
                renderResult(out, false,
                        "We could not save your registration due to a server error. Please try again later.");
            }
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect("index.html#volunteer-form");
    }

    /**
     * Persists the volunteer record to the database.
     * Returns true on success, false on any SQL failure.
     */
    private boolean saveVolunteer(String fullName, String email, String phone,
                                   String interest, String message) {
        String sql = "INSERT INTO volunteers (full_name, email, phone, area_of_interest, message) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, fullName);
            ps.setString(2, email);
            ps.setString(3, phone);
            ps.setString(4, interest);
            ps.setString(5, message == null ? "" : message);

            int rows = ps.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            // In production, log via a proper logging framework
            System.err.println("VolunteerServlet DB error: " + e.getMessage());
            return false;
        }
    }

    private void renderResult(PrintWriter out, boolean success, String text) {
        String statusColor = success ? "#2E7D32" : "#C62828";
        String statusTitle = success ? "Registration Successful" : "Registration Failed";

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
