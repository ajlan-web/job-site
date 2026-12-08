package com.jobsite.servlet;

import com.jobsite.dao.UserDAO;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

/** Serves profile photos: /photo?id=5&v=2  (v changes on every upload, so browsers can cache safely). */
@WebServlet("/photo")
public class PhotoServlet extends HttpServlet {
    private final UserDAO dao = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            Object[] photo = dao.getPhoto(Integer.parseInt(req.getParameter("id")));
            if (photo == null) { resp.sendError(404); return; }
            byte[] data = (byte[]) photo[1];
            resp.setContentType((String) photo[0]);
            resp.setContentLength(data.length);
            resp.setHeader("Cache-Control", "private, max-age=86400");
            resp.setHeader("Content-Security-Policy", "default-src 'none'");
            resp.getOutputStream().write(data);
        } catch (NumberFormatException e) {
            resp.sendError(404);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
