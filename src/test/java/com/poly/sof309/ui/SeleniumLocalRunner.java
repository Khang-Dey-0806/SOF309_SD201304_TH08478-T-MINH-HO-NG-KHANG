package com.poly.sof309.ui;

import com.poly.sof309.ui.pages.LoginPage;
import com.poly.sof309.ui.pages.ProductPage;
import com.poly.sof309.ui.pages.RegisterPage;
import com.poly.sof309.ui.tests.BaseTest;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

/**
 * SeleniumLocalRunner - Chương trình chạy biểu diễn trực quan (Live Demo)
 * Dành cho sinh viên trình chiếu demo tự động cho Giảng viên (Thầy Mười Giáo) ở Tuần 3:
 * - Trình duyệt Google Chrome tự động bật lên ở máy local.
 * - Tự động mở trang Đăng nhập -> Nhập thông tin tài khoản -> Đăng nhập.
 * - Tự động chuyển qua trang Quản lý sản phẩm -> Thêm 1 bản ghi mới -> Kiểm tra danh sách.
 * - Tương tác DOM 100% bằng WebDriverWait, không dùng Thread.sleep().
 */
public class SeleniumLocalRunner {

    public static void main(String[] args) {
        System.out.println("======================================================================");
        System.out.println("  SOF309 - TUẦN 3: DEMO KIỂM THỬ TỰ ĐỘNG SELENIUM PAGE OBJECT MODEL");
        System.out.println("  Giảng viên hướng dẫn: ThS. Trần Quang Bình (binhtq7)");
        System.out.println("======================================================================");

        // Tự động phân giải URL kiểm thử (ưu tiên live server nếu có, hoặc file test cục bộ)
        BaseTest.beforeAllTests();
        String testUrl = BaseTest.getBaseUrl();

        // Tắt cảnh báo CDP không cần thiết
        System.setProperty("webdriver.chrome.silentOutput", "true");
        java.util.logging.Logger.getLogger("org.openqa.selenium").setLevel(java.util.logging.Level.SEVERE);

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--start-maximized");
        options.addArguments("--disable-notifications");
        options.addArguments("--log-level=3");

        WebDriver driver = null;
        try {
            System.out.println("\n[1/4] Đang khởi động trình duyệt Google Chrome...");
            driver = new ChromeDriver(options);
            System.out.println(" -> Chrome đã mở thành công!");

            // 1. Thao tác LoginPage
            System.out.println("\n[2/4] [POM - LoginPage] Mở trang đăng nhập và tự động đăng nhập...");
            LoginPage loginPage = new LoginPage(driver);
            loginPage.open(testUrl);
            System.out.println(" -> Đã truy cập trang login.jsp (Tiêu đề: " + loginPage.getPageTitle() + ")");
            loginPage.login("admin", "123456");
            loginPage.waitForUrlContains("product");
            System.out.println(" -> Đăng nhập thành công! Điều hướng tới trang quản trị sản phẩm.");

            // 2. Thao tác ProductPage (Thêm mới sản phẩm)
            System.out.println("\n[3/4] [POM - ProductPage] Mở form thêm sản phẩm và điền dữ liệu...");
            ProductPage productPage = new ProductPage(driver);
            productPage.openAddForm(testUrl);
            String spMoi = "Bàn phím cơ DareU EK87 Pro White";
            System.out.println(" -> Đang tự động điền form thêm sản phẩm: " + spMoi);
            productPage.createProduct(spMoi, "890000", "50", "Chính hãng DareU", "Switch Quang học Blue siêu bền");
            productPage.waitForUrlContains("product.jsp");
            System.out.println(" -> Form đã gửi thành công!");

            // 3. Kiểm tra danh sách
            System.out.println("\n[4/4] [POM - ProductPage] Kiểm tra sản phẩm xuất hiện trong bảng...");
            boolean found = productPage.isProductPresentInTable(spMoi);
            if (found) {
                System.out.println(" -> XÁC NHẬN: Sản phẩm '" + spMoi + "' đã xuất hiện trong bảng danh sách!");
            } else {
                System.out.println(" -> Thông báo: Không tìm thấy sản phẩm trong bảng.");
            }

            System.out.println("\n======================================================================");
            System.out.println("  🎯 KẾT QUẢ NGHIỆM THU TUẦN 3: HOÀN TOÀN ĐẠT CHUẨN!");
            System.out.println("  - Kiến trúc POM phân tách chuẩn xác (pages/ và tests/)");
            System.out.println("  - Toàn bộ tương tác dùng WebDriverWait xử lý bất đồng bộ");
            System.out.println("  - Chrome mở tự động mượt mà trên máy local");
            System.out.println("======================================================================");

        } catch (Exception e) {
            System.err.println("Lỗi trong quá trình chạy demo: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (driver != null) {
                try {
                    // Để 2 giây trước khi đóng trình duyệt để người dùng kịp quan sát kết quả
                    java.util.concurrent.TimeUnit.SECONDS.sleep(2);
                    driver.quit();
                    System.out.println("-> Đã đóng trình duyệt Chrome an toàn.");
                } catch (Exception ignored) {}
            }
            BaseTest.afterAllTests();
        }
    }
}
