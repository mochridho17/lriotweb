package com.app.controller;

import com.app.model.Factory;
import com.app.model.FactoryDAO;
import com.app.model.FactoryDAOImpl;
import java.io.IOException;
import java.sql.Timestamp;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/factory")
public class FactoryServlet extends HttpServlet {
    private FactoryDAO dao = new FactoryDAOImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) action = "list";

        try {
            switch (action) {
                case "new":      showForm(req, resp); break;
                case "edit":     showEditForm(req, resp); break;
                case "delete":   deleteData(req, resp); break;
                default:         listData(req, resp); break;
            }
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        String action = req.getParameter("action");
        try {
            if ("insert".equals(action)) {
                insertData(req, resp);
            } else if ("update".equals(action)) {
                updateData(req, resp);
            } else {
                listData(req, resp);
            }
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    private void listData(HttpServletRequest req, HttpServletResponse resp)
        throws Exception {
        List<Factory> list = dao.findAll();
        req.setAttribute("dataList", list);
        req.setAttribute("pageContent", "/view/factory_list.jsp");
        req.getRequestDispatcher("/layout/layout.jsp").forward(req, resp);
    }

    private void showForm(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        req.setAttribute("factory", new Factory());
        req.setAttribute("pageContent", "/view/factory_form.jsp");
        req.getRequestDispatcher("/layout/layout.jsp").forward(req, resp);
    }

    private void showEditForm(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        long id = Long.parseLong(req.getParameter("id"));
        Factory factory = dao.findById(id);
        req.setAttribute("factory", factory);
        req.setAttribute("pageContent", "/view/factory_form.jsp");
        req.getRequestDispatcher("/layout/layout.jsp").forward(req, resp);
    }

    private void insertData(HttpServletRequest req, HttpServletResponse resp) 
            throws Exception {
        Factory factory = new Factory();
     
        factory.setCode(req.getParameter("code"));
        factory.setName(req.getParameter("name"));
        Timestamp now = new Timestamp(System.currentTimeMillis());
        factory.setCreatedAt(now);
        factory.setUpdatedAt(now);
        dao.insert(factory);
        resp.sendRedirect(req.getContextPath() + "/factory");
    }

    private void updateData(HttpServletRequest req, HttpServletResponse resp) 
            throws Exception {
        long id = Long.parseLong(req.getParameter("id"));
        Factory factory = dao.findById(id);
        factory.setCode(req.getParameter("code"));
        factory.setName(req.getParameter("name"));
        factory.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
        dao.update(factory);
        resp.sendRedirect(req.getContextPath() + "/factory");
    }

    private void deleteData(HttpServletRequest req, HttpServletResponse resp) 
            throws Exception {
        long id = Long.parseLong(req.getParameter("id"));
        dao.delete(id);
        resp.sendRedirect(req.getContextPath() + "/factory");
    }
}