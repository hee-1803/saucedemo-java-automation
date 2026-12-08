package tests;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.InventoryPage;
import pages.LoginPage;

public class LoginTest extends BaseTest {

    @DataProvider(name = "invalidLoginData")
    public Object[][] getInvalidLoginData() {
        return new Object[][] {
                // { username, password, thông báo lỗi mong đợi }
                { "standard_user", "mat_khau_sai", "Username and password do not match" },
                { "locked_out_user", "secret_sauce", "Sorry, this user has been locked out." },
                { "", "secret_sauce", "Username is required" },
                { "standard_user", "", "Password is required" }
        };
    }

    @Test
    public void testLoginSuccess() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("standard_user", "secret_sauce");

        Assert.assertTrue(driver.getCurrentUrl().contains("inventory.html"), "Đăng nhập thất bại!");
    }

    @Test(dataProvider = "invalidLoginData")
    public void testLoginInvalid(String username, String password, String expectedError) {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(username, password);

        String actualError = loginPage.getErrorMessage();
        Assert.assertTrue(actualError.contains(expectedError),
                "Thông báo lỗi không khớp! Mong đợi chứa: " + expectedError + " | Thực tế: " + actualError);
    }

    @Test
    public void testAddProductToCart() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("standard_user", "secret_sauce");

        InventoryPage inventoryPage = new InventoryPage(driver);
        inventoryPage.addBackpackToCart();

        Assert.assertEquals(inventoryPage.getCartItemCount(), "1", "Số lượng trong giỏ hàng không đúng!");
    }
    @Test
    public void testLogoutSuccess() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("standard_user", "secret_sauce");

        InventoryPage inventoryPage = new InventoryPage(driver);
        inventoryPage.logout();

        Assert.assertEquals(driver.getCurrentUrl(), "https://www.saucedemo.com/", "Đăng xuất thất bại!");
    }
}