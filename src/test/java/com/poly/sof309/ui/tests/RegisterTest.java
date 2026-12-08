package com.poly.sof309.ui.tests;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.poly.sof309.ui.pages.LoginPage;
import com.poly.sof309.ui.pages.RegisterPage;

/**
 * RegisterTest - Kịch bản kiểm thử tự động giao diện Đăng ký tài khoản
 * Tuân thủ mô hình Page Object Model (POM):
 * Sử dụng RegisterPage để thao tác và WebDriverWait để đồng bộ trạng thái giao diện.
 */
public class RegisterTest extends BaseTest {

    @Test
    @DisplayName("TC-REG-01: Hiển thị đầy đủ form đăng ký trên trang register.jsp")
    public void testRegisterFormDisplay() {
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(baseUrl);

        assertTrue(registerPage.isFormReady(), "Form đăng ký phải hiển thị đầy đủ các trường nhập liệu");
    }

    @Test
    @DisplayName("TC-REG-02: Đăng ký thành công với thông tin hợp lệ và điều hướng về trang Login")
    public void testRegisterSuccess() {
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(baseUrl);

        registerPage.register(
            "student_poly",
            "student@poly.edu.vn",
            "Nguyen Van Test",
            "0987654321",
            "Toa nha FPT Polytechnic, Hanoi",
            "Pass@123456",
            "Pass@123456"
        );

        // Chờ chuyển hướng trang
        boolean redirectedToLogin = registerPage.waitForUrlContains("login");
        assertTrue(redirectedToLogin, "Sau khi đăng ký thành công phải chuyển hướng sang trang đăng nhập");
    }

    @Test
    @DisplayName("TC-REG-03: Báo lỗi khi mật khẩu xác nhận không khớp")
    public void testRegisterPasswordMismatch() {
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(baseUrl);

        registerPage.register(
            "student_poly",
            "student@poly.edu.vn",
            "Nguyen Van Test",
            "0987654321",
            "Dia chi test",
            "Pass@123456",
            "Pass@999999" // Không khớp
        );

        assertTrue(registerPage.isMessageDisplayed(), "Phải hiển thị cảnh báo lỗi mật khẩu xác nhận không khớp");
    }

    @Test
    @DisplayName("TC-REG-04: Điều hướng quay lại trang Đăng nhập từ liên kết")
    public void testNavigateBackToLogin() {
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(baseUrl);

        registerPage.clickLoginLink();

        LoginPage loginPage = new LoginPage(driver);
        boolean atLogin = loginPage.waitForUrlContains("login");
        assertTrue(atLogin, "Phải quay về trang đăng nhập khi nhấn Đăng nhập ngay");
    }
}
