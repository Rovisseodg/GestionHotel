<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    // Redirection automatique vers le servlet de connexion
    response.sendRedirect(request.getContextPath() + "/connexion");
%>
