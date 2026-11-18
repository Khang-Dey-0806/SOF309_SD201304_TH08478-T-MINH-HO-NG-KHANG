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

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import nhom3.Dao.KhuyenmaiDao;
import nhom3.Model.Khuyenmai;
import nhom3.Servlet.KhuyenmaiServlet;

/**
 * Unit Test cho KhuyenmaiServlet (Y3 - Unit Test Controller)
 */
public class KhuyenmaiServletTest {

    public static class TestableKhuyenmaiServlet extends KhuyenmaiServlet {
        @Override
        public void doGet(HttpServletRequest req, HttpServletResponse resp)
                throws ServletException, IOException {
            super.doGet(req, resp);
        }
    }

    private TestableKhuyenmaiServlet servlet;
    private KhuyenmaiDao mockDao;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private RequestDispatcher dispatcher;

    @BeforeEach
    void setUp() {
        servlet = new TestableKhuyenmaiServlet();
        mockDao = mock(KhuyenmaiDao.class);
        servlet.setDao(mockDao);

        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        dispatcher = mock(RequestDispatcher.class);

        when(request.getRequestDispatcher("khuyenmai.jsp")).thenReturn(dispatcher);
    }

    @Test
    @DisplayName("Lấy danh sách khuyến mãi thành công và forward tới khuyenmai.jsp")
    void testDoGet_Success_WithItems() throws Exception {
        List<Khuyenmai> list = new ArrayList<>();
        Khuyenmai km1 = new Khuyenmai();
        km1.setMaKM(1);
        km1.setLoaiKM("GIAM10");
        list.add(km1);

        when(mockDao.getAll()).thenReturn(list);

        servlet.doGet(request, response);

        verify(request).setAttribute(eq("kmList"), eq(list));
        verify(request).getRequestDispatcher("khuyenmai.jsp");
        verify(dispatcher).forward(request, response);
    }

    @Test
    @DisplayName("Danh sách khuyến mãi rỗng -> vẫn forward khuyenmai.jsp với list rỗng")
    void testDoGet_EmptyList() throws Exception {
        List<Khuyenmai> emptyList = new ArrayList<>();
        when(mockDao.getAll()).thenReturn(emptyList);

        servlet.doGet(request, response);

        verify(request).setAttribute(eq("kmList"), eq(emptyList));
        verify(dispatcher).forward(request, response);
    }

    @Test
    @DisplayName("DAO ném ngoại lệ -> ném RuntimeException ra ngoài")
    void testDoGet_DaoThrowsException() {
        when(mockDao.getAll()).thenThrow(new RuntimeException("Database error"));

        assertThrows(RuntimeException.class, () -> servlet.doGet(request, response));
    }
}
