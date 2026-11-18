package controllers;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.io.IOException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.MockedStatic;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import nhom3.Dao.UsersDao;
import nhom3.Model.Users;
import nhom3.Servlet.RegisterServlet;
import nhom3.Utils.MailUtil;

/**
 * Unit Test cho RegisterServlet (Y3 - Unit Test Controller)
 */
public class RegisterServletTest {

    // Testable subclass để gọi doPost (protected trong HttpServlet)
    public static class TestableRegisterServlet extends RegisterServlet {
        @Override
        public void doPost(HttpServletRequest req, HttpServletResponse resp)
                throws ServletException, IOException {
            super.doPost(req, resp);
        }
    }

    private TestableRegisterServlet servlet;
    private UsersDao mockUsersDao;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;
    private RequestDispatcher dispatcher;

    @BeforeEach
    void setUp() {
        servlet = new TestableRegisterServlet();
        mockUsersDao = mock(UsersDao.class);
        servlet.setUsersDao(mockUsersDao);

        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);

        when(request.getSession()).thenReturn(session);
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);
    }

    @ParameterizedTest(name = "Mật khẩu không khớp: pass={0}, confirm={1}")
    @CsvSource({
        "123456, 654321",
        "password123, password321",
        "Admin@123, admin@123"
    })
    @DisplayName("Kiểm tra form: Mật khẩu nhập lại không khớp")
    void testDoPost_PasswordMismatch(String pass, String confirm) throws Exception {
        when(request.getParameter("fullName")).thenReturn("Nguyen Van A");
        when(request.getParameter("email")).thenReturn("a@gmail.com");
        when(request.getParameter("sdt")).thenReturn("0901234567");
        when(request.getParameter("password")).thenReturn(pass);
        when(request.getParameter("confirmPassword")).thenReturn(confirm);
        when(request.getParameter("address")).thenReturn("Hà Nội");

        servlet.doPost(request, response);

        verify(request).setAttribute(eq("message"), eq("Mật khẩu nhập lại không khớp!"));
        verify(request).getRequestDispatcher("register.jsp");
        verify(dispatcher).forward(request, response);
        verify(response, never()).sendRedirect(anyString());
    }

    @Test
    @DisplayName("Kiểm tra email đã tồn tại trong DB")
    void testDoPost_EmailAlreadyExists() throws Exception {
        when(request.getParameter("fullName")).thenReturn("Nguyen Van A");
        when(request.getParameter("email")).thenReturn("existed@gmail.com");
        when(request.getParameter("sdt")).thenReturn("0901234567");
        when(request.getParameter("password")).thenReturn("123456");
        when(request.getParameter("confirmPassword")).thenReturn("123456");
        when(request.getParameter("address")).thenReturn("Hà Nội");

        Users existingUser = new Users();
        existingUser.setEmail("existed@gmail.com");
        when(mockUsersDao.getByEmail("existed@gmail.com")).thenReturn(existingUser);

        servlet.doPost(request, response);

        verify(request).setAttribute(eq("message"), eq("Email đã được sử dụng!"));
        verify(request).getRequestDispatcher("register.jsp");
        verify(dispatcher).forward(request, response);
        verify(response, never()).sendRedirect(anyString());
    }

    @Test
    @DisplayName("Kiểm tra số điện thoại đã tồn tại trong DB")
    void testDoPost_PhoneAlreadyExists() throws Exception {
        when(request.getParameter("fullName")).thenReturn("Nguyen Van A");
        when(request.getParameter("email")).thenReturn("newemail@gmail.com");
        when(request.getParameter("sdt")).thenReturn("0901234567");
        when(request.getParameter("password")).thenReturn("123456");
        when(request.getParameter("confirmPassword")).thenReturn("123456");
        when(request.getParameter("address")).thenReturn("Hà Nội");

        when(mockUsersDao.getByEmail("newemail@gmail.com")).thenReturn(null);
        Users existingUser = new Users();
        existingUser.setSdt("0901234567");
        when(mockUsersDao.getBySdt("0901234567")).thenReturn(existingUser);

        servlet.doPost(request, response);

        verify(request).setAttribute(eq("message"), eq("Số điện thoại đã được sử dụng!"));
        verify(request).getRequestDispatcher("register.jsp");
        verify(dispatcher).forward(request, response);
        verify(response, never()).sendRedirect(anyString());
    }

    @Test
    @DisplayName("Đăng ký thành công: gửi OTP, lưu session và redirect verify-register-otp.jsp")
    void testDoPost_Success() throws Exception {
        when(request.getParameter("fullName")).thenReturn("Tran Van B");
        when(request.getParameter("email")).thenReturn("b@gmail.com");
        when(request.getParameter("sdt")).thenReturn("0912345678");
        when(request.getParameter("password")).thenReturn("Pass@123");
        when(request.getParameter("confirmPassword")).thenReturn("Pass@123");
        when(request.getParameter("address")).thenReturn("TP.HCM");

        when(mockUsersDao.getByEmail("b@gmail.com")).thenReturn(null);
        when(mockUsersDao.getBySdt("0912345678")).thenReturn(null);

        try (MockedStatic<MailUtil> mockedMail = mockStatic(MailUtil.class)) {
            mockedMail.when(() -> MailUtil.sendOTP(eq("b@gmail.com"), anyString())).thenAnswer(inv -> null);

            servlet.doPost(request, response);

            verify(session).setAttribute(eq("registerFullName"), eq("Tran Van B"));
            verify(session).setAttribute(eq("registerEmail"), eq("b@gmail.com"));
            verify(session).setAttribute(eq("registerPassword"), eq("Pass@123"));
            verify(session).setAttribute(eq("registerSdt"), eq("0912345678"));
            verify(session).setAttribute(eq("registerAddress"), eq("TP.HCM"));
            verify(session).setAttribute(eq("registerOTP"), anyString());

            verify(response).sendRedirect("verify-register-otp.jsp");
        }
    }

    @Test
    @DisplayName("Ngoại lệ khi gửi mail OTP: ném ServletException")
    void testDoPost_MailException_ThrowsServletException() throws Exception {
        when(request.getParameter("fullName")).thenReturn("Tran Van C");
        when(request.getParameter("email")).thenReturn("c@gmail.com");
        when(request.getParameter("sdt")).thenReturn("0988776655");
        when(request.getParameter("password")).thenReturn("Pass@123");
        when(request.getParameter("confirmPassword")).thenReturn("Pass@123");
        when(request.getParameter("address")).thenReturn("Đà Nẵng");

        when(mockUsersDao.getByEmail("c@gmail.com")).thenReturn(null);
        when(mockUsersDao.getBySdt("0988776655")).thenReturn(null);

        try (MockedStatic<MailUtil> mockedMail = mockStatic(MailUtil.class)) {
            mockedMail.when(() -> MailUtil.sendOTP(anyString(), anyString()))
                      .thenThrow(new RuntimeException("Lỗi kết nối SMTP"));

            assertThrows(ServletException.class, () -> servlet.doPost(request, response));
        }
    }
}
