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

import nhom3.Dao.DanhgiaDao;
import nhom3.Dao.HoadonCTDao;
import nhom3.Dao.SanphamDao;
import nhom3.Model.Sanpham;
import nhom3.Model.Users;
import nhom3.Servlet.SanphamServlet;

/**
 * Unit Test cho SanphamServlet (Y3 - Unit Test Controller)
 */
public class SanphamServletTest {

    public static class TestableSanphamServlet extends SanphamServlet {
        @Override
        public void doGet(HttpServletRequest req, HttpServletResponse resp)
                throws ServletException, IOException {
            super.doGet(req, resp);
        }
    }

    private TestableSanphamServlet servlet;
    private SanphamDao mockSanphamDao;
    private DanhgiaDao mockDanhgiaDao;
    private HoadonCTDao mockHoadonCTDao;

    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;
    private RequestDispatcher dispatcher;

    @BeforeEach
    void setUp() {
        servlet = new TestableSanphamServlet();
        mockSanphamDao = mock(SanphamDao.class);
        mockDanhgiaDao = mock(DanhgiaDao.class);
        mockHoadonCTDao = mock(HoadonCTDao.class);

        servlet.setDao(mockSanphamDao);
        servlet.setDanhgiaDao(mockDanhgiaDao);
        servlet.setHoadonCTDao(mockHoadonCTDao);

        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);

        when(request.getSession(false)).thenReturn(null);
        when(request.getRequestDispatcher("products.jsp")).thenReturn(dispatcher);
    }

    @ParameterizedTest(name = "Tìm kiếm theo từ khóa: keyword={0}")
    @CsvSource({
        "Intel Core",
        "RAM Corsair",
        "RTX 4060"
    })
    @DisplayName("Tìm kiếm sản phẩm theo từ khóa hợp lệ")
    void testDoGet_SearchByKeyword(String keyword) throws Exception {
        when(request.getParameter("keyword")).thenReturn(keyword);
        when(request.getParameter("maDM")).thenReturn(null);

        List<Sanpham> mockList = new ArrayList<>();
        Sanpham sp = new Sanpham();
        sp.setMaSP(1);
        sp.setTenSP(keyword);
        mockList.add(sp);

        when(mockSanphamDao.getByTen(keyword.trim())).thenReturn(mockList);
        when(mockDanhgiaDao.getBySanPham(1)).thenReturn(Collections.emptyList());

        servlet.doGet(request, response);

        verify(mockSanphamDao).getByTen(keyword.trim());
        verify(request).setAttribute(eq("products"), eq(mockList));
        verify(request).getRequestDispatcher("products.jsp");
        verify(dispatcher).forward(request, response);
    }

    @Test
    @DisplayName("Lọc sản phẩm theo danh mục (maDM)")
    void testDoGet_FilterByCategory() throws Exception {
        when(request.getParameter("keyword")).thenReturn(null);
        when(request.getParameter("maDM")).thenReturn("2");

        List<Sanpham> mockList = new ArrayList<>();
        when(mockSanphamDao.getByDanhMuc(2)).thenReturn(mockList);

        servlet.doGet(request, response);

        verify(mockSanphamDao).getByDanhMuc(2);
        verify(request).setAttribute(eq("products"), eq(mockList));
        verify(dispatcher).forward(request, response);
    }

    @Test
    @DisplayName("Mặc định (không keyword, không maDM) -> hiển thị toàn bộ sản phẩm active")
    void testDoGet_Default_AllActiveProducts() throws Exception {
        when(request.getParameter("keyword")).thenReturn(null);
        when(request.getParameter("maDM")).thenReturn(null);

        List<Sanpham> mockList = new ArrayList<>();
        when(mockSanphamDao.getByTrangThai(true)).thenReturn(mockList);

        servlet.doGet(request, response);

        verify(mockSanphamDao).getByTrangThai(true);
        verify(request).setAttribute(eq("products"), eq(mockList));
        verify(dispatcher).forward(request, response);
    }

    @Test
    @DisplayName("Khách hàng đã đăng nhập -> lấy thêm danh sách sản phẩm đã mua để mở khóa đánh giá")
    void testDoGet_LoggedInUser_PopulatesPurchasedSet() throws Exception {
        when(request.getSession(false)).thenReturn(session);

        Users user = new Users();
        user.setMaKH(10);
        when(session.getAttribute("user")).thenReturn(user);

        when(request.getParameter("keyword")).thenReturn(null);
        when(request.getParameter("maDM")).thenReturn(null);

        List<Sanpham> mockList = new ArrayList<>();
        Sanpham sp = new Sanpham();
        sp.setMaSP(100);
        mockList.add(sp);
        when(mockSanphamDao.getByTrangThai(true)).thenReturn(mockList);

        when(mockHoadonCTDao.getPurchasedSanPhamIds(10)).thenReturn(Collections.singleton(100));

        servlet.doGet(request, response);

        verify(mockHoadonCTDao).getPurchasedSanPhamIds(10);
        verify(request).setAttribute(eq("purchasedSet"), eq(Collections.singleton(100)));
        verify(dispatcher).forward(request, response);
    }
}
