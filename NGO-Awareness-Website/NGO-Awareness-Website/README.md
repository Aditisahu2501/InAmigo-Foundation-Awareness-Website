# InAmigos Foundation — NGO Awareness Website

A complete, responsive NGO awareness portal for **InAmigos Foundation** ("Uniting Minds for Change"), built with HTML5, CSS3, and Java Servlets.

## About the Content

All organizational content (founding date, founder, certifications, project names like *Project Seva*, *Project Bachpanshala*, *Project Udaan*, *Project Prakriti*, *Project Vikas*, and impact figures) was sourced from InAmigos Foundation's official website (inamigosfoundation.org.in) and public social profiles (Instagram, Facebook, LinkedIn). Update copy as the foundation's official materials evolve.

## Project Structure

```
NGO-Awareness-Website/
├── index.html                     # Main site (10 sections, semantic HTML5)
├── css/
│   └── style.css                  # Full responsive stylesheet, CSS-only animations
├── images/                        # Add real NGO photos here (see naming below)
├── src/
│   └── com/inamigos/foundation/
│       ├── VolunteerServlet.java  # Handles volunteer registration form
│       ├── ContactServlet.java    # Handles footer contact form
│       └── DatabaseConnection.java# JDBC connection + schema helper
└── WEB-INF/
    └── web.xml                    # Servlet mappings & deployment descriptor
```

## Images Needed

Drop real, permitted photos into `/images/` using these filenames (referenced in `index.html`):

- `about-volunteers.jpg`
- `project-seva.jpg`, `project-bachpanshala.jpg`, `project-udaan.jpg`, `project-prakriti.jpg`, `project-vikas.jpg`, `project-animal.jpg`
- `gallery-1.jpg` through `gallery-8.jpg`

Until real photos are added, the hero section uses a royalty-free stock image via URL so the page renders correctly out of the box.

## Running Locally (Backend)

This project uses **Java Servlets**, so it needs a servlet container such as Apache Tomcat.

1. Install Tomcat 9+ (supports Servlet API 4.0, matching `web.xml`).
2. Compile the servlets with the Servlet API and MySQL Connector/J on the classpath:
   ```
   javac -cp "path/to/servlet-api.jar:path/to/mysql-connector-j.jar" \
       -d WEB-INF/classes src/com/inamigos/foundation/*.java
   ```
3. Create the MySQL database and update credentials in `DatabaseConnection.java` with your own MySQL username/password:
   ```sql
   CREATE DATABASE inamigos_foundation;
   ```
   The app will auto-create the `volunteers` and `contact_messages` tables if you call `DatabaseConnection.initializeSchema()` once (e.g. from a startup listener), or run the `CREATE TABLE` statements found in `DatabaseConnection.java` manually.
4. Deploy the project folder as a WAR/exploded directory to Tomcat's `webapps/`.
5. Visit `http://localhost:8080/NGO-Awareness-Website/`.

## Running the Frontend Only

If you just want to preview the design, open `index.html` directly in a browser — all styling and animations are CSS-only. The volunteer and contact forms will not persist data without the servlet backend running.

## Tech Stack

- **Frontend:** HTML5, CSS3 (Google Fonts: Poppins + Montserrat), zero JavaScript
- **Backend:** Java Servlets (Jakarta/Java EE `javax.servlet`), JDBC (MySQL)
- **Architecture:** Clean separation of presentation (HTML/CSS) and processing (Servlets + DB layer), following MVC-style separation of concerns

## Notes for Submission

- Color palette strictly follows the brief: Green `#2E7D32`, Blue `#1565C0`, Yellow `#FFB300`, Background `#F8F9FA`, Text `#333333`.
- All animations (fade-in hero, card hover elevation, image zoom) are pure CSS — no JS animation libraries.
- Mobile navigation uses a CSS-only checkbox toggle (no JS).
- Forms include both HTML5 validation (`required`, `pattern`, `type=email`) and server-side validation in the servlets.
- ✅ Fully tested locally with Apache Tomcat 9 and MySQL 8 — registration and contact forms confirmed working end-to-end.

## Author

Aditi Sahu
