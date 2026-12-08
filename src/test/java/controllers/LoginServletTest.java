package controllers;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.io.IOException;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import nhom3.Dao.NhatkyDao;
import nhom3.Model.Admin;
import nhom3.Model.Employee;
import nhom3.Model.Users;
import nhom3.Servlet.LoginServlet;

/**
 * Unit Test cho chức năng ĐĂNG NHẬP (LoginServlet)
 * Bao phủ: Request hợp lệ, Sai tài khoản/mật khẩu, Phân quyền 3 vai trò (Admin, Employee, Customer),
 * Ghi log nhật ký, Xử lý Session và finally session.close().
 */
public class LoginServletTest {

    public static class TestableLoginServlet extends LoginServlet {
        @Override
        public void doPost(HttpServletRequest req, HttpServletResponse resp)
                throws ServletException, IOException {
            super.doPost(req, resp);
        }
    }

    private TestableLoginServlet servlet;
    private NhatkyDao mockNhatkyDao;
    private SessionFactory mockSessionFactory;
    private Session mockHibernateSession;

    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;
    private RequestDispatcher dispatcher;

    private Query<Admin> mockAdminQuery;
    private Query<Employee> mockEmpQuery;
    private Query<Users> mockUserQuery;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        servlet = new TestableLoginServlet();
        mockNhatkyDao = mock(NhatkyDao.class);
        mockSessionFactory = mock(SessionFactory.class);
        mockHibernateSession = mock(Session.class);

        servlet.setNhatkyDao(mockNhatkyDao);
        servlet.setSessionFactory(mockSessionFactory);

        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);

        when(mockSessionFactory.openSession()).thenReturn(mockHibernateSession);
        when(request.getSession()).thenReturn(session);
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);

        mockAdminQuery = mock(Query.class);
        mockEmpQuery = mock(Query.class);
        mockUserQuery = mock(Query.class);

        when(mockHibernateSession.createQuery(contains("FROM Admin"), eq(Admin.class))).thenReturn(mockAdminQuery);
        when(mockHibernateSession.createQuery(contains("FROM Employee"), eq(Employee.class))).thenReturn(mockEmpQuery);
        when(mockHibernateSession.createQuery(contains("FROM Users"), eq(Users.class))).thenReturn(mockUserQuery);
    }

    @Test
    @DisplayName("Đăng nhập thành công với vai trò ADMIN -> lưu session, ghi log admin, redirect admin/index.jsp")
    void testDoPost_AdminLoginSuccess() throws Exception {
        when(request.getParameter("username")).thenReturn("admin_haky");
        when(request.getParameter("password")).thenReturn("Admin@123");

        Admin admin = new Admin();
        admin.setMaAdmin(1);
        admin.setHoTen("Võ Quản Trị");
        admin.setUsername("admin_haky");

        when(mockAdminQuery.uniqueResult()).thenReturn(admin);

        servlet.doPost(request, response);

        verify(session).setAttribute(eq("admin"), eq(admin));
        verify(session).setAttribute(eq("ten"), eq("Võ Quản Trị"));
        verify(mockNhatkyDao).ghiLogAdmin(eq(1), eq("Đăng nhập"), contains("Võ Quản Trị"));
        verify(response).sendRedirect("admin/index.jsp");
        verify(mockHibernateSession).close();
        verify(request, never()).getRequestDispatcher(anyString());
    }

    @Test
    @DisplayName("Đăng nhập thành công với vai trò NHÂN VIÊN -> lưu session, ghi log nv, redirect employee/index.jsp")
    void testDoPost_EmployeeLoginSuccess() throws Exception {
        when(request.getParameter("username")).thenReturn("nv_banhang");
        when(request.getParameter("password")).thenReturn("Staff@123");

        when(mockAdminQuery.uniqueResult()).thenReturn(null); // Không phải Admin

        Employee emp = new Employee();
        emp.setMaNV(2);
        emp.setHoTen("Nguyễn Văn Bán Hàng");

        when(mockEmpQuery.uniqueResult()).thenReturn(emp);

        servlet.doPost(request, response);

        verify(session).setAttribute(eq("employee"), eq(emp));
        verify(session).setAttribute(eq("ten"), eq("Nguyễn Văn Bán Hàng"));
        verify(mockNhatkyDao).ghiLogNhanVien(eq(2), eq("Đăng nhập"), contains("Nguyễn Văn Bán Hàng"));
        verify(response).sendRedirect("employee/index.jsp");
        verify(mockHibernateSession).close();
        verify(request, never()).getRequestDispatcher(anyString());
    }

    @Test
    @DisplayName("Đăng nhập thành công với vai trò KHÁCH HÀNG (Users) -> lưu session, ghi log user, redirect index.jsp")
    void testDoPost_CustomerLoginSuccess() throws Exception {
        when(request.getParameter("username")).thenReturn("khachhang@gmail.com");
        when(request.getParameter("password")).thenReturn("Pass@123");

        when(mockAdminQuery.uniqueResult()).thenReturn(null);
        when(mockEmpQuery.uniqueResult()).thenReturn(null);

        Users user = new Users();
        user.setMaKH(10);
        user.setFullName("Lê Khách Mua Hàng");

        when(mockUserQuery.uniqueResult()).thenReturn(user);

        servlet.doPost(request, response);

        verify(session).setAttribute(eq("user"), eq(user));
        verify(session).setAttribute(eq("ten"), eq("Lê Khách Mua Hàng"));
        verify(mockNhatkyDao).ghiLogNhanVien(isNull(), eq("Khách hàng đăng nhập"), contains("Lê Khách Mua Hàng"));
        verify(response).sendRedirect("index.jsp");
        verify(mockHibernateSession).close();
        verify(request, never()).getRequestDispatcher(anyString());
    }

    @ParameterizedTest(name = "Đăng nhập thất bại với: username={0}, password={1}")
    @CsvSource({
        "wronguser, 123456",
        "admin_haky, WrongPassword",
        "'', ''",
        "notexist@gmail.com, 111111"
    })
    @DisplayName("Đăng nhập thất bại: sai thông tin hoặc rỗng -> báo lỗi và forward login.jsp")
    void testDoPost_LoginFailed(String u, String p) throws Exception {
        when(request.getParameter("username")).thenReturn(u);
        when(request.getParameter("password")).thenReturn(p);

        when(mockAdminQuery.uniqueResult()).thenReturn(null);
        when(mockEmpQuery.uniqueResult()).thenReturn(null);
        when(mockUserQuery.uniqueResult()).thenReturn(null);

        servlet.doPost(request, response);

        verify(request).setAttribute(eq("message"), eq("Sai tài khoản hoặc mật khẩu!"));
        verify(request).getRequestDispatcher("login.jsp");
        verify(dispatcher).forward(request, response);
        verify(response, never()).sendRedirect(anyString());
        verify(mockHibernateSession).close();
    }
}
