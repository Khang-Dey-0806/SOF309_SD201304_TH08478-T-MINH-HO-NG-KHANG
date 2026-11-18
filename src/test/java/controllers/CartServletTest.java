package controllers;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.util.ArrayList;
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
import nhom3.Dao.SanphamDao;
import nhom3.Model.Giohang;
import nhom3.Model.GiohangCT;
import nhom3.Model.Sanpham;
import nhom3.Model.Users;
import nhom3.Servlet.CartServlet;

/**
 * Unit Test cho CartServlet (Y3 - Unit Test Controller)
 */
public class CartServletTest {

    public static class TestableCartServlet extends CartServlet {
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

    private TestableCartServlet servlet;
    private GiohangDao mockGiohangDao;
    private GiohangCTDao mockGiohangCTDao;
    private SanphamDao mockSanphamDao;

    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;
    private RequestDispatcher dispatcher;

    @BeforeEach
    void setUp() {
        servlet = new TestableCartServlet();
        mockGiohangDao = mock(GiohangDao.class);
        mockGiohangCTDao = mock(GiohangCTDao.class);
        mockSanphamDao = mock(SanphamDao.class);

        servlet.setGiohangDao(mockGiohangDao);
        servlet.setGiohangCTDao(mockGiohangCTDao);
        servlet.setSanphamDao(mockSanphamDao);

        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);

        when(request.getSession()).thenReturn(session);
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);
    }

    @Test
    @DisplayName("Chưa đăng nhập (user == null) -> redirect login")
    void testDoGet_NotLoggedIn_RedirectsToLogin() throws Exception {
        when(session.getAttribute("user")).thenReturn(null);

        servlet.doGet(request, response);

        verify(response).sendRedirect("login.jsp?message=Vui+long+dang+nhap+truoc");
        verify(request, never()).getRequestDispatcher(anyString());
    }

    @Test
    @DisplayName("Đã đăng nhập nhưng chưa có giỏ hàng (gh == null) -> hiển thị giỏ trống")
    void testDoGet_EmptyCart_ForwardsToCartJsp() throws Exception {
        Users user = new Users();
        user.setMaKH(101);
        when(session.getAttribute("user")).thenReturn(user);

        when(mockGiohangDao.getActiveByKhachHang(101)).thenReturn(null);

        servlet.doGet(request, response);

        verify(request).setAttribute(eq("cartItems"), isNull());
        verify(request).setAttribute(eq("tongTien"), eq(0.0));
        verify(request).setAttribute(eq("soLuongSP"), eq(0));
        verify(request).getRequestDispatcher("cart.jsp");
        verify(dispatcher).forward(request, response);
    }

    @Test
    @DisplayName("Đã đăng nhập, có sản phẩm trong giỏ -> tính đúng tổng tiền và số lượng")
    void testDoGet_CartWithItems_CalculatesTotalCorrectly() throws Exception {
        Users user = new Users();
        user.setMaKH(101);
        when(session.getAttribute("user")).thenReturn(user);

        Giohang gh = new Giohang();
        gh.setMaGH(1);
        gh.setMaKH(101);
        when(mockGiohangDao.getActiveByKhachHang(101)).thenReturn(gh);

        List<GiohangCT> items = new ArrayList<>();

        GiohangCT item1 = new GiohangCT();
        item1.setMaSP(10);
        item1.setSoLuong(2);
        item1.setTongGia(500000.0);
        items.add(item1);

        GiohangCT item2 = new GiohangCT();
        item2.setMaSP(20);
        item2.setSoLuong(3);
        item2.setTongGia(1500000.0);
        items.add(item2);

        when(mockGiohangCTDao.getByGioHang(1)).thenReturn(items);

        Sanpham sp1 = new Sanpham();
        sp1.setMaSP(10);
        sp1.setTenSP("RAM 8GB");
        when(mockSanphamDao.getById(10)).thenReturn(sp1);

        Sanpham sp2 = new Sanpham();
        sp2.setMaSP(20);
        sp2.setTenSP("SSD 512GB");
        when(mockSanphamDao.getById(20)).thenReturn(sp2);

        servlet.doGet(request, response);

        verify(request).setAttribute(eq("cartItems"), eq(items));
        verify(request).setAttribute(eq("tongTien"), eq(2000000.0));
        verify(request).setAttribute(eq("soLuongSP"), eq(5));
        verify(request).getRequestDispatcher("cart.jsp");
        verify(dispatcher).forward(request, response);
    }

    @ParameterizedTest(name = "Message hiển thị: {0}")
    @CsvSource({
        "Thêm thành công",
        "Xóa thành công",
        "Cập nhật thành công"
    })
    @DisplayName("Gắn thông báo message vào request khi có parameter")
    void testDoGet_WithMessageParam(String msg) throws Exception {
        Users user = new Users();
        user.setMaKH(101);
        when(session.getAttribute("user")).thenReturn(user);

        Giohang gh = new Giohang();
        gh.setMaGH(1);
        when(mockGiohangDao.getActiveByKhachHang(101)).thenReturn(gh);
        when(mockGiohangCTDao.getByGioHang(1)).thenReturn(new ArrayList<>());
        when(request.getParameter("message")).thenReturn(msg);

        servlet.doGet(request, response);

        verify(request).setAttribute(eq("message"), eq(msg));
        verify(dispatcher).forward(request, response);
    }

    @Test
    @DisplayName("doPost ủy quyền thực thi cho doGet")
    void testDoPost_DelegatesToDoGet() throws Exception {
        when(session.getAttribute("user")).thenReturn(null);

        servlet.doPost(request, response);

        verify(response).sendRedirect("login.jsp?message=Vui+long+dang+nhap+truoc");
    }
}
