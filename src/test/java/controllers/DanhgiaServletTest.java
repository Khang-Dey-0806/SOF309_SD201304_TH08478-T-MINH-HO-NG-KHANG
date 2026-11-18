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

import nhom3.Dao.DanhgiaDao;
import nhom3.Dao.HoadonCTDao;
import nhom3.Model.Danhgia;
import nhom3.Model.Users;
import nhom3.Servlet.DanhgiaServlet;

/**
 * Unit Test cho DanhgiaServlet (Y3 - Unit Test Controller)
 */
public class DanhgiaServletTest {

    public static class TestableDanhgiaServlet extends DanhgiaServlet {
        @Override
        public void doPost(HttpServletRequest req, HttpServletResponse resp)
                throws ServletException, IOException {
            super.doPost(req, resp);
        }
    }

    private TestableDanhgiaServlet servlet;
    private DanhgiaDao mockDanhgiaDao;
    private HoadonCTDao mockHoadonCTDao;

    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;

    @BeforeEach
    void setUp() {
        servlet = new TestableDanhgiaServlet();
        mockDanhgiaDao = mock(DanhgiaDao.class);
        mockHoadonCTDao = mock(HoadonCTDao.class);

        servlet.setDanhgiaDao(mockDanhgiaDao);
        servlet.setHoadonCTDao(mockHoadonCTDao);

        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);

        when(request.getContextPath()).thenReturn("/app");
        when(request.getSession(false)).thenReturn(session);
    }

    @Test
    @DisplayName("Chưa đăng nhập -> redirect login.jsp")
    void testDoPost_NotLoggedIn_RedirectsToLogin() throws Exception {
        when(session.getAttribute("user")).thenReturn(null);

        servlet.doPost(request, response);

        verify(response).sendRedirect("/app/login.jsp");
    }

    @ParameterizedTest(name = "Mã sản phẩm không hợp lệ: maSP={0}")
    @CsvSource({
        "0",
        "-5",
        "abc",
        "''"
    })
    @DisplayName("Mã sản phẩm <= 0 hoặc sai định dạng -> redirect products.jsp")
    void testDoPost_InvalidProductId(String maSP) throws Exception {
        Users user = new Users();
        user.setMaKH(1);
        when(session.getAttribute("user")).thenReturn(user);

        when(request.getParameter("maSP")).thenReturn(maSP);

        servlet.doPost(request, response);

        verify(response).sendRedirect("/app/products.jsp");
    }

    @Test
    @DisplayName("Khách hàng chưa mua hoặc chưa nhận hàng -> bị từ chối đánh giá")
    void testDoPost_UserHasNotPurchasedOrReceived() throws Exception {
        Users user = new Users();
        user.setMaKH(1);
        when(session.getAttribute("user")).thenReturn(user);

        when(request.getParameter("maSP")).thenReturn("10");
        when(request.getParameter("redirectTo")).thenReturn(null);

        when(mockHoadonCTDao.daMuaVaDaNhan(1, 10)).thenReturn(false);

        servlet.doPost(request, response);

        verify(response).sendRedirect(contains("error=B%E1%BA%A1n+c%E1%BA%A7n+mua+s%E1%BA%A3n+ph%E1%BA%A9m"));
        verify(mockDanhgiaDao, never()).insert(any());
        verify(mockDanhgiaDao, never()).update(any());
    }

    @ParameterizedTest(name = "Biên số sao không hợp lệ: {0}")
    @CsvSource({
        "0",
        "6",
        "-1",
        "10"
    })
    @DisplayName("Số sao nằm ngoài khoảng 1-5 -> báo lỗi biên")
    void testDoPost_InvalidRatingBoundary(String soSao) throws Exception {
        Users user = new Users();
        user.setMaKH(1);
        when(session.getAttribute("user")).thenReturn(user);

        when(request.getParameter("maSP")).thenReturn("10");
        when(mockHoadonCTDao.daMuaVaDaNhan(1, 10)).thenReturn(true);
        when(request.getParameter("soSao")).thenReturn(soSao);
        when(request.getParameter("noiDungDanhGia")).thenReturn("Hàng dùng tốt");

        servlet.doPost(request, response);

        verify(response).sendRedirect(contains("error=Vui+l%C3%B2ng+ch%E1%BB%8Dn+s%E1%BB%91+sao"));
        verify(mockDanhgiaDao, never()).insert(any());
    }

    @Test
    @DisplayName("Nội dung đánh giá rỗng -> báo lỗi")
    void testDoPost_EmptyReviewContent() throws Exception {
        Users user = new Users();
        user.setMaKH(1);
        when(session.getAttribute("user")).thenReturn(user);

        when(request.getParameter("maSP")).thenReturn("10");
        when(mockHoadonCTDao.daMuaVaDaNhan(1, 10)).thenReturn(true);
        when(request.getParameter("soSao")).thenReturn("5");
        when(request.getParameter("noiDungDanhGia")).thenReturn("   ");

        servlet.doPost(request, response);

        verify(response).sendRedirect(contains("error=Vui+l%C3%B2ng+nh%E1%BA%ADp+n%E1%BB%99i+dung"));
    }

    @Test
    @DisplayName("Đánh giá lần đầu thành công -> gọi insert DAO")
    void testDoPost_FirstTimeReview_CallsInsert() throws Exception {
        Users user = new Users();
        user.setMaKH(1);
        when(session.getAttribute("user")).thenReturn(user);

        when(request.getParameter("maSP")).thenReturn("10");
        when(mockHoadonCTDao.daMuaVaDaNhan(1, 10)).thenReturn(true);
        when(request.getParameter("soSao")).thenReturn("5");
        when(request.getParameter("noiDungDanhGia")).thenReturn("Sản phẩm rất đẹp và chất lượng");
        when(request.getParameter("anh")).thenReturn("anh1.jpg");

        when(mockDanhgiaDao.getByKhachHangVaSanPham(1, 10)).thenReturn(null); // chưa có đánh giá
        when(mockDanhgiaDao.insert(any(Danhgia.class))).thenReturn(true);

        servlet.doPost(request, response);

        verify(mockDanhgiaDao).insert(argThat(dg ->
            dg.getMaKH() == 1 && dg.getMaSP() == 10 && dg.getSoSao() == 5
        ));
        verify(response).sendRedirect(contains("message="));
    }

    @Test
    @DisplayName("Cập nhật lại đánh giá cũ thành công -> gọi update DAO")
    void testDoPost_UpdateExistingReview_CallsUpdate() throws Exception {
        Users user = new Users();
        user.setMaKH(1);
        when(session.getAttribute("user")).thenReturn(user);

        when(request.getParameter("maSP")).thenReturn("10");
        when(mockHoadonCTDao.daMuaVaDaNhan(1, 10)).thenReturn(true);
        when(request.getParameter("soSao")).thenReturn("4");
        when(request.getParameter("noiDungDanhGia")).thenReturn("Dùng 1 tháng thấy ổn");
        when(request.getParameter("anh")).thenReturn(null);

        Danhgia oldReview = new Danhgia();
        oldReview.setMaDG(99);
        oldReview.setSoSao(5);
        when(mockDanhgiaDao.getByKhachHangVaSanPham(1, 10)).thenReturn(oldReview);
        when(mockDanhgiaDao.update(any(Danhgia.class))).thenReturn(true);

        servlet.doPost(request, response);

        verify(mockDanhgiaDao).update(argThat(dg ->
            dg.getMaDG() == 99 && dg.getSoSao() == 4 && dg.getNoiDungDanhGia().equals("Dùng 1 tháng thấy ổn")
        ));
        verify(response).sendRedirect(contains("message="));
    }
}
