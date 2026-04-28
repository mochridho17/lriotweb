package com.app.controller;

import com.app.model.Employee;
import com.app.model.EmployeeDAO;
import com.app.model.EmployeeDAOImpl;
import java.io.IOException;
import java.sql.Timestamp;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.google.gson.Gson;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/adjust/factory")
public class AdjustFactoryServlet extends HttpServlet {
    private EmployeeDAO employeeDAO = new EmployeeDAOImpl();
    private Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) 
            throws ServletException, IOException {
        String idsParam = req.getParameter("employeeIds");
        String factoryCode = req.getParameter("factoryCode");
        
        Map<String, Object> response = new HashMap<>();
        
        if (idsParam == null || idsParam.isEmpty() || factoryCode == null || factoryCode.isEmpty()) {
            response.put("success", false);
            response.put("message", "Parameter tidak lengkap");
            sendJson(resp, response);
            return;
        }
        
        String[] idStrs = idsParam.split(",");
        List<Long> ids = new ArrayList<>();
        for (String idStr : idStrs) {
            try {
                ids.add(Long.parseLong(idStr));
            } catch (NumberFormatException e) {
                response.put("success", false);
                response.put("message", "ID tidak valid: " + idStr);
                sendJson(resp, response);
                return;
            }
        }
        
        try {
            employeeDAO.updateFactoryCodeBatch(ids, factoryCode);
            response.put("success", true);
            response.put("message", "Berhasil update " + ids.size() + " employee ke factory " + factoryCode);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
            e.printStackTrace();
        }
        
        sendJson(resp, response);
    }
    
    private void sendJson(HttpServletResponse resp, Map<String, Object> response) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.getWriter().write(gson.toJson(response));
    }
}