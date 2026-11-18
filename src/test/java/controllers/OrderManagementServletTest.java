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

import nhom3.Dao.HoadonCTDao;
import nhom3.Dao.HoadonDao;
import nhom3.Dao.SanphamDao;
import nhom3.Dao.ThanhtoanDao;
import nhom3.Dao.UsersDao;
import nhom3.Model.Employee;
import nhom3.Model.Hoadon;
import nhom3.Model.HoadonCT;
import nhom3.Model.Users;
import nhom3.Servlet.OrderManagementServlet;

/**
 * Unit Test cho OrderManagementServlet (Y3 - Unit Test Controller)
 */
public class OrderManagementServletTest {

    public static class TestableOrderManagementServlet extends OrderManagementServlet {
        @Override
        public void doGet(HttpServletRequest req, HttpServletResponse resp)
                throws ServletException, IOException {
            super.doGet(req, resp);
        }
    }

    private TestableOrderManagementServlet servlet;
    private HoadonDao mockHoadonDao;
    private HoadonCTDao mockHdctDao;
    private UsersDao mockUsersDao;
    private ThanhtoanDao mockThanhtoanDao;
    private SanphamDao mockSanphamDao;

    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;
    private RequestDispatcher dispatcher;

    @BeforeEach
    void setUp() {
        servlet = new TestableOrderManagementServlet();
        mockHoadonDao = mock(HoadonDao.class);
        mockHdctDao = mock(HoadonCTDao.class);
        mockUsersDao = mock(UsersDao.class);
        mockThanhtoanDao = mock(ThanhtoanDao.class);
        mockSanphamDao = mock(SanphamDao.class);

        servlet.setHoadonDao(mockHoadonDao);
        servlet.setHdctDao(mockHdctDao);
        servlet.setUsersDao(mockUsersDao);
        servlet.setThanhtoanDao(mockThanhtoanDao);
        servlet.setSanphamDao(mockSanphamDao);

        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);

        when(request.getContextPath()).thenReturn("/app");
        when(request.getSession(false)).thenReturn(session);
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);
    }

    @Test
    @DisplayName("Chưa đăng nhập (hoặc session không có employee) -> redirect employee-login.jsp")
    void testDoGet_NotLoggedIn_RedirectsToLogin() throws Exception {
        when(session.getAttribute("employee")).thenReturn(null);

        servlet.doGet(request, response);

        verify(response).sendRedirect("/app/employee-login.jsp");
        verify(request, never()).getRequestDispatcher(anyString());
    }

    @Test
    @DisplayName("Hiển thị danh sách hóa đơn (action = null hoặc mặc định)")
    void testDoGet_ShowList_Success() throws Exception {
        Employee emp = new Employee();
        emp.setMaNV(1);
        when(session.getAttribute("employee")).thenReturn(emp);

        when(request.getParameter("action")).thenReturn(null);
        when(request.getParameter("trangThai")).thenReturn(null);

        List<Hoadon> list = new ArrayList<>();
        when(mockHoadonDao.getAll()).thenReturn(list);

        servlet.doGet(request, response);

        verify(request).setAttribute(eq("orderList"), eq(list));
        verify(request).getRequestDispatcher("/employee/order-management.jsp");
        verify(dispatcher).forward(request, response);
    }

    @Test
    @DisplayName("Xem chi tiết hóa đơn (action = detail)")
    void testDoGet_ShowDetail_Success() throws Exception {
        Employee emp = new Employee();
        emp.setMaNV(1);
        when(session.getAttribute("employee")).thenReturn(emp);

        when(request.getParameter("action")).thenReturn("detail");
        when(request.getParameter("maHD")).thenReturn("100");

        Hoadon hd = new Hoadon();
        hd.setMaHD(100);
        hd.setMaKH(10);
        hd.setMaThanhToan(0);
        when(mockHoadonDao.getById(100)).thenReturn(hd);

        List<HoadonCT> items = new ArrayList<>();
        when(mockHdctDao.getByHoaDon(100)).thenReturn(items);

        Users customer = new Users();
        customer.setMaKH(10);
        when(mockUsersDao.getById(10)).thenReturn(customer);

        servlet.doGet(request, response);

        verify(request).setAttribute(eq("hoadon"), eq(hd));
        verify(request).setAttribute(eq("items"), eq(items));
        verify(request).setAttribute(eq("customer"), eq(customer));
        verify(request).getRequestDispatcher("/employee/order-detail.jsp");
        verify(dispatcher).forward(request, response);
    }

    @ParameterizedTest(name = "Cập nhật vòng đời đơn: action={0}, status hiện tại={1}, status mới={2}")
    @CsvSource({
        "process, CHO_XAC_NHAN, DANG_XU_LY",
        "ship, DANG_XU_LY, DANG_GIAO",
        "done, DANG_GIAO, DA_GIAO"
    })
    @DisplayName("Chuyển trạng thái đơn hàng tuần tự theo vòng đời")
    void testDoGet_UpdateStatus_Lifecycle(String action, String currentStatus, String newStatus) throws Exception {
        Employee emp = new Employee();
        emp.setMaNV(1);
        when(session.getAttribute("employee")).thenReturn(emp);

        when(request.getParameter("action")).thenReturn(action);
        when(request.getParameter("maHD")).thenReturn("100");

        Hoadon hd = new Hoadon();
        hd.setMaHD(100);
        hd.setTrangThai(currentStatus);
        when(mockHoadonDao.getById(100)).thenReturn(hd);

        servlet.doGet(request, response);

        verify(mockHoadonDao).updateTrangThai(100, newStatus);
        verify(response).sendRedirect(contains("action=detail&maHD=100"));
    }

    @Test
    @DisplayName("Hủy đơn hàng (action = cancel): cập nhật DA_HUY và hoàn lại tồn kho")
    void testDoGet_CancelOrder_RestoresInventory() throws Exception {
        Employee emp = new Employee();
        emp.setMaNV(1);
        when(session.getAttribute("employee")).thenReturn(emp);

        when(request.getParameter("action")).thenReturn("cancel");
        when(request.getParameter("maHD")).thenReturn("100");

        Hoadon hd = new Hoadon();
        hd.setMaHD(100);
        hd.setTrangThai("CHO_XAC_NHAN");
        when(mockHoadonDao.getById(100)).thenReturn(hd);

        List<HoadonCT> items = new ArrayList<>();
        HoadonCT item1 = new HoadonCT();
        item1.setMaSP(5);
        item1.setSoLuong(2);
        items.add(item1);

        HoadonCT item2 = new HoadonCT();
        item2.setMaSP(8);
        item2.setSoLuong(3);
        items.add(item2);

        when(mockHdctDao.getByHoaDon(100)).thenReturn(items);

        servlet.doGet(request, response);

        verify(mockHoadonDao).updateTrangThai(100, "DA_HUY");
        verify(mockSanphamDao).congTonKho(5, 2);
        verify(mockSanphamDao).congTonKho(8, 3);
        verify(response).sendRedirect(contains("action=detail&maHD=100"));
    }
}
