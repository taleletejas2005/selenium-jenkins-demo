package assignments;

import java.time.Duration;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class SauceDemoTest {

    private WebDriver driver;
    private WebDriverWait wait;
    private static final String BASE_URL = "https://www.saucedemo.com/";

    @BeforeMethod
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.get(BASE_URL);
    }

    @Test(priority = 1, description = "Verify login using textboxes and submit button")
    public void tc01_loginWithTextboxAndButton() {
        WebElement usernameField = driver.findElement(By.id("user-name"));
        Assert.assertTrue(usernameField.isDisplayed(), "Username textbox should be displayed");
        usernameField.sendKeys("wrong_user");
        usernameField.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        usernameField.sendKeys("standard_user");

        WebElement passwordField = driver.findElement(By.cssSelector("input[data-test='password']"));
        passwordField.sendKeys("secret_sauce");

        WebElement loginButton = driver.findElement(By.id("login-button"));
        Assert.assertTrue(loginButton.isEnabled(), "Login button should be enabled");
        loginButton.click();

        String pageTitle = driver.findElement(By.cssSelector("span.title")).getText();
        Assert.assertEquals(pageTitle, "Products", "Expected Products page after login");

        // Example radio button interaction pattern (click + isSelected assertion)
        List<WebElement> radios = driver.findElements(By.xpath("//input[@type='radio']"));
        if (!radios.isEmpty()) {
            WebElement firstRadio = radios.get(0);
            firstRadio.click();
            Assert.assertTrue(firstRadio.isSelected(), "Radio button should be selected");
        }
    }

    @Test(priority = 2, dependsOnMethods = "tc01_loginWithTextboxAndButton",
    	      description = "Sort products using dropdown and assert price order")
    	public void tc02_sortProductsDropdown() {
    	    loginAsStandardUser();

    	    WebElement sortDropdownEl = wait.until(
    	            ExpectedConditions.elementToBeClickable(By.xpath("//select[@class='product_sort_container']"))
    	    );
    	    new Select(sortDropdownEl).selectByValue("lohi");

    	    // Re-find the dropdown after DOM update to avoid StaleElementReferenceException
    	    Select refreshedSelect = new Select(
    	            wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//select[@class='product_sort_container']")))
    	    );
    	    Assert.assertEquals(
    	            refreshedSelect.getFirstSelectedOption().getText().trim(),
    	            "Price (low to high)",
    	            "Dropdown selection should be Price (low to high)"
    	    );

    	    List<WebElement> priceElements = wait.until(
    	            ExpectedConditions.visibilityOfAllElementsLocatedBy(By.cssSelector(".inventory_item_price"))
    	    );
    	    double firstPrice = Double.parseDouble(priceElements.get(0).getText().replace("$", ""));
    	    double lastPrice = Double.parseDouble(priceElements.get(priceElements.size() - 1).getText().replace("$", ""));
    	    Assert.assertTrue(firstPrice <= lastPrice, "Lowest price should appear before highest price");
    	}

    @Test(priority = 3, dependsOnMethods = "tc02_sortProductsDropdown",
          description = "Add backpack to cart and verify cart badge count")
    public void tc03_addProductToCart() {
        loginAsStandardUser();

        WebElement addBackpackBtn = driver.findElement(By.id("add-to-cart-sauce-labs-backpack"));
        addBackpackBtn.click();

        WebElement removeBtn = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.xpath("//button[@id='remove-sauce-labs-backpack']"))
        );
        Assert.assertEquals(removeBtn.getText().trim(), "Remove", "Button text should change to Remove");

        String badgeCount = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("span.shopping_cart_badge"))
        ).getText().trim();
        Assert.assertEquals(badgeCount, "1", "Shopping cart badge should show 1 item");
    }

    private void loginAsStandardUser() {
        driver.findElement(By.id("user-name")).sendKeys("standard_user");
        driver.findElement(By.id("password")).sendKeys("secret_sauce");
        driver.findElement(By.id("login-button")).click();
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
