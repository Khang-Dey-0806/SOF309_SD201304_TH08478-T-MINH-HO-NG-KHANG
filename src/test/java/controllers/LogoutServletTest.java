package controllers;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.io.IOException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import nhom3.Dao.NhatkyDao;
import nhom3.Model.Admin;
import nhom3.Model.Employee;
import nhom3.Model.Users;
import nhom3.Servlet.LogoutServlet;

/**
 * Unit Test cho LogoutServlet (Y3 - Unit Test Controller)
 */
public class LogoutServletTest {

    public static class TestableLogoutServlet extends LogoutServlet {
        @Override
        public void doGet(HttpServletRequest req, HttpServletResponse resp)
                throws ServletException, IOException {
            super.doGet(req, resp);
        }
    }

    private TestableLogoutServlet servlet;
    private NhatkyDao mockNhatkyDao;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;

    @BeforeEach
    void setUp() {
        servlet = new TestableLogoutServlet();
        mockNhatkyDao = mock(NhatkyDao.class);
        servlet.setNhatkyDao(mockNhatkyDao);

        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
    }

    @Test
    @DisplayName("Session null -> vẫn redirect về login.jsp")
    void testDoGet_SessionNull_RedirectsToLogin() throws Exception {
        when(request.getSession(false)).thenReturn(null);

        servlet.doGet(request, response);

        verify(response).sendRedirect("login.jsp");
        verifyNoInteractions(mockNhatkyDao);
    }

    @Test
    @DisplayName("Admin đăng xuất: ghi log Admin, hủy session và redirect login.jsp")
    void testDoGet_AdminLogout() throws Exception {
        when(request.getSession(false)).thenReturn(session);

        Admin admin = new Admin();
        admin.setMaAdmin(1);
        admin.setHoTen("Quản trị viên");
        when(session.getAttribute("admin")).thenReturn(admin);
        when(session.getAttribute("employee")).thenReturn(null);
        when(session.getAttribute("user")).thenReturn(null);

        servlet.doGet(request, response);

        verify(mockNhatkyDao).ghiLogAdmin(eq(1), eq("Đăng xuất"), contains("Quản trị viên"));
        verify(session).invalidate();
        verify(response).sendRedirect("login.jsp");
    }

    @Test
    @DisplayName("Employee đăng xuất: ghi log Employee, hủy session và redirect login.jsp")
    void testDoGet_EmployeeLogout() throws Exception {
        when(request.getSession(false)).thenReturn(session);

        Employee emp = new Employee();
        emp.setMaNV(5);
        emp.setHoTen("Nguyễn Văn NV");
        when(session.getAttribute("admin")).thenReturn(null);
        when(session.getAttribute("employee")).thenReturn(emp);
        when(session.getAttribute("user")).thenReturn(null);

        servlet.doGet(request, response);

        verify(mockNhatkyDao).ghiLogNhanVien(eq(5), eq("Đăng xuất"), contains("Nguyễn Văn NV"));
        verify(session).invalidate();
        verify(response).sendRedirect("login.jsp");
    }

    @Test
    @DisplayName("Customer đăng xuất: ghi log khách hàng, hủy session và redirect login.jsp")
    void testDoGet_CustomerLogout() throws Exception {
        when(request.getSession(false)).thenReturn(session);

        Users user = new Users();
        user.setMaKH(10);
        user.setFullName("Lê Khách Hàng");
        when(session.getAttribute("admin")).thenReturn(null);
        when(session.getAttribute("employee")).thenReturn(null);
        when(session.getAttribute("user")).thenReturn(user);

        servlet.doGet(request, response);

        verify(mockNhatkyDao).ghiLogNhanVien(isNull(), eq("Khách hàng đăng xuất"), contains("Lê Khách Hàng"));
        verify(session).invalidate();
        verify(response).sendRedirect("login.jsp");
    }
}
