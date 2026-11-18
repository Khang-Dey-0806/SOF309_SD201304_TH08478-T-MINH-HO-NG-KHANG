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
import nhom3.Servlet.ForgotPasswordServlet;
import nhom3.Utils.MailUtil;

/**
 * Unit Test cho ForgotPasswordServlet (Y3 - Unit Test Controller)
 */
public class ForgotPasswordServletTest {

    public static class TestableForgotPasswordServlet extends ForgotPasswordServlet {
        @Override
        public void doPost(HttpServletRequest req, HttpServletResponse resp)
                throws ServletException, IOException {
            super.doPost(req, resp);
        }
    }

    private TestableForgotPasswordServlet servlet;
    private UsersDao mockUsersDao;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;
    private RequestDispatcher dispatcher;

    @BeforeEach
    void setUp() {
        servlet = new TestableForgotPasswordServlet();
        mockUsersDao = mock(UsersDao.class);
        servlet.setUsersDao(mockUsersDao);

        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);

        when(request.getSession()).thenReturn(session);
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);
    }

    @ParameterizedTest(name = "Email không tồn tại: {0}")
    @CsvSource({
        "notfound@gmail.com",
        "unknown@hakytech.vn",
        "user999@yahoo.com"
    })
    @DisplayName("Email không tồn tại trong hệ thống -> báo lỗi và forward forgot-password.jsp")
    void testDoPost_EmailNotFound(String email) throws Exception {
        when(request.getParameter("email")).thenReturn(email);
        when(mockUsersDao.getByEmail(email)).thenReturn(null);

        servlet.doPost(request, response);

        verify(request).setAttribute(eq("error"), eq("Email không tồn tại"));
        verify(request).getRequestDispatcher("forgot-password.jsp");
        verify(dispatcher).forward(request, response);
        verify(response, never()).sendRedirect(anyString());
    }

    @Test
    @DisplayName("Email tồn tại hợp lệ -> sinh OTP, lưu session và redirect verify-otp.jsp")
    void testDoPost_ValidEmail_Success() throws Exception {
        String email = "existing@gmail.com";
        when(request.getParameter("email")).thenReturn(email);

        Users user = new Users();
        user.setEmail(email);
        when(mockUsersDao.getByEmail(email)).thenReturn(user);

        try (MockedStatic<MailUtil> mockedMail = mockStatic(MailUtil.class)) {
            mockedMail.when(() -> MailUtil.sendOTP(eq(email), anyString())).thenAnswer(inv -> null);

            servlet.doPost(request, response);

            verify(session).setAttribute(eq("email"), eq(email));
            verify(session).setAttribute(eq("otp"), anyString());
            verify(response).sendRedirect("verify-otp.jsp");
        }
    }

    @Test
    @DisplayName("Ngoại lệ khi gửi mail: ném ServletException")
    void testDoPost_MailException_ThrowsServletException() throws Exception {
        String email = "existing@gmail.com";
        when(request.getParameter("email")).thenReturn(email);

        Users user = new Users();
        user.setEmail(email);
        when(mockUsersDao.getByEmail(email)).thenReturn(user);

        try (MockedStatic<MailUtil> mockedMail = mockStatic(MailUtil.class)) {
            mockedMail.when(() -> MailUtil.sendOTP(eq(email), anyString()))
                      .thenThrow(new RuntimeException("Lỗi kết nối SMTP Gmail"));

            assertThrows(ServletException.class, () -> servlet.doPost(request, response));
        }
    }
}
