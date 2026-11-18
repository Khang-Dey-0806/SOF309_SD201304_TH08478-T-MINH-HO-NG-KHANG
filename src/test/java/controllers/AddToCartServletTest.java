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
import nhom3.Servlet.AddToCartServlet;

/**
 * Unit Test cho AddToCartServlet (Y3 - Unit Test Controller)
 */
public class AddToCartServletTest {

    public static class TestableAddToCartServlet extends AddToCartServlet {
        @Override
        public void doPost(HttpServletRequest req, HttpServletResponse resp)
                throws ServletException, IOException {
            super.doPost(req, resp);
        }

        @Override
        public void doGet(HttpServletRequest req, HttpServletResponse resp)
                throws ServletException, IOException {
            super.doGet(req, resp);
        }
    }

    private TestableAddToCartServlet servlet;
    private SanphamDao mockSanphamDao;
    private GiohangDao mockGiohangDao;
    private GiohangCTDao mockGiohangCTDao;

    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;

    @BeforeEach
    void setUp() {
        servlet = new TestableAddToCartServlet();
        mockSanphamDao = mock(SanphamDao.class);
        mockGiohangDao = mock(GiohangDao.class);
        mockGiohangCTDao = mock(GiohangCTDao.class);

        servlet.setSanphamDao(mockSanphamDao);
        servlet.setGiohangDao(mockGiohangDao);
        servlet.setGiohangCTDao(mockGiohangCTDao);

        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);

        when(request.getSession()).thenReturn(session);
    }

    @Test
    @DisplayName("Chưa đăng nhập -> redirect trang login")
    void testDoPost_NotLoggedIn_RedirectsToLogin() throws Exception {
        when(session.getAttribute("user")).thenReturn(null);

        servlet.doPost(request, response);

        verify(response).sendRedirect("login.jsp?message=Vui+long+dang+nhap+truoc");
    }

    @ParameterizedTest(name = "Tham số sai định dạng: maSP={0}, soLuong={1}")
    @CsvSource({
        "abc, 2",
        "1, xyz",
        "'', 5",
        "1, ''"
    })
    @DisplayName("Tham số không phải số nguyên -> redirect báo lỗi")
    void testDoPost_InvalidNumberFormat(String maSP, String soLuong) throws Exception {
        Users user = new Users();
        user.setMaKH(1);
        when(session.getAttribute("user")).thenReturn(user);

        when(request.getParameter("maSP")).thenReturn(maSP);
        when(request.getParameter("soLuong")).thenReturn(soLuong);

        servlet.doPost(request, response);

        verify(response).sendRedirect("index.jsp?error=Tham+so+khong+hop+le");
    }

    @Test
    @DisplayName("Sản phẩm không tồn tại hoặc đã ngừng bán -> redirect báo lỗi")
    void testDoPost_ProductNotFoundOrInactive() throws Exception {
        Users user = new Users();
        user.setMaKH(1);
        when(session.getAttribute("user")).thenReturn(user);

        when(request.getParameter("maSP")).thenReturn("99");
        when(request.getParameter("soLuong")).thenReturn("1");

        when(mockSanphamDao.getById(99)).thenReturn(null);

        servlet.doPost(request, response);

        verify(response).sendRedirect("index.jsp?error=San+pham+khong+ton+tai");
    }

    @Test
    @DisplayName("Số lượng yêu cầu vượt quá tồn kho -> redirect báo lỗi tồn kho")
    void testDoPost_InsufficientStock() throws Exception {
        Users user = new Users();
        user.setMaKH(1);
        when(session.getAttribute("user")).thenReturn(user);

        when(request.getParameter("maSP")).thenReturn("5");
        when(request.getParameter("soLuong")).thenReturn("10");

        Sanpham sp = new Sanpham();
        sp.setMaSP(5);
        sp.setTrangThai(true);
        sp.setSoLuong(3); // chỉ còn 3
        when(mockSanphamDao.getById(5)).thenReturn(sp);

        servlet.doPost(request, response);

        verify(response).sendRedirect("product-detail?id=5&error=Khong+du+hang+trong+kho");
    }

    @Test
    @DisplayName("Biên số lượng <= 0: tự động điều chỉnh thành 1 và thêm mới vào giỏ hàng")
    void testDoPost_BoundaryQuantity_AutoAdjustsToOneAndAddsNewItem() throws Exception {
        Users user = new Users();
        user.setMaKH(1);
        when(session.getAttribute("user")).thenReturn(user);

        when(request.getParameter("maSP")).thenReturn("10");
        when(request.getParameter("soLuong")).thenReturn("0"); // biên số lượng <= 0

        Sanpham sp = new Sanpham();
        sp.setMaSP(10);
        sp.setTrangThai(true);
        sp.setSoLuong(5);
        sp.setGiaThanh(200000.0);
        when(mockSanphamDao.getById(10)).thenReturn(sp);

        Giohang gh = new Giohang();
        gh.setMaGH(1);
        gh.setMaKH(1);
        when(mockGiohangDao.getActiveByKhachHang(1)).thenReturn(gh);

        when(mockGiohangCTDao.getByGioHangVaSanPham(1, 10)).thenReturn(null); // chưa có trong giỏ
        when(mockGiohangCTDao.insert(any(GiohangCT.class))).thenReturn(true);

        servlet.doPost(request, response);

        verify(mockGiohangCTDao).insert(argThat(item ->
            item.getMaSP() == 10 && item.getSoLuong() == 1 && item.getTongGia() == 200000.0
        ));
        verify(response).sendRedirect("CartServlet?message=Them+vao+gio+hang+thanh+cong");
    }

    @Test
    @DisplayName("Sản phẩm đã có trong giỏ: cộng dồn số lượng thành công")
    void testDoPost_ItemAlreadyInCart_UpdatesQuantity() throws Exception {
        Users user = new Users();
        user.setMaKH(1);
        when(session.getAttribute("user")).thenReturn(user);

        when(request.getParameter("maSP")).thenReturn("10");
        when(request.getParameter("soLuong")).thenReturn("2");

        Sanpham sp = new Sanpham();
        sp.setMaSP(10);
        sp.setTrangThai(true);
        sp.setSoLuong(10);
        sp.setGiaThanh(100000.0);
        when(mockSanphamDao.getById(10)).thenReturn(sp);

        Giohang gh = new Giohang();
        gh.setMaGH(1);
        when(mockGiohangDao.getActiveByKhachHang(1)).thenReturn(gh);

        GiohangCT itemCu = new GiohangCT();
        itemCu.setMaGHCT(50);
        itemCu.setSoLuong(3); // đã có 3
        when(mockGiohangCTDao.getByGioHangVaSanPham(1, 10)).thenReturn(itemCu);

        servlet.doPost(request, response);

        // 3 + 2 = 5, tổng giá mới = 100000 * 5 = 500000.0
        verify(mockGiohangCTDao).updateSoLuong(eq(50), eq(5), eq(500000.0));
        verify(response).sendRedirect("CartServlet?message=Them+vao+gio+hang+thanh+cong");
    }

    @Test
    @DisplayName("Sản phẩm đã có trong giỏ nhưng cộng dồn vượt tồn kho -> báo lỗi")
    void testDoPost_ItemAlreadyInCart_ExceedsStockOnAccumulation() throws Exception {
        Users user = new Users();
        user.setMaKH(1);
        when(session.getAttribute("user")).thenReturn(user);

        when(request.getParameter("maSP")).thenReturn("10");
        when(request.getParameter("soLuong")).thenReturn("5");

        Sanpham sp = new Sanpham();
        sp.setMaSP(10);
        sp.setTrangThai(true);
        sp.setSoLuong(6); // tồn kho chỉ có 6
        when(mockSanphamDao.getById(10)).thenReturn(sp);

        Giohang gh = new Giohang();
        gh.setMaGH(1);
        when(mockGiohangDao.getActiveByKhachHang(1)).thenReturn(gh);

        GiohangCT itemCu = new GiohangCT();
        itemCu.setMaGHCT(50);
        itemCu.setSoLuong(3); // đã có 3 + 5 = 8 > tồn kho 6
        when(mockGiohangCTDao.getByGioHangVaSanPham(1, 10)).thenReturn(itemCu);

        servlet.doPost(request, response);

        verify(response).sendRedirect("product-detail?id=10&error=Vuot+qua+so+luong+ton+kho");
        verify(mockGiohangCTDao, never()).updateSoLuong(anyInt(), anyInt(), anyDouble());
    }
}
