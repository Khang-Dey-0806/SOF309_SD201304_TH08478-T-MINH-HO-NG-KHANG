package controllers;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.io.IOException;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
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

import nhom3.Model.Users;
import nhom3.Servlet.VerifyRegisterOtpServlet;

/**
 * Unit Test cho chức năng XÁC MINH OTP ĐĂNG KÝ (VerifyRegisterOtpServlet)
 * Bước 2 của quy trình Đăng ký tài khoản:
 * - Kiểm tra OTP đúng/sai/hết hạn.
 * - Lưu người dùng vào CSDL và commit transaction.
 * - Rollback transaction khi CSDL phát sinh lỗi.
 */
public class VerifyRegisterOtpServletTest {

    public static class TestableVerifyRegisterOtpServlet extends VerifyRegisterOtpServlet {
        @Override
        public void doPost(HttpServletRequest req, HttpServletResponse resp)
                throws ServletException, IOException {
            super.doPost(req, resp);
        }
    }

    private TestableVerifyRegisterOtpServlet servlet;
    private SessionFactory mockSessionFactory;
    private Session mockHibernateSession;
    private Transaction mockTransaction;

    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;
    private RequestDispatcher dispatcher;

    @BeforeEach
    void setUp() {
        servlet = new TestableVerifyRegisterOtpServlet();
        mockSessionFactory = mock(SessionFactory.class);
        mockHibernateSession = mock(Session.class);
        mockTransaction = mock(Transaction.class);

        servlet.setSessionFactory(mockSessionFactory);

        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);

        when(request.getSession()).thenReturn(session);
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);
        when(mockSessionFactory.openSession()).thenReturn(mockHibernateSession);
        when(mockHibernateSession.beginTransaction()).thenReturn(mockTransaction);
    }

    @ParameterizedTest(name = "OTP không hợp lệ: input={0}, sessionOTP={1}")
    @CsvSource({
        "123456, 654321",
        "000000, 111111",
        "'', 123456"
    })
    @DisplayName("Nhập OTP sai hoặc không khớp -> báo lỗi và forward verify-register-otp.jsp")
    void testDoPost_OtpMismatch(String inputOtp, String sessionOtp) throws Exception {
        when(request.getParameter("otp")).thenReturn(inputOtp);
        when(session.getAttribute("registerOTP")).thenReturn(sessionOtp);

        servlet.doPost(request, response);

        verify(request).setAttribute(eq("message"), eq("OTP không đúng!"));
        verify(request).getRequestDispatcher("verify-register-otp.jsp");
        verify(dispatcher).forward(request, response);
        verify(mockHibernateSession, never()).persist(any());
        verify(response, never()).sendRedirect(anyString());
    }

    @Test
    @DisplayName("OTP trong session null (hết hạn hoặc chưa đăng ký) -> báo lỗi OTP không đúng")
    void testDoPost_SessionOtpNull() throws Exception {
        when(request.getParameter("otp")).thenReturn("123456");
        when(session.getAttribute("registerOTP")).thenReturn(null);

        servlet.doPost(request, response);

        verify(request).setAttribute(eq("message"), eq("OTP không đúng!"));
        verify(request).getRequestDispatcher("verify-register-otp.jsp");
        verify(dispatcher).forward(request, response);
    }

    @Test
    @DisplayName("Nhập OTP đúng -> lưu tài khoản vào CSDL, commit transaction, redirect login.jsp")
    void testDoPost_OtpValid_PersistsUserAndRedirects() throws Exception {
        when(request.getParameter("otp")).thenReturn("888999");
        when(session.getAttribute("registerOTP")).thenReturn("888999");

        when(session.getAttribute("registerFullName")).thenReturn("Nguyễn Văn A");
        when(session.getAttribute("registerEmail")).thenReturn("nva@gmail.com");
        when(session.getAttribute("registerPassword")).thenReturn("Haky@12345");
        when(session.getAttribute("registerSdt")).thenReturn("0912345678");
        when(session.getAttribute("registerAddress")).thenReturn("123 Phố Huế, Hà Nội");

        servlet.doPost(request, response);

        verify(mockHibernateSession).persist(argThat(obj -> {
            Users u = (Users) obj;
            return "Nguyễn Văn A".equals(u.getFullName()) &&
                   "nva@gmail.com".equals(u.getEmail()) &&
                   "Haky@12345".equals(u.getPassword()) &&
                   "0912345678".equals(u.getSdt()) &&
                   "123 Phố Huế, Hà Nội".equals(u.getAddress()) &&
                   u.isTrangThai();
        }));
        verify(mockTransaction).commit();
        verify(session).removeAttribute("registerOTP");
        verify(response).sendRedirect("login.jsp");
        verify(mockTransaction, never()).rollback();
    }

    @Test
    @DisplayName("Lỗi CSDL khi persist người dùng -> rollback transaction và forward kèm thông báo lỗi")
    void testDoPost_DatabaseErrorOnPersist_RollsBackTransaction() throws Exception {
        when(request.getParameter("otp")).thenReturn("888999");
        when(session.getAttribute("registerOTP")).thenReturn("888999");

        when(session.getAttribute("registerFullName")).thenReturn("Nguyễn Văn A");
        when(session.getAttribute("registerEmail")).thenReturn("nva@gmail.com");
        when(session.getAttribute("registerPassword")).thenReturn("Haky@12345");
        when(session.getAttribute("registerSdt")).thenReturn("0912345678");
        when(session.getAttribute("registerAddress")).thenReturn("123 Phố Huế, Hà Nội");

        doThrow(new RuntimeException("Lỗi trùng khóa DB"))
            .when(mockHibernateSession).persist(any(Users.class));

        servlet.doPost(request, response);

        verify(mockTransaction).rollback();
        verify(request).setAttribute(eq("message"), contains("Lỗi lưu tài khoản"));
        verify(request).getRequestDispatcher("/verify-register-otp.jsp");
        verify(dispatcher).forward(request, response);
        verify(response, never()).sendRedirect(anyString());
    }
}
