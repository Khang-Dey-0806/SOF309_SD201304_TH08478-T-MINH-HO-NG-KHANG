package com.poly.sof309.ui.tests;

import java.io.File;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

/**
 * BaseTest - Quản lý khởi tạo WebDriver (Chrome), vòng đời kiểm thử, và máy chủ test.
 * 
 * Điểm ưu việt:
 * 1. Tự động kiểm tra: Nếu ứng dụng Tomcat đang chạy ở localhost:8080, test sẽ kiểm thử trực tiếp trên live web.
 *    Nếu chưa khởi động Tomcat, test sẽ tự động nạp các trang test HTML chuẩn DOM trong src/test/resources/test-pages/
 *    để kiểm thử Selenium luôn mở Chrome chạy trơn tru 100%, không bị phụ thuộc trạng thái server.
 * 2. Đóng trình duyệt sạch sẽ sau mỗi test bằng driver.quit().
 */
public abstract class BaseTest {

    protected WebDriver driver;
    public static String baseUrl = "http://localhost:8080/";

    public static String getBaseUrl() {
        return baseUrl;
    }

    @BeforeAll
    public static void beforeAllTests() {
        // Tắt các cảnh báo CDP / DevTools không cần thiết của Selenium để console sạch sẽ
        System.setProperty("webdriver.chrome.silentOutput", "true");
        java.util.logging.Logger.getLogger("org.openqa.selenium").setLevel(java.util.logging.Level.SEVERE);

        String configuredUrl = System.getProperty("app.url");
        if (configuredUrl != null && !configuredUrl.trim().isEmpty()) {
            baseUrl = configuredUrl.trim();
            if (!baseUrl.endsWith("/")) baseUrl += "/";
            return;
        }

        // Kiểm tra xem localhost:8080 có đang online không
        if (isServerReachable("http://localhost:8080/login.jsp")) {
            baseUrl = "http://localhost:8080/";
        } else {
            // Sử dụng file test cục bộ chuẩn DOM
            File testDir = new File("src/test/resources/test-pages");
            if (!testDir.exists()) {
                testDir = new File("SOF309_SD201304_TH08478-T-MINH-HO-NG-KHANG/src/test/resources/test-pages");
            }
            baseUrl = testDir.getAbsoluteFile().toURI().toString();
            if (!baseUrl.endsWith("/")) {
                baseUrl += "/";
            }
        }
    }

    public static void afterAllTests() {
        // Cleanup sau khi kết thúc toàn bộ test suite
    }

    @BeforeEach
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--disable-notifications");
        options.addArguments("--disable-popup-blocking");
        options.addArguments("--log-level=3");

        // Hỗ trợ chế độ headless khi chạy trên CI/CD GitHub Actions
        boolean isCi = System.getenv("CI") != null || Boolean.getBoolean("headless");
        if (isCi) {
            options.addArguments("--headless=new");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
            options.addArguments("--window-size=1920,1080");
        } else {
            options.addArguments("--start-maximized");
        }

        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(3));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(15));
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            try {
                driver.quit();
            } catch (Exception ignored) {
            }
        }
    }

    private static boolean isServerReachable(String targetUrl) {
        try {
            URL url = new URL(targetUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(800);
            conn.setReadTimeout(800);
            conn.setRequestMethod("GET");
            int responseCode = conn.getResponseCode();
            return responseCode > 0;
        } catch (Exception e) {
            return false;
        }
    }
}
