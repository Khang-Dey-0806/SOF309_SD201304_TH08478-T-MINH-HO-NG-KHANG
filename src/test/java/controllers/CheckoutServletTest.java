package controllers;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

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

import nhom3.Dao.GiohangCTDao;
import nhom3.Dao.GiohangDao;
import nhom3.Dao.HoadonCTDao;
import nhom3.Dao.HoadonDao;
import nhom3.Dao.KhuyenmaiDao;
import nhom3.Dao.SanphamDao;
import nhom3.Dao.ThanhtoanDao;
import nhom3.Model.Giohang;
import nhom3.Model.GiohangCT;
import nhom3.Model.Users;
import nhom3.Servlet.CheckoutServlet;

/**
 * Unit Test cho CheckoutServlet (Y3 - Unit Test Controller)
 */
public class CheckoutServletTest {

    public static class TestableCheckoutServlet extends CheckoutServlet {
        @Override
        public void doGet(HttpServletRequest req, HttpServletResponse resp)
                throws ServletException, IOException {
            super.doGet(req, resp);
        }

        @Override
        public void doPost(HttpServletRequest req, HttpServletResponse resp)
                throws ServletException, IOException {
            super.doPost(req, resp);
        }
    }

    private TestableCheckoutServlet servlet;
    private GiohangDao mockGiohangDao;
    private GiohangCTDao mockGiohangCTDao;
    private SanphamDao mockSanphamDao;
    private KhuyenmaiDao mockKhuyenmaiDao;
    private HoadonDao mockHoadonDao;
    private HoadonCTDao mockHoadonCTDao;
    private ThanhtoanDao mockThanhtoanDao;

    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;
    private RequestDispatcher dispatcher;

    @BeforeEach
    void setUp() {
        servlet = new TestableCheckoutServlet();
        mockGiohangDao = mock(GiohangDao.class);
        mockGiohangCTDao = mock(GiohangCTDao.class);
        mockSanphamDao = mock(SanphamDao.class);
        mockKhuyenmaiDao = mock(KhuyenmaiDao.class);
        mockHoadonDao = mock(HoadonDao.class);
        mockHoadonCTDao = mock(HoadonCTDao.class);
        mockThanhtoanDao = mock(ThanhtoanDao.class);

        servlet.setGiohangDao(mockGiohangDao);
        servlet.setGiohangCTDao(mockGiohangCTDao);
        servlet.setSanphamDao(mockSanphamDao);
        servlet.setKhuyenmaiDao(mockKhuyenmaiDao);
        servlet.setHoadonDao(mockHoadonDao);
        servlet.setHoadonCTDao(mockHoadonCTDao);
        servlet.setThanhtoanDao(mockThanhtoanDao);

        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);

        when(request.getSession()).thenReturn(session);
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);
    }

    @Test
    @DisplayName("doGet: Chưa đăng nhập (user == null) -> redirect login.jsp")
    void testDoGet_NotLoggedIn_RedirectsToLogin() throws Exception {
        when(session.getAttribute("user")).thenReturn(null);

        servlet.doGet(request, response);

        verify(response).sendRedirect("login.jsp");
        verify(request, never()).getRequestDispatcher(anyString());
    }

    @Test
    @DisplayName("doGet: Đã đăng nhập nhưng giỏ hàng chưa có -> redirect CartServlet")
    void testDoGet_CartNull_RedirectsToCart() throws Exception {
        Users user = new Users();
        user.setMaKH(1);
        when(session.getAttribute("user")).thenReturn(user);

        when(mockGiohangDao.getActiveByKhachHang(1)).thenReturn(null);

        servlet.doGet(request, response);

        verify(response).sendRedirect("CartServlet");
    }

    @Test
    @DisplayName("doGet: Giỏ hàng rỗng (items.isEmpty()) -> redirect CartServlet")
    void testDoGet_EmptyCartItems_RedirectsToCart() throws Exception {
        Users user = new Users();
        user.setMaKH(1);
        when(session.getAttribute("user")).thenReturn(user);

        Giohang gh = new Giohang();
        gh.setMaGH(10);
        when(mockGiohangDao.getActiveByKhachHang(1)).thenReturn(gh);
        when(mockGiohangCTDao.getByGioHang(10)).thenReturn(Collections.emptyList());

        servlet.doGet(request, response);

        verify(response).sendRedirect("CartServlet");
    }

    @Test
    @DisplayName("doGet: Giỏ hàng có sản phẩm -> forward checkout.jsp với đầy đủ thuộc tính tính toán")
    void testDoGet_ValidCart_ForwardsToCheckoutJsp() throws Exception {
        Users user = new Users();
        user.setMaKH(1);
        when(session.getAttribute("user")).thenReturn(user);

        Giohang gh = new Giohang();
        gh.setMaGH(10);
        when(mockGiohangDao.getActiveByKhachHang(1)).thenReturn(gh);

        List<GiohangCT> items = new ArrayList<>();
        GiohangCT item = new GiohangCT();
        item.setMaSP(5);
        item.setSoLuong(2);
        item.setTongGia(1000000.0);
        items.add(item);

        when(mockGiohangCTDao.getByGioHang(10)).thenReturn(items);
        when(mockKhuyenmaiDao.getAllActive()).thenReturn(Collections.emptyList());

        servlet.doGet(request, response);

        verify(request).setAttribute(eq("cartItems"), eq(items));
        verify(request).setAttribute(eq("tongTienGoc"), eq(1000000.0));
        verify(request).setAttribute(eq("tongTien"), eq(1000000.0));
        verify(request).getRequestDispatcher("checkout.jsp");
        verify(dispatcher).forward(request, response);
    }

    @Test
    @DisplayName("doPost: Chưa đăng nhập -> redirect login.jsp")
    void testDoPost_NotLoggedIn_RedirectsToLogin() throws Exception {
        when(session.getAttribute("user")).thenReturn(null);

        servlet.doPost(request, response);

        verify(response).sendRedirect("login.jsp");
    }

    @ParameterizedTest(name = "Phương thức thanh toán không hợp lệ: phuongThuc={0}")
    @CsvSource({
        "''",
        "'   '"
    })
    @DisplayName("doPost (confirmOrder): Thiếu phương thức thanh toán -> báo lỗi")
    void testDoPost_ConfirmOrder_MissingPaymentMethod(String pt) throws Exception {
        Users user = new Users();
        user.setMaKH(1);
        when(session.getAttribute("user")).thenReturn(user);

        when(request.getParameter("action")).thenReturn("confirmOrder");
        when(request.getParameter("phuongThuc")).thenReturn(pt);

        when(mockGiohangDao.getActiveByKhachHang(1)).thenReturn(null);

        servlet.doPost(request, response);

        verify(request).setAttribute(eq("error"), eq("Vui lòng chọn phương thức thanh toán."));
    }
}
