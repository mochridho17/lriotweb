package com.app.controller;

import com.app.model.Device;
import com.app.model.DeviceDAO;
import com.app.model.DeviceDAOImpl;
import java.io.IOException;
import java.sql.Timestamp;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/device")
public class DeviceServlet extends HttpServlet {
    private DeviceDAO dao = new DeviceDAOImpl();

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
        List<Device> list = dao.findAll();
        req.setAttribute("dataList", list);
        req.setAttribute("pageContent", "/view/device_list.jsp");
        req.getRequestDispatcher("/layout/layout.jsp").forward(req, resp);
    }

    private void showForm(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        req.setAttribute("device", new Device());
        req.setAttribute("pageContent", "/view/device_form.jsp");
        req.getRequestDispatcher("/layout/layout.jsp").forward(req, resp);
    }

    private void showEditForm(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        long id = Long.parseLong(req.getParameter("id"));
        Device device = dao.findById(id);
        req.setAttribute("device", device);
        req.setAttribute("pageContent", "/view/device_form.jsp");
        req.getRequestDispatcher("/layout/layout.jsp").forward(req, resp);
    }

    private void insertData(HttpServletRequest req, HttpServletResponse resp) 
        throws Exception {
        Device device = new Device();

        device.setName(req.getParameter("name"));
        device.setIp(req.getParameter("ip"));

        // Konversi port dari String ke int, dengan penanganan jika kosong/null
        String portStr = req.getParameter("port");
        int port = 0;
        if (portStr != null && !portStr.trim().isEmpty()) {
            port = Integer.parseInt(portStr);
        }
        device.setPort(port);

        device.setStatus(req.getParameter("status"));
        Timestamp now = new Timestamp(System.currentTimeMillis());
        device.setCreatedAt(now);
        device.setUpdatedAt(now);
        dao.insert(device);
        resp.sendRedirect(req.getContextPath() + "/device");
    }

    private void updateData(HttpServletRequest req, HttpServletResponse resp) 
            throws Exception {
        long id = Long.parseLong(req.getParameter("id"));
        Device device = dao.findById(id);
        device.setName(req.getParameter("name"));
        device.setIp(req.getParameter("ip"));
        device.setStatus(req.getParameter("status"));
        device.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
        dao.update(device);
        resp.sendRedirect(req.getContextPath() + "/device");
    }

    private void deleteData(HttpServletRequest req, HttpServletResponse resp) 
            throws Exception {
        long id = Long.parseLong(req.getParameter("id"));
        dao.delete(id);
        resp.sendRedirect(req.getContextPath() + "/device");
    }
}