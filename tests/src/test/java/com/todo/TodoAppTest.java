package com.todo;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.*;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;
import java.time.Duration;

public class TodoAppTest {

    WebDriver driver;
    String baseUrl = "http://localhost:5173";

    @BeforeClass
    public void setup() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-gpu");
        options.addArguments("--window-size=1920,1080");
        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
    }

    @Test(priority = 1)
    public void testPageLoads() {
        driver.get(baseUrl);
        Assert.assertNotNull(driver.getTitle());
    }

    @Test(priority = 2)
    public void testPageTitle() {
        driver.get(baseUrl);
        String title = driver.getTitle();
        Assert.assertFalse(title.isEmpty());
    }

    @Test(priority = 3)
    public void testInputFieldExists() {
        driver.get(baseUrl);
        WebElement input = driver.findElement(By.tagName("input"));
        Assert.assertTrue(input.isDisplayed());
    }

    @Test(priority = 4)
    public void testAddButtonExists() {
        driver.get(baseUrl);
        WebElement btn = driver.findElement(By.tagName("button"));
        Assert.assertTrue(btn.isDisplayed());
    }

    @Test(priority = 5)
    public void testAddTodo() {
        driver.get(baseUrl);
        WebElement input = driver.findElement(By.tagName("input"));
        input.sendKeys("Test Task 1");
        driver.findElement(By.tagName("button")).click();
        new WebDriverWait(driver, Duration.ofSeconds(5))
            .until(d -> d.getPageSource().contains("Test Task 1"));
        Assert.assertTrue(driver.getPageSource().contains("Test Task 1"));
    }

    @Test(priority = 6)
    public void testInputClearsAfterAdd() {
        driver.get(baseUrl);
        WebElement input = driver.findElement(By.tagName("input"));
        input.sendKeys("Test Task 2");
        driver.findElement(By.tagName("button")).click();
        new WebDriverWait(driver, Duration.ofSeconds(5))
            .until(d -> d.findElement(By.tagName("input")).getAttribute("value").equals(""));
        Assert.assertEquals(input.getAttribute("value"), "");
    }

    @Test(priority = 7)
    public void testAddMultipleTodos() {
        driver.get(baseUrl);
        String[] tasks = {"Task A", "Task B", "Task C"};
        for (String task : tasks) {
            driver.findElement(By.tagName("input")).sendKeys(task);
            driver.findElement(By.tagName("button")).click();
            try { Thread.sleep(500); } catch (Exception e) {}
        }
        String pageText = driver.getPageSource();
        for (String task : tasks) {
            Assert.assertTrue(pageText.contains(task));
        }
    }

    @Test(priority = 8)
    public void testTodoAppearsInList() {
        driver.get(baseUrl);
        driver.findElement(By.tagName("input")).sendKeys("List Check Task");
        driver.findElement(By.tagName("button")).click();
        new WebDriverWait(driver, Duration.ofSeconds(5))
            .until(d -> d.getPageSource().contains("List Check Task"));
        Assert.assertTrue(driver.getPageSource().contains("List Check Task"));
    }

    @Test(priority = 9)
    public void testDeleteTodo() {
        driver.get(baseUrl);
        driver.findElement(By.tagName("input")).sendKeys("Delete Me");
        driver.findElement(By.tagName("button")).click();
        new WebDriverWait(driver, Duration.ofSeconds(5))
            .until(d -> d.getPageSource().contains("Delete Me"));
        WebElement deleteBtn = driver.findElements(By.tagName("button"))
            .stream().filter(b -> b.getText().toLowerCase().contains("delete")
                || b.getAttribute("class").toLowerCase().contains("delete"))
            .findFirst().orElse(null);
        if (deleteBtn != null) deleteBtn.click();
        try { Thread.sleep(1000); } catch (Exception e) {}
        Assert.assertFalse(driver.getPageSource().contains("Delete Me"));
    }

    @Test(priority = 10)
    public void testCompleteTodo() {
        driver.get(baseUrl);
        driver.findElement(By.tagName("input")).sendKeys("Complete Me");
        driver.findElement(By.tagName("button")).click();
        new WebDriverWait(driver, Duration.ofSeconds(5))
            .until(d -> d.getPageSource().contains("Complete Me"));
        WebElement item = driver.findElements(By.tagName("li")).stream()
            .filter(li -> li.getText().contains("Complete Me"))
            .findFirst().orElse(null);
        if (item != null) item.click();
        Assert.assertNotNull(item);
    }

    @Test(priority = 11)
    public void testPageHasHeader() {
        driver.get(baseUrl);
        String source = driver.getPageSource();
        Assert.assertTrue(source.contains("TODO") || source.contains("Todo") || source.contains("todo"));
    }

    @Test(priority = 12)
    public void testAddTodoWithEnterKey() {
        driver.get(baseUrl);
        WebElement input = driver.findElement(By.tagName("input"));
        input.sendKeys("Enter Key Task");
        input.sendKeys(Keys.RETURN);
        new WebDriverWait(driver, Duration.ofSeconds(5))
            .until(d -> d.getPageSource().contains("Enter Key Task"));
        Assert.assertTrue(driver.getPageSource().contains("Enter Key Task"));
    }

    @Test(priority = 13)
    public void testApiGetTodos() throws Exception {
        java.net.URL url = new java.net.URL("http://localhost:5000/todos");
        java.net.HttpURLConnection con = (java.net.HttpURLConnection) url.openConnection();
        con.setRequestMethod("GET");
        int status = con.getResponseCode();
        Assert.assertEquals(status, 200);
    }

    @Test(priority = 14)
    public void testApiAddTodo() throws Exception {
        java.net.URL url = new java.net.URL("http://localhost:5000/todos");
        java.net.HttpURLConnection con = (java.net.HttpURLConnection) url.openConnection();
        con.setRequestMethod("POST");
        con.setRequestProperty("Content-Type", "application/json");
        con.setDoOutput(true);
        String body = "{\"title\": \"API Test Task\"}";
        con.getOutputStream().write(body.getBytes());
        int status = con.getResponseCode();
        Assert.assertEquals(status, 201);
    }

    @Test(priority = 15)
    public void testPageIsResponsive() {
        driver.manage().window().setSize(new Dimension(375, 812));
        driver.get(baseUrl);
        WebElement input = driver.findElement(By.tagName("input"));
        Assert.assertTrue(input.isDisplayed());
        driver.manage().window().setSize(new Dimension(1920, 1080));
    }

    @Test(priority = 16)
    public void testMultipleAddAndVerify() {
        driver.get(baseUrl);
        driver.findElement(By.tagName("input")).sendKeys("Final Task");
        driver.findElement(By.tagName("button")).click();
        new WebDriverWait(driver, Duration.ofSeconds(5))
            .until(d -> d.getPageSource().contains("Final Task"));
        Assert.assertTrue(driver.getPageSource().contains("Final Task"));
    }

    @Test(priority = 17)
    public void testBodyExists() {
        driver.get(baseUrl);
        WebElement body = driver.findElement(By.tagName("body"));
        Assert.assertNotNull(body);
    }

    @AfterClass
    public void teardown() {
        if (driver != null) driver.quit();
    }
}
