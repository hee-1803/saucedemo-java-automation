package tests;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.InventoryPage;
import pages.LoginPage;
import utils.JsonDataReader;

public class LoginTest extends BaseTest {

    @DataProvider(name = "invalidLoginData")
    public Object[][] getInvalidLoginData() {
        return JsonDataReader.getLoginData("src/test/resources/loginData.json");
    }

    @Test
    public void testLoginSuccess() {
        LoginPage loginPage = new LoginPage(getDriver());
        loginPage.login("standard_user", "secret_sauce");

        Assert.assertTrue(getDriver().getCurrentUrl().contains("inventory.html"), "Đăng nhập thất bại!");
    }

    @Test(dataProvider = "invalidLoginData")
    public void testLoginInvalid(String username, String password, String expectedError) {
        LoginPage loginPage = new LoginPage(getDriver());
        loginPage.login(username, password);

        String actualError = loginPage.getErrorMessage();
        Assert.assertTrue(actualError.contains(expectedError),
                "Thông báo lỗi không khớp! Mong đợi chứa: " + expectedError + " | Thực tế: " + actualError);
    }

    @Test
    public void testAddProductToCart() {
        LoginPage loginPage = new LoginPage(getDriver());
        loginPage.login("standard_user", "secret_sauce");

        InventoryPage inventoryPage = new InventoryPage(getDriver());
        inventoryPage.addBackpackToCart();

        Assert.assertEquals(inventoryPage.getCartItemCount(), "1", "Số lượng trong giỏ hàng không đúng!");
    }
    @Test
    public void testLogoutSuccess() {
        LoginPage loginPage = new LoginPage(getDriver());
        loginPage.login("standard_user", "secret_sauce");

        InventoryPage inventoryPage = new InventoryPage(getDriver());
        inventoryPage.logout();

        Assert.assertEquals(getDriver().getCurrentUrl(), "https://www.saucedemo.com/", "Đăng xuất thất bại!");
    }

}