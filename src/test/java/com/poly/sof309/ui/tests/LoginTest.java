package com.poly.sof309.ui.tests;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.poly.sof309.ui.pages.LoginPage;
import com.poly.sof309.ui.pages.RegisterPage;

/**
 * LoginTest - Kịch bản kiểm thử tự động giao diện Đăng nhập
 * Tuân thủ chuẩn Page Object Model (POM) và tiêu chuẩn Tuần 3:
 * 1. Tách biệt Locator (nằm trong LoginPage) và Kịch bản Test (nằm ở LoginTest).
 * 2. Sử dụng WebDriverWait xử lý bất đồng bộ, tuyệt đối không dùng Thread.sleep().
 * 3. Chạy tự động, mở Chrome mượt mà trên máy local.
 */
public class LoginTest extends BaseTest {

    @Test
    @DisplayName("TC-LOGIN-01: Hiển thị đầy đủ form đăng nhập khi mở trang login.jsp")
    public void testLoginFormDisplay() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(baseUrl);

        assertTrue(loginPage.isUsernameInputDisplayed(), "Ô nhập tên đăng nhập/email phải hiển thị");
        assertTrue(loginPage.getPageTitle().contains("Đăng nhập"), "Tiêu đề trang phải có từ khóa Đăng nhập");
    }

    @Test
    @DisplayName("TC-LOGIN-02: Đăng nhập thành công với tài khoản quản trị/nhân viên")
    public void testLoginSuccess() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(baseUrl);

        // Thực hiện đăng nhập với thông tin hợp lệ
        loginPage.login("admin", "123456");

        // Chờ chuyển hướng trang bằng WebDriverWait
        boolean isRedirected = loginPage.waitForUrlContains("product");
        assertTrue(isRedirected, "Sau khi đăng nhập thành công phải chuyển hướng tới trang sản phẩm/quản trị");
    }

    @Test
    @DisplayName("TC-LOGIN-03: Đăng nhập thất bại khi nhập sai thông tin và hiển thị thông báo lỗi")
    public void testLoginFailure_InvalidCredentials() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(baseUrl);

        loginPage.login("errorUser", "wrongPass");

        assertTrue(loginPage.isErrorMessageDisplayed(), "Phải hiển thị thông báo lỗi khi thông tin không chính xác");
    }

    @Test
    @DisplayName("TC-LOGIN-04: Điều hướng thành công từ trang Login sang trang Register")
    public void testNavigateToRegisterPage() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(baseUrl);

        loginPage.clickRegister();

        RegisterPage registerPage = new RegisterPage(driver);
        boolean isAtRegister = registerPage.waitForUrlContains("register");
        assertTrue(isAtRegister, "Trình duyệt phải điều hướng sang trang register");
    }
}
